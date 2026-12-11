package com.example.model

enum class SearchCategory(val label: String) {
    ALL("All"),
    PROJECTS("Projects"),
    ERRORS("Errors"),
    SOLUTIONS("Solutions"),
    LAB_DOCS("Lab Docs")
}

data class SearchResult(
    val id: String,
    val recordId: Long,
    val category: SearchCategory,
    val title: String,
    val subtitle: String,
    val snippet: String,
    val tags: List<String>,
    val isVerified: Boolean,
    val matchScore: Int
)

/**
 * Synchronous/local search contract currently backed by Room keyword matching.
 */
interface KnowledgeSearchProvider {
    val engineLabel: String
    val isSemanticAiActive: Boolean
    suspend fun search(query: String, category: SearchCategory): List<SearchResult>
}

/**
 * Extension point prepared for future AI-powered semantic embedding search
 * (e.g., Supabase pgvector or cloud embedding pipeline) without altering UI callers.
 */
interface SemanticSearchProvider {
    val providerName: String
    suspend fun indexRecord(recordKey: String, content: String, metadata: Map<String, String>)
    suspend fun semanticQuery(query: String, limit: Int = 15): List<SearchResult>
}
