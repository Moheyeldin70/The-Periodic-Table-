package com.periodictable.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.periodictable.app.data.PlatformStrings
import com.periodictable.app.data.QuizEngine
import com.periodictable.app.model.ElementData
import com.periodictable.app.model.LocalElementCollection
import com.periodictable.app.model.LocalQuizAttempt
import com.periodictable.app.model.QuizDifficulty
import com.periodictable.app.model.QuizMode
import com.periodictable.app.model.QuizQuestion
import com.periodictable.app.model.UiStrings
import com.periodictable.app.ui.theme.CATEGORY_ORDER
import com.periodictable.app.ui.theme.JetBrainsMonoFontFamily
import com.periodictable.app.ui.theme.categoryPalette

import androidx.compose.material3.ExperimentalMaterial3Api

private enum class LearnSubTab {
    FLASHCARDS,
    QUIZ,
    PROGRESS,
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    elements: List<ElementData>,
    lang: String,
    isDark: Boolean,
    ui: UiStrings,
    platformUi: PlatformStrings,
    categories: Map<String, Map<String, String>>,
    favorites: Set<Int>,
    collections: List<LocalElementCollection>,
    flashcardsMastered: Set<Int>,
    quizHistory: List<LocalQuizAttempt>,
    totalXp: Int,
    onSetFlashcardMastered: (elementNumber: Int, mastered: Boolean) -> Unit,
    onQuizCompleted: (attempt: LocalQuizAttempt, earnedXp: Int) -> Unit,
    onInspectElement: (ElementData) -> Unit,
) {
    var activeSubTab by remember { mutableStateOf(LearnSubTab.FLASHCARDS) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PrimaryTabRow(
            selectedTabIndex = activeSubTab.ordinal,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Tab(
                selected = activeSubTab == LearnSubTab.FLASHCARDS,
                onClick = { activeSubTab = LearnSubTab.FLASHCARDS },
                modifier = Modifier.testTag("learn_tab_flashcards"),
                text = { Text(platformUi.learnTabFlashcards, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            )
            Tab(
                selected = activeSubTab == LearnSubTab.QUIZ,
                onClick = { activeSubTab = LearnSubTab.QUIZ },
                modifier = Modifier.testTag("learn_tab_quiz"),
                text = { Text(platformUi.learnTabQuiz, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            )
            Tab(
                selected = activeSubTab == LearnSubTab.PROGRESS,
                onClick = { activeSubTab = LearnSubTab.PROGRESS },
                modifier = Modifier.testTag("learn_tab_progress"),
                text = { Text(platformUi.learnTabProgress, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 880.dp)
                    .fillMaxWidth()
                    .padding(14.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (activeSubTab) {
                    LearnSubTab.FLASHCARDS -> FlashcardsSection(
                        elements = elements,
                        lang = lang,
                        isDark = isDark,
                        ui = ui,
                        platformUi = platformUi,
                        categories = categories,
                        favorites = favorites,
                        collections = collections,
                        flashcardsMastered = flashcardsMastered,
                        onSetMastered = onSetFlashcardMastered,
                        onInspectElement = onInspectElement,
                    )
                    LearnSubTab.QUIZ -> QuizSection(
                        elements = elements,
                        lang = lang,
                        isDark = isDark,
                        platformUi = platformUi,
                        categories = categories,
                        onQuizCompleted = onQuizCompleted,
                    )
                    LearnSubTab.PROGRESS -> ProgressSection(
                        totalXp = totalXp,
                        flashcardsMasteredCount = flashcardsMastered.size,
                        totalElementsCount = elements.size,
                        quizHistory = quizHistory,
                        platformUi = platformUi,
                    )
                }
            }
        }
    }
}

@Composable
private fun FlashcardsSection(
    elements: List<ElementData>,
    lang: String,
    isDark: Boolean,
    ui: UiStrings,
    platformUi: PlatformStrings,
    categories: Map<String, Map<String, String>>,
    favorites: Set<Int>,
    collections: List<LocalElementCollection>,
    flashcardsMastered: Set<Int>,
    onSetMastered: (Int, Boolean) -> Unit,
    onInspectElement: (ElementData) -> Unit,
) {
    var deckFilter by remember { mutableStateOf("all") } // "all", "favorites", "cat:<key>", "col:<id>"
    var cardIndex by remember(deckFilter) { mutableIntStateOf(0) }
    var flipped by remember(deckFilter, cardIndex) { mutableStateOf(false) }

    val deck = remember(elements, deckFilter, favorites, collections) {
        val list = when {
            deckFilter == "favorites" -> elements.filter { favorites.contains(it.number) }
            deckFilter.startsWith("cat:") -> {
                val cat = deckFilter.removePrefix("cat:")
                elements.filter { it.category == cat }
            }
            deckFilter.startsWith("col:") -> {
                val colId = deckFilter.removePrefix("col:")
                val nums = collections.firstOrNull { it.id == colId }?.elementNumbers?.toSet() ?: emptySet()
                elements.filter { nums.contains(it.number) }
            }
            else -> elements
        }
        list.ifEmpty { elements }
    }

    val safeIndex = cardIndex.coerceIn(0, (deck.size - 1).coerceAtLeast(0))
    val card = deck[safeIndex]
    val palette = categoryPalette(card.category, isDark)
    val loc = card.localized(lang)
    val isMastered = flashcardsMastered.contains(card.number)

    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
            FilterChip(
                selected = deckFilter == "all",
                onClick = { deckFilter = "all" },
                label = { Text("${ui.allCategories} (${elements.size})", fontSize = 12.sp) },
            )
        }
        if (favorites.isNotEmpty()) {
            item {
                FilterChip(
                    selected = deckFilter == "favorites",
                    onClick = { deckFilter = "favorites" },
                    label = { Text("${platformUi.favoritesLabel} (${favorites.size})", fontSize = 12.sp) },
                )
            }
        }
        items(collections, key = { it.id }) { col ->
            FilterChip(
                selected = deckFilter == "col:${col.id}",
                onClick = { deckFilter = "col:${col.id}" },
                label = { Text("${col.name} (${col.elementNumbers.size})", fontSize = 12.sp) },
            )
        }
        items(CATEGORY_ORDER) { cat ->
            val catName = categories[cat]?.get(lang) ?: categories[cat]?.get("en") ?: cat
            FilterChip(
                selected = deckFilter == "cat:$cat",
                onClick = { deckFilter = "cat:$cat" },
                label = { Text(catName, fontSize = 12.sp) },
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "${safeIndex + 1} / ${deck.size}",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "${platformUi.masteredLabel}: ${deck.count { flashcardsMastered.contains(it.number) }} / ${deck.size}",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
        )
    }

    // Interactive Flashcard
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (!flipped) palette.container else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isMastered) 2.dp else 1.5.dp,
            color = if (isMastered) MaterialTheme.colorScheme.primary else palette.border,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 240.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { flipped = !flipped }
            .testTag("flashcard_surface"),
    ) {
        if (!flipped) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Z = ${card.number}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.content.copy(alpha = 0.8f),
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = card.symbol,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.content,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Flip,
                        contentDescription = null,
                        tint = palette.content.copy(alpha = 0.75f),
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = platformUi.flipCardHint,
                        fontSize = 12.5.sp,
                        color = palette.content.copy(alpha = 0.8f),
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${loc.name} (${card.symbol})",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "#${card.number}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                val catLabel = categories[card.category]?.get(lang) ?: card.category
                Text(
                    text = "$catLabel · P${card.period} G${card.group} (${card.block}-block)",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Text(
                    text = "${ui.atomicMass}: ${card.atomicMass} u · ${ui.electronegativity}: ${card.electronegativity}",
                    fontSize = 12.5.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                )
                Text(
                    text = "${ui.electronConfig}: ${card.electronConfig}",
                    fontSize = 12.5.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (loc.uses.isNotEmpty()) {
                    Text(
                        text = "${ui.usesTitle}: ${loc.uses.take(2).joinToString("; ")}",
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    OutlinedButton(
                        onClick = { onInspectElement(card) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(ui.compareInspectProfile, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    // Navigation & Mastery Actions
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = { cardIndex = if (safeIndex == 0) deck.lastIndex else safeIndex - 1 },
            modifier = Modifier.testTag("flashcard_prev"),
        ) {
            Icon(Icons.Filled.ChevronLeft, contentDescription = ui.previousElement)
        }
        OutlinedButton(
            onClick = {
                onSetMastered(card.number, false)
                cardIndex = (safeIndex + 1) % deck.size
            },
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("flashcard_review_again"),
        ) {
            Text(platformUi.stillLearningLabel, fontSize = 12.5.sp)
        }
        Button(
            onClick = {
                onSetMastered(card.number, true)
                cardIndex = (safeIndex + 1) % deck.size
            },
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("flashcard_mastered_button"),
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(platformUi.masteredLabel, fontSize = 12.5.sp)
        }
        IconButton(
            onClick = { cardIndex = (safeIndex + 1) % deck.size },
            modifier = Modifier.testTag("flashcard_next"),
        ) {
            Icon(Icons.Filled.ChevronRight, contentDescription = ui.nextElement)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuizSection(
    elements: List<ElementData>,
    lang: String,
    isDark: Boolean,
    platformUi: PlatformStrings,
    categories: Map<String, Map<String, String>>,
    onQuizCompleted: (LocalQuizAttempt, Int) -> Unit,
) {
    var selectedMode by remember { mutableStateOf(QuizMode.MIXED) }
    var selectedDifficulty by remember { mutableStateOf(QuizDifficulty.BEGINNER) }
    var questions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var finishedAttempt by remember { mutableStateOf<LocalQuizAttempt?>(null) }

    val startQuiz: () -> Unit = {
        questions = QuizEngine.generateQuiz(
            elements = elements,
            mode = selectedMode,
            difficulty = selectedDifficulty,
            lang = lang,
            categories = categories,
            count = 8,
        )
        currentIndex = 0
        selectedOptionIndex = null
        correctCount = 0
        finishedAttempt = null
    }

    if (questions.isEmpty() && finishedAttempt == null) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(platformUi.learnTabQuiz, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        QuizMode.MIXED to platformUi.modeMixed,
                        QuizMode.SYMBOL to platformUi.modeSymbol,
                        QuizMode.ATOMIC_NUMBER to platformUi.modeAtomicNumber,
                        QuizMode.CLASSIFICATION to platformUi.modeClassification,
                        QuizMode.ELECTRON_CONFIG to platformUi.modeElectronConfig,
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            modifier = Modifier.testTag("quiz_mode_${mode.firestoreKey}"),
                            label = { Text(label, fontSize = 12.sp) },
                        )
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        QuizDifficulty.BEGINNER to platformUi.diffBeginner,
                        QuizDifficulty.INTERMEDIATE to platformUi.diffIntermediate,
                        QuizDifficulty.ADVANCED to platformUi.diffAdvanced,
                    ).forEach { (diff, label) ->
                        FilterChip(
                            selected = selectedDifficulty == diff,
                            onClick = { selectedDifficulty = diff },
                            modifier = Modifier.testTag("quiz_diff_${diff.firestoreKey}"),
                            label = { Text(label, fontSize = 12.sp) },
                        )
                    }
                }

                Button(
                    onClick = startQuiz,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("start_quiz_button"),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(platformUi.startQuizLabel, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    } else if (finishedAttempt != null) {
        val summary = finishedAttempt!!
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(44.dp),
                )
                Text(platformUi.quizScoreTitle, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "${summary.score} / ${summary.totalQuestions} (${summary.accuracyPercent}%)",
                    fontSize = 26.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "+${summary.score * summary.difficulty.xpMultiplier} XP",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            questions = emptyList()
                            finishedAttempt = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(platformUi.resetLabel)
                    }
                    Button(
                        onClick = startQuiz,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("retry_quiz_button"),
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(platformUi.startQuizLabel)
                    }
                }
            }
        }
    } else {
        val q = questions[currentIndex]
        val isAnswered = selectedOptionIndex != null
        val successColor = if (isDark) Color(0xFF34D399) else Color(0xFF047857)
        val errorColor = MaterialTheme.colorScheme.error

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Q${currentIndex + 1} / ${questions.size}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
                Text(
                    text = "Score: $correctCount",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 13.sp,
                )
            }
            LinearProgressIndicator(
                progress = { (currentIndex + 1f) / questions.size.toFloat() },
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = q.prompt,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 23.sp,
                    )

                    q.options.forEachIndexed { idx, opt ->
                        val isChosen = selectedOptionIndex == idx
                        val isCorrect = idx == q.correctIndex
                        val borderColor = when {
                            !isAnswered -> MaterialTheme.colorScheme.outline
                            isCorrect -> successColor
                            isChosen -> errorColor
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        }
                        val bgColor = when {
                            !isAnswered -> MaterialTheme.colorScheme.surface
                            isCorrect -> successColor.copy(alpha = 0.14f)
                            isChosen -> errorColor.copy(alpha = 0.14f)
                            else -> MaterialTheme.colorScheme.surface
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bgColor,
                            border = BorderStroke(if (isChosen || (isAnswered && isCorrect)) 1.5.dp else 1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !isAnswered) {
                                    selectedOptionIndex = idx
                                    if (idx == q.correctIndex) {
                                        correctCount += 1
                                    }
                                }
                                .testTag("quiz_option_$idx"),
                        ) {
                            Text(
                                text = opt,
                                fontSize = 14.sp,
                                fontWeight = if (isChosen || (isAnswered && isCorrect)) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            )
                        }
                    }

                    if (isAnswered) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = q.explanation,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(12.dp),
                            )
                        }

                        Button(
                            onClick = {
                                if (currentIndex < questions.lastIndex) {
                                    currentIndex += 1
                                    selectedOptionIndex = null
                                } else {
                                    val acc = ((correctCount * 100.0) / questions.size.toDouble()).toInt()
                                    val attempt = LocalQuizAttempt(
                                        id = "quiz_${System.currentTimeMillis()}",
                                        mode = selectedMode,
                                        difficulty = selectedDifficulty,
                                        score = correctCount,
                                        totalQuestions = questions.size,
                                        accuracyPercent = acc,
                                        createdAtEpochMs = System.currentTimeMillis(),
                                    )
                                    val earnedXp = correctCount * selectedDifficulty.xpMultiplier
                                    onQuizCompleted(attempt, earnedXp)
                                    finishedAttempt = attempt
                                    questions = emptyList()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("quiz_next_button"),
                        ) {
                            Text(
                                text = if (currentIndex < questions.lastIndex) {
                                    platformUi.nextQuestionLabel
                                } else {
                                    platformUi.finishQuizLabel
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressSection(
    totalXp: Int,
    flashcardsMasteredCount: Int,
    totalElementsCount: Int,
    quizHistory: List<LocalQuizAttempt>,
    platformUi: PlatformStrings,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.weight(1f),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(platformUi.xpLabel, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "$totalXp XP",
                    fontSize = 22.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.weight(1f),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(platformUi.masteredCountLabel, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "$flashcardsMasteredCount / $totalElementsCount",
                    fontSize = 22.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }

    LinearProgressIndicator(
        progress = {
            if (totalElementsCount > 0) flashcardsMasteredCount.toFloat() / totalElementsCount.toFloat() else 0f
        },
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(platformUi.quizHistoryTitle, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            if (quizHistory.isEmpty()) {
                Text(
                    text = "Complete a practice quiz to record your accuracy and XP history.",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                quizHistory.take(15).forEachIndexed { idx, item ->
                    if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.mode.firestoreKey.replace('_', ' ')} · ${item.difficulty.firestoreKey}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${item.score} / ${item.totalQuestions}",
                                fontSize = 11.5.sp,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "${item.accuracyPercent}%",
                            fontSize = 15.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.End,
                        )
                    }
                }
            }
        }
    }
}
