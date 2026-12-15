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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.periodictable.app.model.ElementData
import com.periodictable.app.model.StateLocale
import com.periodictable.app.model.UiStrings
import com.periodictable.app.ui.components.BohrModelCanvas
import com.periodictable.app.ui.theme.JetBrainsMonoFontFamily
import com.periodictable.app.ui.theme.categoryPalette
import com.periodictable.app.ui.theme.stateAccentColor
import com.periodictable.app.ui.theme.stateIcon
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max

private val PRESET_PAIRS = listOf(
    11 to 19,
    6 to 14,
    26 to 29,
    35 to 80,
    1 to 2,
)

private val NUMBER_REGEX = Regex("-?\\d+(\\.\\d+)?")

private data class MetricItem(
    val label: String,
    val unit: String,
    val valA: Double?,
    val valB: Double?,
    val rawA: String,
    val rawB: String,
    val decimals: Int,
)

private data class CompareRow(
    val label: String,
    val valA: String,
    val valB: String,
    val diff: String,
    val isMatch: Boolean,
)

private fun parseNumericValue(raw: String): Double? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty() || trimmed == "—") return null
    val cleaned = trimmed.replace(Regex("[()~]"), "").trim()
    val match = NUMBER_REGEX.find(cleaned) ?: return null
    return match.value.toDoubleOrNull()
}

private fun formatFixed(value: Double, decimals: Int): String =
    String.format(Locale.US, "%.${decimals}f", value)

