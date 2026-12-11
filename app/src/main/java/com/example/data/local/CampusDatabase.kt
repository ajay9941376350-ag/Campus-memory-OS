package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.TransferStatus
import com.example.model.UserRole
import com.example.model.VerificationStatus

@Database(
    entities = [
        UserEntity::class,
        ProjectEntity::class,
        ErrorEntryEntity::class,
        HandoverEntity::class,
        ActivityEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CampusDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun projectDao(): ProjectDao
    abstract fun errorEntryDao(): ErrorEntryDao
    abstract fun handoverDao(): HandoverDao
    abstract fun activityDao(): ActivityDao

    companion object {
        @Volatile
        private var INSTANCE: CampusDatabase? = null

        fun getInstance(context: Context): CampusDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CampusDatabase::class.java,
                    "campus_memory_os.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object InitialSeedData {
    suspend fun ensureSeeded(database: CampusDatabase) {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L

        if (database.userDao().countUsers() == 0) {
            database.userDao().insertUsers(
                listOf(
                    UserEntity(
                        fullName = "Aarav Sharma",
                        email = "aarav.student@campus.edu",
                        password = "demo123",
                        role = UserRole.STUDENT.name,
                        department = "CSE",
                        academicBatch = "2022-2026",
                        isDemoAccount = true,
                        createdAt = now - 72 * hour
                    ),
                    UserEntity(
                        fullName = "Dr. Meera Nair",
                        email = "meera.faculty@campus.edu",
                        password = "demo123",
                        role = UserRole.FACULTY.name,
                        department = "CSE",
                        academicBatch = "Faculty / Staff",
                        isDemoAccount = true,
                        createdAt = now - 96 * hour
                    ),
                    UserEntity(
                        fullName = "Prof. Rajesh Kulkarni",
                        email = "rajesh.hod@campus.edu",
                        password = "demo123",
                        role = UserRole.HOD.name,
                        department = "CSE",
                        academicBatch = "Faculty / Staff",
                        isDemoAccount = true,
                        createdAt = now - 120 * hour
                    ),
                    UserEntity(
                        fullName = "Neha Verma",
                        email = "neha.admin@campus.edu",
                        password = "demo123",
                        role = UserRole.ADMIN.name,
                        department = "IT",
                        academicBatch = "Faculty / Staff",
                        isDemoAccount = true,
                        createdAt = now - 140 * hour
                    )
                )
            )
        }

        if (database.projectDao().countProjects() == 0) {
            database.projectDao().insertProjects(
                listOf(
                    ProjectEntity(
                        title = "Database Integration & Attendance Portal",
                        description = "Enterprise campus attendance and lab allocation platform built for multi-department academic scheduling.",
                        department = "CSE",
                        academicYear = "2025-2026",
                        technologyStack = "Java, Spring Boot, PostgreSQL, REST API",
                        problemStatement = "Previous department portals suffered from connection pool exhaustion during peak exam registration windows.",
                        solution = "Configured HikariCP bounded connection pooling, parameterized JPA queries, and read-replica routing with health checks.",
                        githubUrl = "https://github.com/campus-labs/spring-attendance-portal",
                        documentation = "Lab Architecture Guide v2.4:\n1. Configure SPRING_DATASOURCE_URL with sslmode=require.\n2. Set hikari.maximum-pool-size=15 for campus lab server.\n3. Run Flyway migrations before starting application container.",
                        createdBy = "Aarav Sharma (Batch 2022-2026)",
                        verificationStatus = VerificationStatus.VERIFIED.name,
                        updatedAt = now - 6 * hour
                    ),
                    ProjectEntity(
                        title = "Smart Lab Equipment Telemetry",
                        description = "Android companion app for monitoring IoT microcontroller lab benches and reserving hardware kits.",
                        department = "ECE",
                        academicYear = "2025-2026",
                        technologyStack = "Kotlin, Android, Jetpack Compose, Room, Gradle",
                        problemStatement = "Students lost hardware checkout logs between semester shifts, leading to missing oscilloscope probes and calibration drift.",
                        solution = "Built an offline-first Android inventory and bench diagnostic logger with QR asset tags and semester handover exports.",
                        githubUrl = "https://github.com/campus-labs/ece-bench-telemetry",
                        documentation = "Build & Setup Notes:\n- Uses AGP 9.x with KSP for Room persistence.\n- Keep minSdk 24 and Java 11 toolchain compatibility.\n- Refer to Error KB for Gradle JVM heap configuration.",
                        createdBy = "Riya Deshmukh (Batch 2022-2026)",
                        verificationStatus = VerificationStatus.VERIFIED.name,
                        updatedAt = now - 14 * hour
                    ),
                    ProjectEntity(
                        title = "Campus Energy Anomaly Classifier",
                        description = "Time-series machine learning pipeline detecting HVAC and server-room power anomalies across hostel blocks.",
                        department = "AI & DS",
                        academicYear = "2024-2025",
                        technologyStack = "Python, FastAPI, Scikit-Learn, Pandas, SQL",
                        problemStatement = "Raw smart-meter CSV feeds contained timestamp gaps and caused training scripts to fail across virtual environments.",
                        solution = "Standardized Poetry/venv dependency locking, forward-fill resampling, and modular feature extraction packages.",
                        githubUrl = "https://github.com/campus-labs/energy-anomaly-ml",
                        documentation = "Python Environment Protocol:\n- Always activate .venv before running uvicorn app.main:app.\n- Export PYTHONPATH=. when invoking CLI scripts from repo root.",
                        createdBy = "Karthik Iyer (Batch 2021-2025)",
                        verificationStatus = VerificationStatus.VERIFIED.name,
                        updatedAt = now - 24 * hour
                    ),
                    ProjectEntity(
                        title = "Multi-Branch Capstone CI Pipeline",
                        description = "Automated Git branching model and pre-merge test harness for 4-member student capstone teams.",
                        department = "IT",
                        academicYear = "2025-2026",
                        technologyStack = "Git, GitHub Actions, Docker, TypeScript",
                        problemStatement = "Student teams repeatedly overwrote shared configuration files during sprint deadlines due to unstructured force-pushes.",
                        solution = "Enforced protected main branch rules, rebase-before-PR checklist, and automated merge conflict resolution guidelines.",
                        githubUrl = "https://github.com/campus-labs/capstone-git-workflow",
                        documentation = "Git Team Handover Playbook:\n- Never commit local IDE metadata.\n- Run git fetch origin && git rebase origin/main before opening PR.",
                        createdBy = "Ananya Menon (Batch 2023-2027)",
                        verificationStatus = VerificationStatus.PENDING_REVIEW.name,
                        updatedAt = now - 36 * hour
                    )
                )
            )
        }

        if (database.errorEntryDao().countErrors() == 0) {
            database.errorEntryDao().insertErrors(
                listOf(
                    ErrorEntryEntity(
                        title = "Java NullPointerException",
                        programmingLanguage = "Java",
                        frameworkContext = "Spring Boot / Service Layer",
                        symptom = "java.lang.NullPointerException: Cannot invoke \"StudentRepo.findByRoll(String)\" because \"this.repo\" is null",
                        rootCause = "Service class was instantiated manually with `new AttendanceService()` instead of constructor injection by Spring IoC container, leaving @Autowired fields uninitialized.",
                        verifiedSolution = "1. Replace field injection with constructor injection (`private final StudentRepo repo;`).\n2. Annotate the service with `@Service` and inject it into the controller rather than using `new`.\n3. Add `Objects.requireNonNull` guards for defensive checks.",
                        verificationStatus = VerificationStatus.VERIFIED.name,
                        helpfulCount = 28,
                        createdBy = "Dr. Meera Nair",
                        updatedAt = now - 4 * hour
                    ),
                    ErrorEntryEntity(
                        title = "Python ModuleNotFoundError",
                        programmingLanguage = "Python",
                        frameworkContext = "FastAPI / Virtual Environment",
                        symptom = "ModuleNotFoundError: No module named 'src.features' or 'fastapi'",
                        rootCause = "Script executed outside the project's active virtual environment or without the repository root on PYTHONPATH.",
                        verifiedSolution = "1. Activate the project venv: `source .venv/bin/activate`.\n2. Install locked packages: `pip install -r requirements.txt`.\n3. Run modules from repo root using `python -m src.main` so relative package imports resolve cleanly.",
                        verificationStatus = VerificationStatus.VERIFIED.name,
                        helpfulCount = 22,
                        createdBy = "Karthik Iyer",
                        updatedAt = now - 10 * hour
                    ),
                    ErrorEntryEntity(
                        title = "SQL Connection Error",
                        programmingLanguage = "SQL",
                        frameworkContext = "Spring Boot / PostgreSQL / HikariCP",
                        symptom = "org.postgresql.util.PSQLException: Connection to localhost:5432 refused / HikariPool-1 - Connection is not available",
                        rootCause = "Database service is stopped, port 5432 is blocked, or Hikari connection pool leaks unclosed manual JDBC connections under concurrent requests.",
                        verifiedSolution = "1. Verify PostgreSQL service is listening (`pg_isready -h localhost -p 5432`).\n2. Use try-with-resources for manual JDBC `Connection` objects or Spring `@Transactional`.\n3. Set `spring.datasource.hikari.maximum-pool-size=15` and `connection-timeout=20000`.",
                        verificationStatus = VerificationStatus.VERIFIED.name,
                        helpfulCount = 34,
                        createdBy = "Aarav Sharma",
                        updatedAt = now - 2 * hour
                    ),
                    ErrorEntryEntity(
                        title = "Git Merge Conflict",
                        programmingLanguage = "Git",
                        frameworkContext = "Git CLI / Multi-Student Repo",
                        symptom = "CONFLICT (content): Merge conflict in build.gradle.kts / Automatic merge failed; fix conflicts and then commit the result.",
                        rootCause = "Two branches modified overlapping dependency blocks or manifest lines without syncing against `origin/main` first.",
                        verifiedSolution = "1. Run `git status` to list unmerged paths.\n2. Open conflicted files, inspect `<<<<<<< HEAD` vs `=======` markers, and retain both required changes.\n3. Run build verification (`./gradlew assembleDebug`), then `git add <file>` and `git commit`.",
                        verificationStatus = VerificationStatus.VERIFIED.name,
                        helpfulCount = 19,
                        createdBy = "Ananya Menon",
                        updatedAt = now - 18 * hour
                    ),
                    ErrorEntryEntity(
                        title = "Android Gradle Build Error",
                        programmingLanguage = "Kotlin",
                        frameworkContext = "Android / Gradle / KSP / Compose",
                        symptom = "Execution failed for task ':app:kspDebugKotlin' or Metaspace / Incompatible KSP version with Kotlin compiler",
                        rootCause = "KSP plugin version mismatch with the Kotlin Gradle plugin version, or insufficient Gradle daemon JVM heap in `gradle.properties`.",
                        verifiedSolution = "1. Align `googleDevtoolsKsp` in `libs.versions.toml` with the exact Kotlin version.\n2. Ensure `org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8` is set.\n3. Replace deprecated `kapt` processors with `ksp(...)`.",
                        verificationStatus = VerificationStatus.VERIFIED.name,
                        helpfulCount = 31,
                        createdBy = "Riya Deshmukh",
                        updatedAt = now - 8 * hour
                    ),
                    ErrorEntryEntity(
                        title = "Compose Recomposition State Loss",
                        programmingLanguage = "Kotlin",
                        frameworkContext = "Jetpack Compose / ViewModel",
                        symptom = "Form input resets when rotating device or navigating back from detail screen",
                        rootCause = "Mutable UI state was stored in plain `remember { mutableStateOf(...) }` inside a composable instead of `StateFlow` in a `ViewModel` or `rememberSaveable`.",
                        verifiedSolution = "1. Move durable screen form/filter state into the `ViewModel` using `MutableStateFlow`.\n2. Collect safely with `collectAsStateWithLifecycle()`.",
                        verificationStatus = VerificationStatus.PENDING_REVIEW.name,
                        helpfulCount = 9,
                        createdBy = "Aarav Sharma",
                        updatedAt = now - 1 * hour
                    )
                )
            )
        }

        if (database.handoverDao().countHandovers() == 0) {
            database.handoverDao().insertHandovers(
                listOf(
                    HandoverEntity(
                        title = "Spring Attendance Portal – Lab Architecture Handover",
                        sourceBatch = "2022-2026",
                        destinationBatch = "2023-2027",
                        department = "CSE",
                        attachedProjectId = 1L,
                        attachedProjectTitle = "Database Integration & Attendance Portal",
                        documentationSummary = "Includes PostgreSQL schema ER diagram, HikariCP pool sizing guide, Flyway migration scripts, and campus reverse-proxy SSL setup.",
                        lessonsLearned = "• Never expose raw JDBC connections outside service transactions.\n• Always benchmark SQL queries with EXPLAIN ANALYZE before exam week.\n• Keep staging credentials separate from campus production env.",
                        status = TransferStatus.VERIFIED_BY_HOD.name,
                        createdBy = "Aarav Sharma",
                        createdAt = now - 12 * hour
                    ),
                    HandoverEntity(
                        title = "Energy Anomaly ML Pipeline – Data & Venv Transfer",
                        sourceBatch = "2021-2025",
                        destinationBatch = "2022-2026",
                        department = "AI & DS",
                        attachedProjectId = 3L,
                        attachedProjectTitle = "Campus Energy Anomaly Classifier",
                        documentationSummary = "Covers meter sensor CSV ingestion, missing-interval interpolation scripts, FastAPI deployment Dockerfile, and model evaluation baseline.",
                        lessonsLearned = "• Pin exact pandas and scikit-learn versions to avoid pickle deserialization breaks.\n• Validate timezone offsets on meter exports before training.",
                        status = TransferStatus.COMPLETED.name,
                        createdBy = "Karthik Iyer",
                        createdAt = now - 30 * hour
                    )
                )
            )
        }

        if (database.activityDao().countActivities() == 0) {
            database.activityDao().insertActivities(
                listOf(
                    ActivityEntity(
                        title = "Verified SQL Connection Error Fix",
                        description = "HikariCP pool sizing and try-with-resources solution verified for CSE labs.",
                        category = "ERROR",
                        actorName = "Dr. Meera Nair",
                        actorRole = UserRole.FACULTY.displayName,
                        timestamp = now - 2 * hour
                    ),
                    ActivityEntity(
                        title = "Batch Handover Certified by HOD",
                        description = "Batch 2022-2026 → 2023-2027 transfer for Database Integration Portal approved.",
                        category = "TRANSFER",
                        actorName = "Prof. Rajesh Kulkarni",
                        actorRole = UserRole.HOD.displayName,
                        timestamp = now - 5 * hour
                    ),
                    ActivityEntity(
                        title = "Project Saved to Memory Vault",
                        description = "Smart Lab Equipment Telemetry archived with Kotlin/Room build documentation.",
                        category = "PROJECT",
                        actorName = "Riya Deshmukh",
                        actorRole = UserRole.STUDENT.displayName,
                        timestamp = now - 9 * hour
                    ),
                    ActivityEntity(
                        title = "New Error Logged for Review",
                        description = "Compose Recomposition State Loss submitted for Faculty verification.",
                        category = "ERROR",
                        actorName = "Aarav Sharma",
                        actorRole = UserRole.STUDENT.displayName,
                        timestamp = now - 15 * hour
                    )
                )
            )
        }
    }
}
