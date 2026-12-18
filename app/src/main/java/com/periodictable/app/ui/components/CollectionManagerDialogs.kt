package com.periodictable.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.periodictable.app.data.PlatformStrings
import com.periodictable.app.model.DiscoveryFilters
import com.periodictable.app.model.ElementData
import com.periodictable.app.model.LocalElementCollection
import com.periodictable.app.model.UiStrings
import com.periodictable.app.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvancedFiltersDialog(
    filters: DiscoveryFilters,
    platformUi: PlatformStrings,
    ui: UiStrings,
    onApply: (DiscoveryFilters) -> Unit,
    onDismiss: () -> Unit,
) {
    var block by remember(filters) { mutableStateOf(filters.selectedBlock) }
    var occurrence by remember(filters) { mutableStateOf(filters.selectedOccurrence) }
    var minMassText by remember(filters) { mutableStateOf(filters.minMass?.toString() ?: "") }
    var maxMassText by remember(filters) { mutableStateOf(filters.maxMass?.toString() ?: "") }
    var minEnegText by remember(filters) { mutableStateOf(filters.minElectronegativity?.toString() ?: "") }
    var maxEnegText by remember(filters) { mutableStateOf(filters.maxElectronegativity?.toString() ?: "") }
    var minMeltText by remember(filters) { mutableStateOf(filters.minMeltingK?.toString() ?: "") }
    var maxMeltText by remember(filters) { mutableStateOf(filters.maxMeltingK?.toString() ?: "") }
    var minRadText by remember(filters) { mutableStateOf(filters.minRadiusPm?.toString() ?: "") }
    var maxRadText by remember(filters) { mutableStateOf(filters.maxRadiusPm?.toString() ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp),
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = platformUi.advancedFiltersLabel,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = ui.close)
                    }
                }

                // Orbital Block
                Text(platformUi.blockLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("s", "p", "d", "f").forEach { b ->
                        FilterChip(
                            selected = block == b,
                            onClick = { block = if (block == b) null else b },
                            modifier = Modifier.testTag("filter_block_$b"),
                            label = {
                                Text(
                                    text = "$b-block",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                )
                            },
                        )
                    }
                }

                // Natural Occurrence
                Text(platformUi.occurrenceLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "primordial" to platformUi.occurrencePrimordial,
                        "decay_product" to platformUi.occurrenceDecay,
                        "synthetic" to platformUi.occurrenceSynthetic,
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = occurrence == key,
                            onClick = { occurrence = if (occurrence == key) null else key },
                            modifier = Modifier.testTag("filter_occ_$key"),
                            label = { Text(label, fontSize = 12.sp) },
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                RangeInputRow(
                    label = platformUi.massRangeLabel,
                    minVal = minMassText,
                    maxVal = maxMassText,
                    onMinChange = { minMassText = it },
                    onMaxChange = { maxMassText = it },
                    minTag = "filter_min_mass",
                    maxTag = "filter_max_mass",
                )
                RangeInputRow(
                    label = platformUi.enegRangeLabel,
                    minVal = minEnegText,
                    maxVal = maxEnegText,
                    onMinChange = { minEnegText = it },
                    onMaxChange = { maxEnegText = it },
                    minTag = "filter_min_eneg",
                    maxTag = "filter_max_eneg",
                )
                RangeInputRow(
                    label = platformUi.meltingRangeLabel,
                    minVal = minMeltText,
                    maxVal = maxMeltText,
                    onMinChange = { minMeltText = it },
                    onMaxChange = { maxMeltText = it },
                    minTag = "filter_min_melt",
                    maxTag = "filter_max_melt",
                )
                RangeInputRow(
                    label = platformUi.radiusRangeLabel,
                    minVal = minRadText,
                    maxVal = maxRadText,
                    onMinChange = { minRadText = it },
                    onMaxChange = { maxRadText = it },
                    minTag = "filter_min_radius",
                    maxTag = "filter_max_radius",
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            onApply(
                                filters.copy(
                                    selectedBlock = null,
                                    selectedOccurrence = null,
                                    minMass = null,
                                    maxMass = null,
                                    minElectronegativity = null,
                                    maxElectronegativity = null,
                                    minMeltingK = null,
                                    maxMeltingK = null,
                                    minRadiusPm = null,
                                    maxRadiusPm = null,
                                )
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("advanced_filter_reset"),
                    ) {
                        Text(platformUi.resetLabel)
                    }
                    Button(
                        onClick = {
                            onApply(
                                filters.copy(
                                    selectedBlock = block,
                                    selectedOccurrence = occurrence,
                                    minMass = minMassText.trim().toFloatOrNull(),
                                    maxMass = maxMassText.trim().toFloatOrNull(),
                                    minElectronegativity = minEnegText.trim().toFloatOrNull(),
                                    maxElectronegativity = maxEnegText.trim().toFloatOrNull(),
                                    minMeltingK = minMeltText.trim().toFloatOrNull(),
                                    maxMeltingK = maxMeltText.trim().toFloatOrNull(),
                                    minRadiusPm = minRadText.trim().toFloatOrNull(),
                                    maxRadiusPm = maxRadText.trim().toFloatOrNull(),
                                )
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("advanced_filter_apply"),
                    ) {
                        Text(platformUi.applyLabel)
                    }
                }
            }
        }
    }
}

