package com.periodictable.app.model

enum class AppTab {
    TABLE,
    CARDS,
    COMPARE,
}

enum class NavPosition {
    TOP,
    BOTTOM,
    LEFT,
    RIGHT,
}

enum class StartupDestination {
    TABLE,
    CARDS,
    COMPARE,
    LAST_OPENED,
}

data class LanguageOption(
    val code: String,
    val nativeName: String,
    val shortCode: String,
    val isRtl: Boolean,
)

data class UiStrings(
    val appTitle: String,
    val appSubtitle: String,
    val searchPlaceholder: String,
    val allStates: String,
    val allCategories: String,
    val clearFilters: String,
    val showingCount: String,
    val ofElements: String,
    val roomTempNote: String,
    val tableView: String,
    val gridView: String,
    val lanthanidesSeries: String,
    val actinidesSeries: String,
    val lanthanidesShort: String,
    val actinidesShort: String,
    val groupLabel: String,
    val periodLabel: String,
    val noResults: String,
    val noResultsHint: String,
    val close: String,
    val previousElement: String,
    val nextElement: String,
    val namesSection: String,
    val localNameLabel: String,
    val englishName: String,
    val latinName: String,
    val etymologyTitle: String,
    val symbolOriginPrefix: String,
    val propertiesTitle: String,
    val atomicNumber: String,
    val atomicMass: String,
    val electronConfig: String,
    val electronegativity: String,
    val meltingPoint: String,
    val boilingPoint: String,
    val density: String,
    val oxidationStates: String,
    val block: String,
    val stateAtRoomTemp: String,
    val electronShells: String,
    val compoundsTitle: String,
    val compoundsSubtitle: String,
    val historyTitle: String,
    val discoveredYear: String,
    val discoveredBy: String,
    val usesTitle: String,
    val lightMode: String,
    val darkMode: String,
    val languageLabel: String,
    val stateLegendTitle: String,
    val categoryLegendTitle: String,
    val compareView: String,
    val compareTitle: String,
    val compareSubtitle: String,
    val compareElementA: String,
    val compareElementB: String,
    val compareSwap: String,
    val comparePresets: String,
    val compareProperty: String,
    val compareDifference: String,
    val compareSame: String,
    val compareDifferent: String,
    val compareSameGroup: String,
    val compareSamePeriod: String,
    val compareShellsUnit: String,
    val compareInspectProfile: String,
    val compareQuantitativeTitle: String,
    val compareSelectPlaceholder: String,
    val compareButton: String,
    val footerHint: String,
)

data class StateLocale(
    val names: Map<String, String>,
    val shorts: Map<String, String>,
)

data class LocalizedCompound(
    val formula: String,
    val name: String,
    val secondaryName: String,
)

data class LocalizedElement(
    val name: String,
    val secondaryName: String,
    val etymology: String,
    val discoveredBy: String,
    val history: String,
    val uses: List<String>,
    val compounds: List<LocalizedCompound>,
)

data class ElementData(
    val number: Int,
    val symbol: String,
    val enName: String,
    val arName: String,
    val latinName: String,
    val atomicMass: String,
    val category: String,
    val state: String,
    val period: Int,
    val group: Int,
    val block: String,
    val gridRow: Int,
    val gridCol: Int,
    val shells: List<Int>,
    val electronConfig: String,
    val electronegativity: String,
    val meltingPoint: String,
    val boilingPoint: String,
    val density: String,
    val oxidationStates: String,
    val yearDiscovered: String,
    val translations: Map<String, LocalizedElement>,
) {
    fun localized(lang: String): LocalizedElement =
        translations[lang] ?: translations["en"]!!

    fun displayName(lang: String): String =
        translations[lang]?.name ?: enName

    fun matchesQuery(query: String, lang: String): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        val local = displayName(lang).lowercase()
        return local.contains(q) ||
            enName.lowercase().contains(q) ||
            arName.lowercase().contains(q) ||
            latinName.lowercase().contains(q) ||
            symbol.lowercase().contains(q) ||
            number.toString() == q
    }
}

data class PeriodicBundle(
    val languages: List<LanguageOption>,
    val ui: Map<String, UiStrings>,
    val categories: Map<String, Map<String, String>>,
    val states: Map<String, StateLocale>,
    val elements: List<ElementData>,
)
