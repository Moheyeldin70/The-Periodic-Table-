package com.periodictable.app.data

import android.content.Context
import android.content.res.Configuration
import androidx.core.os.ConfigurationCompat
import com.periodictable.app.model.AppTab
import com.periodictable.app.model.ElementData
import com.periodictable.app.model.LanguageOption
import com.periodictable.app.model.LocalizedCompound
import com.periodictable.app.model.LocalizedElement
import com.periodictable.app.model.NavPosition
import com.periodictable.app.model.PeriodicBundle
import com.periodictable.app.model.StartupDestination
import com.periodictable.app.model.StateLocale
import com.periodictable.app.model.UiStrings
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

data class InitialSessionState(
    val tab: AppTab,
    val selectedElementNumber: Int?,
    val compareNumA: Int,
    val compareNumB: Int,
)

object ElementRepository {
    private const val PREFS_NAME = "pt_prefs"
    private const val KEY_LANG = "pt_lang"
    private const val KEY_THEME = "pt_theme"
    private const val KEY_NAV_POS = "pt_nav_pos"
    private const val KEY_STARTUP_DEST = "pt_startup_dest"
    private const val KEY_LAST_TAB = "pt_last_tab"
    private const val KEY_LAST_ELEMENT = "pt_last_element"
    private const val KEY_LAST_COMPARE_A = "pt_last_compare_a"
    private const val KEY_LAST_COMPARE_B = "pt_last_compare_b"

    @Volatile
    private var cachedBundle: PeriodicBundle? = null

