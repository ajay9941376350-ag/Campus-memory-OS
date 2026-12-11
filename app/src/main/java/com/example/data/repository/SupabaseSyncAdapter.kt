package com.example.data.repository

/**
 * Architectural boundary prepared for future Supabase integration
 * (PostgreSQL + GoTrue Auth + PostgREST sync).
 * In the current local-first demo, LocalRoomSyncAdapter operates offline-only.
 */
sealed interface SyncBackendState {
    data object LocalOnlyMode : SyncBackendState
    data class SupabaseConfigured(val projectUrl: String) : SyncBackendState
}

interface RemoteKnowledgeSyncAdapter {
    val backendState: SyncBackendState
    suspend fun pushPendingChanges(): Result<Int>
    suspend fun pullLatestRecords(): Result<Int>
}

class LocalOnlySyncAdapter : RemoteKnowledgeSyncAdapter {
    override val backendState: SyncBackendState = SyncBackendState.LocalOnlyMode

    override suspend fun pushPendingChanges(): Result<Int> = Result.success(0)

    override suspend fun pullLatestRecords(): Result<Int> = Result.success(0)
}
