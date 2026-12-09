package com.example.calculator

import com.example.ui.theme.ThemeMode

data class CalculationHistoryEntry(
    val id: Long,
    val expression: String,
    val result: String,
    val rawResult: String,
)

data class CalculatorUiState(
    val expression: String = "",
    val livePreview: String = "",
    val error: EvalError? = null,
    val isScientificExpanded: Boolean = false,
    val isDegreeMode: Boolean = true,
    val justEvaluated: Boolean = false,
    val history: List<CalculationHistoryEntry> = emptyList(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showHistorySheet: Boolean = false,
    val showDpShowcase: Boolean = false,
)
