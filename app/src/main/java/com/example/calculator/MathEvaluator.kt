package com.example.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.PI
import kotlin.math.E
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

sealed class EvalResult {
    data class Success(val value: Double, val formatted: String) : EvalResult()
    data class Failure(val reason: EvalError) : EvalResult()
}

enum class EvalError {
    SYNTAX,
    DIVIDE_BY_ZERO,
    DOMAIN,
    OVERFLOW,
}

object MathEvaluator {

    private val symbols = DecimalFormatSymbols(Locale.US)
    private val standardFormat = DecimalFormat("#,##0.##########", symbols)
    private val scientificFormat = DecimalFormat("0.######E0", symbols)

    fun evaluate(rawExpression: String, isDegreeMode: Boolean = true): EvalResult {
        val cleaned = rawExpression
            .replace(",", "")
            .replace(" ", "")
            .replace("−", "-")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("√", "sqrt")

        if (cleaned.isBlank()) {
            return EvalResult.Failure(EvalError.SYNTAX)
        }

        return try {
            val tokens = tokenize(cleaned)
            if (tokens.isEmpty()) return EvalResult.Failure(EvalError.SYNTAX)
            val parser = Parser(tokens, isDegreeMode)
            val value = parser.parseExpression()
            if (!parser.isAtEnd()) {
                return EvalResult.Failure(EvalError.SYNTAX)
            }
            if (value.isNaN()) {
                return EvalResult.Failure(EvalError.DOMAIN)
            }
            if (value.isInfinite()) {
                return EvalResult.Failure(EvalError.DIVIDE_BY_ZERO)
            }
            EvalResult.Success(value = value, formatted = formatNumber(value))
        } catch (e: DivideByZeroException) {
            EvalResult.Failure(EvalError.DIVIDE_BY_ZERO)
        } catch (e: DomainException) {
            EvalResult.Failure(EvalError.DOMAIN)
        } catch (e: OverflowException) {
            EvalResult.Failure(EvalError.OVERFLOW)
        } catch (e: SyntaxException) {
            EvalResult.Failure(EvalError.SYNTAX)
        }
    }

    fun formatNumber(rawValue: Double): String {
        val normalized = if (abs(rawValue) < 1e-12) 0.0 else rawValue
        if (normalized.isNaN() || normalized.isInfinite()) return "Error"

        // Clean binary floating point noise such as 0.1 + 0.2 = 0.30000000000000004
        val rounded = BigDecimal.valueOf(normalized)
            .round(MathContext(12))
            .stripTrailingZeros()
            .toDouble()

        val absVal = abs(rounded)
        return if (absVal != 0.0 && (absVal >= 1e12 || absVal < 1e-7)) {
            scientificFormat.format(rounded)
        } else {
            standardFormat.format(if (abs(rounded) < 1e-12) 0.0 else rounded)
        }
    }

    fun stripFormatting(displayNumber: String): String {
        return displayNumber.replace(",", "")
    }

    private sealed interface Token {
        data class Number(val value: Double) : Token
        data class Op(val char: Char) : Token
        data class Func(val name: String) : Token
        data class Const(val value: Double) : Token
        data object LParen : Token
        data object RParen : Token
        data object Percent : Token
        data object Factorial : Token
    }

