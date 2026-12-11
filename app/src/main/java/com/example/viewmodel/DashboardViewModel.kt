package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ActivityEntity
import com.example.data.repository.KnowledgeRepository
import com.example.model.TransferStatus
import com.example.model.VerificationStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val totalProjects: Int = 0,
    val verifiedKnowledge: Int = 0,
    val savedSolutions: Int = 0,
    val pendingReviews: Int = 0,
    val totalHandovers: Int = 0,
    val totalErrors: Int = 0,
    val recentActivities: List<ActivityEntity> = emptyList()
)

class DashboardViewModel(
    knowledgeRepository: KnowledgeRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        knowledgeRepository.projects,
        knowledgeRepository.errors,
        knowledgeRepository.handovers,
        knowledgeRepository.recentActivities
    ) { projects, errors, handovers, activities ->
        val verifiedProjects = projects.count { it.verificationStatus == VerificationStatus.VERIFIED.name }
        val verifiedErrors = errors.count { it.verificationStatus == VerificationStatus.VERIFIED.name }
        val pendingProjects = projects.count { it.verificationStatus == VerificationStatus.PENDING_REVIEW.name }
        val pendingErrors = errors.count { it.verificationStatus == VerificationStatus.PENDING_REVIEW.name }
        val pendingHandovers = handovers.count { it.status != TransferStatus.VERIFIED_BY_HOD.name }

        DashboardUiState(
            totalProjects = projects.size,
            verifiedKnowledge = verifiedProjects + verifiedErrors,
            savedSolutions = errors.size + projects.count { it.solution.isNotBlank() },
            pendingReviews = pendingProjects + pendingErrors + pendingHandovers,
            totalHandovers = handovers.size,
            totalErrors = errors.size,
            recentActivities = activities
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    class Factory(private val repository: KnowledgeRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(repository) as T
        }
    }
}
