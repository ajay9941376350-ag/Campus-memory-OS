package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferencesRepository
import com.example.model.KnowledgeSearchProvider
import com.example.model.SearchCategory
import com.example.model.SearchResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SmartSearchUiState(
    val query: String = "",
    val selectedCategory: SearchCategory = SearchCategory.ALL,
    val results: List<SearchResult> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val suggestedQueries: List<String> = listOf(
        "SQL Connection",
        "NullPointerException",
        "Spring Boot",
        "Gradle",
        "ModuleNotFoundError",
        "Git Merge",
        "Batch 2022"
    ),
    val engineLabel: String = "",
    val isSemanticAiActive: Boolean = false,
    val hasSearched: Boolean = false
)

class SmartSearchViewModel(
    private val searchProvider: KnowledgeSearchProvider,
    private val prefs: UserPreferencesRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow(SearchCategory.ALL)
    private val _results = MutableStateFlow<List<SearchResult>>(emptyList())
    private val _hasSearched = MutableStateFlow(false)

    val uiState: StateFlow<SmartSearchUiState> = combine(
        _query,
        _selectedCategory,
        _results,
        prefs.recentSearches,
        _hasSearched
    ) { query, category, results, recents, hasSearched ->
        SmartSearchUiState(
            query = query,
            selectedCategory = category,
            results = results,
            recentSearches = recents,
            engineLabel = searchProvider.engineLabel,
            isSemanticAiActive = searchProvider.isSemanticAiActive,
            hasSearched = hasSearched
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SmartSearchUiState(
            engineLabel = searchProvider.engineLabel,
            isSemanticAiActive = searchProvider.isSemanticAiActive
        )
    )

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
        if (newQuery.isBlank()) {
            _results.value = emptyList()
            _hasSearched.value = false
        } else {
            executeSearch(newQuery, _selectedCategory.value, recordHistory = false)
        }
    }

    fun onSubmitSearch(query: String = _query.value) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        _query.value = trimmed
        executeSearch(trimmed, _selectedCategory.value, recordHistory = true)
    }

    fun onSelectCategory(category: SearchCategory) {
        _selectedCategory.value = category
        if (_query.value.isNotBlank()) {
            executeSearch(_query.value, category, recordHistory = false)
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch {
            prefs.clearRecentSearches()
        }
    }

    private fun executeSearch(query: String, category: SearchCategory, recordHistory: Boolean) {
        viewModelScope.launch {
            _hasSearched.value = true
            _results.value = searchProvider.search(query, category)
            if (recordHistory) {
                prefs.addRecentSearch(query)
            }
        }
    }

    class Factory(
        private val searchProvider: KnowledgeSearchProvider,
        private val prefs: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SmartSearchViewModel(searchProvider, prefs) as T
        }
    }
}
