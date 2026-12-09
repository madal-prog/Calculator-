package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.CalculatorViewModel
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCraftCalcColors
import com.example.ui.theme.PlusJakartaSansFontFamily

private enum class KeyStyle {
    DIGIT,
    OPERATOR,
    ACTION,
    CLEAR,
    EQUALS,
    SCIENTIFIC,
}

@Composable
fun CalculatorKeypad(
    isScientificExpanded: Boolean,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier,
) {
    val gap = 10.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        AnimatedVisibility(
            visible = isScientificExpanded,
            enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
            exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SciKey("sin", "btn_sin", Modifier.weight(1f)) { viewModel.appendFunction("sin(") }
                    SciKey("cos", "btn_cos", Modifier.weight(1f)) { viewModel.appendFunction("cos(") }
                    SciKey("tan", "btn_tan", Modifier.weight(1f)) { viewModel.appendFunction("tan(") }
                    SciKey("ln", "btn_ln", Modifier.weight(1f)) { viewModel.appendFunction("ln(") }
                    SciKey("log", "btn_log", Modifier.weight(1f)) { viewModel.appendFunction("log(") }
                    SciKey("±", "btn_sign", Modifier.weight(1f)) { viewModel.toggleSign() }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SciKey("√", "btn_sqrt", Modifier.weight(1f)) { viewModel.appendFunction("√(") }
                    SciKey("x²", "btn_sq", Modifier.weight(1f)) { viewModel.appendSquare() }
                    SciKey("x^y", "btn_pow", Modifier.weight(1f)) { viewModel.appendOperator("^") }
                    SciKey("π", "btn_pi", Modifier.weight(1f)) { viewModel.appendConstant("π") }
                    SciKey("e", "btn_e", Modifier.weight(1f)) { viewModel.appendConstant("e") }
                    SciKey("n!", "btn_fact", Modifier.weight(1f)) { viewModel.appendFactorial() }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            // Row 1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                CalcKey(
                    label = "AC",
                    style = KeyStyle.CLEAR,
                    testTag = "btn_clear",
                    contentDesc = stringResource(R.string.clear_all_desc),
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = { viewModel.clearAll() },
                )
                CalcKey(
                    label = "( )",
                    style = KeyStyle.ACTION,
                    testTag = "btn_parens",
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = { viewModel.appendSmartParenthesis() },
                )
                CalcKey(
                    label = "%",
                    style = KeyStyle.ACTION,
                    testTag = "btn_percent",
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = { viewModel.appendPercent() },
                )
                CalcKey(
                    label = "÷",
                    style = KeyStyle.OPERATOR,
                    testTag = "btn_divide",
                    fontSize = 26.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = { viewModel.appendOperator("÷") },
                )
            }

            // Row 2
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                CalcKey("7", KeyStyle.DIGIT, "btn_7", Modifier.weight(1f).fillMaxHeight()) { viewModel.appendDigit("7") }
                CalcKey("8", KeyStyle.DIGIT, "btn_8", Modifier.weight(1f).fillMaxHeight()) { viewModel.appendDigit("8") }
                CalcKey("9", KeyStyle.DIGIT, "btn_9", Modifier.weight(1f).fillMaxHeight()) { viewModel.appendDigit("9") }
                CalcKey("×", KeyStyle.OPERATOR, "btn_multiply", Modifier.weight(1f).fillMaxHeight(), fontSize = 26.sp) {
                    viewModel.appendOperator("×")
                }
            }

            // Row 3
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                CalcKey("4", KeyStyle.DIGIT, "btn_4", Modifier.weight(1f).fillMaxHeight()) { viewModel.appendDigit("4") }
                CalcKey("5", KeyStyle.DIGIT, "btn_5", Modifier.weight(1f).fillMaxHeight()) { viewModel.appendDigit("5") }
                CalcKey("6", KeyStyle.DIGIT, "btn_6", Modifier.weight(1f).fillMaxHeight()) { viewModel.appendDigit("6") }
                CalcKey("−", KeyStyle.OPERATOR, "btn_subtract", Modifier.weight(1f).fillMaxHeight(), fontSize = 26.sp) {
                    viewModel.appendOperator("−")
                }
            }

            // Row 4
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                CalcKey("1", KeyStyle.DIGIT, "btn_1", Modifier.weight(1f).fillMaxHeight()) { viewModel.appendDigit("1") }
                CalcKey("2", KeyStyle.DIGIT, "btn_2", Modifier.weight(1f).fillMaxHeight()) { viewModel.appendDigit("2") }
                CalcKey("3", KeyStyle.DIGIT, "btn_3", Modifier.weight(1f).fillMaxHeight()) { viewModel.appendDigit("3") }
                CalcKey("+", KeyStyle.OPERATOR, "btn_add", Modifier.weight(1f).fillMaxHeight(), fontSize = 26.sp) {
                    viewModel.appendOperator("+")
                }
            }

            // Row 5
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                CalcKey("0", KeyStyle.DIGIT, "btn_0", Modifier.weight(1f).fillMaxHeight()) { viewModel.appendDigit("0") }
                CalcKey(".", KeyStyle.DIGIT, "btn_dot", Modifier.weight(1f).fillMaxHeight()) { viewModel.appendDecimal() }
                CalcKey(
                    label = "",
                    style = KeyStyle.ACTION,
                    testTag = "btn_backspace",
                    icon = Icons.AutoMirrored.Outlined.Backspace,
                    contentDesc = stringResource(R.string.backspace_desc),
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = { viewModel.backspace() },
                )
                CalcKey(
                    label = "=",
                    style = KeyStyle.EQUALS,
                    testTag = "btn_equals",
                    contentDesc = stringResource(R.string.equals_desc),
                    fontSize = 28.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = { viewModel.evaluate() },
                )
            }
        }
    }
}

