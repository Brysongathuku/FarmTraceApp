// data/network/ApiService.kt
package com.farmtrace.app.data.network

import com.farmtrace.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ── Auth (AuthController.java) ──────────────────────────────────────────

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @GET("api/auth/verify-email")
    suspend fun verifyEmail(@Query("token") token: String): Response<ApiResponse>

    @POST("api/auth/change-password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<ApiResponse>

    // ── Cooperatives (CooperativeController.java) ───────────────────────────
    // GET is public — no auth required, matches backend (no @PreAuthorize on it).

    @GET("api/cooperatives")
    suspend fun getCooperatives(): Response<List<Cooperative>>

    // ── Farmer (FarmerController.java) ──────────────────────────────────────
    // Both require role FARMER. farmerId comes from the JWT via
    // @AuthenticationPrincipal on the backend — do NOT pass an id manually.

    @GET("api/farmer/profile")
    suspend fun getFarmerProfile(): Response<FarmerResponse>

    @PATCH("api/farmer/notification/acknowledge")
    suspend fun acknowledgeNotification(): Response<ApiResponse>

    // ── Clerk (ClerkController.java) ────────────────────────────────────────
    // All require role CLERK.

    @GET("api/clerk/farmers/pending")
    suspend fun getPendingFarmers(): Response<List<FarmerResponse>>

    @GET("api/clerk/farmers")
    suspend fun getAllFarmers(): Response<List<FarmerResponse>>

    @PATCH("api/clerk/farmers/{id}/approve")
    suspend fun approveFarmer(@Path("id") id: String): Response<ApiResponse>

    // Backend takes reason as a @RequestParam (query string), NOT a JSON body.
    @PATCH("api/clerk/farmers/{id}/reject")
    suspend fun rejectFarmer(
        @Path("id") id: String,
        @Query("reason") reason: String
    ): Response<ApiResponse>

    // ═════════════════════════════════════════════════════════════════════
    // SHELVED — no matching backend controller exists yet. Re-add once you
    // paste the corresponding Spring controller (CollectionController, an
    // extended ClerkController with /farmers/{id} and /farmers/approved,
    // or an extended FarmerController with /deliveries).
    // ═════════════════════════════════════════════════════════════════════

    // @GET("api/clerk/farmers/{id}")
    // suspend fun getFarmerDetail(@Path("id") id: String): Response<FarmerDetail>

    // @GET("api/clerk/farmers/approved")
    // suspend fun getApprovedFarmers(): Response<List<FarmerResponse>>

    // @POST("api/clerk/collections")
    // suspend fun recordCollection(@Body body: CollectionRequest): Response<ApiResponse>

    // @GET("api/clerk/collections")
    // suspend fun getCollectionHistory(): Response<List<CollectionRecord>>

    // @GET("api/farmer/deliveries")
    // suspend fun getMyDeliveries(): Response<List<MyDeliveryRecord>>
}