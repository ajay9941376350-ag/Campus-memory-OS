package com.example

import com.example.data.local.ActivityDao
import com.example.data.local.ActivityEntity
import com.example.data.local.ErrorEntryDao
import com.example.data.local.ErrorEntryEntity
import com.example.data.local.HandoverDao
import com.example.data.local.HandoverEntity
import com.example.data.local.ProjectDao
import com.example.data.local.ProjectEntity
import com.example.data.repository.LocalKeywordSearchEngine
import com.example.data.repository.LocalKnowledgeRepository
import com.example.model.SearchCategory
import com.example.model.TransferStatus
import com.example.model.UserRole
import com.example.model.VerificationStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CampusMemoryUnitTest {

    private class FakeProjectDao : ProjectDao {
        private val items = MutableStateFlow<List<ProjectEntity>>(emptyList())
        private var nextId = 1L

        override fun getAllProjects(): Flow<List<ProjectEntity>> = items
        override suspend fun getAllProjectsOnce(): List<ProjectEntity> = items.value
        override fun observeProjectById(id: Long): Flow<ProjectEntity?> = items.map { list -> list.find { it.id == id } }
        override suspend fun getProjectById(id: Long): ProjectEntity? = items.value.find { it.id == id }
        override suspend fun insertProject(project: ProjectEntity): Long {
            val saved = if (project.id == 0L) project.copy(id = nextId++) else project
            items.value = items.value.filterNot { it.id == saved.id } + saved
            return saved.id
        }
        override suspend fun insertProjects(projects: List<ProjectEntity>) {
            projects.forEach { insertProject(it) }
        }
        override suspend fun updateProject(project: ProjectEntity) {
            insertProject(project)
        }
        override suspend fun deleteProject(project: ProjectEntity) {
            items.value = items.value.filterNot { it.id == project.id }
        }
        override suspend fun deleteProjectById(id: Long) {
            items.value = items.value.filterNot { it.id == id }
        }
        override suspend fun countProjects(): Int = items.value.size
    }

    private class FakeErrorDao : ErrorEntryDao {
        private val items = MutableStateFlow<List<ErrorEntryEntity>>(emptyList())
        private var nextId = 1L

        override fun getAllErrors(): Flow<List<ErrorEntryEntity>> = items
        override suspend fun getAllErrorsOnce(): List<ErrorEntryEntity> = items.value
        override fun observeErrorById(id: Long): Flow<ErrorEntryEntity?> = items.map { list -> list.find { it.id == id } }
        override suspend fun getErrorById(id: Long): ErrorEntryEntity? = items.value.find { it.id == id }
        override suspend fun insertError(error: ErrorEntryEntity): Long {
            val saved = if (error.id == 0L) error.copy(id = nextId++) else error
            items.value = items.value.filterNot { it.id == saved.id } + saved
            return saved.id
        }
        override suspend fun insertErrors(errors: List<ErrorEntryEntity>) {
            errors.forEach { insertError(it) }
        }
        override suspend fun updateError(error: ErrorEntryEntity) {
            insertError(error)
        }
        override suspend fun deleteError(error: ErrorEntryEntity) {
            items.value = items.value.filterNot { it.id == error.id }
        }
        override suspend fun countErrors(): Int = items.value.size
    }

    private class FakeHandoverDao : HandoverDao {
        private val items = MutableStateFlow<List<HandoverEntity>>(emptyList())
        private var nextId = 1L

        override fun getAllHandovers(): Flow<List<HandoverEntity>> = items
        override suspend fun getAllHandoversOnce(): List<HandoverEntity> = items.value
        override fun observeHandoverById(id: Long): Flow<HandoverEntity?> = items.map { list -> list.find { it.id == id } }
        override suspend fun insertHandover(handover: HandoverEntity): Long {
            val saved = if (handover.id == 0L) handover.copy(id = nextId++) else handover
            items.value = items.value.filterNot { it.id == saved.id } + saved
            return saved.id
        }
        override suspend fun insertHandovers(handovers: List<HandoverEntity>) {
            handovers.forEach { insertHandover(it) }
        }
        override suspend fun updateHandover(handover: HandoverEntity) {
            insertHandover(handover)
        }
        override suspend fun countHandovers(): Int = items.value.size
    }

    private class FakeActivityDao : ActivityDao {
        private val items = MutableStateFlow<List<ActivityEntity>>(emptyList())
        private var nextId = 1L

        override fun getRecentActivities(): Flow<List<ActivityEntity>> = items
        override suspend fun insertActivity(activity: ActivityEntity): Long {
            val saved = if (activity.id == 0L) activity.copy(id = nextId++) else activity
            items.value = listOf(saved) + items.value
            return saved.id
        }
        override suspend fun insertActivities(activities: List<ActivityEntity>) {
            activities.forEach { insertActivity(it) }
        }
        override suspend fun countActivities(): Int = items.value.size
    }

    @Test
    fun `role permissions enforce governance boundaries`() {
        assertFalse(UserRole.STUDENT.canVerifyKnowledge)
        assertFalse(UserRole.STUDENT.canApproveTransfer)
        assertTrue(UserRole.FACULTY.canVerifyKnowledge)
        assertFalse(UserRole.FACULTY.canApproveTransfer)
        assertTrue(UserRole.HOD.canVerifyKnowledge)
        assertTrue(UserRole.HOD.canApproveTransfer)
        assertTrue(UserRole.ADMIN.canVerifyKnowledge)
        assertTrue(UserRole.ADMIN.canApproveTransfer)
    }

    @Test
    fun `repository crud, search engine, and knowledge graph work end to end`() = runTest {
        val projectDao = FakeProjectDao()
        val errorDao = FakeErrorDao()
        val handoverDao = FakeHandoverDao()
        val activityDao = FakeActivityDao()

        val repo = LocalKnowledgeRepository(projectDao, errorDao, handoverDao, activityDao)
        val search = LocalKeywordSearchEngine(projectDao, errorDao, handoverDao)

        assertFalse(search.isSemanticAiActive)

        val projectId = repo.saveProject(
            ProjectEntity(
                title = "Database Integration Portal",
                description = "Campus scheduling",
                department = "CSE",
                academicYear = "2025-2026",
                technologyStack = "Java, Spring Boot, PostgreSQL",
                problemStatement = "Pool exhaustion",
                solution = "HikariCP tuning",
                githubUrl = "https://github.com/campus-labs/db",
                documentation = "Configure hikari pool size 15",
                createdBy = "Aarav Sharma",
                verificationStatus = VerificationStatus.VERIFIED.name
            ),
            actorName = "Aarav Sharma",
            actorRole = "Student"
        )
        assertTrue(projectId > 0L)

        val errorId = repo.saveError(
            ErrorEntryEntity(
                title = "SQL Connection Error",
                programmingLanguage = "SQL",
                frameworkContext = "Spring Boot",
                symptom = "HikariPool connection timeout",
                rootCause = "Unclosed JDBC connection",
                verifiedSolution = "Use try-with-resources",
                verificationStatus = VerificationStatus.VERIFIED.name,
                helpfulCount = 5,
                createdBy = "Dr. Meera Nair"
            ),
            actorName = "Dr. Meera Nair",
            actorRole = "Faculty"
        )
        assertTrue(errorId > 0L)

        repo.saveHandover(
            HandoverEntity(
                title = "Spring Portal Handover",
                sourceBatch = "2022-2026",
                destinationBatch = "2023-2027",
                department = "CSE",
                attachedProjectId = projectId,
                attachedProjectTitle = "Database Integration Portal",
                documentationSummary = "HikariCP guide",
                lessonsLearned = "Never leak connections",
                status = TransferStatus.IN_PROGRESS.name,
                createdBy = "Aarav Sharma"
            ),
            actorName = "Aarav Sharma",
            actorRole = "Student"
        )

        val results = search.search("Hikari", SearchCategory.ALL)
        assertEquals(5, results.size)
        assertTrue(results.any { it.category == SearchCategory.PROJECTS })
        assertTrue(results.any { it.category == SearchCategory.ERRORS })
        assertTrue(results.any { it.category == SearchCategory.SOLUTIONS })
        assertTrue(results.any { it.category == SearchCategory.LAB_DOCS })

        val graph = repo.knowledgeGraph.first()
        assertTrue(graph.nodes.any { it.id == "lang_java" })
        assertTrue(graph.edges.any { it.fromId == "lang_java" && it.toId == "tech_spring" })
        assertTrue(graph.edges.any { it.fromId == "err_sql_conn" && it.toId == "sol_sql_conn" })
        assertEquals(3, activityDao.countActivities())
    }
}
