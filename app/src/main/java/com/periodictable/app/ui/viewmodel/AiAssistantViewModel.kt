package com.periodictable.app.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.periodictable.app.model.ElementData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "AiAssistantViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
)

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data object Streaming : AiUiState
    data class Error(val message: String, val lastPrompt: String) : AiUiState
}

class AiAssistantViewModel : ViewModel() {

    private val systemPromptContent = content {
        text(
            """
            You are a senior chemistry educator embedded in a scientific Periodic Table learning app.
            Rules you must strictly follow:
            1. Ground quantitative answers in the verified IUPAC CIAAW (2021), NIST Atomic Spectra Database / Chemistry WebBook, Royal Society of Chemistry, and CRC/Cordero data supplied in [VERIFIED_APP_DATA] when present.
            2. Never invent unmeasured physical values for unstable/superheavy elements (e.g., Fr, At, Og). State clearly when a value is unavailable, estimated/predicted, or a mass number [A] of the longest-lived isotope.
            3. Explicitly distinguish **Established Fact / Measured Data** from **Simplified Educational Model** (for example: Bohr shell rings vs. 3D quantum orbitals s/p/d/f and effective nuclear charge).
            4. Safety: Refuse actionable instructions for synthesizing hazardous, toxic, explosive, or dangerous chemical substances; offer safe conceptual chemistry instead.
            5. Keep answers structured, clear, accurate, and concise. Answer in the language requested by [USER_LANGUAGE].
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
                maxOutputTokens = 2048
            },
            systemInstruction = systemPromptContent,
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val _messages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val messages: StateFlow<List<AiChatMessage>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    fun clearConversation() {
        _messages.value = emptyList()
        _uiState.value = AiUiState.Idle
    }

    fun sendQuestion(
        question: String,
        elements: List<ElementData>,
        lang: String,
        focusedElement: ElementData? = null,
    ) {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) return
        if (_uiState.value is AiUiState.Loading || _uiState.value is AiUiState.Streaming) return

        val userMsgId = "u_${System.currentTimeMillis()}"
        val assistantMsgId = "a_${System.currentTimeMillis() + 1}"

        val priorHistory = _messages.value.takeLast(6)
        _messages.update {
            it + AiChatMessage(id = userMsgId, isUser = true, text = trimmed) +
                AiChatMessage(id = assistantMsgId, isUser = false, text = "", isStreaming = true)
        }
        _uiState.value = AiUiState.Loading

        val promptText = buildGroundedPrompt(
            question = trimmed,
            elements = elements,
            lang = lang,
            focusedElement = focusedElement,
            history = priorHistory,
        )

        viewModelScope.launch {
            try {
                val finalAnswer = runWithFallback { model ->
                    _uiState.value = AiUiState.Loading
                    val acc = StringBuilder()
                    model.generateContentStream(promptText).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            acc.append(delta)
                            _uiState.value = AiUiState.Streaming
                            updateAssistantMessage(assistantMsgId, acc.toString(), isStreaming = true)
                        }
                    }
                    acc.toString()
                }
                if (finalAnswer.isBlank()) {
                    throw IllegalStateException("The AI service returned an empty response.")
                }
                updateAssistantMessage(assistantMsgId, finalAnswer.trim(), isStreaming = false)
                _uiState.value = AiUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chemistry request timed out", e)
                removeMessageIfEmpty(assistantMsgId)
                _uiState.value = AiUiState.Error(
                    message = "The request timed out. Please check your connection and try again.",
                    lastPrompt = trimmed,
                )
            } catch (e: CancellationException) {
                removeMessageIfEmpty(assistantMsgId)
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chemistry request failed", e)
                removeMessageIfEmpty(assistantMsgId)
                _uiState.value = AiUiState.Error(
                    message = e.message ?: "Unable to reach the chemistry AI service.",
                    lastPrompt = trimmed,
                )
            }
        }
    }

    private fun updateAssistantMessage(id: String, text: String, isStreaming: Boolean) {
        _messages.update { list ->
            list.map { msg ->
                if (msg.id == id) msg.copy(text = text, isStreaming = isStreaming) else msg
            }
        }
    }

    private fun removeMessageIfEmpty(id: String) {
        _messages.update { list ->
            list.filterNot { it.id == id && it.text.isBlank() }
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun buildGroundedPrompt(
        question: String,
        elements: List<ElementData>,
        lang: String,
        focusedElement: ElementData?,
        history: List<AiChatMessage>,
    ): String {
        val lower = question.lowercase()
        val matched = linkedSetOf<ElementData>()
        if (focusedElement != null) matched.add(focusedElement)

        val tokens = lower.split(Regex("[^a-z0-9\\u0600-\\u06FF]+")).filter { it.isNotBlank() }.toSet()
        elements.forEach { el ->
            val en = el.enName.lowercase()
            val local = el.displayName(lang).lowercase()
            val sym = el.symbol.lowercase()
            if (lower.contains(en) ||
                (local.length >= 2 && lower.contains(local)) ||
                tokens.contains(sym)
            ) {
                matched.add(el)
            }
        }

        val sb = StringBuilder()
        sb.append("[USER_LANGUAGE]: ").append(lang).append('\n')
        if (matched.isNotEmpty()) {
            sb.append("[VERIFIED_APP_DATA]:\n")
            matched.take(6).forEach { el ->
                val ext = el.ext
                val loc = el.localized(lang)
                sb.append("- #${el.number} ${el.enName} (${el.symbol}), local=${loc.name}, cat=${el.category}, ")
                    .append("P${el.period} G${el.group} block=${el.block}, state=${el.state}, ")
                    .append("mass=${el.atomicMass} (${ext?.atomicWeightStatus ?: "standard"}), ")
                    .append("config=${el.electronConfig}, shells=${el.shells.joinToString("-")}, ")
                    .append("EN=${el.electronegativity}, radiusPm=${ext?.atomicRadiusPm ?: "unavailable"}, ")
                    .append("IE1_kJmol=${ext?.firstIonizationKjMol ?: "unavailable"}, ")
                    .append("EA_kJmol=${ext?.electronAffinityKjMol ?: ext?.electronAffinityStatus ?: "unavailable"}, ")
                    .append("MP=${el.meltingPoint}, BP=${el.boilingPoint}, dens=${el.density}, ")
                    .append("ox=${el.oxidationStates}, occ=${ext?.naturalOccurrence ?: "unknown"}, ")
                    .append("uses=${loc.uses.take(3).joinToString("; ")}\n")
            }
        }
        if (history.isNotEmpty()) {
            sb.append("\n[RECENT_CONVERSATION]:\n")
            history.forEach { msg ->
                sb.append(if (msg.isUser) "User: " else "Assistant: ")
                    .append(msg.text.take(500))
                    .append('\n')
            }
        }
        sb.append("\n[CURRENT_QUESTION]:\n").append(question)
        return sb.toString()
    }
}
