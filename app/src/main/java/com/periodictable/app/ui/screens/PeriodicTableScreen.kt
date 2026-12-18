package com.periodictable.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.periodictable.app.data.PlatformStrings
import com.periodictable.app.model.AppTab
import com.periodictable.app.model.DiscoveryFilters
import com.periodictable.app.model.ElementData
import com.periodictable.app.model.LocalElementCollection
import com.periodictable.app.model.StateLocale
import com.periodictable.app.model.UiStrings
import com.periodictable.app.ui.components.AdvancedFiltersDialog
import com.periodictable.app.ui.components.CollectionsDialog
import com.periodictable.app.ui.theme.CATEGORY_ORDER
import com.periodictable.app.ui.theme.JetBrainsMonoFontFamily
import com.periodictable.app.ui.theme.STATE_ORDER
import com.periodictable.app.ui.theme.categoryPalette
import com.periodictable.app.ui.theme.stateAccentColor
import com.periodictable.app.ui.theme.stateIcon
import kotlinx.coroutines.delay

@Composable
fun PeriodicTableScreen(
    elements: List<ElementData>,
    matchedNumbers: Set<Int>,
    selectedElement: ElementData?,
    lang: String,
    isDark: Boolean,
    ui: UiStrings,
    platformUi: PlatformStrings,
    categories: Map<String, Map<String, String>>,
    states: Map<String, StateLocale>,
    filters: DiscoveryFilters,
    onFiltersChange: (DiscoveryFilters) -> Unit,
    onClearFilters: () -> Unit,
    favorites: Set<Int>,
    recentElements: List<Int>,
    collections: List<LocalElementCollection>,
    onToggleFavorite: (Int) -> Unit,
    onCreateCollection: (name: String, description: String, initialElementNumber: Int?) -> Unit,
    onToggleElementInCollection: (collectionId: String, elementNumber: Int) -> Unit,
    onDeleteCollection: (String) -> Unit,
    viewMode: AppTab,
    animateEntrance: Boolean,
    onSelectElement: (ElementData) -> Unit,
) {
    val hasActiveFilter = filters.hasAnyFilter()
    var showAdvancedFilters by remember { mutableStateOf(false) }
    var showCollectionsDialog by remember { mutableStateOf(false) }

    val stateCounts = remember(elements) {
        STATE_ORDER.associateWith { st -> elements.count { it.state == st } }
    }
    val categoryCounts = remember(elements) {
        CATEGORY_ORDER.associateWith { cat -> elements.count { it.category == cat } }
    }
    val activeCollection = remember(collections, filters.selectedCollectionId) {
        collections.firstOrNull { it.id == filters.selectedCollectionId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Search & Filter Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = filters.searchQuery,
                    onValueChange = { onFiltersChange(filters.copy(searchQuery = it)) },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = ui.searchPlaceholder,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 13.sp,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    trailingIcon = {
                        if (filters.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onFiltersChange(filters.copy(searchQuery = "")) },
                                modifier = Modifier.testTag("clear_search_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = ui.clearFilters,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input"),
                )

                // Discovery & State Filter Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    item {
                        FilterChip(
                            selected = filters.selectedState == null && !filters.hasAdvancedFilters(),
                            onClick = {
                                onFiltersChange(
                                    filters.copy(
                                        selectedState = null,
                                        favoritesOnly = false,
                                        recentOnly = false,
                                        selectedCollectionId = null,
                                    )
                                )
                            },
                            modifier = Modifier.testTag("state_filter_all"),
                            label = { Text("${ui.allStates} (${elements.size})", fontSize = 12.sp) },
                        )
                    }
                    item {
                        FilterChip(
                            selected = filters.favoritesOnly,
                            onClick = {
                                onFiltersChange(filters.copy(favoritesOnly = !filters.favoritesOnly))
                            },
                            modifier = Modifier.testTag("filter_favorites_chip"),
                            leadingIcon = {
                                Icon(
                                    imageVector = if (filters.favoritesOnly) Icons.Filled.Star else Icons.Filled.StarBorder,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(15.dp),
                                )
                            },
                            label = { Text("${platformUi.favoritesLabel} (${favorites.size})", fontSize = 12.sp) },
                        )
                    }
                    item {
                        FilterChip(
                            selected = filters.recentOnly,
                            onClick = {
                                onFiltersChange(filters.copy(recentOnly = !filters.recentOnly))
                            },
                            modifier = Modifier.testTag("filter_recent_chip"),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.History,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                )
                            },
                            label = { Text("${platformUi.recentLabel} (${recentElements.size})", fontSize = 12.sp) },
                        )
                    }
                    item {
                        FilterChip(
                            selected = activeCollection != null,
                            onClick = { showCollectionsDialog = true },
                            modifier = Modifier.testTag("filter_collections_chip"),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Bookmarks,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = activeCollection?.name ?: "${platformUi.collectionsLabel} (${collections.size})",
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                        )
                    }
                    item {
                        val advActive = filters.selectedBlock != null ||
                            filters.selectedOccurrence != null ||
                            filters.minMass != null || filters.maxMass != null ||
                            filters.minElectronegativity != null || filters.maxElectronegativity != null ||
                            filters.minMeltingK != null || filters.maxMeltingK != null ||
                            filters.minRadiusPm != null || filters.maxRadiusPm != null
                        FilterChip(
                            selected = advActive,
                            onClick = { showAdvancedFilters = true },
                            modifier = Modifier.testTag("open_advanced_filters_chip"),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                )
                            },
                            label = { Text(platformUi.advancedFiltersLabel, fontSize = 12.sp) },
                        )
                    }
                    items(STATE_ORDER) { st ->
                        val stateName = states[st]?.names?.get(lang)
                            ?: states[st]?.names?.get("en")
                            ?: st
                        val count = stateCounts[st] ?: 0
                        val icon = stateIcon(st)
                        val iconTint = stateAccentColor(st, isDark)
                        FilterChip(
                            selected = filters.selectedState == st,
                            onClick = {
                                onFiltersChange(
                                    filters.copy(selectedState = if (filters.selectedState == st) null else st)
                                )
                            },
                            modifier = Modifier.testTag("state_filter_$st"),
                            leadingIcon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(15.dp),
                                )
                            },
                            label = { Text("$stateName ($count)", fontSize = 12.sp) },
                        )
                    }
                }

                // Category Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    item {
                        FilterChip(
                            selected = filters.selectedCategory == null,
                            onClick = { onFiltersChange(filters.copy(selectedCategory = null)) },
                            modifier = Modifier.testTag("category_filter_all"),
                            label = { Text(ui.allCategories, fontSize = 12.sp) },
                        )
                    }
                    items(CATEGORY_ORDER) { cat ->
                        val catName = categories[cat]?.get(lang)
                            ?: categories[cat]?.get("en")
                            ?: cat
                        val palette = categoryPalette(cat, isDark)
                        val count = categoryCounts[cat] ?: 0
                        FilterChip(
                            selected = filters.selectedCategory == cat,
                            onClick = {
                                onFiltersChange(
                                    filters.copy(
                                        selectedCategory = if (filters.selectedCategory == cat) null else cat
                                    )
                                )
                            },
                            modifier = Modifier.testTag("category_filter_$cat"),
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(palette.swatch)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.container,
                                selectedLabelColor = palette.content,
                            ),
                            label = { Text("$catName ($count)", fontSize = 12.sp) },
                        )
                    }
                }

                // Status & Reset Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${ui.showingCount} ${matchedNumbers.size} ${ui.ofElements} ${elements.size} · ${ui.roomTempNote}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (hasActiveFilter) {
                        TextButton(
                            onClick = onClearFilters,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.testTag("clear_filters_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(ui.clearFilters, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Main Body: 18-Column Table OR Index Cards
        if (viewMode == AppTab.CARDS) {
            val matchedElements = remember(elements, matchedNumbers, filters.recentOnly, recentElements) {
                val matched = elements.filter { matchedNumbers.contains(it.number) }
                if (filters.recentOnly && recentElements.isNotEmpty()) {
                    val order = recentElements.withIndex().associate { it.value to it.index }
                    matched.sortedBy { order[it.number] ?: Int.MAX_VALUE }
                } else {
                    matched
                }
            }

            if (matchedElements.isEmpty()) {
                EmptyFilterState(ui = ui, onClearFilters = onClearFilters)
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 166.dp),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    itemsIndexed(
                        items = matchedElements,
                        key = { _, el -> el.number },
                    ) { index, el ->
                        IndexElementCard(
                            element = el,
                            lang = lang,
                            isDark = isDark,
                            categories = categories,
                            states = states,
                            isFavorite = favorites.contains(el.number),
                            isSelected = selectedElement?.number == el.number,
                            animateEntrance = animateEntrance,
                            enterDelayMs = (index.coerceAtMost(16)) * 16L,
                            onToggleFavorite = { onToggleFavorite(el.number) },
                            onClick = { onSelectElement(el) },
                        )
                    }
                }
            }
        } else {
            PeriodicTableMatrix(
                elements = elements,
                matchedNumbers = matchedNumbers,
                favorites = favorites,
                selectedElement = selectedElement,
                lang = lang,
                isDark = isDark,
                ui = ui,
                states = states,
                animateEntrance = animateEntrance,
                onSelectElement = onSelectElement,
                onSelectCategory = { cat ->
                    onFiltersChange(
                        filters.copy(
                            selectedCategory = if (filters.selectedCategory == cat) null else cat
                        )
                    )
                },
            )
        }
    }

    if (showAdvancedFilters) {
        AdvancedFiltersDialog(
            filters = filters,
            platformUi = platformUi,
            ui = ui,
            onApply = { updated ->
                onFiltersChange(updated)
                showAdvancedFilters = false
            },
            onDismiss = { showAdvancedFilters = false },
        )
    }

    if (showCollectionsDialog) {
        CollectionsDialog(
            collections = collections,
            targetElement = null,
            selectedCollectionId = filters.selectedCollectionId,
            platformUi = platformUi,
            ui = ui,
            onSelectFilterCollection = { id ->
                onFiltersChange(filters.copy(selectedCollectionId = id))
            },
            onToggleElementInCollection = onToggleElementInCollection,
            onCreateCollection = onCreateCollection,
            onDeleteCollection = onDeleteCollection,
            onDismiss = { showCollectionsDialog = false },
        )
    }
}

