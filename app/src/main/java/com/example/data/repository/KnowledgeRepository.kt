package com.example.data.repository

import com.example.data.local.ActivityDao
import com.example.data.local.ActivityEntity
import com.example.data.local.ErrorEntryDao
import com.example.data.local.ErrorEntryEntity
import com.example.data.local.HandoverDao
import com.example.data.local.HandoverEntity
import com.example.data.local.ProjectDao
import com.example.data.local.ProjectEntity
import com.example.model.GraphEdge
import com.example.model.GraphNode
import com.example.model.GraphNodeType
import com.example.model.KnowledgeGraphData
import com.example.model.TransferStatus
import com.example.model.VerificationStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

interface KnowledgeRepository {
    val projects: Flow<List<ProjectEntity>>
    val errors: Flow<List<ErrorEntryEntity>>
    val handovers: Flow<List<HandoverEntity>>
    val recentActivities: Flow<List<ActivityEntity>>
    val knowledgeGraph: Flow<KnowledgeGraphData>

    fun observeProject(id: Long): Flow<ProjectEntity?>
    fun observeError(id: Long): Flow<ErrorEntryEntity?>

    suspend fun saveProject(project: ProjectEntity, actorName: String, actorRole: String): Long
    suspend fun deleteProject(project: ProjectEntity, actorName: String, actorRole: String)
    suspend fun updateProjectVerification(
        project: ProjectEntity,
        newStatus: VerificationStatus,
        actorName: String,
        actorRole: String
    )

    suspend fun saveError(error: ErrorEntryEntity, actorName: String, actorRole: String): Long
    suspend fun toggleHelpful(error: ErrorEntryEntity)
    suspend fun updateErrorVerification(
        error: ErrorEntryEntity,
        newStatus: VerificationStatus,
        actorName: String,
        actorRole: String
    )

    suspend fun saveHandover(handover: HandoverEntity, actorName: String, actorRole: String): Long
    suspend fun updateHandoverStatus(
        handover: HandoverEntity,
        newStatus: TransferStatus,
        actorName: String,
        actorRole: String
    )
}

