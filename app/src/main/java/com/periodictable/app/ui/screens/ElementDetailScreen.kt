package com.periodictable.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.periodictable.app.data.CompareAnalyzer
import com.periodictable.app.data.PlatformStrings
import com.periodictable.app.model.ElementData
import com.periodictable.app.model.LocalElementCollection
import com.periodictable.app.model.LocalizedCompound
import com.periodictable.app.model.ScientificMetadata
import com.periodictable.app.model.StateLocale
import com.periodictable.app.model.UiStrings
import com.periodictable.app.ui.components.BohrModelCanvas
import com.periodictable.app.ui.components.CollectionsDialog
import com.periodictable.app.ui.components.FormulaText
import com.periodictable.app.ui.components.buildSymbolHighlightText
import com.periodictable.app.ui.components.hasSymbolMatch
import com.periodictable.app.ui.theme.JetBrainsMonoFontFamily
import com.periodictable.app.ui.theme.categoryPalette
import com.periodictable.app.ui.theme.stateAccentColor
import com.periodictable.app.ui.theme.stateIcon

private val SHELL_LETTERS = listOf("K", "L", "M", "N", "O", "P", "Q")

private data class PropertyTileSpec(
    val label: String,
    val value: String,
    val statusBadge: String? = null,
    val footnote: String? = null,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ElementDetailScreen(
    element: ElementData,
    lang: String,
    isRtl: Boolean,
    isDark: Boolean,
    ui: UiStrings,
    platformUi: PlatformStrings,
    scientificMetadata: ScientificMetadata,
    categories: Map<String, Map<String, String>>,
    states: Map<String, StateLocale>,
    isFavorite: Boolean,
    collections: List<LocalElementCollection>,
    onToggleFavorite: () -> Unit,
    onCreateCollection: (name: String, description: String, initialElementNumber: Int?) -> Unit,
    onToggleElementInCollection: (collectionId: String, elementNumber: Int) -> Unit,
    onDeleteCollection: (String) -> Unit,
    onAskAi: (ElementData) -> Unit,
    onBack: () -> Unit,
    onNavigate: (Int) -> Unit,
    onCompareElement: (ElementData) -> Unit,
) {
    val loc = element.localized(lang)
    val ext = element.ext
    val palette = categoryPalette(element.category, isDark)
    val stateColor = stateAccentColor(element.state, isDark)
    val sIcon = stateIcon(element.state)
    val categoryName = categories[element.category]?.get(lang)
        ?: categories[element.category]?.get("en")
        ?: element.category
    val stateName = states[element.state]?.names?.get(lang)
        ?: states[element.state]?.names?.get("en")
        ?: element.state

    var selectedShellIdx by remember(element.number) { mutableStateOf<Int?>(null) }
    var animateOrbits by remember { mutableStateOf(false) }
    var showCollectionDialog by remember { mutableStateOf(false) }

    val hasPrev = element.number > 1
    val hasNext = element.number < 118

    val englishDiffersFromLatin = !element.enName.equals(element.latinName, ignoreCase = true)
    val latinAnnotated = buildSymbolHighlightText(
        name = element.latinName,
        symbol = element.symbol,
        highlightColor = MaterialTheme.colorScheme.primary,
        highlightBackground = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
        dimColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
    )
    val englishAnnotated = buildSymbolHighlightText(
        name = element.enName,
        symbol = element.symbol,
        highlightColor = MaterialTheme.colorScheme.primary,
        highlightBackground = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        dimColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    val refMassNumber = ext?.referenceMassNumber
        ?: CompareAnalyzer.parseNumericValue(element.atomicMass)?.let { kotlin.math.round(it).toInt() }
        ?: element.number
    val refNeutrons = (refMassNumber - element.number).coerceAtLeast(0)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = ui.close,
                        )
                    }
                },
                title = {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "#${element.number} · ${element.symbol}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFontFamily,
                            )
                            Text(
                                text = "· $categoryName",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = sIcon,
                                contentDescription = null,
                                tint = stateColor,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = stateName,
                                fontSize = 11.sp,
                                color = stateColor,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("detail_favorite_button"),
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = platformUi.favoritesLabel,
                            tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = { showCollectionDialog = true },
                        modifier = Modifier.testTag("detail_collection_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BookmarkAdd,
                            contentDescription = platformUi.addToCollectionLabel,
                        )
                    }
                    IconButton(
                        onClick = { onAskAi(element) },
                        modifier = Modifier.testTag("detail_ask_ai_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = platformUi.aiAskElement,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(
                        onClick = { onCompareElement(element) },
                        modifier = Modifier.testTag("detail_compare_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                            contentDescription = ui.compareButton,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(
                        onClick = { if (hasPrev) onNavigate(element.number - 1) },
                        enabled = hasPrev,
                        modifier = Modifier.testTag("detail_prev_button"),
                    ) {
                        Icon(
                            imageVector = if (isRtl) Icons.Filled.ChevronRight else Icons.Filled.ChevronLeft,
                            contentDescription = ui.previousElement,
                        )
                    }
                    IconButton(
                        onClick = { if (hasNext) onNavigate(element.number + 1) },
                        enabled = hasNext,
                        modifier = Modifier.testTag("detail_next_button"),
                    ) {
                        Icon(
                            imageVector = if (isRtl) Icons.Filled.ChevronLeft else Icons.Filled.ChevronRight,
                            contentDescription = ui.nextElement,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            val isWide = maxWidth >= 600.dp

            Column(
                modifier = Modifier
                    .widthIn(max = 900.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Hero Section: Element Tile + Names + Interactive Bohr Structure
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = palette.container,
                                    contentColor = palette.content,
                                    border = BorderStroke(1.5.dp, palette.border),
                                    modifier = Modifier.size(width = 104.dp, height = 122.dp),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = element.number.toString(),
                                                fontSize = 12.sp,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Icon(
                                                imageVector = sIcon,
                                                contentDescription = null,
                                                tint = stateColor,
                                                modifier = Modifier.size(14.dp),
                                            )
                                        }
                                        Text(
                                            text = element.symbol,
                                            fontSize = 36.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                        Text(
                                            text = "${element.atomicMass} u",
                                            fontSize = 11.sp,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            color = palette.content.copy(alpha = 0.85f),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = loc.name,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("detail_hero_name"),
                                )
                                Text(
                                    text = loc.secondaryName,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = palette.container,
                                        border = BorderStroke(1.dp, palette.border),
                                    ) {
                                        Text(
                                            text = categoryName,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.content,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                    if (ext != null) {
                                        val occText = when (ext.naturalOccurrence) {
                                            "primordial" -> platformUi.occurrencePrimordial
                                            "decay_product" -> platformUi.occurrenceDecay
                                            else -> platformUi.occurrenceSynthetic
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        ) {
                                            Text(
                                                text = occText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (lang == "en") {
                                NameColumn(
                                    label = ui.englishName,
                                    value = element.enName,
                                    dir = LayoutDirection.Ltr,
                                    modifier = Modifier.weight(1f),
                                )
                                NameColumn(
                                    label = "العربية",
                                    value = element.arName,
                                    dir = LayoutDirection.Rtl,
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                NameColumn(
                                    label = ui.localNameLabel,
                                    value = loc.name,
                                    dir = LocalLayoutDirection.current,
                                    modifier = Modifier.weight(1f),
                                )
                                NameColumn(
                                    label = ui.englishName,
                                    value = element.enName,
                                    dir = LayoutDirection.Ltr,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            NameColumn(
                                label = ui.latinName,
                                value = element.latinName,
                                dir = LayoutDirection.Ltr,
                                italic = true,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        // Interactive Atomic Structure Section
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = platformUi.atomicModelTitle,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                FilterChip(
                                    selected = animateOrbits,
                                    onClick = { animateOrbits = !animateOrbits },
                                    modifier = Modifier.testTag("toggle_orbit_animation"),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (animateOrbits) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    label = { Text(platformUi.toggleMotionLabel, fontSize = 11.5.sp) },
                                )
                            }

                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center,
                            ) {
                                BohrModelCanvas(
                                    symbol = element.symbol,
                                    shells = element.shells,
                                    size = 164.dp,
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    orbitColor = MaterialTheme.colorScheme.outlineVariant,
                                    nucleusColor = palette.container,
                                    onNucleusColor = palette.content,
                                    highlightedShellIndex = selectedShellIdx,
                                    animateOrbits = animateOrbits,
                                )
                            }

                            // Interactive Shell Selector Pills (K..Q)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                element.shells.forEachIndexed { idx, count ->
                                    val shellName = SHELL_LETTERS.getOrElse(idx) { "n=${idx + 1}" }
                                    FilterChip(
                                        selected = selectedShellIdx == idx,
                                        onClick = {
                                            selectedShellIdx = if (selectedShellIdx == idx) null else idx
                                        },
                                        modifier = Modifier.testTag("shell_chip_$idx"),
                                        label = {
                                            Text(
                                                text = "$shellName(n=${idx + 1}): $count e⁻",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 11.sp,
                                            )
                                        },
                                    )
                                }
                            }

                            // Subshell breakdown + Proton / Neutron / Electron bar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ParticleCountTile(
                                    label = platformUi.protonsLabel,
                                    value = "${element.number} p⁺",
                                    modifier = Modifier.weight(1f),
                                )
                                ParticleCountTile(
                                    label = platformUi.neutronsLabel,
                                    value = "$refNeutrons n⁰",
                                    modifier = Modifier.weight(1f),
                                )
                                ParticleCountTile(
                                    label = platformUi.electronsLabel,
                                    value = "${element.number} e⁻",
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            if (ext != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "${platformUi.isotopeRefLabel}: ${ext.isotopeSummary}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = ext.occurrenceSummary,
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            // Quantum Mechanics Model Disclaimer
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(16.dp),
                                    )
                                    Text(
                                        text = platformUi.atomicModelDisclaimer,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }

                // Symbol Etymology Highlight Section
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = ui.etymologyTitle,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = ui.symbolOriginPrefix,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text(
                                            text = latinAnnotated,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "→",
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = element.symbol,
                                            fontSize = 20.sp,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }

                                if (englishDiffersFromLatin) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = "EN:",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            if (hasSymbolMatch(element.enName, element.symbol)) {
                                                Text(
                                                    text = englishAnnotated,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                            } else {
                                                Text(
                                                    text = element.enName,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = loc.etymology,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                // Atomic & Physical Properties Grid with Data Integrity Qualifiers
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = ui.propertiesTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    val massBadge = when (ext?.atomicWeightStatus) {
                        "interval" -> platformUi.statusInterval
                        "radioactive_mass_number" -> platformUi.statusRadioactiveMass
                        "standard" -> platformUi.statusStandard
                        else -> null
                    }
                    val radiusValue = ext?.atomicRadiusPm?.let { "$it pm" } ?: "—"
                    val radiusBadge = when (ext?.radiusStatus) {
                        "empirical_covalent" -> platformUi.statusMeasured
                        "estimated" -> platformUi.statusEstimated
                        "unavailable" -> platformUi.statusUnavailable
                        else -> null
                    }
                    val ieValue = ext?.firstIonizationKjMol?.let {
                        "${CompareAnalyzer.formatFixed(it, 1)} kJ/mol"
                    } ?: "—"
                    val ieBadge = when (ext?.ionizationStatus) {
                        "measured" -> platformUi.statusMeasured
                        "estimated" -> platformUi.statusEstimated
                        "unavailable" -> platformUi.statusUnavailable
                        else -> null
                    }
                    val eaValue = ext?.electronAffinityKjMol?.let {
                        "${CompareAnalyzer.formatFixed(it, 1)} kJ/mol"
                    } ?: "—"
                    val eaBadge = when (ext?.electronAffinityStatus) {
                        "measured" -> platformUi.statusMeasured
                        "endothermic" -> platformUi.statusEndothermic
                        "estimated" -> platformUi.statusEstimated
                        "unavailable" -> platformUi.statusUnavailable
                        else -> null
                    }

                    val properties = listOf(
                        PropertyTileSpec(ui.atomicMass, "${element.atomicMass} u", massBadge),
                        PropertyTileSpec(ui.electronConfig, element.electronConfig),
                        PropertyTileSpec(
                            ui.electronegativity,
                            element.electronegativity,
                            qualifierLabel(ext?.electronegativityQualifier, platformUi),
                        ),
                        PropertyTileSpec(platformUi.atomicRadiusLabel, radiusValue, radiusBadge),
                        PropertyTileSpec(platformUi.ionizationEnergyLabel, ieValue, ieBadge),
                        PropertyTileSpec(platformUi.electronAffinityLabel, eaValue, eaBadge, ext?.electronAffinityNote),
                        PropertyTileSpec(
                            ui.meltingPoint,
                            element.meltingPoint,
                            qualifierLabel(ext?.meltingQualifier, platformUi),
                        ),
                        PropertyTileSpec(
                            ui.boilingPoint,
                            element.boilingPoint,
                            qualifierLabel(ext?.boilingQualifier, platformUi),
                        ),
                        PropertyTileSpec(
                            ui.density,
                            element.density,
                            qualifierLabel(ext?.densityQualifier, platformUi),
                        ),
                        PropertyTileSpec(ui.oxidationStates, element.oxidationStates),
                        PropertyTileSpec(
                            "${ui.periodLabel} / ${ui.groupLabel} / ${ui.block}",
                            "P${element.period} · G${element.group} · ${element.block}",
                        ),
                    )
                    val cols = if (isWide) 3 else 2
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (rowItems in properties.chunked(cols)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowItems.forEach { prop ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = prop.label,
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                if (prop.statusBadge != null) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                                    ) {
                                                        Text(
                                                            text = prop.statusBadge,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                        )
                                                    }
                                                }
                                            }
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                Text(
                                                    text = prop.value,
                                                    fontSize = 13.5.sp,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                            }
                                            if (!prop.footnote.isNullOrBlank()) {
                                                Text(
                                                    text = prop.footnote,
                                                    fontSize = 10.sp,
                                                    lineHeight = 13.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                                repeat(cols - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Top 10 Compounds
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        icon = Icons.Filled.Science,
                        title = ui.compoundsTitle,
                        subtitle = ui.compoundsSubtitle,
                    )
                    val compoundsList = loc.compounds.take(10)
                    if (isWide) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            compoundsList.chunked(2).forEachIndexed { rowIdx, pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    pair.forEachIndexed { colIdx, comp ->
                                        CompoundCard(
                                            index = rowIdx * 2 + colIdx,
                                            compound = comp,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            compoundsList.forEachIndexed { idx, comp ->
                                CompoundCard(
                                    index = idx,
                                    compound = comp,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }

                // History & Practical Uses
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        HistoryCard(
                            ui = ui,
                            yearDiscovered = element.yearDiscovered,
                            discoveredBy = loc.discoveredBy,
                            history = loc.history,
                            modifier = Modifier.weight(1f),
                        )
                        UsesCard(
                            ui = ui,
                            uses = loc.uses,
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    HistoryCard(
                        ui = ui,
                        yearDiscovered = element.yearDiscovered,
                        discoveredBy = loc.discoveredBy,
                        history = loc.history,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    UsesCard(
                        ui = ui,
                        uses = loc.uses,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Scientific Data Integrity & Sources
                if (scientificMetadata.sources.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SectionHeader(
                                icon = Icons.Filled.VerifiedUser,
                                title = platformUi.dataSourcesTitle,
                                subtitle = scientificMetadata.standardConditions,
                            )
                            scientificMetadata.sources.forEach { src ->
                                Text(
                                    text = "• ${src.name} — ${src.scope}",
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCollectionDialog) {
        CollectionsDialog(
            collections = collections,
            targetElement = element,
            selectedCollectionId = null,
            platformUi = platformUi,
            ui = ui,
            onSelectFilterCollection = {},
            onToggleElementInCollection = onToggleElementInCollection,
            onCreateCollection = onCreateCollection,
            onDeleteCollection = onDeleteCollection,
            onDismiss = { showCollectionDialog = false },
        )
    }
}

private fun qualifierLabel(qualifier: String?, platformUi: PlatformStrings): String? = when (qualifier) {
    "sublimes" -> platformUi.statusSublimes
    "high_pressure" -> platformUi.statusHighPressure
    "predicted" -> platformUi.statusPredicted
    "estimated" -> platformUi.statusEstimated
    "unavailable" -> platformUi.statusUnavailable
    else -> null
}

@Composable
private fun ParticleCountTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = value,
                    fontSize = 13.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun CompoundCard(
    index: Int,
    compound: LocalizedCompound,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${(index + 1).toString().padStart(2, '0')}.",
                    fontSize = 12.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = compound.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = compound.secondaryName,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                FormulaText(
                    formula = compound.formula,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
    }
}

@Composable
private fun HistoryCard(
    ui: UiStrings,
    yearDiscovered: String,
    discoveredBy: String,
    history: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SectionHeader(icon = Icons.Filled.History, title = ui.historyTitle)
            Text(
                text = "${ui.discoveredYear}: $yearDiscovered · ${ui.discoveredBy}: $discoveredBy",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = history,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun UsesCard(
    ui: UiStrings,
    uses: List<String>,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SectionHeader(icon = Icons.Filled.Build, title = ui.usesTitle)
            uses.forEach { use ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 7.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        text = use,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun NameColumn(
    label: String,
    value: String,
    dir: LayoutDirection,
    modifier: Modifier = Modifier,
    italic: Boolean = false,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        CompositionLocalProvider(LocalLayoutDirection provides dir) {
            Text(
                text = value,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        if (subtitle != null) {
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
