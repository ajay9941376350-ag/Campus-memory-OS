package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ErrorEntryEntity
import com.example.data.repository.KnowledgeRepository
import com.example.model.VerificationStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ErrorKnowledgeUiState(
    val errors: List<ErrorEntryEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedLanguage: String = "All",
    val availableLanguages: List<String> = listOf("All")
)

class ErrorKnowledgeViewModel(
    private val repository: KnowledgeRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedLanguage = MutableStateFlow("All")

    val uiState: StateFlow<ErrorKnowledgeUiState> = combine(
        repository.errors,
        _searchQuery,
        _selectedLanguage
    ) { allErrors, query, language ->
        val langs = allErrors
            .map { it.programmingLanguage.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()

        val filtered = allErrors.filter { error ->
            val matchesQuery = query.isBlank() ||
                error.title.contains(query, ignoreCase = true) ||
                error.symptom.contains(query, ignoreCase = true) ||
                error.rootCause.contains(query, ignoreCase = true) ||
                error.verifiedSolution.contains(query, ignoreCase = true) ||
                error.frameworkContext.contains(query, ignoreCase = true)

            val matchesLanguage = language == "All" ||
                error.programmingLanguage.equals(language, ignoreCase = true)

            matchesQuery && matchesLanguage
        }

        ErrorKnowledgeUiState(
            errors = filtered,
            searchQuery = query,
            selectedLanguage = language,
            availableLanguages = listOf("All") + langs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ErrorKnowledgeUiState()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setLanguageFilter(language: String) {
        _selectedLanguage.value = language
    }

    fun observeError(errorId: Long): Flow<ErrorEntryEntity?> = repository.observeError(errorId)

    fun saveError(
        error: ErrorEntryEntity,
        actorName: String,
        actorRole: String,
        onSaved: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val savedId = repository.saveError(error, actorName, actorRole)
            onSaved(savedId)
        }
    }

    fun toggleHelpful(error: ErrorEntryEntity) {
        viewModelScope.launch {
            repository.toggleHelpful(error)
        }
    }

    fun updateVerificationStatus(
        error: ErrorEntryEntity,
        status: VerificationStatus,
        actorName: String,
        actorRole: String
    ) {
        viewModelScope.launch {
            repository.updateErrorVerification(error, status, actorName, actorRole)
        }
    }

    class Factory(private val repository: KnowledgeRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ErrorKnowledgeViewModel(repository) as T
        }
    }
}
