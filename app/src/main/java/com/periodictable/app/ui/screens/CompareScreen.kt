package com.periodictable.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.periodictable.app.data.CompareAnalyzer
import com.periodictable.app.data.CompareMetricKey
import com.periodictable.app.data.MetricComparisonResult
import com.periodictable.app.data.PlatformStrings
import com.periodictable.app.model.ElementData
import com.periodictable.app.model.StateLocale
import com.periodictable.app.model.UiStrings
import com.periodictable.app.ui.components.BohrModelCanvas
import com.periodictable.app.ui.theme.JetBrainsMonoFontFamily
import com.periodictable.app.ui.theme.categoryPalette
import com.periodictable.app.ui.theme.stateAccentColor
import com.periodictable.app.ui.theme.stateIcon
import kotlin.math.max

private val PRESET_PAIRS = listOf(
    11 to 19,
    6 to 14,
    26 to 29,
    35 to 80,
    1 to 2,
)

private data class MultiCompareRow(
    val label: String,
    val values: List<String>,
    val summary: String,
    val isUniform: Boolean = false,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompareScreen(
    elements: List<ElementData>,
    compareNumbers: List<Int>,
    lang: String,
    isDark: Boolean,
    ui: UiStrings,
    platformUi: PlatformStrings,
    categories: Map<String, Map<String, String>>,
    states: Map<String, StateLocale>,
    onUpdateCompareNumbers: (List<Int>) -> Unit,
    onSwapFirstTwo: () -> Unit,
    onInspectElement: (ElementData) -> Unit,
) {
    var pickingForSlot by remember { mutableStateOf<Int?>(null) }

    val slotColors = if (isDark) {
        listOf(Color(0xFF38BDF8), Color(0xFFFBBF24), Color(0xFF34D399), Color(0xFFF472B6))
    } else {
        listOf(Color(0xFF0284C7), Color(0xFFD97706), Color(0xFF059669), Color(0xFFDB2777))
    }
    val matchColor = if (isDark) Color(0xFF34D399) else Color(0xFF047857)
    val warnColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)

    val byNumber = remember(elements) { elements.associateBy { it.number } }
    val selectedElements = remember(compareNumbers, byNumber, elements) {
        val resolved = compareNumbers.mapNotNull { byNumber[it] }.take(4)
        when {
            resolved.size >= 2 -> resolved
            elements.size >= 2 -> listOf(elements[0], elements[1])
            else -> elements
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isWide = maxWidth >= 600.dp

        Column(
            modifier = Modifier
                .widthIn(max = 980.dp)
                .fillMaxWidth()
                .padding(14.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Title & Presets
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = ui.compareTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = ui.compareSubtitle,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${ui.comparePresets}:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                PRESET_PAIRS.forEach { (numA, numB) ->
                    val pA = byNumber[numA]
                    val pB = byNumber[numB]
                    if (pA != null && pB != null) {
                        val active = selectedElements.size == 2 &&
                            selectedElements[0].number == numA &&
                            selectedElements[1].number == numB
                        FilterChip(
                            selected = active,
                            onClick = { onUpdateCompareNumbers(listOf(numA, numB)) },
                            modifier = Modifier.testTag("preset_${numA}_$numB"),
                            label = {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = "${pA.symbol} vs ${pB.symbol}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            },
                        )
                    }
                }
            }

            // Pickers (2 to 4 slots) + Swap
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    ElementPickerButton(
                        label = ui.compareElementA,
                        element = selectedElements[0],
                        lang = lang,
                        isDark = isDark,
                        accentColor = slotColors[0],
                        onClick = { pickingForSlot = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("compare_picker_a"),
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        IconButton(
                            onClick = onSwapFirstTwo,
                            modifier = Modifier.testTag("compare_swap_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SwapHoriz,
                                contentDescription = ui.compareSwap,
                            )
                        }
                    }

                    ElementPickerButton(
                        label = ui.compareElementB,
                        element = selectedElements[1],
                        lang = lang,
                        isDark = isDark,
                        accentColor = slotColors[1],
                        onClick = { pickingForSlot = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("compare_picker_b"),
                    )
                }

                if (selectedElements.size > 2 || selectedElements.size < 4) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        selectedElements.drop(2).forEachIndexed { offsetIdx, extraEl ->
                            val slotIdx = offsetIdx + 2
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                ElementPickerButton(
                                    label = "#${slotIdx + 1}",
                                    element = extraEl,
                                    lang = lang,
                                    isDark = isDark,
                                    accentColor = slotColors[slotIdx],
                                    onClick = { pickingForSlot = slotIdx },
                                    modifier = Modifier
                                        .widthIn(min = 140.dp, max = 210.dp)
                                        .testTag("compare_picker_$slotIdx"),
                                )
                                IconButton(
                                    onClick = {
                                        val updated = selectedElements.map { it.number }.toMutableList()
                                        updated.removeAt(slotIdx)
                                        onUpdateCompareNumbers(updated)
                                    },
                                    modifier = Modifier.testTag("compare_remove_$slotIdx"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = ui.close,
                                    )
                                }
                            }
                        }

                        if (selectedElements.size < 4) {
                            OutlinedButton(
                                onClick = {
                                    val candidate = elements.firstOrNull { cand ->
                                        selectedElements.none { it.number == cand.number }
                                    } ?: elements.first()
                                    onUpdateCompareNumbers(selectedElements.map { it.number } + candidate.number)
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .align(Alignment.CenterVertically)
                                    .testTag("compare_add_element_button"),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(platformUi.compareAddElement, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Overview Cards
            val overviewChunkCols = if (isWide) 2 else 1
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                selectedElements.chunked(overviewChunkCols).forEach { chunk ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        chunk.forEach { el ->
                            val idx = selectedElements.indexOf(el)
                            CompareOverviewCard(
                                element = el,
                                lang = lang,
                                isDark = isDark,
                                accentColor = slotColors.getOrElse(idx) { slotColors.first() },
                                ui = ui,
                                categories = categories,
                                states = states,
                                onInspect = { onInspectElement(el) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (chunk.size < overviewChunkCols) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Quantitative Visual Bar Comparisons with Compatibility Guardrails
            val metricResults: List<MetricComparisonResult> = remember(selectedElements, ui, platformUi) {
                listOf(
                    CompareAnalyzer.analyzeMetric(CompareMetricKey.ATOMIC_MASS, ui.atomicMass, selectedElements),
                    CompareAnalyzer.analyzeMetric(CompareMetricKey.ELECTRONEGATIVITY, ui.electronegativity, selectedElements),
                    CompareAnalyzer.analyzeMetric(CompareMetricKey.ATOMIC_RADIUS, platformUi.atomicRadiusLabel, selectedElements),
                    CompareAnalyzer.analyzeMetric(CompareMetricKey.IONIZATION_ENERGY, platformUi.ionizationEnergyLabel, selectedElements),
                    CompareAnalyzer.analyzeMetric(CompareMetricKey.MELTING_POINT, ui.meltingPoint, selectedElements),
                    CompareAnalyzer.analyzeMetric(CompareMetricKey.BOILING_POINT, ui.boilingPoint, selectedElements),
                    CompareAnalyzer.analyzeMetric(CompareMetricKey.DENSITY, ui.density, selectedElements),
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = ui.compareQuantitativeTitle,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                selectedElements.forEachIndexed { idx, el ->
                                    LegendDot(color = slotColors[idx], label = el.symbol)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    metricResults.forEach { m ->
                        val maxVal = max(m.values.filterNotNull().maxOrNull() ?: 0.0, 0.0001)

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = m.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = if (m.comparableForDelta) m.formattedRangeDelta else "Δ —",
                                        fontSize = 11.sp,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            if (!m.compatibilityWarning.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = warnColor.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, warnColor.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.WarningAmber,
                                            contentDescription = null,
                                            tint = warnColor,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = m.compatibilityWarning,
                                            fontSize = 10.5.sp,
                                            lineHeight = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }

                            selectedElements.forEachIndexed { idx, el ->
                                val numVal = m.values.getOrNull(idx)
                                val frac = if (numVal != null) ((numVal / maxVal).toFloat().coerceIn(0.04f, 1f)) else 0f
                                MetricBarRow(
                                    symbol = el.symbol,
                                    rawValue = m.rawLabels.getOrElse(idx) { "—" },
                                    fraction = frac,
                                    barColor = slotColors[idx],
                                )
                            }
                        }
                    }
                }
            }

            // Full Comparison Matrix (scrolls horizontally if 3-4 elements on narrow screen)
            val rows = buildList {
                val distinctStates = selectedElements.map { it.state }.distinct()
                add(
                    MultiCompareRow(
                        label = ui.stateAtRoomTemp,
                        values = selectedElements.map { states[it.state]?.names?.get(lang) ?: it.state },
                        summary = if (distinctStates.size == 1) ui.compareSame else ui.compareDifferent,
                        isUniform = distinctStates.size == 1,
                    )
                )
                val distinctCats = selectedElements.map { it.category }.distinct()
                add(
                    MultiCompareRow(
                        label = ui.categoryLegendTitle,
                        values = selectedElements.map { categories[it.category]?.get(lang) ?: it.category },
                        summary = if (distinctCats.size == 1) ui.compareSame else ui.compareDifferent,
                        isUniform = distinctCats.size == 1,
                    )
                )
                add(
                    MultiCompareRow(
                        label = ui.atomicNumber,
                        values = selectedElements.map { it.number.toString() },
                        summary = "Z ${selectedElements.minOf { it.number }}..${selectedElements.maxOf { it.number }}",
                    )
                )
                metricResults.forEach { m ->
                    add(
                        MultiCompareRow(
                            label = m.label,
                            values = m.rawLabels,
                            summary = if (m.comparableForDelta) m.formattedRangeDelta else "—",
                        )
                    )
                }
                val distinctShellCounts = selectedElements.map { it.shells.size }.distinct()
                add(
                    MultiCompareRow(
                        label = ui.electronConfig,
                        values = selectedElements.map { it.electronConfig },
                        summary = selectedElements.joinToString("/") { "${it.shells.size}" } + " ${ui.compareShellsUnit}",
                        isUniform = distinctShellCounts.size == 1,
                    )
                )
                val sameGroup = selectedElements.map { it.group }.distinct().size == 1
                val samePeriod = selectedElements.map { it.period }.distinct().size == 1
                add(
                    MultiCompareRow(
                        label = "${ui.periodLabel} / ${ui.groupLabel} / ${ui.block}",
                        values = selectedElements.map { "P${it.period} · G${it.group} · ${it.block}" },
                        summary = when {
                            sameGroup -> ui.compareSameGroup
                            samePeriod -> ui.compareSamePeriod
                            else -> ui.compareDifferent
                        },
                        isUniform = sameGroup || samePeriod,
                    )
                )
                add(
                    MultiCompareRow(
                        label = ui.oxidationStates,
                        values = selectedElements.map { it.oxidationStates },
                        summary = if (selectedElements.map { it.oxidationStates }.distinct().size == 1) {
                            ui.compareSame
                        } else {
                            ui.compareDifferent
                        },
                    )
                )
                add(
                    MultiCompareRow(
                        label = ui.discoveredYear,
                        values = selectedElements.map { it.yearDiscovered },
                        summary = "—",
                    )
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                val hScroll = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (selectedElements.size > 2) Modifier.horizontalScroll(hScroll) else Modifier),
                ) {
                    val colMinWidth = if (selectedElements.size > 2) 110.dp else 80.dp
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = ui.compareProperty,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.widthIn(min = 108.dp).weight(1.1f),
                        )
                        selectedElements.forEachIndexed { idx, el ->
                            Text(
                                text = el.symbol,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = slotColors[idx],
                                modifier = Modifier.widthIn(min = colMinWidth).weight(1f),
                            )
                        }
                        Text(
                            text = ui.compareDifference,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.widthIn(min = 90.dp).weight(0.9f),
                        )
                    }

                    rows.forEachIndexed { idx, row ->
                        if (idx > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = row.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.widthIn(min = 108.dp).weight(1.1f),
                            )
                            row.values.forEach { v ->
                                Text(
                                    text = v,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.widthIn(min = colMinWidth).weight(1f),
                                )
                            }
                            Text(
                                text = row.summary,
                                fontSize = 11.sp,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = if (row.isUniform) FontWeight.Bold else FontWeight.Normal,
                                color = if (row.isUniform) matchColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.End,
                                modifier = Modifier.widthIn(min = 90.dp).weight(0.9f),
                            )
                        }
                    }
                }
            }
        }
    }

    val activeSlot = pickingForSlot
    if (activeSlot != null) {
        val currentSelected = selectedElements.getOrElse(activeSlot) { selectedElements.first() }
        ElementPickerDialog(
            elements = elements,
            selected = currentSelected,
            lang = lang,
            isDark = isDark,
            ui = ui,
            onDismiss = { pickingForSlot = null },
            onSelect = { chosen ->
                val updated = selectedElements.map { it.number }.toMutableList()
                if (activeSlot in updated.indices) {
                    updated[activeSlot] = chosen.number
                    onUpdateCompareNumbers(updated)
                }
                pickingForSlot = null
            },
        )
    }
}

@Composable
private fun ElementPickerButton(
    label: String,
    element: ElementData,
    lang: String,
    isDark: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = categoryPalette(element.category, isDark)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onClick),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.container)
                            .border(1.dp, palette.border, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = element.symbol,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.content,
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = element.displayName(lang),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "#${element.number}",
                        fontSize = 10.5.sp,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = accentColor,
                    )
                }

                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun CompareOverviewCard(
    element: ElementData,
    lang: String,
    isDark: Boolean,
    accentColor: Color,
    ui: UiStrings,
    categories: Map<String, Map<String, String>>,
    states: Map<String, StateLocale>,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val loc = element.localized(lang)
    val palette = categoryPalette(element.category, isDark)
    val stateColor = stateAccentColor(element.state, isDark)
    val sIcon = stateIcon(element.state)
    val catLabel = categories[element.category]?.get(lang) ?: element.category
    val stateLabel = states[element.state]?.names?.get(lang) ?: element.state

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.container,
                    contentColor = palette.content,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .size(width = 70.dp, height = 84.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onInspect)
                        .testTag("compare_inspect_tile_${element.number}"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = element.number.toString(),
                                fontSize = 10.sp,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                            )
                            Icon(
                                imageVector = sIcon,
                                contentDescription = null,
                                tint = stateColor,
                                modifier = Modifier.size(11.dp),
                            )
                        }
                        Text(
                            text = element.symbol,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = element.atomicMass,
                            fontSize = 9.5.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Text(
                        text = loc.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = loc.secondaryName,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "· ${element.latinName}",
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = catLabel,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text("·", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Icon(
                        imageVector = sIcon,
                        contentDescription = null,
                        tint = stateColor,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = stateLabel,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = stateColor,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onInspect)
                        .testTag("compare_inspect_link_${element.number}"),
                ) {
                    Text(
                        text = ui.compareInspectProfile,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Icon(
                        imageVector = Icons.Filled.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }

            BohrModelCanvas(
                symbol = element.symbol,
                shells = element.shells,
                size = 76.dp,
                accentColor = accentColor,
                orbitColor = MaterialTheme.colorScheme.outlineVariant,
                nucleusColor = palette.container,
                onNucleusColor = palette.content,
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun MetricBarRow(
    symbol: String,
    rawValue: String,
    fraction: Float,
    barColor: Color,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = symbol,
                fontSize = 11.sp,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = barColor,
                modifier = Modifier.width(28.dp),
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                if (fraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .clip(RoundedCornerShape(4.dp))
                            .background(barColor)
                    )
                }
            }
            Text(
                text = rawValue,
                fontSize = 11.sp,
                fontFamily = JetBrainsMonoFontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(92.dp),
            )
        }
    }
}

@Composable
private fun ElementPickerDialog(
    elements: List<ElementData>,
    selected: ElementData,
    lang: String,
    isDark: Boolean,
    ui: UiStrings,
    onDismiss: () -> Unit,
    onSelect: (ElementData) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(elements, query, lang) {
        if (query.isBlank()) elements else elements.filter { it.matchesQuery(query, lang) }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 540.dp),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = ui.compareSelectPlaceholder,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = ui.close,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text(ui.searchPlaceholder, fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("picker_search_input"),
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            Text(
                                text = ui.noResults,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                            )
                        }
                    } else {
                        items(filtered, key = { it.number }) { el ->
                            val isCurrent = el.number == selected.number
                            val palette = categoryPalette(el.category, isDark)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isCurrent) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    Color.Transparent
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelect(el) }
                                    .testTag("picker_element_${el.number}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        text = "#${el.number}",
                                        fontSize = 11.sp,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(34.dp),
                                    )
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(palette.container)
                                                .border(1.dp, palette.border, RoundedCornerShape(6.dp)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = el.symbol,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.content,
                                            )
                                        }
                                    }
                                    Text(
                                        text = el.displayName(lang),
                                        fontSize = 13.sp,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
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
