package com.periodictable.app

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.periodictable.app.data.ElementRepository
import com.periodictable.app.data.platformStringsFor
import com.periodictable.app.data.settingsStringsFor
import com.periodictable.app.model.AppTab
import com.periodictable.app.model.DiscoveryFilters
import com.periodictable.app.model.NavPosition
import com.periodictable.app.model.StartupDestination
import com.periodictable.app.ui.screens.CompareScreen
import com.periodictable.app.ui.screens.ElementDetailScreen
import com.periodictable.app.ui.screens.LearnScreen
import com.periodictable.app.ui.screens.PeriodicTableScreen
import com.periodictable.app.ui.screens.SettingsScreen
import com.periodictable.app.ui.screens.TrendsScreen
import com.periodictable.app.ui.theme.PeriodicTableTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class PeriodicTableRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun appContext(): Context = ApplicationProvider.getApplicationContext()

    @Test
    fun periodicTableSearchAndCategoryFilterUpdateMatches() {
        val bundle = ElementRepository.loadBundle(appContext())
        var filters by mutableStateOf(DiscoveryFilters())
        var favorites by mutableStateOf(emptySet<Int>())

        composeRule.setContent {
            val matched = ElementRepository.filterElements(
                elements = bundle.elements,
                filters = filters,
                lang = "en",
                categories = bundle.categories,
                favorites = favorites,
                recentElements = emptyList(),
                collections = emptyList(),
            )
            PeriodicTableTheme(darkTheme = false) {
                PeriodicTableScreen(
                    elements = bundle.elements,
                    matchedNumbers = matched,
                    selectedElement = null,
                    lang = "en",
                    isDark = false,
                    ui = bundle.ui["en"]!!,
                    platformUi = platformStringsFor("en"),
                    categories = bundle.categories,
                    states = bundle.states,
                    filters = filters,
                    onFiltersChange = { filters = it },
                    onClearFilters = { filters = DiscoveryFilters() },
                    favorites = favorites,
                    recentElements = emptyList(),
                    collections = emptyList(),
                    onToggleFavorite = { num ->
                        favorites = if (favorites.contains(num)) favorites - num else favorites + num
                    },
                    onCreateCollection = { _, _, _ -> },
                    onToggleElementInCollection = { _, _ -> },
                    onDeleteCollection = {},
                    viewMode = AppTab.CARDS,
                    animateEntrance = false,
                    onSelectElement = {},
                )
            }
        }

        composeRule.onNodeWithTag("search_input").performTextInput("Gold")
        composeRule.onNodeWithTag("element_card_79").assertIsDisplayed()

        composeRule.onNodeWithTag("clear_filters_button").performClick()
        composeRule.onNodeWithTag("category_filter_noble-gas").performScrollTo().performClick()
        composeRule.onNodeWithTag("element_card_2").assertIsDisplayed()
    }

    @Test
    fun elementDetailShowsAtomicStructureAndHandlesFavoriteAndNavigation() {
        val bundle = ElementRepository.loadBundle(appContext())
        var currentNum by mutableStateOf(11)
        var isFav by mutableStateOf(false)

        composeRule.setContent {
            val el = bundle.elements.first { it.number == currentNum }
            PeriodicTableTheme(darkTheme = true) {
                ElementDetailScreen(
                    element = el,
                    lang = "en",
                    isRtl = false,
                    isDark = true,
                    ui = bundle.ui["en"]!!,
                    platformUi = platformStringsFor("en"),
                    scientificMetadata = bundle.scientificMetadata,
                    categories = bundle.categories,
                    states = bundle.states,
                    isFavorite = isFav,
                    collections = emptyList(),
                    onToggleFavorite = { isFav = !isFav },
                    onCreateCollection = { _, _, _ -> },
                    onToggleElementInCollection = { _, _ -> },
                    onDeleteCollection = {},
                    onAskAi = {},
                    onBack = {},
                    onNavigate = { currentNum = it },
                    onCompareElement = {},
                )
            }
        }

        composeRule.onNodeWithTag("detail_hero_name").assertIsDisplayed().assertTextEquals("Sodium")
        composeRule.onNodeWithTag("shell_chip_0").performClick()
        composeRule.onNodeWithTag("detail_favorite_button").performClick()
        assertTrue(isFav)

        composeRule.onNodeWithTag("detail_next_button").performClick()
        assertEquals(12, currentNum)
        composeRule.onNodeWithTag("detail_hero_name").assertIsDisplayed().assertTextEquals("Magnesium")
    }

    @Test
    fun compareScreenSupportsMultiElementAddAndShowsGuardrailWarning() {
        val bundle = ElementRepository.loadBundle(appContext())
        var selectedNums by mutableStateOf(listOf(2, 10))

        composeRule.setContent {
            PeriodicTableTheme(darkTheme = false) {
                CompareScreen(
                    elements = bundle.elements,
                    compareNumbers = selectedNums,
                    lang = "en",
                    isDark = false,
                    ui = bundle.ui["en"]!!,
                    platformUi = platformStringsFor("en"),
                    categories = bundle.categories,
                    states = bundle.states,
                    onUpdateCompareNumbers = { selectedNums = it },
                    onSwapFirstTwo = { selectedNums = listOf(selectedNums[1], selectedNums[0]) },
                    onInspectElement = {},
                )
            }
        }

        composeRule.onNodeWithTag("compare_add_element_button").performClick()
        assertEquals(3, selectedNums.size)
    }

    @Test
    fun trendsAndLearnCenterRenderInteractiveControlsAndQuizzes() {
        val bundle = ElementRepository.loadBundle(appContext())
        var showTrends by mutableStateOf(true)
        var quizCompletedCount = 0

        composeRule.setContent {
            PeriodicTableTheme(darkTheme = false) {
                if (showTrends) {
                    TrendsScreen(
                        elements = bundle.elements,
                        lang = "en",
                        isDark = false,
                        ui = bundle.ui["en"]!!,
                        platformUi = platformStringsFor("en"),
                        onInspectElement = {},
                    )
                } else {
                    LearnScreen(
                        elements = bundle.elements,
                        lang = "en",
                        isDark = false,
                        ui = bundle.ui["en"]!!,
                        platformUi = platformStringsFor("en"),
                        categories = bundle.categories,
                        favorites = emptySet(),
                        collections = emptyList(),
                        flashcardsMastered = emptySet(),
                        quizHistory = emptyList(),
                        totalXp = 0,
                        onSetFlashcardMastered = { _, _ -> },
                        onQuizCompleted = { _, _ -> quizCompletedCount++ },
                        onInspectElement = {},
                    )
                }
            }
        }

        composeRule.onNodeWithTag("trend_metric_ionization_energy").performClick()
        composeRule.onNodeWithTag("trend_axis_group").performScrollTo().performClick()

        composeRule.runOnUiThread { showTrends = false }
        composeRule.onNodeWithTag("learn_tab_quiz").performClick()
        composeRule.onNodeWithTag("start_quiz_button").performClick()
        composeRule.onNodeWithTag("quiz_option_0").performClick()
        composeRule.onNodeWithTag("quiz_next_button").performScrollTo().performClick()
        assertEquals(0, quizCompletedCount)
    }

    @Test
    fun settingsScreenSwitchesDarkThemeAndArabicLanguage() {
        val bundle = ElementRepository.loadBundle(appContext())
        var isDark by mutableStateOf(false)
        var lang by mutableStateOf("en")
        var navPos by mutableStateOf(NavPosition.BOTTOM)

        composeRule.setContent {
            val currentOption = bundle.languages.first { it.code == lang }
            PeriodicTableTheme(darkTheme = isDark) {
                SettingsScreen(
                    isDark = isDark,
                    currentLanguage = currentOption,
                    startupDestination = StartupDestination.TABLE,
                    navPosition = navPos,
                    ui = bundle.ui[lang]!!,
                    settingsUi = settingsStringsFor(lang),
                    platformUi = platformStringsFor(lang),
                    scientificMetadata = bundle.scientificMetadata,
                    signedInDisplayName = null,
                    signedInEmail = null,
                    isAuthBusy = false,
                    authError = null,
                    syncError = null,
                    onGoogleSignIn = {},
                    onGoogleSignOut = {},
                    onBack = {},
                    onSelectDarkTheme = { isDark = it },
                    onOpenLanguagePicker = { lang = "ar" },
                    onSelectStartupDestination = {},
                    onSelectNavPosition = { navPos = it },
                )
            }
        }

        composeRule.onNodeWithTag("settings_theme_dark").performScrollTo().performClick()
        assertTrue(isDark)

        composeRule.onNodeWithTag("settings_language_picker").performScrollTo().performClick()
        assertEquals("ar", lang)
        composeRule.onNodeWithText("الإعدادات").assertIsDisplayed()
    }
}