class LocalKnowledgeRepository(
    private val projectDao: ProjectDao,
    private val errorEntryDao: ErrorEntryDao,
    private val handoverDao: HandoverDao,
    private val activityDao: ActivityDao
) : KnowledgeRepository {

    override val projects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()
    override val errors: Flow<List<ErrorEntryEntity>> = errorEntryDao.getAllErrors()
    override val handovers: Flow<List<HandoverEntity>> = handoverDao.getAllHandovers()
    override val recentActivities: Flow<List<ActivityEntity>> = activityDao.getRecentActivities()

    override val knowledgeGraph: Flow<KnowledgeGraphData> = combine(
        projects,
        errors
    ) { projectList, errorList ->
        buildDynamicKnowledgeGraph(projectList, errorList)
    }

    override fun observeProject(id: Long): Flow<ProjectEntity?> = projectDao.observeProjectById(id)

    override fun observeError(id: Long): Flow<ErrorEntryEntity?> = errorEntryDao.observeErrorById(id)

    override suspend fun saveProject(
        project: ProjectEntity,
        actorName: String,
        actorRole: String
    ): Long {
        val isNew = project.id == 0L
        val updated = project.copy(updatedAt = System.currentTimeMillis())
        val savedId = projectDao.insertProject(updated)
        activityDao.insertActivity(
            ActivityEntity(
                title = if (isNew) "Added Project: ${project.title}" else "Updated Project: ${project.title}",
                description = "${project.department} • ${project.technologyStack}",
                category = "PROJECT",
                actorName = actorName,
                actorRole = actorRole
            )
        )
        return savedId
    }

    override suspend fun deleteProject(
        project: ProjectEntity,
        actorName: String,
        actorRole: String
    ) {
        projectDao.deleteProject(project)
        activityDao.insertActivity(
            ActivityEntity(
                title = "Removed Project: ${project.title}",
                description = "Archived from ${project.department} Memory Vault.",
                category = "PROJECT",
                actorName = actorName,
                actorRole = actorRole
            )
        )
    }

    override suspend fun updateProjectVerification(
        project: ProjectEntity,
        newStatus: VerificationStatus,
        actorName: String,
        actorRole: String
    ) {
        projectDao.updateProject(
            project.copy(
                verificationStatus = newStatus.name,
                updatedAt = System.currentTimeMillis()
            )
        )
        activityDao.insertActivity(
            ActivityEntity(
                title = "Project ${newStatus.label}: ${project.title}",
                description = "Reviewed by $actorName ($actorRole).",
                category = "VERIFICATION",
                actorName = actorName,
                actorRole = actorRole
            )
        )
    }

    override suspend fun saveError(
        error: ErrorEntryEntity,
        actorName: String,
        actorRole: String
    ): Long {
        val isNew = error.id == 0L
        val savedId = errorEntryDao.insertError(
            error.copy(updatedAt = System.currentTimeMillis())
        )
        activityDao.insertActivity(
            ActivityEntity(
                title = if (isNew) "Logged Error: ${error.title}" else "Updated Error: ${error.title}",
                description = "${error.programmingLanguage} • ${error.frameworkContext}",
                category = "ERROR",
                actorName = actorName,
                actorRole = actorRole
            )
        )
        return savedId
    }

    override suspend fun toggleHelpful(error: ErrorEntryEntity) {
        val nextMarked = !error.markedHelpfulByUser
        val nextCount = if (nextMarked) error.helpfulCount + 1 else (error.helpfulCount - 1).coerceAtLeast(0)
        errorEntryDao.updateError(
            error.copy(
                markedHelpfulByUser = nextMarked,
                helpfulCount = nextCount
            )
        )
    }

    override suspend fun updateErrorVerification(
        error: ErrorEntryEntity,
        newStatus: VerificationStatus,
        actorName: String,
        actorRole: String
    ) {
        errorEntryDao.updateError(
            error.copy(
                verificationStatus = newStatus.name,
                updatedAt = System.currentTimeMillis()
            )
        )
        activityDao.insertActivity(
            ActivityEntity(
                title = "Solution ${newStatus.label}: ${error.title}",
                description = "${error.programmingLanguage} entry reviewed by $actorName.",
                category = "VERIFICATION",
                actorName = actorName,
                actorRole = actorRole
            )
        )
    }

    override suspend fun saveHandover(
        handover: HandoverEntity,
        actorName: String,
        actorRole: String
    ): Long {
        val savedId = handoverDao.insertHandover(handover)
        activityDao.insertActivity(
            ActivityEntity(
                title = "Created Batch Handover",
                description = "${handover.sourceBatch} → ${handover.destinationBatch}: ${handover.title}",
                category = "TRANSFER",
                actorName = actorName,
                actorRole = actorRole
            )
        )
        return savedId
    }

    override suspend fun updateHandoverStatus(
        handover: HandoverEntity,
        newStatus: TransferStatus,
        actorName: String,
        actorRole: String
    ) {
        handoverDao.updateHandover(handover.copy(status = newStatus.name))
        activityDao.insertActivity(
            ActivityEntity(
                title = "Handover ${newStatus.label}",
                description = "${handover.title} (${handover.sourceBatch} → ${handover.destinationBatch})",
                category = "TRANSFER",
                actorName = actorName,
                actorRole = actorRole
            )
        )
    }

    private fun buildDynamicKnowledgeGraph(
        projects: List<ProjectEntity>,
        errors: List<ErrorEntryEntity>
    ): KnowledgeGraphData {
        val nodes = mutableListOf<GraphNode>()
        val edges = mutableListOf<GraphEdge>()

        // Canonical anchor nodes + dynamic linkage to Room records
        val javaProject = projects.firstOrNull { it.technologyStack.contains("Java", ignoreCase = true) }
        val sqlError = errors.firstOrNull { it.title.contains("SQL Connection", ignoreCase = true) }
        val javaNpeError = errors.firstOrNull { it.title.contains("NullPointer", ignoreCase = true) }

        val kotlinProject = projects.firstOrNull { it.technologyStack.contains("Kotlin", ignoreCase = true) }
        val gradleError = errors.firstOrNull { it.title.contains("Gradle", ignoreCase = true) }

        val pythonProject = projects.firstOrNull { it.technologyStack.contains("Python", ignoreCase = true) }
        val pythonError = errors.firstOrNull { it.title.contains("ModuleNotFound", ignoreCase = true) }

        val gitProject = projects.firstOrNull { it.technologyStack.contains("Git", ignoreCase = true) }
        val gitError = errors.firstOrNull { it.title.contains("Merge Conflict", ignoreCase = true) }

        // Cluster 1: Java -> Spring Boot -> Database Integration -> SQL Connection Error -> Verified Solution
        nodes += GraphNode(
            id = "lang_java",
            label = "Java",
            type = GraphNodeType.LANGUAGE,
            cluster = "Java / Spring",
            summary = "Core institutional backend language used in CSE enterprise & database integration courses.",
            metadata = mapOf("Adoption" to "CSE / IT Core", "Runtime" to "JVM 17+"),
            columnIndex = 0,
            rowWeight = 0f
        )
        nodes += GraphNode(
            id = "tech_spring",
            label = "Spring Boot",
            type = GraphNodeType.TECHNOLOGY,
            cluster = "Java / Spring",
            summary = "Production Java framework powering REST APIs, IoC dependency injection, and JPA data layers.",
            metadata = mapOf("Layer" to "Backend Framework", "Pool" to "HikariCP"),
            columnIndex = 1,
            rowWeight = 0f
        )
        nodes += GraphNode(
            id = "proj_db_integration",
            label = javaProject?.title?.take(22)?.let { if (javaProject.title.length > 22) "$it…" else it }
                ?: "Database Integration",
            type = GraphNodeType.PROJECT,
            cluster = "Java / Spring",
            summary = javaProject?.problemStatement ?: "Multi-department database integration & attendance scheduling portal.",
            metadata = mapOf(
                "Full Title" to (javaProject?.title ?: "Database Integration"),
                "Department" to (javaProject?.department ?: "CSE"),
                "Status" to (javaProject?.verificationStatus ?: "VERIFIED")
            ),
            linkedProjectId = javaProject?.id,
            columnIndex = 2,
            rowWeight = 0f
        )
        nodes += GraphNode(
            id = "err_sql_conn",
            label = sqlError?.title ?: "SQL Connection Error",
            type = GraphNodeType.ERROR,
            cluster = "Java / Spring",
            summary = sqlError?.rootCause ?: "Database service stopped or Hikari connection pool leak under concurrent requests.",
            metadata = mapOf(
                "Language" to "SQL / Java",
                "Helpful Votes" to "${sqlError?.helpfulCount ?: 34}"
            ),
            linkedErrorId = sqlError?.id,
            columnIndex = 3,
            rowWeight = 0f
        )
        nodes += GraphNode(
            id = "sol_sql_conn",
            label = "Verified Pool & JDBC Fix",
            type = GraphNodeType.SOLUTION,
            cluster = "Java / Spring",
            summary = sqlError?.verifiedSolution ?: "Configure bounded HikariCP pool size and try-with-resources.",
            metadata = mapOf("Verification" to (sqlError?.verificationStatus ?: "VERIFIED")),
            linkedErrorId = sqlError?.id,
            columnIndex = 4,
            rowWeight = 0f
        )

        edges += GraphEdge("lang_java", "tech_spring", "powers")
        edges += GraphEdge("tech_spring", "proj_db_integration", "implements")
        edges += GraphEdge("proj_db_integration", "err_sql_conn", "encounters")
        edges += GraphEdge("err_sql_conn", "sol_sql_conn", "resolved by")

        if (javaNpeError != null) {
            nodes += GraphNode(
                id = "err_java_npe",
                label = javaNpeError.title,
                type = GraphNodeType.ERROR,
                cluster = "Java / Spring",
                summary = javaNpeError.rootCause,
                metadata = mapOf("Context" to javaNpeError.frameworkContext),
                linkedErrorId = javaNpeError.id,
                columnIndex = 3,
                rowWeight = 0.7f
            )
            nodes += GraphNode(
                id = "sol_java_npe",
                label = "Constructor Injection Fix",
                type = GraphNodeType.SOLUTION,
                cluster = "Java / Spring",
                summary = javaNpeError.verifiedSolution,
                metadata = mapOf("Verification" to javaNpeError.verificationStatus),
                linkedErrorId = javaNpeError.id,
                columnIndex = 4,
                rowWeight = 0.7f
            )
            edges += GraphEdge("tech_spring", "err_java_npe", "triggers")
            edges += GraphEdge("err_java_npe", "sol_java_npe", "resolved by")
        }

        // Cluster 2: Kotlin -> Jetpack Compose -> Android Telemetry -> Gradle Build Error -> Verified KSP Fix
        nodes += GraphNode(
            id = "lang_kotlin",
            label = "Kotlin",
            type = GraphNodeType.LANGUAGE,
            cluster = "Android / Kotlin",
            summary = "Primary language for native Android mobile engineering and Coroutines/Flow state management.",
            metadata = mapOf("Target" to "Android SDK 36", "Concurrency" to "Coroutines"),
            columnIndex = 0,
            rowWeight = 1.6f
        )
        nodes += GraphNode(
            id = "tech_compose",
            label = "Jetpack Compose & Room",
            type = GraphNodeType.TECHNOLOGY,
            cluster = "Android / Kotlin",
            summary = "Declarative Material 3 UI toolkit paired with Room SQLite and KSP compile-time code generation.",
            metadata = mapOf("Codegen" to "KSP", "Persistence" to "Room"),
            columnIndex = 1,
            rowWeight = 1.6f
        )
        nodes += GraphNode(
            id = "proj_android",
            label = kotlinProject?.title?.take(20)?.let { if (kotlinProject.title.length > 20) "$it…" else it }
                ?: "Lab Telemetry App",
            type = GraphNodeType.PROJECT,
            cluster = "Android / Kotlin",
            summary = kotlinProject?.problemStatement ?: "Offline-first Android hardware bench telemetry and checkout app.",
            metadata = mapOf(
                "Full Title" to (kotlinProject?.title ?: "Smart Lab Equipment Telemetry"),
                "Department" to (kotlinProject?.department ?: "ECE")
            ),
            linkedProjectId = kotlinProject?.id,
            columnIndex = 2,
            rowWeight = 1.6f
        )
        nodes += GraphNode(
            id = "err_gradle",
            label = gradleError?.title ?: "Android Gradle Error",
            type = GraphNodeType.ERROR,
            cluster = "Android / Kotlin",
            summary = gradleError?.rootCause ?: "KSP version mismatch with Kotlin compiler or insufficient Gradle JVM heap.",
            metadata = mapOf("Language" to "Kotlin / Gradle"),
            linkedErrorId = gradleError?.id,
            columnIndex = 3,
            rowWeight = 1.6f
        )
        nodes += GraphNode(
            id = "sol_gradle",
            label = "KSP Alignment & Heap",
            type = GraphNodeType.SOLUTION,
            cluster = "Android / Kotlin",
            summary = gradleError?.verifiedSolution ?: "Align KSP version with Kotlin in libs.versions.toml and set -Xmx2048m.",
            metadata = mapOf("Verification" to (gradleError?.verificationStatus ?: "VERIFIED")),
            linkedErrorId = gradleError?.id,
            columnIndex = 4,
            rowWeight = 1.6f
        )

        edges += GraphEdge("lang_kotlin", "tech_compose", "powers")
        edges += GraphEdge("tech_compose", "proj_android", "builds")
        edges += GraphEdge("proj_android", "err_gradle", "encounters")
        edges += GraphEdge("err_gradle", "sol_gradle", "resolved by")

        // Cluster 3: Python -> FastAPI & ML -> Energy Classifier -> ModuleNotFoundError -> Venv Protocol
        nodes += GraphNode(
            id = "lang_python",
            label = "Python",
            type = GraphNodeType.LANGUAGE,
            cluster = "Python / Data",
            summary = "Core language for AI & Data Science research, time-series analytics, and FastAPI microservices.",
            metadata = mapOf("Env" to "venv / Poetry"),
            columnIndex = 0,
            rowWeight = 2.6f
        )
        nodes += GraphNode(
            id = "tech_fastapi",
            label = "FastAPI & Scikit-Learn",
            type = GraphNodeType.TECHNOLOGY,
            cluster = "Python / Data",
            summary = "Python ML pipeline and typed REST serving stack used in AI & DS capstones.",
            metadata = mapOf("Domain" to "ML Serving"),
            columnIndex = 1,
            rowWeight = 2.6f
        )
        nodes += GraphNode(
            id = "proj_ml",
            label = pythonProject?.title?.take(20)?.let { if (pythonProject.title.length > 20) "$it…" else it }
                ?: "Energy Anomaly ML",
            type = GraphNodeType.PROJECT,
            cluster = "Python / Data",
            summary = pythonProject?.problemStatement ?: "Smart-meter time-series anomaly detection for campus blocks.",
            metadata = mapOf("Department" to (pythonProject?.department ?: "AI & DS")),
            linkedProjectId = pythonProject?.id,
            columnIndex = 2,
            rowWeight = 2.6f
        )
        nodes += GraphNode(
            id = "err_py_mod",
            label = pythonError?.title ?: "ModuleNotFoundError",
            type = GraphNodeType.ERROR,
            cluster = "Python / Data",
            summary = pythonError?.rootCause ?: "Script run outside active .venv or without repo root on PYTHONPATH.",
            metadata = mapOf("Language" to "Python"),
            linkedErrorId = pythonError?.id,
            columnIndex = 3,
            rowWeight = 2.6f
        )
        nodes += GraphNode(
            id = "sol_py_mod",
            label = "Venv & Module Execution",
            type = GraphNodeType.SOLUTION,
            cluster = "Python / Data",
            summary = pythonError?.verifiedSolution ?: "Activate .venv and execute with python -m src.main.",
            metadata = mapOf("Verification" to (pythonError?.verificationStatus ?: "VERIFIED")),
            linkedErrorId = pythonError?.id,
            columnIndex = 4,
            rowWeight = 2.6f
        )

        edges += GraphEdge("lang_python", "tech_fastapi", "powers")
        edges += GraphEdge("tech_fastapi", "proj_ml", "drives")
        edges += GraphEdge("proj_ml", "err_py_mod", "encounters")
        edges += GraphEdge("err_py_mod", "sol_py_mod", "resolved by")

        // Cluster 4: Git / DevOps
        nodes += GraphNode(
            id = "lang_git",
            label = "Git",
            type = GraphNodeType.LANGUAGE,
            cluster = "DevOps / Git",
            summary = "Distributed version control workflow across all multi-student capstone repositories.",
            metadata = mapOf("Policy" to "Protected main"),
            columnIndex = 0,
            rowWeight = 3.5f
        )
        nodes += GraphNode(
            id = "tech_ci",
            label = "GitHub Actions CI",
            type = GraphNodeType.TECHNOLOGY,
            cluster = "DevOps / Git",
            summary = "Automated pull-request build checks and merge verification pipelines.",
            metadata = mapOf("Workflow" to "PR Rebase Gate"),
            columnIndex = 1,
            rowWeight = 3.5f
        )
        nodes += GraphNode(
            id = "proj_ci",
            label = gitProject?.title?.take(20)?.let { if (gitProject.title.length > 20) "$it…" else it }
                ?: "Capstone CI Pipeline",
            type = GraphNodeType.PROJECT,
            cluster = "DevOps / Git",
            summary = gitProject?.problemStatement ?: "Branching discipline and merge conflict prevention for student teams.",
            metadata = mapOf("Department" to (gitProject?.department ?: "IT")),
            linkedProjectId = gitProject?.id,
            columnIndex = 2,
            rowWeight = 3.5f
        )
        nodes += GraphNode(
            id = "err_git_conflict",
            label = gitError?.title ?: "Git Merge Conflict",
            type = GraphNodeType.ERROR,
            cluster = "DevOps / Git",
            summary = gitError?.rootCause ?: "Overlapping edits on shared build config without rebasing onto main.",
            metadata = mapOf("Context" to "Git CLI"),
            linkedErrorId = gitError?.id,
            columnIndex = 3,
            rowWeight = 3.5f
        )
        nodes += GraphNode(
            id = "sol_git_conflict",
            label = "Rebase & Marker Audit",
            type = GraphNodeType.SOLUTION,
            cluster = "DevOps / Git",
            summary = gitError?.verifiedSolution ?: "Resolve conflict markers cleanly, run build check, then commit.",
            metadata = mapOf("Verification" to (gitError?.verificationStatus ?: "VERIFIED")),
            linkedErrorId = gitError?.id,
            columnIndex = 4,
            rowWeight = 3.5f
        )

        edges += GraphEdge("lang_git", "tech_ci", "enables")
        edges += GraphEdge("tech_ci", "proj_ci", "governs")
        edges += GraphEdge("proj_ci", "err_git_conflict", "surfaces")
        edges += GraphEdge("err_git_conflict", "sol_git_conflict", "resolved by")

        // Dynamically connect any additional user-created projects to their matching language node
        val coreIds = setOfNotNull(javaProject?.id, kotlinProject?.id, pythonProject?.id, gitProject?.id)
        var extraRow = 4.3f
        projects.filter { it.id !in coreIds }.take(4).forEach { extra ->
            val pNodeId = "proj_extra_${extra.id}"
            val matchedLangId = when {
                extra.technologyStack.contains("Java", true) -> "lang_java"
                extra.technologyStack.contains("Kotlin", true) -> "lang_kotlin"
                extra.technologyStack.contains("Python", true) -> "lang_python"
                else -> "lang_git"
            }
            val matchedCluster = when (matchedLangId) {
                "lang_java" -> "Java / Spring"
                "lang_kotlin" -> "Android / Kotlin"
                "lang_python" -> "Python / Data"
                else -> "DevOps / Git"
            }
            nodes += GraphNode(
                id = pNodeId,
                label = extra.title.take(20).let { if (extra.title.length > 20) "$it…" else it },
                type = GraphNodeType.PROJECT,
                cluster = matchedCluster,
                summary = extra.problemStatement,
                metadata = mapOf("Department" to extra.department, "Stack" to extra.technologyStack),
                linkedProjectId = extra.id,
                columnIndex = 2,
                rowWeight = extraRow
            )
            edges += GraphEdge(matchedLangId, pNodeId, "used in")
            extraRow += 0.8f
        }

        val clusters = listOf("All", "Java / Spring", "Android / Kotlin", "Python / Data", "DevOps / Git")
        return KnowledgeGraphData(nodes = nodes, edges = edges, clusters = clusters)
    }
}
