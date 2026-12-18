package com.periodictable.app.data

import com.periodictable.app.model.ElementData
import java.util.Locale

enum class CompareMetricKey {
    ATOMIC_MASS,
    ELECTRONEGATIVITY,
    ATOMIC_RADIUS,
    IONIZATION_ENERGY,
    MELTING_POINT,
    BOILING_POINT,
    DENSITY,
}

data class MetricComparisonResult(
    val key: CompareMetricKey,
    val label: String,
    val unit: String,
    val values: List<Double?>,
    val rawLabels: List<String>,
    val comparableForDelta: Boolean,
    val compatibilityWarning: String?,
    val formattedRangeDelta: String,
)

object CompareAnalyzer {
    private val NUMBER_REGEX = Regex("-?\\d+(\\.\\d+)?")

    fun parseNumericValue(raw: String): Double? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed == "—") return null
        val cleaned = trimmed.replace(Regex("[()~\\[\\]]"), "").trim()
        val match = NUMBER_REGEX.find(cleaned) ?: return null
        return match.value.toDoubleOrNull()
    }

    fun formatFixed(value: Double, decimals: Int): String =
        String.format(Locale.US, "%.${decimals}f", value)

    fun analyzeMetric(
        key: CompareMetricKey,
        label: String,
        elements: List<ElementData>,
    ): MetricComparisonResult {
        val unit: String
        val decimals: Int
        val values: List<Double?>
        val rawLabels: List<String>
        val qualifiers: List<String>

        when (key) {
            CompareMetricKey.ATOMIC_MASS -> {
                unit = "u"
                decimals = 3
                values = elements.map { parseNumericValue(it.atomicMass) }
                rawLabels = elements.map { "${it.atomicMass} u" }
                qualifiers = elements.map { el ->
                    el.ext?.atomicWeightStatus ?: if (el.atomicMass.trim().startsWith("(")) {
                        "radioactive_mass_number"
                    } else {
                        "standard"
                    }
                }
            }
            CompareMetricKey.ELECTRONEGATIVITY -> {
                unit = "Pauling"
                decimals = 2
                values = elements.map { parseNumericValue(it.electronegativity) }
                rawLabels = elements.map { it.electronegativity }
                qualifiers = elements.map { el ->
                    el.ext?.electronegativityQualifier ?: if (el.electronegativity == "—") "unavailable" else "standard"
                }
            }
            CompareMetricKey.ATOMIC_RADIUS -> {
                unit = "pm"
                decimals = 0
                values = elements.map { it.ext?.atomicRadiusPm?.toDouble() }
                rawLabels = elements.map { el ->
                    val r = el.ext?.atomicRadiusPm
                    if (r != null) "$r pm" else "—"
                }
                qualifiers = elements.map { it.ext?.radiusStatus ?: "unavailable" }
            }
            CompareMetricKey.IONIZATION_ENERGY -> {
                unit = "kJ/mol"
                decimals = 1
                values = elements.map { it.ext?.firstIonizationKjMol }
                rawLabels = elements.map { el ->
                    val v = el.ext?.firstIonizationKjMol
                    if (v != null) "${formatFixed(v, 1)} kJ/mol" else "—"
                }
                qualifiers = elements.map { it.ext?.ionizationStatus ?: "unavailable" }
            }
            CompareMetricKey.MELTING_POINT -> {
                unit = "K"
                decimals = 1
                values = elements.map { parseNumericValue(it.meltingPoint) }
                rawLabels = elements.map { it.meltingPoint }
                qualifiers = elements.map { el ->
                    el.ext?.meltingQualifier ?: inferPointQualifier(el.meltingPoint)
                }
            }
            CompareMetricKey.BOILING_POINT -> {
                unit = "K"
                decimals = 1
                values = elements.map { parseNumericValue(it.boilingPoint) }
                rawLabels = elements.map { it.boilingPoint }
                qualifiers = elements.map { el ->
                    el.ext?.boilingQualifier ?: inferPointQualifier(el.boilingPoint)
                }
            }
            CompareMetricKey.DENSITY -> {
                unit = "g/cm³"
                decimals = 3
                values = elements.map { parseNumericValue(it.density) }
                rawLabels = elements.map { it.density }
                qualifiers = elements.map { el ->
                    el.ext?.densityQualifier ?: inferPointQualifier(el.density)
                }
            }
        }

        val activeQualifiers = values.zip(qualifiers).mapNotNull { (v, q) -> if (v != null) q else null }.toSet()
        val hasMissing = values.any { it == null }

        val compatibilityWarning: String?
        val comparableForDelta: Boolean

        when {
            values.count { it != null } < 2 -> {
                comparableForDelta = false
                compatibilityWarning = "Unavailable for one or more selected elements; delta omitted."
            }
            key == CompareMetricKey.ATOMIC_MASS &&
                activeQualifiers.any { it == "radioactive_mass_number" || it == "synthetic_mass_number" } &&
                activeQualifiers.any { it == "standard" || it == "interval" } -> {
                comparableForDelta = false
                compatibilityWarning = "Mixed definitions: integer mass number [A] for unstable isotopes vs. IUPAC standard atomic weight (Ar)."
            }
            (key == CompareMetricKey.MELTING_POINT || key == CompareMetricKey.BOILING_POINT) &&
                (activeQualifiers.contains("sublimes") || activeQualifiers.contains("high_pressure")) -> {
                comparableForDelta = false
                compatibilityWarning = buildPhaseConditionWarning(activeQualifiers)
            }
            activeQualifiers.contains("predicted") || activeQualifiers.contains("estimated") -> {
                comparableForDelta = false
                compatibilityWarning = "Contains predicted or theoretical estimates; direct numerical spread is indicative only."
            }
            key == CompareMetricKey.DENSITY && activeQualifiers.contains("allotrope_note") -> {
                comparableForDelta = true
                compatibilityWarning = "Reference density depends on allotrope or phase at STP."
            }
            else -> {
                comparableForDelta = !hasMissing
                compatibilityWarning = if (hasMissing) "Missing values omitted." else null
            }
        }

        val valid = values.filterNotNull()
        val formattedDelta = if (comparableForDelta && valid.size >= 2) {
            val spread = (valid.maxOrNull() ?: 0.0) - (valid.minOrNull() ?: 0.0)
            "Δ ${formatFixed(spread, decimals)} $unit"
        } else {
            "—"
        }

        return MetricComparisonResult(
            key = key,
            label = label,
            unit = unit,
            values = values,
            rawLabels = rawLabels,
            comparableForDelta = comparableForDelta,
            compatibilityWarning = compatibilityWarning,
            formattedRangeDelta = formattedDelta,
        )
    }

    private fun inferPointQualifier(raw: String): String {
        val lower = raw.lowercase()
        return when {
            lower == "—" || lower.isEmpty() -> "unavailable"
            lower.contains("sublim") -> "sublimes"
            lower.contains("mpa") || lower.contains("atm") || lower.contains("pressure") -> "high_pressure"
            lower.contains("~") || lower.contains("est") -> "predicted"
            else -> "standard"
        }
    }

    private fun buildPhaseConditionWarning(qualifiers: Set<String>): String {
        val reasons = mutableListOf<String>()
        if (qualifiers.contains("sublimes")) reasons.add("sublimation at 1 atm")
        if (qualifiers.contains("high_pressure")) reasons.add("elevated pressure (e.g. He at 2.5 MPa)")
        return "Incompatible phase conditions (${reasons.joinToString(" & ")}); direct temperature delta suppressed."
    }
}