@Composable
private fun EmptyFilterState(
    ui: UiStrings,
    onClearFilters: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = ui.noResults,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = ui.noResultsHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                TextButton(
                    onClick = onClearFilters,
                    modifier = Modifier.testTag("empty_clear_filters_button"),
                ) {
                    Text(ui.clearFilters)
                }
            }
        }
    }
}

@Composable
private fun PeriodicTableMatrix(
    elements: List<ElementData>,
    matchedNumbers: Set<Int>,
    favorites: Set<Int>,
    selectedElement: ElementData?,
    lang: String,
    isDark: Boolean,
    ui: UiStrings,
    states: Map<String, StateLocale>,
    animateEntrance: Boolean,
    onSelectElement: (ElementData) -> Unit,
    onSelectCategory: (String) -> Unit,
) {
    val outerDir = LocalLayoutDirection.current
    val horizontalScroll = rememberScrollState()
    val verticalScroll = rememberScrollState()

    val elementByPos = remember(elements) {
        elements.associateBy { it.gridRow to it.gridCol }
    }

    val periodAxisWidth: Dp = 26.dp
    val cellWidth: Dp = 64.dp
    val cellHeight: Dp = 78.dp
    val gap: Dp = 5.dp

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(horizontalScroll)
                .verticalScroll(verticalScroll)
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(modifier = Modifier.width(periodAxisWidth))
                    for (g in 1..18) {
                        Text(
                            text = g.toString(),
                            fontSize = 11.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(cellWidth),
                        )
                    }
                }

                for (row in 1..7) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(gap),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(periodAxisWidth)
                                .height(cellHeight),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = row.toString(),
                                fontSize = 11.sp,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        for (col in 1..18) {
                            val el = elementByPos[row to col]
                            if (el != null) {
                                CompactPeriodicTile(
                                    element = el,
                                    lang = lang,
                                    isDark = isDark,
                                    states = states,
                                    isFavorite = favorites.contains(el.number),
                                    isMatched = matchedNumbers.contains(el.number),
                                    isSelected = selectedElement?.number == el.number,
                                    animateEntrance = animateEntrance,
                                    enterDelayMs = ((row - 1 + col - 1) * 10L).coerceAtMost(240L),
                                    width = cellWidth,
                                    height = cellHeight,
                                    onClick = { onSelectElement(el) },
                                )
                            } else if (row == 6 && col == 3) {
                                SeriesPlaceholderMarker(
                                    rangeLabel = "57–71",
                                    shortLabel = ui.lanthanidesShort,
                                    outerDir = outerDir,
                                    isDark = isDark,
                                    isLanthanide = true,
                                    width = cellWidth,
                                    height = cellHeight,
                                    onClick = { onSelectCategory("lanthanide") },
                                )
                            } else if (row == 7 && col == 3) {
                                SeriesPlaceholderMarker(
                                    rangeLabel = "89–103",
                                    shortLabel = ui.actinidesShort,
                                    outerDir = outerDir,
                                    isDark = isDark,
                                    isLanthanide = false,
                                    width = cellWidth,
                                    height = cellHeight,
                                    onClick = { onSelectCategory("actinide") },
                                )
                            } else {
                                Spacer(modifier = Modifier.width(cellWidth).height(cellHeight))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Row 9: Lanthanides (57–71 at gridCol 4..18)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val seriesLabelWidth = periodAxisWidth + gap + (cellWidth * 3) + (gap * 2)
                    CompositionLocalProvider(LocalLayoutDirection provides outerDir) {
                        Box(
                            modifier = Modifier
                                .width(seriesLabelWidth)
                                .height(cellHeight)
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            Text(
                                text = ui.lanthanidesSeries,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) Color(0xFFFDBA74) else Color(0xFFC2410C),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    for (col in 4..18) {
                        val el = elementByPos[9 to col]
                        if (el != null) {
                            CompactPeriodicTile(
                                element = el,
                                lang = lang,
                                isDark = isDark,
                                states = states,
                                isFavorite = favorites.contains(el.number),
                                isMatched = matchedNumbers.contains(el.number),
                                isSelected = selectedElement?.number == el.number,
                                animateEntrance = animateEntrance,
                                enterDelayMs = ((8 + col - 1) * 10L).coerceAtMost(240L),
                                width = cellWidth,
                                height = cellHeight,
                                onClick = { onSelectElement(el) },
                            )
                        } else {
                            Spacer(modifier = Modifier.width(cellWidth).height(cellHeight))
                        }
                    }
                }

                // Row 10: Actinides (89–103 at gridCol 4..18)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val seriesLabelWidth = periodAxisWidth + gap + (cellWidth * 3) + (gap * 2)
                    CompositionLocalProvider(LocalLayoutDirection provides outerDir) {
                        Box(
                            modifier = Modifier
                                .width(seriesLabelWidth)
                                .height(cellHeight)
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            Text(
                                text = ui.actinidesSeries,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) Color(0xFFF0ABFC) else Color(0xFFA21CAF),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    for (col in 4..18) {
                        val el = elementByPos[10 to col]
                        if (el != null) {
                            CompactPeriodicTile(
                                element = el,
                                lang = lang,
                                isDark = isDark,
                                states = states,
                                isFavorite = favorites.contains(el.number),
                                isMatched = matchedNumbers.contains(el.number),
                                isSelected = selectedElement?.number == el.number,
                                animateEntrance = animateEntrance,
                                enterDelayMs = ((9 + col - 1) * 10L).coerceAtMost(240L),
                                width = cellWidth,
                                height = cellHeight,
                                onClick = { onSelectElement(el) },
                            )
                        } else {
                            Spacer(modifier = Modifier.width(cellWidth).height(cellHeight))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactPeriodicTile(
    element: ElementData,
    lang: String,
    isDark: Boolean,
    states: Map<String, StateLocale>,
    isFavorite: Boolean,
    isMatched: Boolean,
    isSelected: Boolean,
    animateEntrance: Boolean,
    enterDelayMs: Long,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
) {
    val palette = categoryPalette(element.category, isDark)
    val stateColor = stateAccentColor(element.state, isDark)
    val sIcon = stateIcon(element.state)
    val stateShort = states[element.state]?.shorts?.get(lang)
        ?: states[element.state]?.shorts?.get("en")
        ?: ""
    val localName = element.displayName(lang)

    val progress = remember(element.number, animateEntrance) {
        Animatable(if (animateEntrance) 0f else 1f)
    }

    LaunchedEffect(element.number, animateEntrance) {
        if (animateEntrance && progress.value < 1f) {
            delay(enterDelayMs)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
            )
        }
    }

    val p = progress.value
    val matchAlpha = if (isMatched) 1f else 0.24f

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = palette.container,
        contentColor = palette.content,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else palette.border,
        ),
        modifier = Modifier
            .width(width)
            .height(height)
            .graphicsLayer {
                alpha = p * matchAlpha
                translationY = (1f - p) * 14f
                val s = 0.92f + (0.08f * p)
                scaleX = s
                scaleY = s
            }
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("element_tile_${element.number}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 5.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = element.number.toString(),
                        fontSize = 9.sp,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.content.copy(alpha = 0.85f),
                    )
                    if (isFavorite) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(8.dp),
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector = sIcon,
                        contentDescription = null,
                        tint = stateColor,
                        modifier = Modifier.size(9.5.dp),
                    )
                    if (stateShort.isNotEmpty()) {
                        Text(
                            text = stateShort,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = stateColor,
                            lineHeight = 9.sp,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = element.symbol,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.content,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = localName,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.content.copy(alpha = 0.92f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    lineHeight = 10.sp,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Text(
                text = element.atomicMass,
                fontSize = 8.sp,
                fontFamily = JetBrainsMonoFontFamily,
                color = palette.content.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                lineHeight = 9.sp,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SeriesPlaceholderMarker(
    rangeLabel: String,
    shortLabel: String,
    outerDir: LayoutDirection,
    isDark: Boolean,
    isLanthanide: Boolean,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
) {
    val bg = if (isLanthanide) {
        if (isDark) Color(0xFF431407).copy(alpha = 0.45f) else Color(0xFFFFF7ED)
    } else {
        if (isDark) Color(0xFF4A044E).copy(alpha = 0.45f) else Color(0xFFFDF4FF)
    }
    val strokeColor = if (isLanthanide) {
        if (isDark) Color(0xFF9A3412) else Color(0xFFFDBA74)
    } else {
        if (isDark) Color(0xFF86198F) else Color(0xFFF0ABFC)
    }
    val textColor = if (isLanthanide) {
        if (isDark) Color(0xFFFDBA74) else Color(0xFF9A3412)
    } else {
        if (isDark) Color(0xFFF0ABFC) else Color(0xFF86198F)
    }

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .drawBehind {
                drawRoundRect(
                    color = strokeColor,
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    style = Stroke(
                        width = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f),
                    ),
                )
            }
            .clickable(onClick = onClick)
            .padding(4.dp)
            .testTag(if (isLanthanide) "series_lanthanide" else "series_actinide"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = rangeLabel,
                fontSize = 10.sp,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = textColor,
            )
            CompositionLocalProvider(LocalLayoutDirection provides outerDir) {
                Text(
                    text = shortLabel,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    lineHeight = 10.sp,
                )
            }
        }
    }
}

@Composable
private fun IndexElementCard(
    element: ElementData,
    lang: String,
    isDark: Boolean,
    categories: Map<String, Map<String, String>>,
    states: Map<String, StateLocale>,
    isFavorite: Boolean,
    isSelected: Boolean,
    animateEntrance: Boolean,
    enterDelayMs: Long,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
) {
    val palette = categoryPalette(element.category, isDark)
    val stateColor = stateAccentColor(element.state, isDark)
    val sIcon = stateIcon(element.state)
    val loc = element.localized(lang)
    val catLabel = categories[element.category]?.get(lang)
        ?: categories[element.category]?.get("en")
        ?: element.category
    val stateLabel = states[element.state]?.names?.get(lang)
        ?: states[element.state]?.names?.get("en")
        ?: element.state

    val progress = remember(element.number, animateEntrance) {
        Animatable(if (animateEntrance) 0f else 1f)
    }

    LaunchedEffect(element.number, animateEntrance) {
        if (animateEntrance && progress.value < 1f) {
            delay(enterDelayMs)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
            )
        }
    }

    val p = progress.value

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = p
                translationY = (1f - p) * 18f
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("element_card_${element.number}"),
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
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.container)
                            .border(1.dp, palette.border, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = element.symbol,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.content,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "#${element.number}",
                            fontSize = 12.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = sIcon,
                                contentDescription = null,
                                tint = stateColor,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = stateLabel,
                                fontSize = 10.sp,
                                color = stateColor,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("card_favorite_${element.number}"),
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = "Favorite ${element.symbol}",
                            tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = loc.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = loc.secondaryName,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(palette.swatch)
                    )
                    Text(
                        text = catLabel,
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "${element.atomicMass} u",
                    fontSize = 10.5.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