@Composable
private fun SciKey(
    label: String,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    CalcKey(
        label = label,
        style = KeyStyle.SCIENTIFIC,
        testTag = testTag,
        fontSize = 14.sp,
        cornerRadius = 14.dp,
        modifier = modifier.height(48.dp),
        onClick = onClick,
    )
}

@Composable
private fun CalcKey(
    label: String,
    style: KeyStyle,
    testTag: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentDesc: String? = null,
    fontSize: TextUnit = 22.sp,
    cornerRadius: Dp = 20.dp,
    onClick: () -> Unit,
) {
    val craftColors = LocalCraftCalcColors.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "key_scale",
    )

    val (containerColor, contentColor) = when (style) {
        KeyStyle.DIGIT -> craftColors.digitContainer to craftColors.digitContent
        KeyStyle.OPERATOR -> craftColors.operatorContainer to craftColors.operatorContent
        KeyStyle.ACTION -> craftColors.actionContainer to craftColors.actionContent
        KeyStyle.CLEAR -> craftColors.clearContainer to craftColors.clearContent
        KeyStyle.EQUALS -> craftColors.equalsContainer to craftColors.equalsContent
        KeyStyle.SCIENTIFIC -> craftColors.scientificContainer to craftColors.scientificContent
    }

    val border = when (style) {
        KeyStyle.DIGIT -> BorderStroke(1.dp, craftColors.cardBorder.copy(alpha = 0.7f))
        KeyStyle.EQUALS -> BorderStroke(1.dp, craftColors.goldAccent.copy(alpha = 0.6f))
        else -> null
    }

    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        interactionSource = interactionSource,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        contentColor = contentColor,
        border = border,
        tonalElevation = if (style == KeyStyle.DIGIT) 1.dp else 0.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDesc,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp),
                )
            } else {
                Text(
                    text = label,
                    fontFamily = if (style == KeyStyle.DIGIT || style == KeyStyle.OPERATOR || style == KeyStyle.EQUALS) {
                        JetBrainsMonoFontFamily
                    } else {
                        PlusJakartaSansFontFamily
                    },
                    fontWeight = if (style == KeyStyle.EQUALS || style == KeyStyle.OPERATOR || style == KeyStyle.CLEAR) {
                        FontWeight.Bold
                    } else {
                        FontWeight.SemiBold
                    },
                    fontSize = fontSize,
                    color = contentColor,
                    maxLines = 1,
                )
            }
        }
    }
}
