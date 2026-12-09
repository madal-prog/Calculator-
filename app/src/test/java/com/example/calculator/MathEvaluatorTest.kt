package com.example.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MathEvaluatorTest {

    @Test
    fun `basic arithmetic follows order of operations`() {
        val result = MathEvaluator.evaluate("2+3×4−6÷2")
        assertTrue(result is EvalResult.Success)
        assertEquals("11", (result as EvalResult.Success).formatted)
    }

    @Test
    fun `floating point decimal addition cleans precision noise`() {
        val result = MathEvaluator.evaluate("0.1+0.2")
        assertTrue(result is EvalResult.Success)
        assertEquals("0.3", (result as EvalResult.Success).formatted)
    }

    @Test
    fun `parentheses and implicit multiplication evaluate properly`() {
        val result = MathEvaluator.evaluate("2(3+4)")
        assertTrue(result is EvalResult.Success)
        assertEquals("14", (result as EvalResult.Success).formatted)
    }

    @Test
    fun `degree trigonometry evaluates exact angles cleanly`() {
        val sin30 = MathEvaluator.evaluate("sin(30)", isDegreeMode = true) as EvalResult.Success
        val cos90 = MathEvaluator.evaluate("cos(90)", isDegreeMode = true) as EvalResult.Success
        val tan45 = MathEvaluator.evaluate("tan(45)", isDegreeMode = true) as EvalResult.Success
        assertEquals("0.5", sin30.formatted)
        assertEquals("0", cos90.formatted)
        assertEquals("1", tan45.formatted)
    }

    @Test
    fun `factorial, square root, power, and percent evaluate accurately`() {
        val fact = MathEvaluator.evaluate("5!") as EvalResult.Success
        val sqrtVal = MathEvaluator.evaluate("√(144)") as EvalResult.Success
        val powVal = MathEvaluator.evaluate("2^3^2") as EvalResult.Success
        val pctVal = MathEvaluator.evaluate("200×15%") as EvalResult.Success
        assertEquals("120", fact.formatted)
        assertEquals("12", sqrtVal.formatted)
        assertEquals("512", powVal.formatted)
        assertEquals("30", pctVal.formatted)
    }

    @Test
    fun `division by zero returns divide by zero error`() {
        val result = MathEvaluator.evaluate("42÷0")
        assertEquals(EvalResult.Failure(EvalError.DIVIDE_BY_ZERO), result)
    }

    @Test
    fun `negative sqrt returns domain error`() {
        val result = MathEvaluator.evaluate("√(−9)")
        assertEquals(EvalResult.Failure(EvalError.DOMAIN), result)
    }
}
