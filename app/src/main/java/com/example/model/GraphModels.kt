package com.example.model

enum class GraphNodeType(val label: String) {
    LANGUAGE("Language"),
    TECHNOLOGY("Technology"),
    PROJECT("Project"),
    ERROR("Error"),
    SOLUTION("Solution")
}

data class GraphNode(
    val id: String,
    val label: String,
    val type: GraphNodeType,
    val cluster: String,
    val summary: String,
    val metadata: Map<String, String> = emptyMap(),
    val linkedProjectId: Long? = null,
    val linkedErrorId: Long? = null,
    val columnIndex: Int,
    val rowWeight: Float
)

data class GraphEdge(
    val fromId: String,
    val toId: String,
    val relationship: String
)

data class KnowledgeGraphData(
    val nodes: List<GraphNode>,
    val edges: List<GraphEdge>,
    val clusters: List<String>
)
