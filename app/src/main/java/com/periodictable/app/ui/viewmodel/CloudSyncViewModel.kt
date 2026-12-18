package com.periodictable.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.periodictable.app.data.CloudSyncRepository
import com.periodictable.app.model.FirestoreUserProfile
import com.periodictable.app.model.LocalElementCollection
import com.periodictable.app.model.LocalQuizAttempt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CloudSyncUiState(
    val isSyncing: Boolean = false,
    val profile: FirestoreUserProfile? = null,
    val cloudCollections: List<LocalElementCollection> = emptyList(),
    val cloudQuizAttempts: List<LocalQuizAttempt> = emptyList(),
    val errorMessage: String? = null,
    val lastSyncedAtMs: Long? = null,
)

class CloudSyncViewModel(
    private val repository: CloudSyncRepository,
    private val uid: String,
    private val displayName: String,
    private val email: String?,
    initialFavorites: Set<Int>,
    initialRecent: List<Int>,
    initialMastered: Set<Int>,
    initialXp: Int,
    initialQuizzesCount: Int,
    private val initialCollections: List<LocalElementCollection>,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CloudSyncUiState(isSyncing = true))
    val uiState: StateFlow<CloudSyncUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val mergeResult = repository.ensureAndMergeProfile(
                uid = uid,
                displayName = displayName,
                email = email,
                localFavorites = initialFavorites,
                localRecent = initialRecent,
                localMastered = initialMastered,
                localXp = initialXp,
                localQuizzesCount = initialQuizzesCount,
            )
            initialCollections.forEach { col ->
                repository.saveCollection(uid, col)
            }
            _uiState.update {
                it.copy(
                    isSyncing = false,
                    errorMessage = mergeResult.exceptionOrNull()?.message,
                    lastSyncedAtMs = if (mergeResult.isSuccess) System.currentTimeMillis() else it.lastSyncedAtMs,
                )
            }
        }

        viewModelScope.launch {
            repository.observeUserProfile(uid)
                .catch { e -> _uiState.update { it.copy(errorMessage = e.message) } }
                .collect { profile ->
                    _uiState.update {
                        it.copy(
                            profile = profile,
                            lastSyncedAtMs = if (profile != null) System.currentTimeMillis() else it.lastSyncedAtMs,
                        )
                    }
                }
        }

        viewModelScope.launch {
            repository.observeCollections(uid)
                .catch { e -> _uiState.update { it.copy(errorMessage = e.message) } }
                .collect { collections ->
                    _uiState.update { it.copy(cloudCollections = collections) }
                }
        }

        viewModelScope.launch {
            repository.observeQuizAttempts(uid)
                .catch { e -> _uiState.update { it.copy(errorMessage = e.message) } }
                .collect { attempts ->
                    _uiState.update { it.copy(cloudQuizAttempts = attempts) }
                }
        }
    }

    fun syncFavorites(favorites: Set<Int>) {
        viewModelScope.launch {
            val res = repository.updateFavorites(uid, favorites)
            if (res.isFailure) {
                _uiState.update { it.copy(errorMessage = res.exceptionOrNull()?.message) }
            }
        }
    }

    fun syncRecent(recent: List<Int>) {
        viewModelScope.launch {
            val res = repository.updateRecent(uid, recent)
            if (res.isFailure) {
                _uiState.update { it.copy(errorMessage = res.exceptionOrNull()?.message) }
            }
        }
    }

    fun syncMastered(mastered: Set<Int>) {
        viewModelScope.launch {
            val res = repository.updateFlashcardsMastered(uid, mastered)
            if (res.isFailure) {
                _uiState.update { it.copy(errorMessage = res.exceptionOrNull()?.message) }
            }
        }
    }

    fun saveCollection(collection: LocalElementCollection) {
        viewModelScope.launch {
            val res = repository.saveCollection(uid, collection)
            if (res.isFailure) {
                _uiState.update { it.copy(errorMessage = res.exceptionOrNull()?.message) }
            }
        }
    }

    fun deleteCollection(collectionId: String) {
        viewModelScope.launch {
            val res = repository.deleteCollection(uid, collectionId)
            if (res.isFailure) {
                _uiState.update { it.copy(errorMessage = res.exceptionOrNull()?.message) }
            }
        }
    }

    fun recordQuizAttempt(
        attempt: LocalQuizAttempt,
        newTotalXp: Int,
        newQuizzesCompleted: Int,
    ) {
        viewModelScope.launch {
            val res = repository.recordQuizAttempt(uid, attempt, newTotalXp, newQuizzesCompleted)
            if (res.isFailure) {
                _uiState.update { it.copy(errorMessage = res.exceptionOrNull()?.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    class Factory(
        private val repository: CloudSyncRepository,
        private val uid: String,
        private val displayName: String,
        private val email: String?,
        private val initialFavorites: Set<Int>,
        private val initialRecent: List<Int>,
        private val initialMastered: Set<Int>,
        private val initialXp: Int,
        private val initialQuizzesCount: Int,
        private val initialCollections: List<LocalElementCollection>,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CloudSyncViewModel(
                repository = repository,
                uid = uid,
                displayName = displayName,
                email = email,
                initialFavorites = initialFavorites,
                initialRecent = initialRecent,
                initialMastered = initialMastered,
                initialXp = initialXp,
                initialQuizzesCount = initialQuizzesCount,
                initialCollections = initialCollections,
            ) as T
        }
    }
}
