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
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TrendingUp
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.periodictable.app.R
import com.periodictable.app.data.CloudSyncRepository
import com.periodictable.app.data.ElementRepository
import com.periodictable.app.data.platformStringsFor
import com.periodictable.app.data.settingsStringsFor
import com.periodictable.app.model.AppTab
import com.periodictable.app.model.DiscoveryFilters
import com.periodictable.app.model.ElementData
import com.periodictable.app.model.LanguageOption
import com.periodictable.app.model.LocalElementCollection
import com.periodictable.app.model.NavPosition
import com.periodictable.app.model.PeriodicBundle
import com.periodictable.app.model.StartupDestination
import com.periodictable.app.ui.auth.attemptAutoSignIn
import com.periodictable.app.ui.auth.authStateFlow
import com.periodictable.app.ui.auth.signInWithGoogle
import com.periodictable.app.ui.auth.signOutUser
import com.periodictable.app.ui.screens.AssistantScreen
import com.periodictable.app.ui.screens.CompareScreen
import com.periodictable.app.ui.screens.ElementDetailScreen
import com.periodictable.app.ui.screens.LearnScreen
import com.periodictable.app.ui.screens.PeriodicTableScreen
import com.periodictable.app.ui.screens.SettingsScreen
import com.periodictable.app.ui.screens.TrendsScreen
import com.periodictable.app.ui.theme.JetBrainsMonoFontFamily
import com.periodictable.app.ui.theme.PeriodicTableTheme
import com.periodictable.app.ui.viewmodel.AiAssistantViewModel
import com.periodictable.app.ui.viewmodel.CloudSyncViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed interface RootRoute {
    data object Main : RootRoute
    data object Settings : RootRoute
    data class Assistant(val focusedElement: ElementData?) : RootRoute
    data class Detail(val element: ElementData) : RootRoute
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodicTableApp(
    onDarkThemeChanged: (Boolean) -> Unit,
    onBundleReady: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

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

    // Auth state observed cleanly without blocking offline startup
    val authFlow = remember { authStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = null)
    var isAuthBusy by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(context)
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
    var compareNumbers by rememberSaveable {
        mutableStateOf(listOf(initialSession.compareNumA, initialSession.compareNumB))
    }
    var navPosition by rememberSaveable { mutableStateOf(ElementRepository.getNavPosition(context)) }
    var startupDestination by rememberSaveable {
        mutableStateOf(ElementRepository.getStartupDestination(context))
    }

    var filters by remember { mutableStateOf(DiscoveryFilters()) }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showAssistant by rememberSaveable { mutableStateOf(false) }
    var assistantFocusedElementNumber by rememberSaveable { mutableStateOf<Int?>(null) }
    var animateEntrance by rememberSaveable { mutableStateOf(true) }

    // Local durable offline state (automatically backed up to Firestore when signed in)
    var favorites by remember { mutableStateOf(ElementRepository.getFavorites(context)) }
    var recentElements by remember { mutableStateOf(ElementRepository.getRecentElements(context)) }
    var flashcardsMastered by remember { mutableStateOf(ElementRepository.getFlashcardsMastered(context)) }
    var quizHistory by remember { mutableStateOf(ElementRepository.getQuizHistory(context)) }
    var totalXp by remember { mutableIntStateOf(ElementRepository.getTotalXp(context)) }
    var collections by remember { mutableStateOf(ElementRepository.getCollections(context)) }

    // Strictly auth-gated CloudSyncViewModel: zero Firestore listeners or calls when signed out
    var activeCloudViewModel: CloudSyncViewModel? = null
    var syncError: String? = null
    val user = currentUser
    if (user != null) {
        key(user.uid) {
            val cloudRepo = remember(user.uid) {
                val db = FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
                CloudSyncRepository(db)
            }
            val cloudVm: CloudSyncViewModel = viewModel(
                key = user.uid,
                factory = CloudSyncViewModel.Factory(
                    repository = cloudRepo,
                    uid = user.uid,
                    displayName = user.displayName ?: "Chemistry Explorer",
                    email = user.email,
                    initialFavorites = favorites,
                    initialRecent = recentElements,
                    initialMastered = flashcardsMastered,
                    initialXp = totalXp,
                    initialQuizzesCount = quizHistory.size,
                    initialCollections = collections,
                ),
            )
            activeCloudViewModel = cloudVm
            val syncState by cloudVm.uiState.collectAsStateWithLifecycle()
            syncError = syncState.errorMessage

            LaunchedEffect(syncState.profile) {
                syncState.profile?.let { prof ->
                    val mergedFavs = (favorites + prof.favoriteElements).filter { it in 1..118 }.toSet()
                    if (mergedFavs != favorites) {
                        favorites = mergedFavs
                        ElementRepository.saveFavorites(context, mergedFavs)
                    }
                    val mergedMastered = (flashcardsMastered + prof.flashcardsMastered).filter { it in 1..118 }.toSet()
                    if (mergedMastered != flashcardsMastered) {
                        flashcardsMastered = mergedMastered
                        ElementRepository.saveFlashcardsMastered(context, mergedMastered)
                    }
                    val mergedRecent = (recentElements + prof.recentElements).distinct().take(25)
                    if (mergedRecent != recentElements) {
                        recentElements = mergedRecent
                        ElementRepository.saveRecentElements(context, mergedRecent)
                    }
                    if (prof.totalXp > totalXp) {
                        totalXp = prof.totalXp
                        ElementRepository.saveTotalXp(context, totalXp)
                    }
                }
            }

            LaunchedEffect(syncState.cloudCollections) {
                if (syncState.cloudCollections.isNotEmpty()) {
                    val byId = LinkedHashMap<String, LocalElementCollection>()
                    collections.forEach { byId[it.id] = it }
                    syncState.cloudCollections.forEach { byId[it.id] = it }
                    val merged = byId.values.sortedByDescending { it.updatedAtEpochMs }
                    collections = merged
                    ElementRepository.saveCollections(context, merged)
                }
            }

            LaunchedEffect(syncState.cloudQuizAttempts) {
                if (syncState.cloudQuizAttempts.isNotEmpty()) {
                    val byId = LinkedHashMap<String, com.periodictable.app.model.LocalQuizAttempt>()
                    quizHistory.forEach { byId[it.id] = it }
                    syncState.cloudQuizAttempts.forEach { byId[it.id] = it }
                    val merged = byId.values.sortedByDescending { it.createdAtEpochMs }.take(40)
                    quizHistory = merged
                    ElementRepository.saveQuizHistory(context, merged)
                }
            }
        }
    }

    val aiViewModel: AiAssistantViewModel = viewModel()

    LaunchedEffect(currentTab, selectedElementNumber, compareNumbers) {
        ElementRepository.saveLastSessionState(
            context = context,
            tab = currentTab,
            selectedElementNumber = selectedElementNumber,
            compareNumA = compareNumbers.getOrElse(0) { 11 },
            compareNumB = compareNumbers.getOrElse(1) { 19 },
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
    val platformUi = remember(lang) { platformStringsFor(lang) }
    val currentLanguageOption = bundle.languages.find { it.code == lang } ?: bundle.languages.first()
    val isRtl = currentLanguageOption.isRtl
    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val byNumber = remember(bundle.elements) { bundle.elements.associateBy { it.number } }
    val selectedElement = selectedElementNumber?.let { byNumber[it] }
    val assistantFocusedElement = assistantFocusedElementNumber?.let { byNumber[it] }

    val openElementDetail: (ElementData) -> Unit = { el ->
        selectedElementNumber = el.number
        val updatedRecent = ElementRepository.recordRecentElement(context, el.number)
        recentElements = updatedRecent
        activeCloudViewModel?.syncRecent(updatedRecent)
    }

    val toggleFavorite: (Int) -> Unit = { number ->
        val updated = if (favorites.contains(number)) favorites - number else favorites + number
        favorites = updated
        ElementRepository.saveFavorites(context, updated)
        activeCloudViewModel?.syncFavorites(updated)
    }

    val createCollection: (String, String, Int?) -> Unit = { name, desc, initialEl ->
        val newCol = LocalElementCollection(
            id = "col_${System.currentTimeMillis()}",
            name = name.take(60),
            description = desc.take(200),
            elementNumbers = if (initialEl != null) listOf(initialEl) else emptyList(),
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        val updated = listOf(newCol) + collections
        collections = updated
        ElementRepository.saveCollections(context, updated)
        activeCloudViewModel?.saveCollection(newCol)
    }

    val toggleElementInCollection: (String, Int) -> Unit = { colId, elementNum ->
        var modified: LocalElementCollection? = null
        val updated = collections.map { col ->
            if (col.id == colId) {
                val nextNums = if (col.elementNumbers.contains(elementNum)) {
                    col.elementNumbers - elementNum
                } else {
                    (col.elementNumbers + elementNum).distinct()
                }
                val copy = col.copy(
                    elementNumbers = nextNums,
                    updatedAtEpochMs = System.currentTimeMillis(),
                )
                modified = copy
                copy
            } else {
                col
            }
        }
        collections = updated
        ElementRepository.saveCollections(context, updated)
        modified?.let { activeCloudViewModel?.saveCollection(it) }
    }

    val deleteCollection: (String) -> Unit = { colId ->
        val updated = collections.filterNot { it.id == colId }
        collections = updated
        ElementRepository.saveCollections(context, updated)
        if (filters.selectedCollectionId == colId) {
            filters = filters.copy(selectedCollectionId = null)
        }
        activeCloudViewModel?.deleteCollection(colId)
    }

    val matchedNumbers = remember(
        bundle.elements,
        filters,
        lang,
        favorites,
        recentElements,
        collections,
    ) {
        ElementRepository.filterElements(
            elements = bundle.elements,
            filters = filters,
            lang = lang,
            categories = bundle.categories,
            favorites = favorites,
            recentElements = recentElements,
            collections = collections,
        )
    }

    val defaultHomeTab = when (startupDestination) {
        StartupDestination.CARDS -> AppTab.CARDS
        StartupDestination.TRENDS -> AppTab.TRENDS
        StartupDestination.COMPARE -> AppTab.COMPARE
        StartupDestination.LEARN -> AppTab.LEARN
        StartupDestination.TABLE, StartupDestination.LAST_OPENED -> AppTab.TABLE
    }

    BackHandler(
        enabled = showLanguageDialog ||
            showSettings ||
            showAssistant ||
            selectedElement != null ||
            currentTab != defaultHomeTab
    ) {
        when {
            showLanguageDialog -> showLanguageDialog = false
            showSettings -> showSettings = false
            showAssistant -> {
                showAssistant = false
                assistantFocusedElementNumber = null
            }
            selectedElement != null -> selectedElementNumber = null
            currentTab != defaultHomeTab -> currentTab = defaultHomeTab
        }
    }

    val currentRoute: RootRoute = when {
        showSettings -> RootRoute.Settings
        showAssistant -> RootRoute.Assistant(assistantFocusedElement)
        selectedElement != null -> RootRoute.Detail(selectedElement)
        else -> RootRoute.Main
    }

    val navItems: List<Triple<AppTab, String, ImageVector>> = remember(ui, platformUi) {
        listOf(
            Triple(AppTab.TABLE, ui.tableView, Icons.Filled.TableChart),
            Triple(AppTab.CARDS, ui.gridView, Icons.Filled.GridView),
            Triple(AppTab.TRENDS, platformUi.navTrends, Icons.Filled.TrendingUp),
            Triple(AppTab.COMPARE, ui.compareView, Icons.AutoMirrored.Filled.CompareArrows),
            Triple(AppTab.LEARN, platformUi.navLearn, Icons.Filled.School),
        )
    }

    val tabTestTag: (AppTab) -> String = { tab ->
        when (tab) {
            AppTab.TABLE -> "nav_table"
            AppTab.CARDS -> "nav_cards"
            AppTab.TRENDS -> "nav_trends"
            AppTab.COMPARE -> "nav_compare"
            AppTab.LEARN -> "nav_learn"
        }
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
                                platformUi = platformUi,
                                scientificMetadata = bundle.scientificMetadata,
                                signedInDisplayName = user?.displayName ?: user?.uid,
                                signedInEmail = user?.email,
                                isAuthBusy = isAuthBusy,
                                authError = authError,
                                syncError = syncError,
                                onGoogleSignIn = {
                                    scope.launch {
                                        isAuthBusy = true
                                        authError = null
                                        val res = signInWithGoogle(context)
                                        isAuthBusy = false
                                        val err = res.exceptionOrNull()
                                        if (err != null && err !is GetCredentialCancellationException) {
                                            authError = err.message
                                        }
                                    }
                                },
                                onGoogleSignOut = {
                                    scope.launch {
                                        isAuthBusy = true
                                        authError = null
                                        signOutUser(context)
                                        isAuthBusy = false
                                    }
                                },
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
                        is RootRoute.Assistant -> {
                            AssistantScreen(
                                viewModel = aiViewModel,
                                elements = bundle.elements,
                                focusedElement = route.focusedElement,
                                lang = lang,
                                ui = ui,
                                platformUi = platformUi,
                                onBack = {
                                    showAssistant = false
                                    assistantFocusedElementNumber = null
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
                                platformUi = platformUi,
                                scientificMetadata = bundle.scientificMetadata,
                                categories = bundle.categories,
                                states = bundle.states,
                                isFavorite = favorites.contains(route.element.number),
                                collections = collections,
                                onToggleFavorite = { toggleFavorite(route.element.number) },
                                onCreateCollection = createCollection,
                                onToggleElementInCollection = toggleElementInCollection,
                                onDeleteCollection = deleteCollection,
                                onAskAi = { el ->
                                    assistantFocusedElementNumber = el.number
                                    showAssistant = true
                                },
                                onBack = { selectedElementNumber = null },
                                onNavigate = { targetNum ->
                                    byNumber[targetNum]?.let(openElementDetail)
                                        ?: run { selectedElementNumber = targetNum }
                                },
                                onCompareElement = { el ->
                                    val rest = compareNumbers.filter { it != el.number }
                                    compareNumbers = (listOf(el.number) + rest).take(4).let { list ->
                                        if (list.size >= 2) list else listOf(el.number, if (el.number == 1) 2 else 1)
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
                                                onClick = {
                                                    assistantFocusedElementNumber = null
                                                    showAssistant = true
                                                },
                                                modifier = Modifier.testTag("ai_assistant_button"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.AutoAwesome,
                                                    contentDescription = platformUi.aiAssistantTitle,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                )
                                            }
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
                                            navItems.forEach { (tab, label, icon) ->
                                                NavigationBarItem(
                                                    selected = currentTab == tab,
                                                    onClick = { currentTab = tab },
                                                    modifier = Modifier.testTag(tabTestTag(tab)),
                                                    icon = {
                                                        Icon(imageVector = icon, contentDescription = label)
                                                    },
                                                    label = {
                                                        Text(
                                                            text = label,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            fontSize = 11.sp,
                                                        )
                                                    },
                                                )
                                            }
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
                                                        platformUi = platformUi,
                                                        categories = bundle.categories,
                                                        states = bundle.states,
                                                        filters = filters,
                                                        onFiltersChange = { filters = it },
                                                        onClearFilters = { filters = DiscoveryFilters() },
                                                        favorites = favorites,
                                                        recentElements = recentElements,
                                                        collections = collections,
                                                        onToggleFavorite = toggleFavorite,
                                                        onCreateCollection = createCollection,
                                                        onToggleElementInCollection = toggleElementInCollection,
                                                        onDeleteCollection = deleteCollection,
                                                        viewMode = tab,
                                                        animateEntrance = animateEntrance,
                                                        onSelectElement = openElementDetail,
                                                    )
                                                }
                                                AppTab.TRENDS -> {
                                                    TrendsScreen(
                                                        elements = bundle.elements,
                                                        lang = lang,
                                                        isDark = isDark,
                                                        ui = ui,
                                                        platformUi = platformUi,
                                                        onInspectElement = openElementDetail,
                                                    )
                                                }
                                                AppTab.COMPARE -> {
                                                    CompareScreen(
                                                        elements = bundle.elements,
                                                        compareNumbers = compareNumbers,
                                                        lang = lang,
                                                        isDark = isDark,
                                                        ui = ui,
                                                        platformUi = platformUi,
                                                        categories = bundle.categories,
                                                        states = bundle.states,
                                                        onUpdateCompareNumbers = { updated ->
                                                            if (updated.size >= 2) compareNumbers = updated
                                                        },
                                                        onSwapFirstTwo = {
                                                            if (compareNumbers.size >= 2) {
                                                                val mutable = compareNumbers.toMutableList()
                                                                val first = mutable[0]
                                                                mutable[0] = mutable[1]
                                                                mutable[1] = first
                                                                compareNumbers = mutable
                                                            }
                                                        },
                                                        onInspectElement = openElementDetail,
                                                    )
                                                }
                                                AppTab.LEARN -> {
                                                    LearnScreen(
                                                        elements = bundle.elements,
                                                        lang = lang,
                                                        isDark = isDark,
                                                        ui = ui,
                                                        platformUi = platformUi,
                                                        categories = bundle.categories,
                                                        favorites = favorites,
                                                        collections = collections,
                                                        flashcardsMastered = flashcardsMastered,
                                                        quizHistory = quizHistory,
                                                        totalXp = totalXp,
                                                        onSetFlashcardMastered = { num, mastered ->
                                                            val updated = if (mastered) {
                                                                flashcardsMastered + num
                                                            } else {
                                                                flashcardsMastered - num
                                                            }
                                                            flashcardsMastered = updated
                                                            ElementRepository.saveFlashcardsMastered(context, updated)
                                                            activeCloudViewModel?.syncMastered(updated)
                                                        },
                                                        onQuizCompleted = { attempt, earnedXp ->
                                                            val nextHistory = (listOf(attempt) + quizHistory).take(40)
                                                            val nextXp = totalXp + earnedXp
                                                            quizHistory = nextHistory
                                                            totalXp = nextXp
                                                            ElementRepository.saveQuizHistory(context, nextHistory)
                                                            ElementRepository.saveTotalXp(context, nextXp)
                                                            activeCloudViewModel?.recordQuizAttempt(
                                                                attempt = attempt,
                                                                newTotalXp = nextXp,
                                                                newQuizzesCompleted = nextHistory.size,
                                                            )
                                                        },
                                                        onInspectElement = openElementDetail,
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
                                            navItems.forEach { (tab, label, icon) ->
                                                Tab(
                                                    selected = currentTab == tab,
                                                    onClick = { currentTab = tab },
                                                    modifier = Modifier.testTag(tabTestTag(tab)),
                                                    icon = { Icon(imageVector = icon, contentDescription = label) },
                                                    text = {
                                                        Text(
                                                            text = label,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            fontSize = 11.sp,
                                                        )
                                                    },
                                                )
                                            }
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
                                                navItems.forEach { (tab, label, icon) ->
                                                    NavigationRailItem(
                                                        selected = currentTab == tab,
                                                        onClick = { currentTab = tab },
                                                        modifier = Modifier.testTag(tabTestTag(tab)),
                                                        icon = { Icon(imageVector = icon, contentDescription = label) },
                                                        label = {
                                                            Text(
                                                                text = label,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                fontSize = 10.5.sp,
                                                            )
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                    }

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
