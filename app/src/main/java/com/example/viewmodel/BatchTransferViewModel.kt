package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.HandoverEntity
import com.example.data.local.ProjectEntity
import com.example.data.repository.KnowledgeRepository
import com.example.model.TransferStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BatchTransferUiState(
    val handovers: List<HandoverEntity> = emptyList(),
    val availableProjects: List<ProjectEntity> = emptyList()
)

class BatchTransferViewModel(
    private val repository: KnowledgeRepository
) : ViewModel() {

    val uiState: StateFlow<BatchTransferUiState> = combine(
        repository.handovers,
        repository.projects
    ) { handovers, projects ->
        BatchTransferUiState(
            handovers = handovers,
            availableProjects = projects
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BatchTransferUiState()
    )

    fun createHandover(
        handover: HandoverEntity,
        actorName: String,
        actorRole: String,
        onCreated: () -> Unit
    ) {
        viewModelScope.launch {
            repository.saveHandover(handover, actorName, actorRole)
            onCreated()
        }
    }

    fun updateStatus(
        handover: HandoverEntity,
        status: TransferStatus,
        actorName: String,
        actorRole: String
    ) {
        viewModelScope.launch {
            repository.updateHandoverStatus(handover, status, actorName, actorRole)
        }
    }

    class Factory(private val repository: KnowledgeRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BatchTransferViewModel(repository) as T
        }
    }
}
