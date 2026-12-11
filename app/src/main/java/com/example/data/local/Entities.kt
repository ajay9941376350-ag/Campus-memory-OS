package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val password: String,
    val role: String,
    val department: String,
    val academicBatch: String,
    val isDemoAccount: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val department: String,
    val academicYear: String,
    val technologyStack: String,
    val problemStatement: String,
    val solution: String,
    val githubUrl: String,
    val documentation: String,
    val createdBy: String,
    val verificationStatus: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "error_entries")
data class ErrorEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val programmingLanguage: String,
    val frameworkContext: String,
    val symptom: String,
    val rootCause: String,
    val verifiedSolution: String,
    val verificationStatus: String,
    val helpfulCount: Int = 0,
    val markedHelpfulByUser: Boolean = false,
    val createdBy: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "handovers")
data class HandoverEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val sourceBatch: String,
    val destinationBatch: String,
    val department: String,
    val attachedProjectId: Long? = null,
    val attachedProjectTitle: String,
    val documentationSummary: String,
    val lessonsLearned: String,
    val status: String,
    val createdBy: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: String,
    val actorName: String,
    val actorRole: String,
    val timestamp: Long = System.currentTimeMillis()
)
