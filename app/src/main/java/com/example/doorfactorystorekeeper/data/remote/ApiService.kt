package com.example.doorfactorystorekeeper.data.remote

import com.example.doorfactorystorekeeper.data.remote.dto.*
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.GET

interface ApiService {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("api/v1/inventory/sessions")
    suspend fun startSession(@Body request: StartSessionRequest): StartSessionResponse

    @POST("api/v1/inventory/sessions/{id}/sync")
    suspend fun syncCounts(
        @Path("id") sessionId: Int,
        @Body request: SyncRequest
    ): SyncResponse

    @GET("api/v1/inventory/sessions/active")
    suspend fun getActiveSession(): ActiveSessionResponse

    @GET("api/v1/inventory/sessions/{id}")
    suspend fun getSessionReport(@Path("id") sessionId: Int): InventoryReportResponse

    // Внутри interface ApiService
    @POST("api/v1/inventory/sessions/{id}/apply")
    suspend fun applyCorrections(
        @Path("id") sessionId: Int,
        @Body request: ApplyRequest
    ): ApplyResponse

    @GET("api/v1/inventory/sessions")
    suspend fun getHistory(): List<SessionHistoryDto>
}