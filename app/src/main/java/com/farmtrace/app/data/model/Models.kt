// data/model/Models.kt
package com.farmtrace.app.data.model

// ═══════════════════════════════════════════════════════════════════════════
// ACTIVE — these match real backend endpoints/controllers you've shown me.
// ═══════════════════════════════════════════════════════════════════════════

// ── Auth ──────────────────────────────────────────────────────────────────────

data class LoginRequest(
    val email: String,
    val password: String
)

// Matches com.farmtrace.dto.response.AuthResponse exactly.
// status is nullable: null for ADMIN/CLERK, populated (PENDING/APPROVED/REJECTED) for FARMER.
data class AuthResponse(
    val token: String,
    val role: String,
    val status: String?,
    val forcePasswordChange: Boolean,
    val hasUnreadNotification: Boolean
)

data class RegisterRequest(
    val fullName: String,
    val nationalId: String,
    val email: String,
    val password: String,
    val phone: String,
    val farmSizeAcres: Double,
    val cropType: String,       // must match backend CropType enum values exactly, e.g. "COFFEE"
    val county: String,
    val location: String,
    val cooperativeId: String,  // UUID as string
    val gpsLatitude: Double,
    val gpsLongitude: Double
)

data class ChangePasswordRequest(
    val oldPassword: String,
    val newPassword: String
    // NOTE: confirm these exact field names against ChangePasswordRequest.java —
    // not yet pasted, so verify before relying on this.
)

data class ApiResponse(val message: String)

// ── Cooperative ───────────────────────────────────────────────────────────────
// NOTE: fields unconfirmed — CooperativeResponse.java not yet shared.
// Update this once you paste it; placeholder based on what register needs (id, name).
data class Cooperative(
    val id: String,
    val name: String
)

// ── Farmer ────────────────────────────────────────────────────────────────────
// Matches com.farmtrace.dto.response.FarmerResponse exactly — confirmed via
// your successful Postman registration test. Used for BOTH:
//   - GET /api/farmer/profile          (farmer's own profile)
//   - GET /api/clerk/farmers/pending   (clerk's pending list)
//   - GET /api/clerk/farmers           (clerk's full list)
data class FarmerResponse(
    val farmerId: String,
    val userId: String,
    val fullName: String,
    val nationalId: String,
    val email: String,
    val phone: String,
    val farmSizeAcres: Double,
    val cropType: String,
    val county: String,
    val location: String,
    val gpsLatitude: Double,
    val gpsLongitude: Double,
    val status: String,         // PENDING | APPROVED | REJECTED
    val registeredAt: String
)

// ═══════════════════════════════════════════════════════════════════════════
// SHELVED — no matching backend controller/endpoint exists yet.
// Keeping these commented so your screen designs (FarmerDetailScreen,
// RecordCollectionScreen, CollectionHistoryScreen) aren't blocked forever —
// uncomment + fix once you paste the matching Spring controller.
// ═══════════════════════════════════════════════════════════════════════════

// data class FarmerDetail(...)          // needs GET /api/clerk/farmers/{id}
// data class FarmerSummary(...)         // replaced by FarmerResponse above — delete, don't revive
// data class RejectFarmerRequest(...)   // backend takes ?reason= as query param, NOT a JSON body
// data class CollectionRequest(...)     // needs a CollectionController
// data class CollectionRecord(...)      // needs a CollectionController
// data class FarmerProfile(...)         // replaced by FarmerResponse above — delete, don't revive
// data class MyDeliveryRecord(...)      // needs GET /api/farmer/deliveries