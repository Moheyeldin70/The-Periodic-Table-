package com.periodictable.app.data

import com.periodictable.app.model.ElementData
import com.periodictable.app.model.QuizDifficulty
import com.periodictable.app.model.QuizMode
import com.periodictable.app.model.QuizQuestion
import kotlin.random.Random

object QuizEngine {

    fun generateQuiz(
        elements: List<ElementData>,
        mode: QuizMode,
        difficulty: QuizDifficulty,
        lang: String,
        categories: Map<String, Map<String, String>>,
        count: Int = 8,
        seed: Int = Random.nextInt(),
    ): List<QuizQuestion> {
        if (elements.size < 4) return emptyList()
        val rng = Random(seed)
        val pool = poolForDifficulty(elements, difficulty)
        val selectedTargets = pool.shuffled(rng).take(count.coerceIn(1, pool.size))

        return selectedTargets.mapIndexed { idx, target ->
            val actualMode = if (mode == QuizMode.MIXED) {
                listOf(
                    QuizMode.SYMBOL,
                    QuizMode.ATOMIC_NUMBER,
                    QuizMode.CLASSIFICATION,
                    QuizMode.ELECTRON_CONFIG,
                )[idx % 4]
            } else {
                mode
            }
            buildQuestion(
                index = idx,
                target = target,
                allElements = elements,
                difficultyPool = pool,
                mode = actualMode,
                difficulty = difficulty,
                lang = lang,
                categories = categories,
                rng = rng,
            )
        }
    }

    fun poolForDifficulty(
        elements: List<ElementData>,
        difficulty: QuizDifficulty,
    ): List<ElementData> {
        val filtered = when (difficulty) {
            QuizDifficulty.BEGINNER -> elements.filter { it.number <= 20 || it.number in listOf(26, 29, 47, 79, 80, 82) }
            QuizDifficulty.INTERMEDIATE -> elements.filter { it.number <= 54 || it.number in listOf(74, 78, 79, 80, 82, 92) }
            QuizDifficulty.ADVANCED -> elements
        }
        return if (filtered.size >= 8) filtered else elements
    }

