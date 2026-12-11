package com.example.data.repository

import com.example.data.local.ErrorEntryDao
import com.example.data.local.HandoverDao
import com.example.data.local.ProjectDao
import com.example.model.KnowledgeSearchProvider
import com.example.model.SearchCategory
import com.example.model.SearchResult
import com.example.model.VerificationStatus

/**
 * Honest local keyword search across Projects, Programming Errors,
 * Technical Solutions, and Lab/Handover Documentation stored in Room.
 */
class LocalKeywordSearchEngine(
    private val projectDao: ProjectDao,
    private val errorEntryDao: ErrorEntryDao,
    private val handoverDao: HandoverDao
) : KnowledgeSearchProvider {

    override val engineLabel: String = "Local Keyword Search Engine (Offline Room Index)"
    override val isSemanticAiActive: Boolean = false

    override suspend fun search(query: String, category: SearchCategory): List<SearchResult> {
        val normalized = query.trim().lowercase()
        val tokens = normalized.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (tokens.isEmpty()) return emptyList()

        val results = mutableListOf<SearchResult>()

        if (category == SearchCategory.ALL || category == SearchCategory.PROJECTS) {
            projectDao.getAllProjectsOnce().forEach { project ->
                val score = scoreMatch(
                    tokens,
                    project.title,
                    project.technologyStack,
                    project.department,
                    project.description,
                    project.problemStatement,
                    project.solution
                )
                if (score > 0) {
                    results.add(
                        SearchResult(
                            id = "project_${project.id}",
                            recordId = project.id,
                            category = SearchCategory.PROJECTS,
                            title = project.title,
                            subtitle = "${project.department} • ${project.academicYear} • ${project.technologyStack}",
                            snippet = project.problemStatement,
                            tags = project.technologyStack.split(",").map { it.trim() }.filter { it.isNotBlank() },
                            isVerified = project.verificationStatus == VerificationStatus.VERIFIED.name,
                            matchScore = score
                        )
                    )
                }
            }
        }

        if (category == SearchCategory.ALL || category == SearchCategory.ERRORS) {
            errorEntryDao.getAllErrorsOnce().forEach { error ->
                val score = scoreMatch(
                    tokens,
                    error.title,
                    error.programmingLanguage,
                    error.frameworkContext,
                    error.symptom,
                    error.rootCause
                )
                if (score > 0) {
                    results.add(
                        SearchResult(
                            id = "error_${error.id}",
                            recordId = error.id,
                            category = SearchCategory.ERRORS,
                            title = error.title,
                            subtitle = "${error.programmingLanguage} • ${error.frameworkContext}",
                            snippet = error.rootCause,
                            tags = listOf(error.programmingLanguage, error.frameworkContext),
                            isVerified = error.verificationStatus == VerificationStatus.VERIFIED.name,
                            matchScore = score
                        )
                    )
                }
            }
        }

        if (category == SearchCategory.ALL || category == SearchCategory.SOLUTIONS) {
            errorEntryDao.getAllErrorsOnce().forEach { error ->
                val score = scoreMatch(
                    tokens,
                    error.verifiedSolution,
                    error.title,
                    error.programmingLanguage
                )
                if (score > 0) {
                    results.add(
                        SearchResult(
                            id = "solution_err_${error.id}",
                            recordId = error.id,
                            category = SearchCategory.SOLUTIONS,
                            title = "Solution: ${error.title}",
                            subtitle = "${error.programmingLanguage} • ${error.helpfulCount} marked helpful",
                            snippet = error.verifiedSolution.replace("\n", " "),
                            tags = listOf(error.programmingLanguage, "Verified Fix"),
                            isVerified = error.verificationStatus == VerificationStatus.VERIFIED.name,
                            matchScore = score
                        )
                    )
                }
            }
            projectDao.getAllProjectsOnce().forEach { project ->
                val score = scoreMatch(tokens, project.solution, project.title, project.technologyStack)
                if (score > 0) {
                    results.add(
                        SearchResult(
                            id = "solution_proj_${project.id}",
                            recordId = project.id,
                            category = SearchCategory.SOLUTIONS,
                            title = "Architecture Solution: ${project.title}",
                            subtitle = "${project.department} • ${project.technologyStack}",
                            snippet = project.solution,
                            tags = listOf(project.department, "Project Solution"),
                            isVerified = project.verificationStatus == VerificationStatus.VERIFIED.name,
                            matchScore = score
                        )
                    )
                }
            }
        }

        if (category == SearchCategory.ALL || category == SearchCategory.LAB_DOCS) {
            projectDao.getAllProjectsOnce().forEach { project ->
                val score = scoreMatch(tokens, project.documentation, project.title, project.department)
                if (score > 0 && project.documentation.isNotBlank()) {
                    results.add(
                        SearchResult(
                            id = "doc_proj_${project.id}",
                            recordId = project.id,
                            category = SearchCategory.LAB_DOCS,
                            title = "Lab Docs: ${project.title}",
                            subtitle = "${project.department} • ${project.academicYear}",
                            snippet = project.documentation.replace("\n", " "),
                            tags = listOf(project.department, "Documentation"),
                            isVerified = project.verificationStatus == VerificationStatus.VERIFIED.name,
                            matchScore = score
                        )
                    )
                }
            }
            handoverDao.getAllHandoversOnce().forEach { handover ->
                val score = scoreMatch(
                    tokens,
                    handover.title,
                    handover.documentationSummary,
                    handover.lessonsLearned,
                    handover.sourceBatch,
                    handover.destinationBatch,
                    handover.department
                )
                if (score > 0) {
                    results.add(
                        SearchResult(
                            id = "doc_handover_${handover.id}",
                            recordId = handover.id,
                            category = SearchCategory.LAB_DOCS,
                            title = "Handover: ${handover.title}",
                            subtitle = "${handover.sourceBatch} → ${handover.destinationBatch} • ${handover.department}",
                            snippet = handover.documentationSummary,
                            tags = listOf(handover.department, "Batch Transfer"),
                            isVerified = handover.status.contains("VERIFIED", ignoreCase = true),
                            matchScore = score
                        )
                    )
                }
            }
        }

        return results.sortedByDescending { it.matchScore }
    }

    private fun scoreMatch(tokens: List<String>, vararg fields: String): Int {
        var score = 0
        fields.forEachIndexed { index, raw ->
            val lower = raw.lowercase()
            val weight = if (index == 0) 5 else 2
            tokens.forEach { token ->
                if (lower.contains(token)) {
                    score += weight
                }
            }
        }
        return score
    }
}
