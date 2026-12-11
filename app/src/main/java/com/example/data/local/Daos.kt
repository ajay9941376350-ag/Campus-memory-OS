package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY id ASC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUserById(id: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int
}

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    suspend fun getAllProjectsOnce(): List<ProjectEntity>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    fun observeProjectById(id: Long): Flow<ProjectEntity?>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getProjectById(id: Long): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<ProjectEntity>)

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProjectById(id: Long)

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun countProjects(): Int
}

@Dao
interface ErrorEntryDao {
    @Query("SELECT * FROM error_entries ORDER BY helpfulCount DESC, updatedAt DESC")
    fun getAllErrors(): Flow<List<ErrorEntryEntity>>

    @Query("SELECT * FROM error_entries ORDER BY helpfulCount DESC, updatedAt DESC")
    suspend fun getAllErrorsOnce(): List<ErrorEntryEntity>

    @Query("SELECT * FROM error_entries WHERE id = :id LIMIT 1")
    fun observeErrorById(id: Long): Flow<ErrorEntryEntity?>

    @Query("SELECT * FROM error_entries WHERE id = :id LIMIT 1")
    suspend fun getErrorById(id: Long): ErrorEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertError(error: ErrorEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertErrors(errors: List<ErrorEntryEntity>)

    @Update
    suspend fun updateError(error: ErrorEntryEntity)

    @Delete
    suspend fun deleteError(error: ErrorEntryEntity)

    @Query("SELECT COUNT(*) FROM error_entries")
    suspend fun countErrors(): Int
}

@Dao
interface HandoverDao {
    @Query("SELECT * FROM handovers ORDER BY createdAt DESC")
    fun getAllHandovers(): Flow<List<HandoverEntity>>

    @Query("SELECT * FROM handovers ORDER BY createdAt DESC")
    suspend fun getAllHandoversOnce(): List<HandoverEntity>

    @Query("SELECT * FROM handovers WHERE id = :id LIMIT 1")
    fun observeHandoverById(id: Long): Flow<HandoverEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHandover(handover: HandoverEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHandovers(handovers: List<HandoverEntity>)

    @Update
    suspend fun updateHandover(handover: HandoverEntity)

    @Query("SELECT COUNT(*) FROM handovers")
    suspend fun countHandovers(): Int
}

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities ORDER BY timestamp DESC LIMIT 20")
    fun getRecentActivities(): Flow<List<ActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ActivityEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivities(activities: List<ActivityEntity>)

    @Query("SELECT COUNT(*) FROM activities")
    suspend fun countActivities(): Int
}