@Composable
private fun RangeInputRow(
    label: String,
    minVal: String,
    maxVal: String,
    onMinChange: (String) -> Unit,
    onMaxChange: (String) -> Unit,
    minTag: String,
    maxTag: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = minVal,
                onValueChange = onMinChange,
                singleLine = true,
                placeholder = { Text("Min", fontSize = 12.sp) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag(minTag),
            )
            OutlinedTextField(
                value = maxVal,
                onValueChange = onMaxChange,
                singleLine = true,
                placeholder = { Text("Max", fontSize = 12.sp) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag(maxTag),
            )
        }
    }
}

@Composable
fun CollectionsDialog(
    collections: List<LocalElementCollection>,
    targetElement: ElementData?,
    selectedCollectionId: String?,
    platformUi: PlatformStrings,
    ui: UiStrings,
    onSelectFilterCollection: (String?) -> Unit,
    onToggleElementInCollection: (collectionId: String, elementNumber: Int) -> Unit,
    onCreateCollection: (name: String, description: String, initialElementNumber: Int?) -> Unit,
    onDeleteCollection: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var newName by remember { mutableStateOf("") }
    var newDesc by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (targetElement != null) {
                            "${platformUi.addToCollectionLabel} · ${targetElement.symbol}"
                        } else {
                            platformUi.collectionsLabel
                        },
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = ui.close)
                    }
                }

                // Inline Quick Create
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { if (it.length <= 60) newName = it },
                            singleLine = true,
                            placeholder = { Text(platformUi.collectionNameHint, fontSize = 12.sp) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("collection_name_input"),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = newDesc,
                                onValueChange = { if (it.length <= 200) newDesc = it },
                                singleLine = true,
                                placeholder = { Text(platformUi.collectionDescHint, fontSize = 12.sp) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                onClick = {
                                    val clean = newName.trim()
                                    if (clean.isNotEmpty()) {
                                        onCreateCollection(clean, newDesc.trim(), targetElement?.number)
                                        newName = ""
                                        newDesc = ""
                                    }
                                },
                                enabled = newName.isNotBlank(),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("create_collection_button"),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(platformUi.createLabel, fontSize = 12.sp)
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (targetElement == null && selectedCollectionId != null) {
                        item {
                            TextButton(
                                onClick = {
                                    onSelectFilterCollection(null)
                                    onDismiss()
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(ui.clearFilters)
                            }
                        }
                    }

                    if (collections.isEmpty()) {
                        item {
                            Text(
                                text = "No custom collections yet. Create one above to organize study sets.",
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    } else {
                        items(collections, key = { it.id }) { col ->
                            val isSelectedFilter = targetElement == null && selectedCollectionId == col.id
                            val containsTarget = targetElement != null && col.elementNumbers.contains(targetElement.number)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelectedFilter || containsTarget) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (targetElement != null) {
                                            onToggleElementInCollection(col.id, targetElement.number)
                                        } else {
                                            onSelectFilterCollection(if (isSelectedFilter) null else col.id)
                                            onDismiss()
                                        }
                                    }
                                    .testTag("collection_item_${col.id}"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    if (targetElement != null) {
                                        Checkbox(
                                            checked = containsTarget,
                                            onCheckedChange = null,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = col.name,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${col.elementNumbers.size} elements" +
                                                if (col.description.isNotBlank()) " · ${col.description}" else "",
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (isSelectedFilter) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteCollection(col.id) },
                                        modifier = Modifier.testTag("delete_collection_${col.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = platformUi.deleteLabel,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp),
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
}