    private fun buildQuestion(
        index: Int,
        target: ElementData,
        allElements: List<ElementData>,
        difficultyPool: List<ElementData>,
        mode: QuizMode,
        difficulty: QuizDifficulty,
        lang: String,
        categories: Map<String, Map<String, String>>,
        rng: Random,
    ): QuizQuestion {
        val targetName = target.displayName(lang)
        val isAr = lang == "ar"
        val catLabel = categories[target.category]?.get(lang)
            ?: categories[target.category]?.get("en")
            ?: target.category

        val prompt: String
        val correctOption: String
        val distractors: List<String>
        val explanation: String

        when (mode) {
            QuizMode.SYMBOL, QuizMode.MIXED -> {
                val askSymbolFromName = index % 2 == 0
                if (askSymbolFromName) {
                    prompt = if (isAr) {
                        "ما هو الرمز الكيميائي لعنصر $targetName؟"
                    } else {
                        "What is the chemical symbol for $targetName?"
                    }
                    correctOption = target.symbol
                    distractors = difficultyPool
                        .filter { it.number != target.number && it.symbol != target.symbol }
                        .shuffled(rng)
                        .map { it.symbol }
                        .distinct()
                        .take(3)
                } else {
                    prompt = if (isAr) {
                        "أي عنصر يمثله الرمز الكيميائي «${target.symbol}»؟"
                    } else {
                        "Which element is represented by the chemical symbol '${target.symbol}'?"
                    }
                    correctOption = targetName
                    distractors = difficultyPool
                        .filter { it.number != target.number }
                        .shuffled(rng)
                        .map { it.displayName(lang) }
                        .distinct()
                        .take(3)
                }
                explanation = if (isAr) {
                    "الرمز ${target.symbol} يعود إلى $targetName (العدد الذري ${target.number})، ومشتق من الاسم اللاتيني ${target.latinName}."
                } else {
                    "${target.symbol} is $targetName (Z = ${target.number}), from Latin '${target.latinName}'."
                }
            }

            QuizMode.ATOMIC_NUMBER -> {
                prompt = if (isAr) {
                    "ما هو العدد الذري (عدد البروتونات) لعنصر $targetName (${target.symbol})؟"
                } else {
                    "What is the atomic number (proton count Z) of $targetName (${target.symbol})?"
                }
                correctOption = target.number.toString()
                val nearbyNums = difficultyPool
                    .filter { it.number != target.number }
                    .sortedBy { kotlin.math.abs(it.number - target.number) }
                    .take(10)
                    .shuffled(rng)
                    .map { it.number.toString() }
                    .distinct()
                    .take(3)
                distractors = if (nearbyNums.size == 3) {
                    nearbyNums
                } else {
                    allElements.filter { it.number != target.number }
                        .shuffled(rng)
                        .map { it.number.toString() }
                        .distinct()
                        .take(3)
                }
                explanation = if (isAr) {
                    "يحتوي عنصر $targetName (${target.symbol}) على ${target.number} بروتوناً في نواته، ويقع في الدورة ${target.period} والمجموعة ${target.group}."
                } else {
                    "$targetName (${target.symbol}) has ${target.number} protons in its nucleus (Period ${target.period}, Group ${target.group})."
                }
            }

            QuizMode.CLASSIFICATION -> {
                prompt = if (isAr) {
                    "إلى أي عائلة كيميائية ينتمي عنصر $targetName (${target.symbol}، Z=${target.number})؟"
                } else {
                    "Which chemical family does $targetName (${target.symbol}, Z = ${target.number}) belong to?"
                }
                correctOption = catLabel
                distractors = categories.keys
                    .filter { it != target.category }
                    .shuffled(rng)
                    .map { categories[it]?.get(lang) ?: categories[it]?.get("en") ?: it }
                    .distinct()
                    .take(3)
                explanation = if (isAr) {
                    "عنصر $targetName (${target.symbol}) يُصنف ضمن «$catLabel» في الفئة ${target.block} (المجموعة ${target.group}، الدورة ${target.period})."
                } else {
                    "$targetName (${target.symbol}) is classified as $catLabel in the ${target.block}-block (Group ${target.group}, Period ${target.period})."
                }
            }

            QuizMode.ELECTRON_CONFIG -> {
                val askShells = difficulty == QuizDifficulty.BEGINNER
                if (askShells) {
                    prompt = if (isAr) {
                        "ما هو توزيع الإلكترونات في الأغلفة الرئيسية لعنصر $targetName (${target.symbol}، Z=${target.number})؟"
                    } else {
                        "What is the electron shell distribution for neutral $targetName (${target.symbol}, Z = ${target.number})?"
                    }
                    correctOption = target.shells.joinToString(" · ")
                    distractors = difficultyPool
                        .filter { it.number != target.number && it.shells != target.shells }
                        .sortedBy { kotlin.math.abs(it.number - target.number) }
                        .take(12)
                        .shuffled(rng)
                        .map { it.shells.joinToString(" · ") }
                        .distinct()
                        .take(3)
                } else {
                    prompt = if (isAr) {
                        "ما هو التوزيع الإلكتروني تحت المداري للحالة المستقرة لعنصر $targetName (${target.symbol})؟"
                    } else {
                        "Which ground-state electron configuration matches $targetName (${target.symbol}, Z = ${target.number})?"
                    }
                    correctOption = target.electronConfig
                    distractors = allElements
                        .filter { it.number != target.number && it.electronConfig != target.electronConfig }
                        .sortedBy { kotlin.math.abs(it.number - target.number) }
                        .take(12)
                        .shuffled(rng)
                        .map { it.electronConfig }
                        .distinct()
                        .take(3)
                }
                explanation = if (isAr) {
                    "يمتلك $targetName (${target.symbol}) عدد ${target.number} إلكتروناً موزعة في ${target.shells.size} أغلفة (${target.shells.joinToString(" · ")}) بالتوزيع ${target.electronConfig}."
                } else {
                    "Neutral $targetName (${target.symbol}) has ${target.number} electrons across ${target.shells.size} shells (${target.shells.joinToString(" · ")}): ${target.electronConfig}."
                }
            }
        }

        val combined = (listOf(correctOption) + distractors).distinct().shuffled(rng)
        val correctIndex = combined.indexOf(correctOption).coerceAtLeast(0)

        return QuizQuestion(
            id = "q_${index}_${target.number}_${mode.firestoreKey}",
            prompt = prompt,
            targetElementNumber = target.number,
            options = combined,
            correctIndex = correctIndex,
            explanation = explanation,
            mode = mode,
            difficulty = difficulty,
        )
    }
}