    fun loadBundle(context: Context): PeriodicBundle {
        cachedBundle?.let { return it }
        synchronized(this) {
            cachedBundle?.let { return it }
            val jsonText = context.assets.open("elements_bundle.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val root = JSONObject(jsonText)

            val languages = parseLanguages(root.getJSONArray("languages"))
            val ui = parseUiMap(root.getJSONObject("ui"))
            val categories = parseCategories(root.getJSONObject("categories"))
            val states = parseStates(root.getJSONObject("states"))
            val elements = parseElements(root.getJSONArray("elements"))

            val bundle = PeriodicBundle(
                languages = languages,
                ui = ui,
                categories = categories,
                states = states,
                elements = elements,
            )
            cachedBundle = bundle
            return bundle
        }
    }

    fun getInitialLanguage(context: Context, supportedCodes: Set<String>): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_LANG, null)
        if (!saved.isNullOrEmpty() && supportedCodes.contains(saved)) {
            return saved
        }
        return detectDeviceLanguage(context, supportedCodes)
    }

    fun saveLanguage(context: Context, langCode: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANG, langCode)
            .apply()
    }

    fun getInitialDarkMode(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_THEME, null)
        if (saved == "dark") return true
        if (saved == "light") return false
        val nightMask = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return nightMask == Configuration.UI_MODE_NIGHT_YES
    }

    fun saveDarkMode(context: Context, isDark: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME, if (isDark) "dark" else "light")
            .apply()
    }

    fun getNavPosition(context: Context): NavPosition {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_NAV_POS, null) ?: return NavPosition.BOTTOM
        return runCatching { NavPosition.valueOf(raw) }.getOrDefault(NavPosition.BOTTOM)
    }

    fun saveNavPosition(context: Context, position: NavPosition) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NAV_POS, position.name)
            .apply()
    }

    fun getStartupDestination(context: Context): StartupDestination {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_STARTUP_DEST, null) ?: return StartupDestination.TABLE
        return runCatching { StartupDestination.valueOf(raw) }.getOrDefault(StartupDestination.TABLE)
    }

    fun saveStartupDestination(context: Context, destination: StartupDestination) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_STARTUP_DEST, destination.name)
            .apply()
    }

    fun getInitialSessionState(context: Context): InitialSessionState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val destination = getStartupDestination(context)
        val lastCompareA = prefs.getInt(KEY_LAST_COMPARE_A, 11).takeIf { it in 1..118 } ?: 11
        val lastCompareB = prefs.getInt(KEY_LAST_COMPARE_B, 19).takeIf { it in 1..118 } ?: 19

        return when (destination) {
            StartupDestination.TABLE -> InitialSessionState(AppTab.TABLE, null, 11, 19)
            StartupDestination.CARDS -> InitialSessionState(AppTab.CARDS, null, 11, 19)
            StartupDestination.COMPARE -> InitialSessionState(AppTab.COMPARE, null, lastCompareA, lastCompareB)
            StartupDestination.LAST_OPENED -> {
                val rawTab = prefs.getString(KEY_LAST_TAB, null)
                val tab = rawTab?.let { runCatching { AppTab.valueOf(it) }.getOrNull() } ?: AppTab.TABLE
                val lastEl = prefs.getInt(KEY_LAST_ELEMENT, -1).takeIf { it in 1..118 }
                InitialSessionState(tab, lastEl, lastCompareA, lastCompareB)
            }
        }
    }

    fun saveLastSessionState(
        context: Context,
        tab: AppTab,
        selectedElementNumber: Int?,
        compareNumA: Int,
        compareNumB: Int,
    ) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_TAB, tab.name)
            .putInt(KEY_LAST_ELEMENT, selectedElementNumber ?: -1)
            .putInt(KEY_LAST_COMPARE_A, compareNumA)
            .putInt(KEY_LAST_COMPARE_B, compareNumB)
            .apply()
    }

    fun detectDeviceLanguage(context: Context, supportedCodes: Set<String>): String {
        val localeList = ConfigurationCompat.getLocales(context.resources.configuration)
        for (i in 0 until localeList.size()) {
            val locale = localeList[i] ?: continue
            val code = locale.language.lowercase(Locale.ROOT)
            if (supportedCodes.contains(code)) return code
        }
        val fallback = Locale.getDefault().language.lowercase(Locale.ROOT)
        return if (supportedCodes.contains(fallback)) fallback else "en"
    }

    private fun parseLanguages(arr: JSONArray): List<LanguageOption> {
        val list = ArrayList<LanguageOption>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                LanguageOption(
                    code = obj.getString("code"),
                    nativeName = obj.getString("nativeName"),
                    shortCode = obj.getString("shortCode"),
                    isRtl = obj.optString("dir", "ltr") == "rtl",
                )
            )
        }
        return list
    }

    private fun parseUiMap(obj: JSONObject): Map<String, UiStrings> {
        val map = LinkedHashMap<String, UiStrings>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val lang = keys.next()
            val u = obj.getJSONObject(lang)
            map[lang] = UiStrings(
                appTitle = u.getString("appTitle"),
                appSubtitle = u.getString("appSubtitle"),
                searchPlaceholder = u.getString("searchPlaceholder"),
                allStates = u.getString("allStates"),
                allCategories = u.getString("allCategories"),
                clearFilters = u.getString("clearFilters"),
                showingCount = u.getString("showingCount"),
                ofElements = u.getString("ofElements"),
                roomTempNote = u.getString("roomTempNote"),
                tableView = u.getString("tableView"),
                gridView = u.getString("gridView"),
                lanthanidesSeries = u.getString("lanthanidesSeries"),
                actinidesSeries = u.getString("actinidesSeries"),
                lanthanidesShort = u.getString("lanthanidesShort"),
                actinidesShort = u.getString("actinidesShort"),
                groupLabel = u.getString("groupLabel"),
                periodLabel = u.getString("periodLabel"),
                noResults = u.getString("noResults"),
                noResultsHint = u.getString("noResultsHint"),
                close = u.getString("close"),
                previousElement = u.getString("previousElement"),
                nextElement = u.getString("nextElement"),
                namesSection = u.getString("namesSection"),
                localNameLabel = u.getString("localNameLabel"),
                englishName = u.getString("englishName"),
                latinName = u.getString("latinName"),
                etymologyTitle = u.getString("etymologyTitle"),
                symbolOriginPrefix = u.getString("symbolOriginPrefix"),
                propertiesTitle = u.getString("propertiesTitle"),
                atomicNumber = u.getString("atomicNumber"),
                atomicMass = u.getString("atomicMass"),
                electronConfig = u.getString("electronConfig"),
                electronegativity = u.getString("electronegativity"),
                meltingPoint = u.getString("meltingPoint"),
                boilingPoint = u.getString("boilingPoint"),
                density = u.getString("density"),
                oxidationStates = u.getString("oxidationStates"),
                block = u.getString("block"),
                stateAtRoomTemp = u.getString("stateAtRoomTemp"),
                electronShells = u.getString("electronShells"),
                compoundsTitle = u.getString("compoundsTitle"),
                compoundsSubtitle = u.getString("compoundsSubtitle"),
                historyTitle = u.getString("historyTitle"),
                discoveredYear = u.getString("discoveredYear"),
                discoveredBy = u.getString("discoveredBy"),
                usesTitle = u.getString("usesTitle"),
                lightMode = u.getString("lightMode"),
                darkMode = u.getString("darkMode"),
                languageLabel = u.getString("languageLabel"),
                stateLegendTitle = u.getString("stateLegendTitle"),
                categoryLegendTitle = u.getString("categoryLegendTitle"),
                compareView = u.getString("compareView"),
                compareTitle = u.getString("compareTitle"),
                compareSubtitle = u.getString("compareSubtitle"),
                compareElementA = u.getString("compareElementA"),
                compareElementB = u.getString("compareElementB"),
                compareSwap = u.getString("compareSwap"),
                comparePresets = u.getString("comparePresets"),
                compareProperty = u.getString("compareProperty"),
                compareDifference = u.getString("compareDifference"),
                compareSame = u.getString("compareSame"),
                compareDifferent = u.getString("compareDifferent"),
                compareSameGroup = u.getString("compareSameGroup"),
                compareSamePeriod = u.getString("compareSamePeriod"),
                compareShellsUnit = u.getString("compareShellsUnit"),
                compareInspectProfile = u.getString("compareInspectProfile"),
                compareQuantitativeTitle = u.getString("compareQuantitativeTitle"),
                compareSelectPlaceholder = u.getString("compareSelectPlaceholder"),
                compareButton = u.getString("compareButton"),
                footerHint = u.getString("footerHint"),
            )
        }
        return map
    }

    private fun parseCategories(obj: JSONObject): Map<String, Map<String, String>> {
        val map = LinkedHashMap<String, Map<String, String>>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val cat = keys.next()
            map[cat] = parseStringMap(obj.getJSONObject(cat))
        }
        return map
    }

    private fun parseStates(obj: JSONObject): Map<String, StateLocale> {
        val map = LinkedHashMap<String, StateLocale>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val state = keys.next()
            val sObj = obj.getJSONObject(state)
            map[state] = StateLocale(
                names = parseStringMap(sObj.getJSONObject("names")),
                shorts = parseStringMap(sObj.getJSONObject("shorts")),
            )
        }
        return map
    }

    private fun parseElements(arr: JSONArray): List<ElementData> {
        val list = ArrayList<ElementData>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val shellsArr = obj.getJSONArray("shells")
            val shells = List(shellsArr.length()) { idx -> shellsArr.getInt(idx) }

            val transObj = obj.getJSONObject("translations")
            val transMap = LinkedHashMap<String, LocalizedElement>()
            val langKeys = transObj.keys()
            while (langKeys.hasNext()) {
                val lang = langKeys.next()
                val lObj = transObj.getJSONObject(lang)
                val usesArr = lObj.getJSONArray("uses")
                val uses = List(usesArr.length()) { idx -> usesArr.getString(idx) }
                val compArr = lObj.getJSONArray("compounds")
                val compounds = List(compArr.length()) { idx ->
                    val cObj = compArr.getJSONObject(idx)
                    LocalizedCompound(
                        formula = cObj.getString("formula"),
                        name = cObj.getString("name"),
                        secondaryName = cObj.getString("secondaryName"),
                    )
                }
                transMap[lang] = LocalizedElement(
                    name = lObj.getString("name"),
                    secondaryName = lObj.getString("secondaryName"),
                    etymology = lObj.getString("etymology"),
                    discoveredBy = lObj.getString("discoveredBy"),
                    history = lObj.getString("history"),
                    uses = uses,
                    compounds = compounds,
                )
            }

            list.add(
                ElementData(
                    number = obj.getInt("number"),
                    symbol = obj.getString("symbol"),
                    enName = obj.getString("enName"),
                    arName = obj.getString("arName"),
                    latinName = obj.getString("latinName"),
                    atomicMass = obj.getString("atomicMass"),
                    category = obj.getString("category"),
                    state = obj.getString("state"),
                    period = obj.getInt("period"),
                    group = obj.getInt("group"),
                    block = obj.getString("block"),
                    gridRow = obj.getInt("gridRow"),
                    gridCol = obj.getInt("gridCol"),
                    shells = shells,
                    electronConfig = obj.getString("electronConfig"),
                    electronegativity = obj.getString("electronegativity"),
                    meltingPoint = obj.getString("meltingPoint"),
                    boilingPoint = obj.getString("boilingPoint"),
                    density = obj.getString("density"),
                    oxidationStates = obj.getString("oxidationStates"),
                    yearDiscovered = obj.getString("yearDiscovered"),
                    translations = transMap,
                )
            )
        }
        return list
    }

    private fun parseStringMap(obj: JSONObject): Map<String, String> {
        val map = LinkedHashMap<String, String>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            map[k] = obj.getString(k)
        }
        return map
    }
}
