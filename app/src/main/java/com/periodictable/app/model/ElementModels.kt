package com.periodictable.app.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

enum class AppTab {
    TABLE,
    CARDS,
    TRENDS,
    COMPARE,
    LEARN,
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
    TRENDS,
    COMPARE,
    LEARN,
    LAST_OPENED,
}

enum class QuizMode(val firestoreKey: String) {
    SYMBOL("symbol"),
    ATOMIC_NUMBER("atomic_number"),
    CLASSIFICATION("classification"),
    ELECTRON_CONFIG("electron_config"),
    MIXED("mixed");

    companion object {
        fun fromKey(key: String): QuizMode =
            entries.firstOrNull { it.firestoreKey == key } ?: MIXED
    }
}

enum class QuizDifficulty(val firestoreKey: String, val xpMultiplier: Int) {
    BEGINNER("beginner", 10),
    INTERMEDIATE("intermediate", 15),
    ADVANCED("advanced", 25);

    companion object {
        fun fromKey(key: String): QuizDifficulty =
            entries.firstOrNull { it.firestoreKey == key } ?: BEGINNER
    }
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

data class ElementScientificExt(
    val number: Int,
    val atomicRadiusPm: Int?,
    val radiusStatus: String,
    val firstIonizationKjMol: Double?,
    val ionizationStatus: String,
    val electronAffinityKjMol: Double?,
    val electronAffinityStatus: String,
    val electronAffinityNote: String,
    val atomicWeightStatus: String,
    val referenceMassNumber: Int,
    val naturalOccurrence: String,
    val occurrenceSummary: String,
    val isotopeSummary: String,
    val meltingQualifier: String,
    val boilingQualifier: String,
    val densityQualifier: String,
    val electronegativityQualifier: String,
)

data class ScientificSource(
    val id: String,
    val name: String,
    val scope: String,
)

data class ScientificMetadata(
    val version: String,
    val standardConditions: String,
    val sources: List<ScientificSource>,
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
    val ext: ElementScientificExt? = null,
) {
    fun localized(lang: String): LocalizedElement =
        translations[lang] ?: translations["en"]!!

    fun displayName(lang: String): String =
        translations[lang]?.name ?: enName

    fun matchesQuery(
        query: String,
        lang: String,
        categoryLabel: String? = null,
    ): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        val loc = localized(lang)
        val local = loc.name.lowercase()
        val cleanCat = category.replace('-', ' ').lowercase()
        val blockLower = block.lowercase()
        if (local.contains(q) ||
            enName.lowercase().contains(q) ||
            arName.lowercase().contains(q) ||
            latinName.lowercase().contains(q) ||
            symbol.lowercase().contains(q) ||
            number.toString() == q ||
            cleanCat.contains(q) ||
            (categoryLabel != null && categoryLabel.lowercase().contains(q)) ||
            q == "block $blockLower" ||
            q == "$blockLower-block" ||
            q == "$blockLower block"
        ) {
            return true
        }
        if (loc.uses.any { it.lowercase().contains(q) }) return true
        if (loc.compounds.any {
                it.name.lowercase().contains(q) ||
                    it.formula.lowercase().contains(q)
            }
        ) {
            return true
        }
        return false
    }
}

data class PeriodicBundle(
    val languages: List<LanguageOption>,
    val ui: Map<String, UiStrings>,
    val categories: Map<String, Map<String, String>>,
    val states: Map<String, StateLocale>,
    val elements: List<ElementData>,
    val scientificMetadata: ScientificMetadata = ScientificMetadata(
        version = "2026.12",
        standardConditions = "298.15 K (25 °C), 101.325 kPa (1 atm)",
        sources = emptyList(),
    ),
)

data class DiscoveryFilters(
    val searchQuery: String = "",
    val selectedState: String? = null,
    val selectedCategory: String? = null,
    val selectedBlock: String? = null,
    val selectedOccurrence: String? = null,
    val favoritesOnly: Boolean = false,
    val recentOnly: Boolean = false,
    val selectedCollectionId: String? = null,
    val minMass: Float? = null,
    val maxMass: Float? = null,
    val minElectronegativity: Float? = null,
    val maxElectronegativity: Float? = null,
    val minMeltingK: Float? = null,
    val maxMeltingK: Float? = null,
    val minRadiusPm: Float? = null,
    val maxRadiusPm: Float? = null,
) {
    fun hasAdvancedFilters(): Boolean =
        selectedBlock != null ||
            selectedOccurrence != null ||
            favoritesOnly ||
            recentOnly ||
            selectedCollectionId != null ||
            minMass != null || maxMass != null ||
            minElectronegativity != null || maxElectronegativity != null ||
            minMeltingK != null || maxMeltingK != null ||
            minRadiusPm != null || maxRadiusPm != null

    fun hasAnyFilter(): Boolean =
        searchQuery.isNotBlank() ||
            selectedState != null ||
            selectedCategory != null ||
            hasAdvancedFilters()
}

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val targetElementNumber: Int,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val mode: QuizMode,
    val difficulty: QuizDifficulty,
)

data class LocalQuizAttempt(
    val id: String,
    val mode: QuizMode,
    val difficulty: QuizDifficulty,
    val score: Int,
    val totalQuestions: Int,
    val accuracyPercent: Int,
    val createdAtEpochMs: Long,
)

data class LocalElementCollection(
    val id: String,
    val name: String,
    val description: String = "",
    val elementNumbers: List<Int> = emptyList(),
    val colorHex: String = "#0284C7",
    val updatedAtEpochMs: Long = 0L,
)

@Keep
@IgnoreExtraProperties
data class FirestoreUserProfile(
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val favoriteElements: List<Int> = emptyList(),
    val recentElements: List<Int> = emptyList(),
    val totalXp: Int = 0,
    val quizzesCompleted: Int = 0,
    val flashcardsMastered: List<Int> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreElementCollection(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val description: String = "",
    val elementNumbers: List<Int> = emptyList(),
    val colorHex: String = "#0284C7",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreQuizAttempt(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val mode: String = "mixed",
    val difficulty: String = "beginner",
    val score: Int = 0,
    val totalQuestions: Int = 0,
    val accuracyPercent: Int = 0,
    val createdAt: Timestamp? = null,
)
