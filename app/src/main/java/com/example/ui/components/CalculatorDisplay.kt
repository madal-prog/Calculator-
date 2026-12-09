package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.EvalError
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCraftCalcColors

@Composable
fun CalculatorDisplay(
    expression: String,
    livePreview: String,
    error: EvalError?,
    isScientificExpanded: Boolean,
    isDegreeMode: Boolean,
    onToggleScientific: () -> Unit,
    onToggleAngleMode: () -> Unit,
    onCopyResult: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val craftColors = LocalCraftCalcColors.current
    val scrollState = rememberScrollState()

    LaunchedEffect(expression) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val expressionFontSize = when {
        expression.length > 22 -> 24.sp
        expression.length > 15 -> 30.sp
        expression.length > 10 -> 38.sp
        else -> 46.sp
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, craftColors.cardBorder),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(craftColors.displayGlowStart, craftColors.displayGlowEnd)
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilterChip(
                        selected = isScientificExpanded,
                        onClick = onToggleScientific,
                        label = {
                            Text(
                                text = stringResource(R.string.toggle_scientific),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Functions,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier.testTag("btn_scientific_toggle"),
                    )

                    if (isScientificExpanded) {
                        FilterChip(
                            selected = !isDegreeMode,
                            onClick = onToggleAngleMode,
                            label = {
                                Text(
                                    text = stringResource(
                                        if (isDegreeMode) R.string.deg_mode else R.string.rad_mode
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            modifier = Modifier.testTag("btn_angle_mode"),
                        )
                    }
                }

                if (expression.isNotEmpty() || livePreview.isNotEmpty()) {
                    IconButton(
                        onClick = onCopyResult,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_copy_result"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.copy_result),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Text(
                    text = expression.ifEmpty { "0" },
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = expressionFontSize,
                    lineHeight = (expressionFontSize.value + 6).sp,
                    color = if (expression.isEmpty()) {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    modifier = Modifier.testTag("display_expression"),
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                AnimatedContent(
                    targetState = Pair(error, livePreview),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "preview_or_error",
                ) { (err, preview) ->
                    when {
                        err != null -> {
                            val msg = when (err) {
                                EvalError.DIVIDE_BY_ZERO -> stringResource(R.string.error_math)
                                EvalError.DOMAIN, EvalError.OVERFLOW -> stringResource(R.string.error_domain)
                                EvalError.SYNTAX -> stringResource(R.string.error_syntax)
                            }
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.End,
                                modifier = Modifier.testTag("display_error"),
                            )
                        }
                        preview.isNotEmpty() -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "=",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 20.sp,
                                    color = craftColors.goldAccent,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = preview,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    modifier = Modifier.testTag("display_result"),
                                )
                            }
                        }
                        else -> {
                            Spacer(modifier = Modifier.height(22.dp))
                        }
                    }
                }
            }
        }
    }
}
