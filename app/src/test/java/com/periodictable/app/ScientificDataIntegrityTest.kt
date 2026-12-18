package com.periodictable.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.periodictable.app.data.CompareAnalyzer
import com.periodictable.app.data.CompareMetricKey
import com.periodictable.app.data.ElementRepository
import com.periodictable.app.data.QuizEngine
import com.periodictable.app.data.TrendMetric
import com.periodictable.app.data.TrendsCatalog
import com.periodictable.app.model.DiscoveryFilters
import com.periodictable.app.model.LocalElementCollection
import com.periodictable.app.model.QuizDifficulty
import com.periodictable.app.model.QuizMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ScientificDataIntegrityTest {

    private fun appContext(): Context = ApplicationProvider.getApplicationContext()

    @Test
    fun all118ElementsPresentWithValidPositionsShellsAndScientificExt() {
        val bundle = ElementRepository.loadBundle(appContext())
        assertEquals(118, bundle.elements.size)

        val numbers = bundle.elements.map { it.number }.sorted()
        assertEquals((1..118).toList(), numbers)

        val uniquePositions = bundle.elements.map { it.gridRow to it.gridCol }.toSet()
        assertEquals(118, uniquePositions.size)

        assertTrue(bundle.scientificMetadata.sources.size >= 4)

        bundle.elements.forEach { el ->
            assertEquals(
                "Electron shell sum mismatch for ${el.symbol} (Z=${el.number})",
                el.number,
                el.shells.sum(),
            )
            assertNotNull("Missing scientific ext for Z=${el.number}", el.ext)
            val ext = el.ext!!
            assertTrue(
                "Reference mass number should be >= Z for Z=${el.number}",
                ext.referenceMassNumber >= el.number,
            )
            assertTrue(
                "Invalid naturalOccurrence '${ext.naturalOccurrence}' for Z=${el.number}",
                ext.naturalOccurrence in setOf("primordial", "decay_product", "synthetic"),
            )
        }
    }

    @Test
    fun searchAndDiscoveryFiltersSupportNamesSymbolsNumbersBlocksAndRanges() {
        val bundle = ElementRepository.loadBundle(appContext())
        val byNum = bundle.elements.associateBy { it.number }

        assertTrue(byNum[11]!!.matchesQuery("Sodium", "en"))
        assertTrue(byNum[79]!!.matchesQuery("الذهب", "ar"))
        assertTrue(byNum[26]!!.matchesQuery("Fe", "en"))
        assertTrue(byNum[79]!!.matchesQuery("79", "en"))
        assertTrue(byNum[29]!!.matchesQuery("d-block", "en"))
        assertTrue(byNum[11]!!.matchesQuery("NaCl", "en"))

        val favorites = setOf(1, 6, 79)
        val recent = listOf(14, 79)
        val collections = listOf(
            LocalElementCollection(id = "c1", name = "Coinage", elementNumbers = listOf(29, 47, 79))
        )

        val nobleGases = ElementRepository.filterElements(
            elements = bundle.elements,
            filters = DiscoveryFilters(selectedCategory = "noble-gas"),
            lang = "en",
            categories = bundle.categories,
            favorites = favorites,
            recentElements = recent,
            collections = collections,
        )
        assertEquals(setOf(2, 10, 18, 36, 54, 86, 118), nobleGases)

        val favFiltered = ElementRepository.filterElements(
            elements = bundle.elements,
            filters = DiscoveryFilters(favoritesOnly = true),
            lang = "en",
            categories = bundle.categories,
            favorites = favorites,
            recentElements = recent,
            collections = collections,
        )
        assertEquals(favorites, favFiltered)

        val colFiltered = ElementRepository.filterElements(
            elements = bundle.elements,
            filters = DiscoveryFilters(selectedCollectionId = "c1"),
            lang = "en",
            categories = bundle.categories,
            favorites = favorites,
            recentElements = recent,
            collections = collections,
        )
        assertEquals(setOf(29, 47, 79), colFiltered)

        val highEneg = ElementRepository.filterElements(
            elements = bundle.elements,
            filters = DiscoveryFilters(minElectronegativity = 3.0f),
            lang = "en",
            categories = bundle.categories,
            favorites = favorites,
            recentElements = recent,
            collections = collections,
        )
        assertTrue(highEneg.contains(9)) // Fluorine 3.98
        assertTrue(highEneg.contains(8)) // Oxygen 3.44
        assertFalse(highEneg.contains(11)) // Sodium 0.93
    }

    @Test
    fun compareAnalyzerEnforcesUnitAndConditionGuardrails() {
        val bundle = ElementRepository.loadBundle(appContext())
        val byNum = bundle.elements.associateBy { it.number }

        // He (melting at 2.5 MPa) vs Ne (standard 1 atm): delta suppressed
        val heVsNeMelt = CompareAnalyzer.analyzeMetric(
            CompareMetricKey.MELTING_POINT,
            "Melting Point",
            listOf(byNum[2]!!, byNum[10]!!),
        )
        assertFalse(heVsNeMelt.comparableForDelta)
        assertNotNull(heVsNeMelt.compatibilityWarning)

        // Carbon (sublimes at 1 atm) vs Silicon: delta suppressed
        val cVsSiMelt = CompareAnalyzer.analyzeMetric(
            CompareMetricKey.MELTING_POINT,
            "Melting Point",
            listOf(byNum[6]!!, byNum[14]!!),
        )
        assertFalse(cVsSiMelt.comparableForDelta)

        // H (standard/interval atomic weight) vs Og (radioactive mass number [294]): delta suppressed
        val hVsOgMass = CompareAnalyzer.analyzeMetric(
            CompareMetricKey.ATOMIC_MASS,
            "Atomic Mass",
            listOf(byNum[1]!!, byNum[118]!!),
        )
        assertFalse(hVsOgMass.comparableForDelta)

        // Na vs K (compatible standard measurements): valid delta computed
        val naVsKMelt = CompareAnalyzer.analyzeMetric(
            CompareMetricKey.MELTING_POINT,
            "Melting Point",
            listOf(byNum[11]!!, byNum[19]!!),
        )
        assertTrue(naVsKMelt.comparableForDelta)
        assertTrue(naVsKMelt.formattedRangeDelta.startsWith("Δ "))
    }

    @Test
    fun trendsCatalogProducesScientificPeriodAndGroupSeries() {
        val bundle = ElementRepository.loadBundle(appContext())
        val p2Radius = TrendsCatalog.periodSeries(bundle.elements, 2, TrendMetric.ATOMIC_RADIUS)
        assertEquals(8, p2Radius.size)
        // Lithium covalent radius (128 pm) > Fluorine covalent radius (57 pm)
        assertTrue(p2Radius.first().value!! > p2Radius[6].value!!)

        val g1Ie = TrendsCatalog.groupSeries(bundle.elements, 1, TrendMetric.IONIZATION_ENERGY)
        assertEquals(7, g1Ie.size)
        // Hydrogen IE1 > Lithium IE1 > Cesium IE1
        assertTrue(g1Ie[0].value!! > g1Ie[1].value!!)
        assertTrue(g1Ie[1].value!! > g1Ie[5].value!!)
    }

    @Test
    fun quizEngineGeneratesValidQuestionsAcrossAllModesAndDifficulties() {
        val bundle = ElementRepository.loadBundle(appContext())
        for (mode in QuizMode.entries) {
            for (diff in QuizDifficulty.entries) {
                val questions = QuizEngine.generateQuiz(
                    elements = bundle.elements,
                    mode = mode,
                    difficulty = diff,
                    lang = "en",
                    categories = bundle.categories,
                    count = 6,
                    seed = 42,
                )
                assertEquals(6, questions.size)
                questions.forEach { q ->
                    assertEquals(4, q.options.size)
                    assertEquals(4, q.options.distinct().size)
                    assertTrue(q.correctIndex in 0..3)
                    assertTrue(q.prompt.isNotBlank())
                    assertTrue(q.explanation.isNotBlank())
                }
            }
        }
    }
}
