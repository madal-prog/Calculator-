package com.example.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorViewModelTest {

    @Test
    fun `live preview updates while typing and evaluate records history`() {
        val vm = CalculatorViewModel()
        vm.appendDigit("1")
        vm.appendDigit("2")
        vm.appendOperator("×")
        vm.appendDigit("5")

        assertEquals("12×5", vm.uiState.value.expression)
        assertEquals("60", vm.uiState.value.livePreview)

        vm.evaluate()
        assertEquals("60", vm.uiState.value.expression)
        assertEquals("", vm.uiState.value.livePreview)
        assertEquals(1, vm.uiState.value.history.size)
        assertEquals("12×5", vm.uiState.value.history.first().expression)
        assertEquals("60", vm.uiState.value.history.first().result)
    }

    @Test
    fun `backspace removes whole function tokens cleanly`() {
        val vm = CalculatorViewModel()
        vm.appendFunction("sin(")
        assertEquals("sin(", vm.uiState.value.expression)

        vm.backspace()
        assertEquals("", vm.uiState.value.expression)
    }

    @Test
    fun `smart parenthesis balances open and closed parens`() {
        val vm = CalculatorViewModel()
        vm.appendSmartParenthesis()
        vm.appendDigit("4")
        vm.appendOperator("+")
        vm.appendDigit("6")
        vm.appendSmartParenthesis()
        assertEquals("(4+6)", vm.uiState.value.expression)
        assertEquals("10", vm.uiState.value.livePreview)
    }

    @Test
    fun `error clears when editing resumes`() {
        val vm = CalculatorViewModel()
        vm.appendDigit("5")
        vm.appendOperator("÷")
        vm.appendDigit("0")
        vm.evaluate()
        assertEquals(EvalError.DIVIDE_BY_ZERO, vm.uiState.value.error)

        vm.backspace()
        assertNull(vm.uiState.value.error)
    }
}