    private fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            when {
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var dotCount = 0
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
                        if (input[i] == '.') dotCount++
                        if (dotCount > 1) throw SyntaxException()
                        i++
                    }
                    // Handle scientific notation like 1.5E10 or 1.5e-4
                    if (i < input.length && (input[i] == 'E' || input[i] == 'e')) {
                        val nextIdx = i + 1
                        if (nextIdx < input.length && (input[nextIdx].isDigit() || input[nextIdx] == '+' || input[nextIdx] == '-')) {
                            i++ // consume E
                            if (input[i] == '+' || input[i] == '-') i++
                            if (i >= input.length || !input[i].isDigit()) throw SyntaxException()
                            while (i < input.length && input[i].isDigit()) i++
                        }
                    }
                    val numStr = input.substring(start, i)
                    val value = numStr.toDoubleOrNull() ?: throw SyntaxException()
                    maybeInsertImplicitMultiply(tokens)
                    tokens.add(Token.Number(value))
                }

                ch == 'π' -> {
                    maybeInsertImplicitMultiply(tokens)
                    tokens.add(Token.Const(PI))
                    i++
                }

                ch == 'e' -> {
                    maybeInsertImplicitMultiply(tokens)
                    tokens.add(Token.Const(E))
                    i++
                }

                ch == '(' -> {
                    maybeInsertImplicitMultiply(tokens)
                    tokens.add(Token.LParen)
                    i++
                }

                ch == ')' -> {
                    tokens.add(Token.RParen)
                    i++
                }

                ch == '%' -> {
                    tokens.add(Token.Percent)
                    i++
                }

                ch == '!' -> {
                    tokens.add(Token.Factorial)
                    i++
                }

                ch in listOf('+', '-', '*', '/', '^') -> {
                    tokens.add(Token.Op(ch))
                    i++
                }

                ch.isLetter() -> {
                    val start = i
                    while (i < input.length && input[i].isLetter()) i++
                    val name = input.substring(start, i).lowercase(Locale.US)
                    when (name) {
                        "sin", "cos", "tan", "ln", "log", "sqrt" -> {
                            maybeInsertImplicitMultiply(tokens)
                            tokens.add(Token.Func(name))
                        }
                        "pi" -> {
                            maybeInsertImplicitMultiply(tokens)
                            tokens.add(Token.Const(PI))
                        }
                        else -> throw SyntaxException()
                    }
                }

                else -> throw SyntaxException()
            }
        }
        return tokens
    }

    private fun maybeInsertImplicitMultiply(tokens: MutableList<Token>) {
        val last = tokens.lastOrNull() ?: return
        if (last is Token.Number || last is Token.Const || last is Token.RParen || last is Token.Percent || last is Token.Factorial) {
            tokens.add(Token.Op('*'))
        }
    }

    private class Parser(
        private val tokens: List<Token>,
        private val isDegreeMode: Boolean,
    ) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= tokens.size

        private fun peek(): Token? = tokens.getOrNull(pos)

        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val op = peek() as? Token.Op ?: break
                if (op.char != '+' && op.char != '-') break
                consume()
                val right = parseTerm()
                left = if (op.char == '+') left + right else left - right
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parsePower()
            while (true) {
                val op = peek() as? Token.Op ?: break
                if (op.char != '*' && op.char != '/') break
                consume()
                val right = parsePower()
                left = if (op.char == '*') {
                    left * right
                } else {
                    if (right == 0.0) throw DivideByZeroException()
                    left / right
                }
            }
            return left
        }

        private fun parsePower(): Double {
            val base = parseUnary()
            val op = peek() as? Token.Op
            if (op != null && op.char == '^') {
                consume()
                val exponent = parsePower() // Right-associative
                val result = base.pow(exponent)
                if (result.isNaN()) throw DomainException()
                if (result.isInfinite()) throw OverflowException()
                return result
            }
            return base
        }

        private fun parseUnary(): Double {
            val op = peek() as? Token.Op
            if (op != null && (op.char == '+' || op.char == '-')) {
                consume()
                val value = parseUnary()
                return if (op.char == '-') -value else value
            }
            return parsePostfix()
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                when (peek()) {
                    is Token.Percent -> {
                        consume()
                        value /= 100.0
                    }
                    is Token.Factorial -> {
                        consume()
                        value = factorial(value)
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            val token = peek() ?: throw SyntaxException()
            return when (token) {
                is Token.Number -> {
                    consume()
                    token.value
                }
                is Token.Const -> {
                    consume()
                    token.value
                }
                is Token.LParen -> {
                    consume()
                    val inner = parseExpression()
                    if (peek() !is Token.RParen) throw SyntaxException()
                    consume()
                    inner
                }
                is Token.Func -> {
                    consume()
                    val arg = if (peek() is Token.LParen) {
                        consume()
                        val inner = parseExpression()
                        if (peek() !is Token.RParen) throw SyntaxException()
                        consume()
                        inner
                    } else {
                        parseUnary()
                    }
                    applyFunction(token.name, arg)
                }
                else -> throw SyntaxException()
            }
        }

        private fun applyFunction(name: String, arg: Double): Double {
            val angle = if (isDegreeMode) Math.toRadians(arg) else arg
            return when (name) {
                "sin" -> cleanTrig(sin(angle))
                "cos" -> cleanTrig(cos(angle))
                "tan" -> {
                    val c = cleanTrig(cos(angle))
                    if (c == 0.0) throw DomainException()
                    cleanTrig(tan(angle))
                }
                "ln" -> {
                    if (arg <= 0.0) throw DomainException()
                    ln(arg)
                }
                "log" -> {
                    if (arg <= 0.0) throw DomainException()
                    log10(arg)
                }
                "sqrt" -> {
                    if (arg < 0.0) throw DomainException()
                    sqrt(arg)
                }
                else -> throw SyntaxException()
            }
        }

        private fun cleanTrig(value: Double): Double = if (abs(value) < 1e-12) 0.0 else value

        private fun factorial(n: Double): Double {
            if (n < 0.0 || n > 170.0 || abs(n - n.toLong()) > 1e-9) {
                throw DomainException()
            }
            val intVal = n.toInt()
            var acc = 1.0
            for (k in 2..intVal) {
                acc *= k
            }
            if (acc.isInfinite()) throw OverflowException()
            return acc
        }
    }

    private class SyntaxException : RuntimeException()
    private class DivideByZeroException : RuntimeException()
    private class DomainException : RuntimeException()
    private class OverflowException : RuntimeException()
}
