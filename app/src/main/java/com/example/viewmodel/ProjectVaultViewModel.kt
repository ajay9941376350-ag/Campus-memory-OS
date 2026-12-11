package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ProjectEntity
import com.example.data.repository.KnowledgeRepository
import com.example.model.VerificationStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProjectVaultUiState(
    val projects: List<ProjectEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedDepartment: String = "All",
    val selectedTechnology: String = "All",
    val availableTechnologies: List<String> = listOf("All")
)

class ProjectVaultViewModel(
    private val repository: KnowledgeRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedDepartment = MutableStateFlow("All")
    private val _selectedTechnology = MutableStateFlow("All")
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    val uiState: StateFlow<ProjectVaultUiState> = combine(
        repository.projects,
        _searchQuery,
        _selectedDepartment,
        _selectedTechnology
    ) { allProjects, query, dept, tech ->
        val techTokens = allProjects
            .flatMap { it.technologyStack.split(",") }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()

        val filtered = allProjects.filter { project ->
            val matchesQuery = query.isBlank() ||
                project.title.contains(query, ignoreCase = true) ||
                project.description.contains(query, ignoreCase = true) ||
                project.technologyStack.contains(query, ignoreCase = true) ||
                project.problemStatement.contains(query, ignoreCase = true) ||
                project.createdBy.contains(query, ignoreCase = true)

            val matchesDept = dept == "All" || project.department.equals(dept, ignoreCase = true)
            val matchesTech = tech == "All" || project.technologyStack.contains(tech, ignoreCase = true)

            matchesQuery && matchesDept && matchesTech
        }

        ProjectVaultUiState(
            projects = filtered,
            searchQuery = query,
            selectedDepartment = dept,
            selectedTechnology = tech,
            availableTechnologies = listOf("All") + techTokens
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProjectVaultUiState()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setDepartmentFilter(department: String) {
        _selectedDepartment.value = department
    }

    fun setTechnologyFilter(technology: String) {
        _selectedTechnology.value = technology
    }

    fun observeProject(projectId: Long): Flow<ProjectEntity?> = repository.observeProject(projectId)

    fun saveProject(
        project: ProjectEntity,
        actorName: String,
        actorRole: String,
        onSaved: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val savedId = repository.saveProject(project, actorName, actorRole)
            _message.value = if (project.id == 0L) "Project archived to Memory Vault." else "Project updated."
            onSaved(savedId)
        }
    }

    fun deleteProject(
        project: ProjectEntity,
        actorName: String,
        actorRole: String,
        onDeleted: () -> Unit
    ) {
        viewModelScope.launch {
            repository.deleteProject(project, actorName, actorRole)
            _message.value = "Project deleted from Memory Vault."
            onDeleted()
        }
    }

    fun updateVerificationStatus(
        project: ProjectEntity,
        status: VerificationStatus,
        actorName: String,
        actorRole: String
    ) {
        viewModelScope.launch {
            repository.updateProjectVerification(project, status, actorName, actorRole)
            _message.value = "Status updated to ${status.label}."
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    class Factory(private val repository: KnowledgeRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProjectVaultViewModel(repository) as T
        }
    }
}
