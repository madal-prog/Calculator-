package com.example.calculator

import androidx.lifecycle.ViewModel
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private var nextHistoryId = 1L

    fun appendDigit(digit: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            // Prevent multiple leading zeros like "00" at the start of a number token
            val updated = if (digit == "0" && isTrailingZeroToken(base)) {
                base
            } else if (base == "0" && digit != ".") {
                digit
            } else {
                base + digit
            }
            withLivePreview(state.copy(expression = updated, justEvaluated = false, error = null))
        }
    }

    fun appendDecimal() {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val lastToken = currentNumberToken(base)
            if (lastToken.contains(".")) return@update state

            val updated = when {
                base.isEmpty() -> "0."
                lastToken.isEmpty() -> "${base}0."
                else -> "$base."
            }
            withLivePreview(state.copy(expression = updated, justEvaluated = false, error = null))
        }
    }

    fun appendOperator(operator: String) {
        _uiState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) {
                if (operator == "−") {
                    return@update withLivePreview(
                        state.copy(expression = "−", justEvaluated = false, error = null)
                    )
                }
                return@update state
            }

            val lastChar = expr.last().toString()
            val updated = when {
                expr == "−" && operator != "−" -> expr
                lastChar in BINARY_OPERATORS -> expr.dropLast(1) + operator
                lastChar == "(" && operator != "−" -> expr
                else -> expr + operator
            }
            withLivePreview(state.copy(expression = updated, justEvaluated = false, error = null))
        }
    }

    fun appendFunction(funcPrefix: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            withLivePreview(
                state.copy(
                    expression = base + funcPrefix,
                    justEvaluated = false,
                    error = null,
                )
            )
        }
    }

    fun appendConstant(symbol: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            withLivePreview(
                state.copy(
                    expression = base + symbol,
                    justEvaluated = false,
                    error = null,
                )
            )
        }
    }

    fun appendSmartParenthesis() {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val openCount = base.count { it == '(' }
            val closeCount = base.count { it == ')' }
            val lastChar = base.lastOrNull()
            val shouldClose = openCount > closeCount &&
                lastChar != null &&
                lastChar != '(' &&
                lastChar.toString() !in BINARY_OPERATORS

            val updated = base + if (shouldClose) ")" else "("
            withLivePreview(state.copy(expression = updated, justEvaluated = false, error = null))
        }
    }

    fun appendPercent() {
        _uiState.update { state ->
            val expr = state.expression
            val lastChar = expr.lastOrNull() ?: return@update state
            if (lastChar.isDigit() || lastChar == ')' || lastChar == 'π' || lastChar == 'e') {
                withLivePreview(
                    state.copy(
                        expression = "$expr%",
                        justEvaluated = false,
                        error = null,
                    )
                )
            } else {
                state
            }
        }
    }

    fun appendSquare() {
        _uiState.update { state ->
            val expr = state.expression
            val lastChar = expr.lastOrNull() ?: return@update state
            if (lastChar.isDigit() || lastChar == ')' || lastChar == 'π' || lastChar == 'e') {
                withLivePreview(
                    state.copy(
                        expression = "$expr^2",
                        justEvaluated = false,
                        error = null,
                    )
                )
            } else {
                state
            }
        }
    }

    fun appendFactorial() {
        _uiState.update { state ->
            val expr = state.expression
            val lastChar = expr.lastOrNull() ?: return@update state
            if (lastChar.isDigit() || lastChar == ')') {
                withLivePreview(
                    state.copy(
                        expression = "$expr!",
                        justEvaluated = false,
                        error = null,
                    )
                )
            } else {
                state
            }
        }
    }

    fun toggleSign() {
        _uiState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) {
                return@update state.copy(expression = "−", justEvaluated = false, error = null)
            }
            val updated = if (expr.startsWith("−") && expr.drop(1).all { it.isDigit() || it == '.' }) {
                expr.drop(1)
            } else if (expr.all { it.isDigit() || it == '.' }) {
                "−$expr"
            } else if (expr.endsWith("(−")) {
                expr.dropLast(2)
            } else {
                "$expr(−"
            }
            withLivePreview(state.copy(expression = updated, justEvaluated = false, error = null))
        }
    }

    fun backspace() {
        _uiState.update { state ->
            if (state.expression.isEmpty()) return@update state
            // Remove whole function tokens cleanly (e.g., "sin(", "sqrt(", "log(")
            val expr = state.expression
            val tokenRemoved = FUNCTION_TOKENS.firstOrNull { expr.endsWith(it) }?.let { token ->
                expr.dropLast(token.length)
            } ?: expr.dropLast(1)

            withLivePreview(
                state.copy(
                    expression = tokenRemoved,
                    justEvaluated = false,
                    error = null,
                )
            )
        }
    }

    fun clearAll() {
        _uiState.update { state ->
            state.copy(
                expression = "",
                livePreview = "",
                error = null,
                justEvaluated = false,
            )
        }
    }

    fun evaluate() {
        _uiState.update { state ->
            if (state.expression.isBlank()) return@update state
            val balanced = autoCloseParentheses(state.expression)
            when (val result = MathEvaluator.evaluate(balanced, state.isDegreeMode)) {
                is EvalResult.Success -> {
                    val raw = MathEvaluator.stripFormatting(result.formatted)
                    val shouldRecord = balanced != raw
                    val entry = if (shouldRecord) {
                        CalculationHistoryEntry(
                            id = nextHistoryId++,
                            expression = balanced,
                            result = result.formatted,
                            rawResult = raw,
                        )
                    } else null

                    state.copy(
                        expression = raw,
                        livePreview = "",
                        error = null,
                        justEvaluated = true,
                        history = if (entry != null) listOf(entry) + state.history else state.history,
                    )
                }
                is EvalResult.Failure -> {
                    state.copy(
                        error = result.reason,
                        justEvaluated = false,
                    )
                }
            }
        }
    }

    fun loadFromHistory(entry: CalculationHistoryEntry, useResultOnly: Boolean = true) {
        _uiState.update { state ->
            val loaded = if (useResultOnly) entry.rawResult else entry.expression
            withLivePreview(
                state.copy(
                    expression = loaded,
                    justEvaluated = useResultOnly,
                    error = null,
                    showHistorySheet = false,
                )
            )
        }
    }

    fun clearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun toggleScientific() {
        _uiState.update { it.copy(isScientificExpanded = !it.isScientificExpanded) }
    }

    fun toggleAngleMode() {
        _uiState.update { state ->
            withLivePreview(state.copy(isDegreeMode = !state.isDegreeMode))
        }
    }

    fun cycleThemeMode() {
        _uiState.update { state ->
            val next = when (state.themeMode) {
                ThemeMode.SYSTEM -> ThemeMode.LIGHT
                ThemeMode.LIGHT -> ThemeMode.DARK
                ThemeMode.DARK -> ThemeMode.SYSTEM
            }
            state.copy(themeMode = next)
        }
    }

    fun setHistorySheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showHistorySheet = visible) }
    }

    fun setDpShowcaseVisible(visible: Boolean) {
        _uiState.update { it.copy(showDpShowcase = visible) }
    }

    private fun withLivePreview(state: CalculatorUiState): CalculatorUiState {
        if (state.expression.isBlank()) {
            return state.copy(livePreview = "")
        }
        val balanced = autoCloseParentheses(state.expression)
        return when (val result = MathEvaluator.evaluate(balanced, state.isDegreeMode)) {
            is EvalResult.Success -> {
                val raw = MathEvaluator.stripFormatting(result.formatted)
                // Only show preview if expression actually performs an operation or differs from input
                val showPreview = raw != state.expression && state.expression.any { !it.isDigit() && it != '.' }
                state.copy(livePreview = if (showPreview) result.formatted else "")
            }
            is EvalResult.Failure -> state.copy(livePreview = "")
        }
    }

    private fun autoCloseParentheses(expr: String): String {
        val open = expr.count { it == '(' }
        val close = expr.count { it == ')' }
        return if (open > close) expr + ")".repeat(open - close) else expr
    }

    private fun currentNumberToken(expr: String): String {
        val idx = expr.indexOfLast { !it.isDigit() && it != '.' }
        return if (idx == -1) expr else expr.substring(idx + 1)
    }

    private fun isTrailingZeroToken(expr: String): Boolean {
        val token = currentNumberToken(expr)
        return token == "0"
    }

    companion object {
        private val BINARY_OPERATORS = setOf("+", "−", "×", "÷", "^")
        private val FUNCTION_TOKENS = listOf("sqrt(", "sin(", "cos(", "tan(", "log(", "ln(")
    }
}
