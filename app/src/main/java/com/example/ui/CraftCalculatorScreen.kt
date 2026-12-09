package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.calculator.CalculatorViewModel
import com.example.ui.components.CalculatorDisplay
import com.example.ui.components.CalculatorKeypad
import com.example.ui.components.DpShowcaseCard
import com.example.ui.components.DpShowcaseDialog
import com.example.ui.components.FrontPortraitHeader
import com.example.ui.components.HistoryBottomSheet
import com.example.ui.components.HistoryLedgerContent
import com.example.ui.theme.LocalCraftCalcColors
import kotlinx.coroutines.launch

@Composable
fun CraftCalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val craftColors = LocalCraftCalcColors.current
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.copied_feedback)

    val onCopyResult: () -> Unit = {
        val textToCopy = state.livePreview.ifEmpty { state.expression }
        if (textToCopy.isNotEmpty()) {
            clipboardManager.setText(AnnotatedString(textToCopy))
            coroutineScope.launch {
                snackbarHostState.showSnackbar(copiedMessage)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                            MaterialTheme.colorScheme.background,
                        )
                    )
                )
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideLayout = maxWidth >= 700.dp

                if (isWideLayout) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.42f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            DpShowcaseCard(
                                onClick = { viewModel.setDpShowcaseVisible(true) },
                            )
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, craftColors.cardBorder),
                            ) {
                                HistoryLedgerContent(
                                    history = state.history,
                                    onSelectEntry = { viewModel.loadFromHistory(it) },
                                    onClearHistory = { viewModel.clearHistory() },
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(0.58f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            FrontPortraitHeader(
                                historyCount = state.history.size,
                                themeMode = state.themeMode,
                                showHistoryButton = false,
                                onDpClick = { viewModel.setDpShowcaseVisible(true) },
                                onHistoryClick = {},
                                onThemeCycleClick = { viewModel.cycleThemeMode() },
                            )
                            CalculatorDisplay(
                                expression = state.expression,
                                livePreview = state.livePreview,
                                error = state.error,
                                isScientificExpanded = state.isScientificExpanded,
                                isDegreeMode = state.isDegreeMode,
                                onToggleScientific = { viewModel.toggleScientific() },
                                onToggleAngleMode = { viewModel.toggleAngleMode() },
                                onCopyResult = onCopyResult,
                            )
                            CalculatorKeypad(
                                isScientificExpanded = state.isScientificExpanded,
                                viewModel = viewModel,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        FrontPortraitHeader(
                            historyCount = state.history.size,
                            themeMode = state.themeMode,
                            showHistoryButton = true,
                            onDpClick = { viewModel.setDpShowcaseVisible(true) },
                            onHistoryClick = { viewModel.setHistorySheetVisible(true) },
                            onThemeCycleClick = { viewModel.cycleThemeMode() },
                        )

                        CalculatorDisplay(
                            expression = state.expression,
                            livePreview = state.livePreview,
                            error = state.error,
                            isScientificExpanded = state.isScientificExpanded,
                            isDegreeMode = state.isDegreeMode,
                            onToggleScientific = { viewModel.toggleScientific() },
                            onToggleAngleMode = { viewModel.toggleAngleMode() },
                            onCopyResult = onCopyResult,
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        CalculatorKeypad(
                            isScientificExpanded = state.isScientificExpanded,
                            viewModel = viewModel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        )
                    }
                }
            }
        }
    }

    if (state.showHistorySheet) {
        HistoryBottomSheet(
            history = state.history,
            onSelectEntry = { viewModel.loadFromHistory(it) },
            onClearHistory = { viewModel.clearHistory() },
            onDismiss = { viewModel.setHistorySheetVisible(false) },
        )
    }

    if (state.showDpShowcase) {
        DpShowcaseDialog(
            onDismiss = { viewModel.setDpShowcaseVisible(false) },
        )
    }
}
