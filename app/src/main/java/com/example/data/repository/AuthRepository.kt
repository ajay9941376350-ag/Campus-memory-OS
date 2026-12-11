package com.example.data.repository

import com.example.data.local.ActivityDao
import com.example.data.local.ActivityEntity
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.data.local.UserPreferencesRepository
import com.example.model.UserRole
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

sealed interface AuthResult {
    data class Success(val user: UserEntity) : AuthResult
    data class Error(val message: String) : AuthResult
}

interface AuthRepository {
    val currentUser: Flow<UserEntity?>
    val allUsers: Flow<List<UserEntity>>
    suspend fun login(email: String, password: String): AuthResult
    suspend fun register(
        fullName: String,
        email: String,
        password: String,
        role: UserRole,
        department: String,
        academicBatch: String
    ): AuthResult
    suspend fun signInAsDemoRole(role: UserRole): AuthResult
    suspend fun logout()
}

class LocalAuthRepository(
    private val userDao: UserDao,
    private val activityDao: ActivityDao,
    private val prefs: UserPreferencesRepository
) : AuthRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val currentUser: Flow<UserEntity?> = prefs.loggedInUserId.flatMapLatest { userId ->
        if (userId == null) flowOf(null) else userDao.observeUserById(userId)
    }

    override val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()

    override suspend fun login(email: String, password: String): AuthResult {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return AuthResult.Error("Please enter both institutional email and password.")
        }
        val user = userDao.getUserByEmail(cleanEmail)
            ?: return AuthResult.Error("No local demo account found for $cleanEmail.")
        if (user.password != password) {
            return AuthResult.Error("Incorrect password for this local demo account.")
        }
        prefs.setLoggedInUserId(user.id)
        return AuthResult.Success(user)
    }

    override suspend fun register(
        fullName: String,
        email: String,
        password: String,
        role: UserRole,
        department: String,
        academicBatch: String
    ): AuthResult {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim()
        if (cleanName.length < 2) {
            return AuthResult.Error("Please enter your full name.")
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return AuthResult.Error("Please enter a valid institutional email address.")
        }
        if (password.length < 4) {
            return AuthResult.Error("Password must be at least 4 characters.")
        }
        val existing = userDao.getUserByEmail(cleanEmail)
        if (existing != null) {
            return AuthResult.Error("An account with this email already exists locally.")
        }
        val newUser = UserEntity(
            fullName = cleanName,
            email = cleanEmail,
            password = password,
            role = role.name,
            department = department,
            academicBatch = academicBatch,
            isDemoAccount = false
        )
        val newId = userDao.insertUser(newUser)
        val savedUser = userDao.getUserById(newId) ?: newUser.copy(id = newId)
        prefs.setLoggedInUserId(savedUser.id)
        activityDao.insertActivity(
            ActivityEntity(
                title = "New Member Registered",
                description = "${savedUser.fullName} joined $department as ${role.displayName}.",
                category = "AUTH",
                actorName = savedUser.fullName,
                actorRole = role.displayName
            )
        )
        return AuthResult.Success(savedUser)
    }

    override suspend fun signInAsDemoRole(role: UserRole): AuthResult {
        val targetEmail = when (role) {
            UserRole.STUDENT -> "aarav.student@campus.edu"
            UserRole.FACULTY -> "meera.faculty@campus.edu"
            UserRole.HOD -> "rajesh.hod@campus.edu"
            UserRole.ADMIN -> "neha.admin@campus.edu"
        }
        val demoUser = userDao.getUserByEmail(targetEmail)
            ?: return AuthResult.Error("Demo profile for ${role.displayName} is not initialized yet.")
        prefs.setLoggedInUserId(demoUser.id)
        return AuthResult.Success(demoUser)
    }

    override suspend fun logout() {
        prefs.setLoggedInUserId(null)
    }
}
