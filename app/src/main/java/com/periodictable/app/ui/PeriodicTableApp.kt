package com.periodictable.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.periodictable.app.data.ElementRepository
import com.periodictable.app.data.settingsStringsFor
import com.periodictable.app.model.AppTab
import com.periodictable.app.model.ElementData
import com.periodictable.app.model.LanguageOption
import com.periodictable.app.model.NavPosition
import com.periodictable.app.model.PeriodicBundle
import com.periodictable.app.model.StartupDestination
import com.periodictable.app.ui.screens.CompareScreen
import com.periodictable.app.ui.screens.ElementDetailScreen
import com.periodictable.app.ui.screens.PeriodicTableScreen
import com.periodictable.app.ui.screens.SettingsScreen
import com.periodictable.app.ui.theme.JetBrainsMonoFontFamily
import com.periodictable.app.ui.theme.PeriodicTableTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private sealed interface RootRoute {
    data object Main : RootRoute
    data object Settings : RootRoute
    data class Detail(val element: ElementData) : RootRoute
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodicTableApp(
    onDarkThemeChanged: (Boolean) -> Unit,
    onBundleReady: () -> Unit,
) {
    val context = LocalContext.current

    val bundleState by produceState<PeriodicBundle?>(initialValue = null) {
        value = withContext(Dispatchers.IO) {
            ElementRepository.loadBundle(context)
        }
        onBundleReady()
    }

    val bundle = bundleState
    if (bundle == null) {
        PeriodicTableTheme(darkTheme = ElementRepository.getInitialDarkMode(context)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }
        return
    }

    val supportedCodes = remember(bundle) { bundle.languages.map { it.code }.toSet() }
    var lang by rememberSaveable {
        mutableStateOf(ElementRepository.getInitialLanguage(context, supportedCodes))
    }
    var isDark by rememberSaveable {
        mutableStateOf(ElementRepository.getInitialDarkMode(context))
    }

    LaunchedEffect(isDark) {
        onDarkThemeChanged(isDark)
    }

    val initialSession = remember { ElementRepository.getInitialSessionState(context) }

    var currentTab by rememberSaveable { mutableStateOf(initialSession.tab) }
    var selectedElementNumber by rememberSaveable { mutableStateOf(initialSession.selectedElementNumber) }
    var compareNumA by rememberSaveable { mutableIntStateOf(initialSession.compareNumA) }
    var compareNumB by rememberSaveable { mutableIntStateOf(initialSession.compareNumB) }
    var navPosition by rememberSaveable { mutableStateOf(ElementRepository.getNavPosition(context)) }
    var startupDestination by rememberSaveable {
        mutableStateOf(ElementRepository.getStartupDestination(context))
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedState by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var animateEntrance by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(currentTab, selectedElementNumber, compareNumA, compareNumB) {
        ElementRepository.saveLastSessionState(
            context = context,
            tab = currentTab,
            selectedElementNumber = selectedElementNumber,
            compareNumA = compareNumA,
            compareNumB = compareNumB,
        )
    }

    val appIntroProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        appIntroProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        )
        animateEntrance = false
    }

    val ui = bundle.ui[lang] ?: bundle.ui["en"]!!
    val settingsUi = remember(lang) { settingsStringsFor(lang) }
    val currentLanguageOption = bundle.languages.find { it.code == lang } ?: bundle.languages.first()
    val isRtl = currentLanguageOption.isRtl
    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val byNumber = remember(bundle.elements) { bundle.elements.associateBy { it.number } }
    val selectedElement = selectedElementNumber?.let { byNumber[it] }
    val compareElementA = byNumber[compareNumA] ?: bundle.elements.first()
    val compareElementB = byNumber[compareNumB] ?: bundle.elements.drop(1).firstOrNull() ?: bundle.elements.first()

    val matchedNumbers = remember(bundle.elements, searchQuery, selectedState, selectedCategory, lang) {
        bundle.elements.asSequence()
            .filter { el ->
                val stateOk = selectedState == null || el.state == selectedState
                val catOk = selectedCategory == null || el.category == selectedCategory
                val queryOk = searchQuery.isBlank() || el.matchesQuery(searchQuery, lang)
                stateOk && catOk && queryOk
            }
            .map { it.number }
            .toSet()
    }

    val defaultHomeTab = when (startupDestination) {
        StartupDestination.CARDS -> AppTab.CARDS
        StartupDestination.COMPARE -> AppTab.COMPARE
        StartupDestination.TABLE, StartupDestination.LAST_OPENED -> AppTab.TABLE
    }

    BackHandler(
        enabled = showLanguageDialog || showSettings || selectedElement != null || currentTab != defaultHomeTab
    ) {
        when {
            showLanguageDialog -> showLanguageDialog = false
            showSettings -> showSettings = false
            selectedElement != null -> selectedElementNumber = null
            currentTab != defaultHomeTab -> currentTab = defaultHomeTab
        }
    }

    val currentRoute: RootRoute = when {
        showSettings -> RootRoute.Settings
        selectedElement != null -> RootRoute.Detail(selectedElement)
        else -> RootRoute.Main
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        PeriodicTableTheme(darkTheme = isDark) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .graphicsLayer {
                        val p = appIntroProgress.value
                        alpha = p
                        translationY = (1f - p) * 28f
                        val scale = 0.97f + (0.03f * p)
                        scaleX = scale
                        scaleY = scale
                    }
            ) {
                AnimatedContent(
                    targetState = currentRoute,
                    transitionSpec = {
                        if (targetState != RootRoute.Main && initialState == RootRoute.Main) {
                            (slideInHorizontally(tween(260)) { fullWidth ->
                                if (isRtl) -fullWidth / 4 else fullWidth / 4
                            } + fadeIn(tween(220)))
                                .togetherWith(fadeOut(tween(180)))
                        } else if (targetState == RootRoute.Main && initialState != RootRoute.Main) {
                            fadeIn(tween(220))
                                .togetherWith(
                                    slideOutHorizontally(tween(220)) { fullWidth ->
                                        if (isRtl) -fullWidth / 4 else fullWidth / 4
                                    } + fadeOut(tween(180))
                                )
                        } else {
                            fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                        }
                    },
                    label = "rootScreenTransition",
                ) { route ->
                    when (route) {
                        is RootRoute.Settings -> {
                            SettingsScreen(
                                isDark = isDark,
                                currentLanguage = currentLanguageOption,
                                startupDestination = startupDestination,
                                navPosition = navPosition,
                                ui = ui,
                                settingsUi = settingsUi,
                                onBack = { showSettings = false },
                                onSelectDarkTheme = { dark ->
                                    isDark = dark
                                    ElementRepository.saveDarkMode(context, dark)
                                },
                                onOpenLanguagePicker = { showLanguageDialog = true },
                                onSelectStartupDestination = { dest ->
                                    startupDestination = dest
                                    ElementRepository.saveStartupDestination(context, dest)
                                },
                                onSelectNavPosition = { pos ->
                                    navPosition = pos
                                    ElementRepository.saveNavPosition(context, pos)
                                },
                            )
                        }
                        is RootRoute.Detail -> {
                            ElementDetailScreen(
                                element = route.element,
                                lang = lang,
                                isRtl = isRtl,
                                isDark = isDark,
                                ui = ui,
                                categories = bundle.categories,
                                states = bundle.states,
                                onBack = { selectedElementNumber = null },
                                onNavigate = { targetNum -> selectedElementNumber = targetNum },
                                onCompareElement = { el ->
                                    if (el.number != compareNumA) {
                                        compareNumB = compareNumA
                                        compareNumA = el.number
                                    }
                                    selectedElementNumber = null
                                    currentTab = AppTab.COMPARE
                                },
                            )
                        }
                        is RootRoute.Main -> {
                            Scaffold(
                                containerColor = MaterialTheme.colorScheme.background,
                                contentWindowInsets = WindowInsets.navigationBars,
                            topBar = {
                                TopAppBar(
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                    ),
                                    navigationIcon = {
                                        Box(
                                            modifier = Modifier
                                                .padding(start = 12.dp, end = 6.dp)
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Science,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    },
                                    title = {
                                        Column {
                                            Text(
                                                text = ui.appTitle,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = ui.appSubtitle,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    },
                                    actions = {
                                        IconButton(
                                            onClick = { showSettings = true },
                                            modifier = Modifier.testTag("settings_button"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Settings,
                                                contentDescription = settingsUi.settingsTitle,
                                            )
                                        }
                                    },
                                )
                            },
                            bottomBar = {
                                if (navPosition == NavPosition.BOTTOM) {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        windowInsets = WindowInsets.navigationBars,
                                    ) {
                                        NavigationBarItem(
                                            selected = currentTab == AppTab.TABLE,
                                            onClick = { currentTab = AppTab.TABLE },
                                            modifier = Modifier.testTag("nav_table"),
                                            icon = {
                                                Icon(
                                                    imageVector = Icons.Filled.TableChart,
                                                    contentDescription = ui.tableView,
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = ui.tableView,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            },
                                        )
                                        NavigationBarItem(
                                            selected = currentTab == AppTab.CARDS,
                                            onClick = { currentTab = AppTab.CARDS },
                                            modifier = Modifier.testTag("nav_cards"),
                                            icon = {
                                                Icon(
                                                    imageVector = Icons.Filled.GridView,
                                                    contentDescription = ui.gridView,
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = ui.gridView,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            },
                                        )
                                        NavigationBarItem(
                                            selected = currentTab == AppTab.COMPARE,
                                            onClick = { currentTab = AppTab.COMPARE },
                                            modifier = Modifier.testTag("nav_compare"),
                                            icon = {
                                                Icon(
                                                    imageVector = Icons.Filled.CompareArrows,
                                                    contentDescription = ui.compareView,
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = ui.compareView,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            },
                                        )
                                    }
                                }
                            },
                        ) { innerPadding ->
                            val isSideRail = navPosition == NavPosition.LEFT || navPosition == NavPosition.RIGHT
                            val mainContent: @Composable (Modifier) -> Unit = { boxModifier ->
                                Box(modifier = boxModifier) {
                                    AnimatedContent(
                                        targetState = currentTab,
                                        transitionSpec = {
                                            fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                                        },
                                        label = "tabTransition",
                                    ) { tab ->
                                        when (tab) {
                                            AppTab.TABLE, AppTab.CARDS -> {
                                                PeriodicTableScreen(
                                                    elements = bundle.elements,
                                                    matchedNumbers = matchedNumbers,
                                                    selectedElement = selectedElement,
                                                    lang = lang,
                                                    isDark = isDark,
                                                    ui = ui,
                                                    categories = bundle.categories,
                                                    states = bundle.states,
                                                    searchQuery = searchQuery,
                                                    onSearchChange = { searchQuery = it },
                                                    selectedState = selectedState,
                                                    onStateChange = { selectedState = it },
                                                    selectedCategory = selectedCategory,
                                                    onCategoryChange = { selectedCategory = it },
                                                    onClearFilters = {
                                                        searchQuery = ""
                                                        selectedState = null
                                                        selectedCategory = null
                                                    },
                                                    viewMode = tab,
                                                    animateEntrance = animateEntrance,
                                                    onSelectElement = { el -> selectedElementNumber = el.number },
                                                )
                                            }
                                            AppTab.COMPARE -> {
                                                CompareScreen(
                                                    elements = bundle.elements,
                                                    elementA = compareElementA,
                                                    elementB = compareElementB,
                                                    lang = lang,
                                                    isDark = isDark,
                                                    ui = ui,
                                                    categories = bundle.categories,
                                                    states = bundle.states,
                                                    onChangeA = { el -> compareNumA = el.number },
                                                    onChangeB = { el -> compareNumB = el.number },
                                                    onSwap = {
                                                        val tmp = compareNumA
                                                        compareNumA = compareNumB
                                                        compareNumB = tmp
                                                    },
                                                    onInspectElement = { el -> selectedElementNumber = el.number },
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (navPosition == NavPosition.TOP) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding),
                                ) {
                                    PrimaryTabRow(
                                        selectedTabIndex = currentTab.ordinal,
                                        containerColor = MaterialTheme.colorScheme.surface,
                                    ) {
                                        Tab(
                                            selected = currentTab == AppTab.TABLE,
                                            onClick = { currentTab = AppTab.TABLE },
                                            modifier = Modifier.testTag("nav_table"),
                                            icon = {
                                                Icon(
                                                    imageVector = Icons.Filled.TableChart,
                                                    contentDescription = ui.tableView,
                                                )
                                            },
                                            text = {
                                                Text(
                                                    text = ui.tableView,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            },
                                        )
                                        Tab(
                                            selected = currentTab == AppTab.CARDS,
                                            onClick = { currentTab = AppTab.CARDS },
                                            modifier = Modifier.testTag("nav_cards"),
                                            icon = {
                                                Icon(
                                                    imageVector = Icons.Filled.GridView,
                                                    contentDescription = ui.gridView,
                                                )
                                            },
                                            text = {
                                                Text(
                                                    text = ui.gridView,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            },
                                        )
                                        Tab(
                                            selected = currentTab == AppTab.COMPARE,
                                            onClick = { currentTab = AppTab.COMPARE },
                                            modifier = Modifier.testTag("nav_compare"),
                                            icon = {
                                                Icon(
                                                    imageVector = Icons.Filled.CompareArrows,
                                                    contentDescription = ui.compareView,
                                                )
                                            },
                                            text = {
                                                Text(
                                                    text = ui.compareView,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            },
                                        )
                                    }
                                    mainContent(Modifier.weight(1f).fillMaxWidth())
                                }
                            } else if (isSideRail) {
                                val sideRail: @Composable () -> Unit = {
                                    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                                        NavigationRail(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            windowInsets = WindowInsets(0),
                                            modifier = Modifier.fillMaxHeight(),
                                        ) {
                                            NavigationRailItem(
                                                selected = currentTab == AppTab.TABLE,
                                                onClick = { currentTab = AppTab.TABLE },
                                                modifier = Modifier.testTag("nav_table"),
                                                icon = {
                                                    Icon(
                                                        imageVector = Icons.Filled.TableChart,
                                                        contentDescription = ui.tableView,
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = ui.tableView,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                },
                                            )
                                            NavigationRailItem(
                                                selected = currentTab == AppTab.CARDS,
                                                onClick = { currentTab = AppTab.CARDS },
                                                modifier = Modifier.testTag("nav_cards"),
                                                icon = {
                                                    Icon(
                                                        imageVector = Icons.Filled.GridView,
                                                        contentDescription = ui.gridView,
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = ui.gridView,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                },
                                            )
                                            NavigationRailItem(
                                                selected = currentTab == AppTab.COMPARE,
                                                onClick = { currentTab = AppTab.COMPARE },
                                                modifier = Modifier.testTag("nav_compare"),
                                                icon = {
                                                    Icon(
                                                        imageVector = Icons.Filled.CompareArrows,
                                                        contentDescription = ui.compareView,
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = ui.compareView,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                },
                                            )
                                        }
                                    }
                                }

                                // Force LTR on outer Row so LEFT/RIGHT correspond to physical screen edges even in RTL
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding)
                                    ) {
                                        if (navPosition == NavPosition.LEFT) {
                                            sideRail()
                                            VerticalDivider(color = MaterialTheme.colorScheme.outline)
                                        }
                                        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                                            mainContent(Modifier.weight(1f).fillMaxHeight())
                                        }
                                        if (navPosition == NavPosition.RIGHT) {
                                            VerticalDivider(color = MaterialTheme.colorScheme.outline)
                                            sideRail()
                                        }
                                    }
                                }
                            } else {
                                mainContent(
                                    Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                )
                            }
                        }
                        }
                    }
                }
            }

            if (showLanguageDialog) {
                LanguagePickerDialog(
                    languages = bundle.languages,
                    selectedCode = lang,
                    title = ui.languageLabel,
                    closeLabel = ui.close,
                    onSelect = { chosenCode ->
                        lang = chosenCode
                        ElementRepository.saveLanguage(context, chosenCode)
                        showLanguageDialog = false
                    },
                    onDismiss = { showLanguageDialog = false },
                )
            }
        }
    }
}

@Composable
private fun LanguagePickerDialog(
    languages: List<LanguageOption>,
    selectedCode: String,
    title: String,
    closeLabel: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(languages, key = { it.code }) { option ->
                        val isSelected = option.code == selectedCode
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            } else {
                                Color.Transparent
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelect(option.code) }
                                .testTag("lang_option_${option.code}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        text = option.shortCode,
                                        fontSize = 11.sp,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = option.nativeName,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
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
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Text(closeLabel)
                    }
                }
            }
        }
    }
}
