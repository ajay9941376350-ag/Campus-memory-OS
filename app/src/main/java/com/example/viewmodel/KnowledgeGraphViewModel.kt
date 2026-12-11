package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.KnowledgeRepository
import com.example.model.GraphEdge
import com.example.model.GraphNode
import com.example.model.KnowledgeGraphData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KnowledgeGraphUiState(
    val graphData: KnowledgeGraphData = KnowledgeGraphData(emptyList(), emptyList(), listOf("All")),
    val selectedCluster: String = "All",
    val visibleNodes: List<GraphNode> = emptyList(),
    val visibleEdges: List<GraphEdge> = emptyList(),
    val selectedNode: GraphNode? = null
)

class KnowledgeGraphViewModel(
    knowledgeRepository: KnowledgeRepository,
    private val prefs: UserPreferencesRepository
) : ViewModel() {

    private val _selectedNodeId = MutableStateFlow<String?>("proj_db_integration")

    val uiState: StateFlow<KnowledgeGraphUiState> = combine(
        knowledgeRepository.knowledgeGraph,
        prefs.selectedGraphCluster,
        _selectedNodeId
    ) { graph, cluster, selectedId ->
        val filteredNodes = if (cluster == "All") {
            graph.nodes
        } else {
            graph.nodes.filter { it.cluster == cluster }
        }
        val visibleIds = filteredNodes.map { it.id }.toSet()
        val filteredEdges = graph.edges.filter { it.fromId in visibleIds && it.toId in visibleIds }
        val selectedNode = filteredNodes.firstOrNull { it.id == selectedId }
            ?: filteredNodes.firstOrNull()

        KnowledgeGraphUiState(
            graphData = graph,
            selectedCluster = cluster,
            visibleNodes = filteredNodes,
            visibleEdges = filteredEdges,
            selectedNode = selectedNode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KnowledgeGraphUiState()
    )

    fun selectCluster(cluster: String) {
        viewModelScope.launch {
            prefs.setSelectedGraphCluster(cluster)
        }
    }

    fun selectNode(nodeId: String) {
        _selectedNodeId.value = nodeId
    }

    class Factory(
        private val repository: KnowledgeRepository,
        private val prefs: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KnowledgeGraphViewModel(repository, prefs) as T
        }
    }
}
