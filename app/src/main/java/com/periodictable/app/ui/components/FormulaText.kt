package com.periodictable.app.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.periodictable.app.ui.theme.JetBrainsMonoFontFamily

private val SUBSCRIPT_DIGITS = mapOf(
    '₀' to '0',
    '₁' to '1',
    '₂' to '2',
    '₃' to '3',
    '₄' to '4',
    '₅' to '5',
    '₆' to '6',
    '₇' to '7',
    '₈' to '8',
    '₉' to '9',
)

private val FORMULA_SUB_REGEX = Regex("([A-Za-z)\\]])(\\d+)")

fun buildFormulaAnnotatedString(formula: String): AnnotatedString {
    val normalized = buildString(formula.length) {
        for (ch in formula) {
            append(SUBSCRIPT_DIGITS[ch] ?: ch)
        }
    }

    return buildAnnotatedString {
        var lastIndex = 0
        for (match in FORMULA_SUB_REGEX.findAll(normalized)) {
            val prefixGroup = match.groups[1]!!
            val digitsGroup = match.groups[2]!!
            val letterEnd = prefixGroup.range.last + 1
            if (letterEnd > lastIndex) {
                append(normalized.substring(lastIndex, letterEnd))
            }
            pushStyle(
                SpanStyle(
                    fontSize = 10.sp,
                    baselineShift = BaselineShift.Subscript,
                    fontWeight = FontWeight.SemiBold,
                )
            )
            append(digitsGroup.value)
            pop()
            lastIndex = digitsGroup.range.last + 1
        }
        if (lastIndex < normalized.length) {
            append(normalized.substring(lastIndex))
        }
    }
}

@Composable
fun FormulaText(
    formula: String,
    color: Color,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
) {
    val annotated = remember(formula) { buildFormulaAnnotatedString(formula) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = annotated,
            color = color,
            fontFamily = JetBrainsMonoFontFamily,
            style = style,
            modifier = modifier,
        )
    }
}
