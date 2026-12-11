package com.example.model

enum class UserRole(
    val displayName: String,
    val badgeLabel: String,
    val description: String,
    val canVerifyKnowledge: Boolean,
    val canApproveTransfer: Boolean,
    val canDeleteAnyRecord: Boolean
) {
    STUDENT(
        displayName = "Student",
        badgeLabel = "Student",
        description = "Submit capstone projects, log technical errors, explore the knowledge graph, and prepare batch handovers.",
        canVerifyKnowledge = false,
        canApproveTransfer = false,
        canDeleteAnyRecord = false
    ),
    FACULTY(
        displayName = "Faculty",
        badgeLabel = "Faculty",
        description = "Review student submissions, verify technical solutions, mentor lab documentation, and audit handovers.",
        canVerifyKnowledge = true,
        canApproveTransfer = false,
        canDeleteAnyRecord = false
    ),
    HOD(
        displayName = "HOD",
        badgeLabel = "Head of Dept",
        description = "Approve cross-batch knowledge transfers, oversee department archives, and certify institutional memory.",
        canVerifyKnowledge = true,
        canApproveTransfer = true,
        canDeleteAnyRecord = true
    ),
    ADMIN(
        displayName = "Admin",
        badgeLabel = "Platform Admin",
        description = "Manage institutional governance, audit all departments, verify records, and configure platform transfer policies.",
        canVerifyKnowledge = true,
        canApproveTransfer = true,
        canDeleteAnyRecord = true
    );

    companion object {
        fun fromString(value: String): UserRole =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: STUDENT
    }
}

enum class VerificationStatus(val label: String) {
    VERIFIED("Verified"),
    PENDING_REVIEW("Pending Review"),
    NEEDS_REVISION("Needs Revision");

    companion object {
        fun fromString(value: String): VerificationStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true) }
                ?: PENDING_REVIEW
    }
}

enum class TransferStatus(val label: String) {
    SCHEDULED("Scheduled"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    VERIFIED_BY_HOD("Verified by HOD");

    companion object {
        fun fromString(value: String): TransferStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true) }
                ?: IN_PROGRESS
    }
}

object InstitutionalConstants {
    val departments = listOf("CSE", "IT", "ECE", "AI & DS", "MECH")
    val academicYears = listOf("2022-2023", "2023-2024", "2024-2025", "2025-2026")
    val batches = listOf("2021-2025", "2022-2026", "2023-2027", "2024-2028", "Faculty / Staff")
    val studentBatches = listOf("2021-2025", "2022-2026", "2023-2027", "2024-2028")
    val languages = listOf("Java", "Kotlin", "Python", "SQL", "Git", "TypeScript")
}
