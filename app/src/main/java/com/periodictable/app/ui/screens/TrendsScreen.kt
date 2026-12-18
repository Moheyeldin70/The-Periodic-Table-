package com.periodictable.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.periodictable.app.data.CompareAnalyzer
import com.periodictable.app.data.PlatformStrings
import com.periodictable.app.data.TrendMetric
import com.periodictable.app.data.TrendPoint
import com.periodictable.app.data.TrendsCatalog
import com.periodictable.app.model.ElementData
import com.periodictable.app.model.UiStrings
import com.periodictable.app.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrendsScreen(
    elements: List<ElementData>,
    lang: String,
    isDark: Boolean,
    ui: UiStrings,
    platformUi: PlatformStrings,
    onInspectElement: (ElementData) -> Unit,
) {
    var selectedMetric by remember { mutableStateOf(TrendMetric.ATOMIC_RADIUS) }
    var chartAxisIsPeriod by remember { mutableStateOf(true) }
    var selectedPeriod by remember { mutableIntStateOf(2) }
    var selectedGroup by remember { mutableIntStateOf(1) }
    var focusedElementNumber by remember { mutableIntStateOf(11) }

    val byPos = remember(elements) { elements.associateBy { it.gridRow to it.gridCol } }
    val byNumber = remember(elements) { elements.associateBy { it.number } }
    val metricValues = remember(elements, selectedMetric) {
        elements.associate { it.number to TrendsCatalog.valueFor(it, selectedMetric) }
    }
    val validNums = metricValues.values.filterNotNull()
    val minVal = validNums.minOrNull() ?: 0.0
    val maxVal = validNums.maxOrNull() ?: 1.0

    val chartPoints: List<TrendPoint> = remember(
        elements,
        selectedMetric,
        chartAxisIsPeriod,
        selectedPeriod,
        selectedGroup,
    ) {
        if (chartAxisIsPeriod) {
            TrendsCatalog.periodSeries(elements, selectedPeriod, selectedMetric)
        } else {
            TrendsCatalog.groupSeries(elements, selectedGroup, selectedMetric)
        }
    }

    val focusedElement = byNumber[focusedElementNumber] ?: elements.first()
    val focusedValue = metricValues[focusedElement.number]

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 980.dp)
                .fillMaxWidth()
                .padding(14.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = platformUi.trendsTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = platformUi.trendsSubtitle,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Property Selector Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(TrendMetric.entries) { metric ->
                    FilterChip(
                        selected = selectedMetric == metric,
                        onClick = { selectedMetric = metric },
                        modifier = Modifier.testTag("trend_metric_${metric.name.lowercase()}"),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.TrendingUp,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                        },
                        label = { Text(metric.title(lang), fontSize = 12.sp) },
                    )
                }
            }

            // Focused Element Readout Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "#${focusedElement.number} ${focusedElement.displayName(lang)} (${focusedElement.symbol})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        val formattedValue = if (focusedValue != null) {
                            "${CompareAnalyzer.formatFixed(focusedValue, if (selectedMetric == TrendMetric.ATOMIC_RADIUS) 0 else 1)} ${selectedMetric.unit}"
                        } else {
                            platformUi.statusUnavailable
                        }
                        Text(
                            text = "${selectedMetric.title(lang)}: $formattedValue",
                            fontSize = 12.5.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    TextButton(
                        onClick = { onInspectElement(focusedElement) },
                        modifier = Modifier.testTag("trend_inspect_element"),
                    ) {
                        Text(ui.compareInspectProfile, fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                    }
                }
            }

            // Interactive Periodic Heatmap Grid
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = selectedMetric.title(lang),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${CompareAnalyzer.formatFixed(minVal, 1)} – ${CompareAnalyzer.formatFixed(maxVal, 1)} ${selectedMetric.unit}",
                            fontSize = 11.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    val lowColor = if (isDark) Color(0xFF0F2942) else Color(0xFFE0F2FE)
                    val highColor = if (isDark) Color(0xFF38BDF8) else Color(0xFF0369A1)
                    val unavailableColor = MaterialTheme.colorScheme.surfaceVariant

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            val rows = listOf(1, 2, 3, 4, 5, 6, 7, 9, 10)
                            rows.forEach { r ->
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    for (c in 1..18) {
                                        val el = byPos[r to c]
                                        if (el == null) {
                                            Spacer(modifier = Modifier.size(30.dp))
                                        } else {
                                            val v = metricValues[el.number]
                                            val norm = if (v != null && maxVal > minVal) {
                                                ((v - minVal) / (maxVal - minVal)).toFloat().coerceIn(0f, 1f)
                                            } else {
                                                null
                                            }
                                            val bg = if (norm != null) lerp(lowColor, highColor, norm) else unavailableColor
                                            val fg = if (norm != null && norm > 0.55f) {
                                                if (isDark) Color(0xFF082F49) else Color.White
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                            val isFocused = el.number == focusedElement.number
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(bg)
                                                    .border(
                                                        width = if (isFocused) 2.dp else 0.5.dp,
                                                        color = if (isFocused) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                                                        shape = RoundedCornerShape(5.dp),
                                                    )
                                                    .clickable { focusedElementNumber = el.number }
                                                    .testTag("trend_cell_${el.number}"),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = el.symbol,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = fg,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Period / Group Trend Chart
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilterChip(
                            selected = chartAxisIsPeriod,
                            onClick = { chartAxisIsPeriod = true },
                            modifier = Modifier.testTag("trend_axis_period"),
                            label = { Text(ui.periodLabel, fontSize = 12.sp) },
                        )
                        FilterChip(
                            selected = !chartAxisIsPeriod,
                            onClick = { chartAxisIsPeriod = false },
                            modifier = Modifier.testTag("trend_axis_group"),
                            label = { Text(ui.groupLabel, fontSize = 12.sp) },
                        )
                    }

                    // Selector for Period 1..7 or Group 1..18
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (chartAxisIsPeriod) {
                            items((1..7).toList()) { p ->
                                FilterChip(
                                    selected = selectedPeriod == p,
                                    onClick = { selectedPeriod = p },
                                    label = { Text("P$p", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp) },
                                )
                            }
                        } else {
                            items((1..18).toList()) { g ->
                                FilterChip(
                                    selected = selectedGroup == g,
                                    onClick = { selectedGroup = g },
                                    label = { Text("G$g", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.5.sp) },
                                )
                            }
                        }
                    }

                    TrendLineChart(
                        points = chartPoints,
                        focusedNumber = focusedElement.number,
                        lineColor = MaterialTheme.colorScheme.primary,
                        gridColor = MaterialTheme.colorScheme.outline,
                        highlightColor = MaterialTheme.colorScheme.secondary,
                    )

                    // Point pills below chart
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(chartPoints, key = { it.element.number }) { pt ->
                            val isSel = pt.element.number == focusedElement.number
                            val valStr = pt.value?.let {
                                CompareAnalyzer.formatFixed(it, if (selectedMetric == TrendMetric.ATOMIC_RADIUS) 0 else 1)
                            } ?: "—"
                            FilterChip(
                                selected = isSel,
                                onClick = { focusedElementNumber = pt.element.number },
                                label = {
                                    Text(
                                        text = "${pt.element.symbol}: $valStr",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                    )
                                },
                            )
                        }
                    }
                }
            }

            // Scientific Explanation Cards
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ExplanationBlock(
                        title = platformUi.trendsAcrossPeriod,
                        body = selectedMetric.acrossPeriod(lang),
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ExplanationBlock(
                        title = platformUi.trendsDownGroup,
                        body = selectedMetric.downGroup(lang),
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ExplanationBlock(
                        title = platformUi.trendsExceptions,
                        body = selectedMetric.exceptions(lang),
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendLineChart(
    points: List<TrendPoint>,
    focusedNumber: Int,
    lineColor: Color,
    gridColor: Color,
    highlightColor: Color,
) {
    val valid = points.mapNotNull { it.value }
    val minY = (valid.minOrNull() ?: 0.0) * 0.9
    val maxY = (valid.maxOrNull() ?: 1.0).coerceAtLeast(minY + 1.0)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                val w = size.width
                val h = size.height
                val topPad = 14.dp.toPx()
                val bottomPad = 14.dp.toPx()
                val plotH = (h - topPad - bottomPad).coerceAtLeast(10f)

                // Horizontal reference grid lines
                for (i in 0..2) {
                    val y = topPad + plotH * (i / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                if (points.isEmpty()) return@Canvas
                val stepX = if (points.size <= 1) 0f else w / (points.size - 1)
                val path = Path()
                var penDown = false

                points.forEachIndexed { idx, pt ->
                    val x = if (points.size == 1) w / 2f else idx * stepX
                    val v = pt.value
                    if (v != null) {
                        val frac = ((v - minY) / (maxY - minY)).toFloat().coerceIn(0f, 1f)
                        val y = topPad + plotH * (1f - frac)
                        if (!penDown) {
                            path.moveTo(x, y)
                            penDown = true
                        } else {
                            path.lineTo(x, y)
                        }
                    } else {
                        penDown = false
                    }
                }

                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                )

                points.forEachIndexed { idx, pt ->
                    val x = if (points.size == 1) w / 2f else idx * stepX
                    val v = pt.value
                    val isFocus = pt.element.number == focusedNumber
                    if (v != null) {
                        val frac = ((v - minY) / (maxY - minY)).toFloat().coerceIn(0f, 1f)
                        val y = topPad + plotH * (1f - frac)
                        drawCircle(
                            color = if (isFocus) highlightColor else lineColor,
                            radius = if (isFocus) 6.dp.toPx() else 4.dp.toPx(),
                            center = Offset(x, y),
                        )
                    } else {
                        drawCircle(
                            color = gridColor,
                            radius = 3.5.dp.toPx(),
                            center = Offset(x, topPad + plotH),
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                    }
                }
            }

            if (points.isNotEmpty() && points.size <= 18) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    points.forEach { pt ->
                        Text(
                            text = pt.element.symbol,
                            fontSize = if (points.size > 12) 8.5.sp else 10.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = if (pt.element.number == focusedNumber) FontWeight.Bold else FontWeight.Normal,
                            color = if (pt.element.number == focusedNumber) highlightColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExplanationBlock(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = body,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