@Composable
fun CompareScreen(
    elements: List<ElementData>,
    elementA: ElementData,
    elementB: ElementData,
    lang: String,
    isDark: Boolean,
    ui: UiStrings,
    categories: Map<String, Map<String, String>>,
    states: Map<String, StateLocale>,
    onChangeA: (ElementData) -> Unit,
    onChangeB: (ElementData) -> Unit,
    onSwap: () -> Unit,
    onInspectElement: (ElementData) -> Unit,
) {
    var pickingForSide by remember { mutableStateOf<String?>(null) }

    val colorA = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    val colorB = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val matchColor = if (isDark) Color(0xFF34D399) else Color(0xFF047857)

    val byNumber = remember(elements) { elements.associateBy { it.number } }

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
                .widthIn(max = 960.dp)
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
                        val active = elementA.number == numA && elementB.number == numB
                        FilterChip(
                            selected = active,
                            onClick = {
                                onChangeA(pA)
                                onChangeB(pB)
                            },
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

            // Dual Selector Controls + Swap
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                ElementPickerButton(
                    label = ui.compareElementA,
                    element = elementA,
                    lang = lang,
                    isDark = isDark,
                    accentColor = colorA,
                    onClick = { pickingForSide = "A" },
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
                        onClick = onSwap,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("compare_swap_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapHoriz,
                            contentDescription = ui.compareSwap,
                        )
                    }
                }

                ElementPickerButton(
                    label = ui.compareElementB,
                    element = elementB,
                    lang = lang,
                    isDark = isDark,
                    accentColor = colorB,
                    onClick = { pickingForSide = "B" },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("compare_picker_b"),
                )
            }

            // Side-by-Side Overview Cards
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CompareOverviewCard(
                        element = elementA,
                        lang = lang,
                        isDark = isDark,
                        accentColor = colorA,
                        ui = ui,
                        categories = categories,
                        states = states,
                        onInspect = { onInspectElement(elementA) },
                        modifier = Modifier.weight(1f),
                    )
                    CompareOverviewCard(
                        element = elementB,
                        lang = lang,
                        isDark = isDark,
                        accentColor = colorB,
                        ui = ui,
                        categories = categories,
                        states = states,
                        onInspect = { onInspectElement(elementB) },
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CompareOverviewCard(
                        element = elementA,
                        lang = lang,
                        isDark = isDark,
                        accentColor = colorA,
                        ui = ui,
                        categories = categories,
                        states = states,
                        onInspect = { onInspectElement(elementA) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    CompareOverviewCard(
                        element = elementB,
                        lang = lang,
                        isDark = isDark,
                        accentColor = colorB,
                        ui = ui,
                        categories = categories,
                        states = states,
                        onInspect = { onInspectElement(elementB) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Quantitative Visual Bar Comparisons
            val massA = parseNumericValue(elementA.atomicMass)
            val massB = parseNumericValue(elementB.atomicMass)
            val enegA = parseNumericValue(elementA.electronegativity)
            val enegB = parseNumericValue(elementB.electronegativity)
            val meltA = parseNumericValue(elementA.meltingPoint)
            val meltB = parseNumericValue(elementB.meltingPoint)
            val boilA = parseNumericValue(elementA.boilingPoint)
            val boilB = parseNumericValue(elementB.boilingPoint)
            val densA = parseNumericValue(elementA.density)
            val densB = parseNumericValue(elementB.density)

            val metrics = listOf(
                MetricItem(ui.atomicMass, "u", massA, massB, "${elementA.atomicMass} u", "${elementB.atomicMass} u", 3),
                MetricItem(ui.electronegativity, "Pauling", enegA, enegB, elementA.electronegativity, elementB.electronegativity, 2),
                MetricItem(ui.meltingPoint, "K", meltA, meltB, elementA.meltingPoint, elementB.meltingPoint, 1),
                MetricItem(ui.boilingPoint, "K", boilA, boilB, elementA.boilingPoint, elementB.boilingPoint, 1),
                MetricItem(ui.density, "g/cm³", densA, densB, elementA.density, elementB.density, 3),
            )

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
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                LegendDot(color = colorA, label = elementA.symbol)
                                LegendDot(color = colorB, label = elementB.symbol)
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    metrics.forEach { m ->
                        val maxVal = max(max(m.valA ?: 0.0, m.valB ?: 0.0), 0.0001)
                        val fracA = if (m.valA != null) ((m.valA / maxVal).toFloat().coerceIn(0.04f, 1f)) else 0f
                        val fracB = if (m.valB != null) ((m.valB / maxVal).toFloat().coerceIn(0.04f, 1f)) else 0f
                        val deltaText = if (m.valA != null && m.valB != null) {
                            "Δ ${formatFixed(abs(m.valA - m.valB), m.decimals)} ${m.unit}"
                        } else {
                            "Δ —"
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = m.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = deltaText,
                                        fontSize = 11.sp,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            MetricBarRow(
                                symbol = elementA.symbol,
                                rawValue = m.rawA,
                                fraction = fracA,
                                barColor = colorA,
                            )
                            MetricBarRow(
                                symbol = elementB.symbol,
                                rawValue = m.rawB,
                                fraction = fracB,
                                barColor = colorB,
                            )
                        }
                    }
                }
            }

            // Full Comparison Table
            val catNameA = categories[elementA.category]?.get(lang) ?: elementA.category
            val catNameB = categories[elementB.category]?.get(lang) ?: elementB.category
            val stateNameA = states[elementA.state]?.names?.get(lang) ?: elementA.state
            val stateNameB = states[elementB.state]?.names?.get(lang) ?: elementB.state

            val rows = listOf(
                CompareRow(
                    label = ui.stateAtRoomTemp,
                    valA = stateNameA,
                    valB = stateNameB,
                    diff = if (elementA.state == elementB.state) ui.compareSame else ui.compareDifferent,
                    isMatch = elementA.state == elementB.state,
                ),
                CompareRow(
                    label = ui.categoryLegendTitle,
                    valA = catNameA,
                    valB = catNameB,
                    diff = if (elementA.category == elementB.category) ui.compareSame else ui.compareDifferent,
                    isMatch = elementA.category == elementB.category,
                ),
                CompareRow(
                    label = ui.atomicNumber,
                    valA = elementA.number.toString(),
                    valB = elementB.number.toString(),
                    diff = "Δ ${abs(elementA.number - elementB.number)}",
                    isMatch = elementA.number == elementB.number,
                ),
                CompareRow(
                    label = ui.atomicMass,
                    valA = "${elementA.atomicMass} u",
                    valB = "${elementB.atomicMass} u",
                    diff = if (massA != null && massB != null) "Δ ${formatFixed(abs(massA - massB), 3)} u" else "—",
                    isMatch = massA != null && massB != null && massA == massB,
                ),
                CompareRow(
                    label = ui.electronegativity,
                    valA = elementA.electronegativity,
                    valB = elementB.electronegativity,
                    diff = if (enegA != null && enegB != null) "Δ ${formatFixed(abs(enegA - enegB), 2)}" else "—",
                    isMatch = enegA != null && enegB != null && enegA == enegB,
                ),
                CompareRow(
                    label = ui.electronConfig,
                    valA = elementA.electronConfig,
                    valB = elementB.electronConfig,
                    diff = "${elementA.shells.size} vs ${elementB.shells.size} ${ui.compareShellsUnit}",
                    isMatch = elementA.shells.size == elementB.shells.size,
                ),
                CompareRow(
                    label = "${ui.periodLabel} / ${ui.groupLabel} / ${ui.block}",
                    valA = "P${elementA.period} · G${elementA.group} · ${elementA.block}",
                    valB = "P${elementB.period} · G${elementB.group} · ${elementB.block}",
                    diff = when {
                        elementA.group == elementB.group -> ui.compareSameGroup
                        elementA.period == elementB.period -> ui.compareSamePeriod
                        else -> ui.compareDifferent
                    },
                    isMatch = elementA.group == elementB.group || elementA.period == elementB.period,
                ),
                CompareRow(
                    label = ui.meltingPoint,
                    valA = elementA.meltingPoint,
                    valB = elementB.meltingPoint,
                    diff = if (meltA != null && meltB != null) "Δ ${formatFixed(abs(meltA - meltB), 1)} K" else "—",
                    isMatch = false,
                ),
                CompareRow(
                    label = ui.boilingPoint,
                    valA = elementA.boilingPoint,
                    valB = elementB.boilingPoint,
                    diff = if (boilA != null && boilB != null) "Δ ${formatFixed(abs(boilA - boilB), 1)} K" else "—",
                    isMatch = false,
                ),
                CompareRow(
                    label = ui.density,
                    valA = elementA.density,
                    valB = elementB.density,
                    diff = if (densA != null && densB != null) "Δ ${formatFixed(abs(densA - densB), 3)} g/cm³" else "—",
                    isMatch = false,
                ),
                CompareRow(
                    label = ui.oxidationStates,
                    valA = elementA.oxidationStates,
                    valB = elementB.oxidationStates,
                    diff = if (elementA.oxidationStates == elementB.oxidationStates) ui.compareSame else ui.compareDifferent,
                    isMatch = elementA.oxidationStates == elementB.oxidationStates,
                ),
                CompareRow(
                    label = ui.discoveredYear,
                    valA = elementA.yearDiscovered,
                    valB = elementB.yearDiscovered,
                    diff = "—",
                    isMatch = false,
                ),
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = ui.compareProperty,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1.1f),
                        )
                        Text(
                            text = elementA.symbol,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorA,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = elementB.symbol,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorB,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = ui.compareDifference,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.9f),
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = row.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1.1f),
                            )
                            Text(
                                text = row.valA,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = row.valB,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = row.diff,
                                fontSize = 11.sp,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = if (row.isMatch) FontWeight.Bold else FontWeight.Normal,
                                color = if (row.isMatch) matchColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.9f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (pickingForSide != null) {
        val currentSelected = if (pickingForSide == "A") elementA else elementB
        ElementPickerDialog(
            elements = elements,
            selected = currentSelected,
            lang = lang,
            isDark = isDark,
            ui = ui,
            onDismiss = { pickingForSide = null },
            onSelect = { chosen ->
                if (pickingForSide == "A") onChangeA(chosen) else onChangeB(chosen)
                pickingForSide = null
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
                        .padding(top = 3.dp)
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
                modifier = Modifier.width(84.dp),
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
                    IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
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
                                                .clip(RoundedCornerShape(7.dp))
                                                .background(palette.container),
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(ui.close)
                    }
                }
            }
        }
    }
}
