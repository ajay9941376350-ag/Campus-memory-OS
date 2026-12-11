package com.example.data.repository

import android.content.Context
import com.example.data.local.CampusDatabase
import com.example.data.local.InitialSeedData
import com.example.data.local.UserPreferencesRepository
import com.example.model.KnowledgeSearchProvider

class AppContainer(context: Context) {
    private val database = CampusDatabase.getInstance(context)
    val preferencesRepository = UserPreferencesRepository(context)
    val syncAdapter: RemoteKnowledgeSyncAdapter = LocalOnlySyncAdapter()

    val authRepository: AuthRepository = LocalAuthRepository(
        userDao = database.userDao(),
        activityDao = database.activityDao(),
        prefs = preferencesRepository
    )

    val knowledgeRepository: KnowledgeRepository = LocalKnowledgeRepository(
        projectDao = database.projectDao(),
        errorEntryDao = database.errorEntryDao(),
        handoverDao = database.handoverDao(),
        activityDao = database.activityDao()
    )

    val searchProvider: KnowledgeSearchProvider = LocalKeywordSearchEngine(
        projectDao = database.projectDao(),
        errorEntryDao = database.errorEntryDao(),
        handoverDao = database.handoverDao()
    )

    suspend fun initializeDatabase() {
        InitialSeedData.ensureSeeded(database)
    }
}
