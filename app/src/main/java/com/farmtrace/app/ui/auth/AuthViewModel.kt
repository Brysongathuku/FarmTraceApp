// ui/auth/AuthViewModel.kt
package com.farmtrace.app.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.farmtrace.app.data.datastore.SessionManager
import com.farmtrace.app.data.model.FarmerResponse
import com.farmtrace.app.data.model.LoginRequest
import com.farmtrace.app.data.model.RegisterRequest
import com.farmtrace.app.data.network.RetrofitClient
import com.farmtrace.app.ui.clerk.UiState
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ── UI States ─────────────────────────────────────────────────────────────────
sealed class AuthState {
    object Idle    : AuthState()
    object Loading : AuthState()
    // status is nullable: backend's AuthResponse.status is null for CLERK/ADMIN.
    data class Success(val role: String, val status: String?) : AuthState()
    data class Error(val message: String) : AuthState()
}

// ── Register form data (held across 2 steps) ──────────────────────────────────
// NOTE: farmName and profile/farm photos were dropped — the backend's
// RegisterRequest has no fields for them. If you add backend support later,
// re-add the fields here and wire them into submitRegistration() below.
data class RegisterForm(
    // Step 1
    val fullName: String    = "",
    val nationalId: String  = "",
    val email: String       = "",
    val password: String    = "",
    val phone: String       = "",
    // Step 2
    val farmSize: String    = "",
    val cropType: String    = "",
    val county: String      = "",
    val location: String    = "",
    val cooperative: String = "",
    val cooperativeId: String = "",
    val gpsLat: Double      = 0.0,
    val gpsLng: Double      = 0.0
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    val session = SessionManager(application)

    // ── Login ─────────────────────────────────────────────────────────────────
    private val _loginState = MutableStateFlow<AuthState>(AuthState.Idle)
    val loginState: StateFlow<AuthState> = _loginState.asStateFlow()

    fun login(email: String, password: String) {
        _loginState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.login(
                    LoginRequest(email.trim(), password)
                )
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        RetrofitClient.setToken(body.token)
                        session.saveSession(
                            token               = body.token,
                            role                = body.role,
                            status              = body.status,
                            forcePasswordChange = body.forcePasswordChange,
                            hasNotification     = body.hasUnreadNotification
                        )
                        _loginState.value = AuthState.Success(body.role, body.status)
                    } else {
                        _loginState.value = AuthState.Error("Empty response from server")
                    }
                } else {
                    _loginState.value = AuthState.Error("Invalid email or password")
                }
            } catch (e: Exception) {
                _loginState.value = AuthState.Error("No internet connection")
            }
        }
    }

    fun resetLoginState() { _loginState.value = AuthState.Idle }

    // ── Register ──────────────────────────────────────────────────────────────
    private val _registerForm = MutableStateFlow(RegisterForm())
    val registerForm: StateFlow<RegisterForm> = _registerForm.asStateFlow()

    fun updateForm(update: RegisterForm.() -> RegisterForm) {
        _registerForm.value = _registerForm.value.update()
    }

    private val _registerState = MutableStateFlow<AuthState>(AuthState.Idle)
    val registerState: StateFlow<AuthState> = _registerState.asStateFlow()

    fun submitRegistration() {
        _registerState.value = AuthState.Loading
        val form = _registerForm.value
        viewModelScope.launch {
            try {
                val request = RegisterRequest(
                    fullName      = form.fullName,
                    nationalId    = form.nationalId,
                    email         = form.email,
                    password      = form.password,
                    phone         = form.phone,
                    farmSizeAcres = form.farmSize.toDoubleOrNull() ?: 0.0,
                    cropType      = form.cropType.uppercase(),  // must match backend enum, e.g. "COFFEE"
                    county        = form.county,
                    location      = form.location,
                    cooperativeId = form.cooperativeId,
                    gpsLatitude   = form.gpsLat,
                    gpsLongitude  = form.gpsLng
                )

                val response = RetrofitClient.apiService.register(request)
                if (response.isSuccessful) {
                    // Backend's register() doesn't return a token/role — it just
                    // confirms submission. Success here just means "go log in".
                    _registerState.value = AuthState.Success("FARMER", null)
                } else {
                    val msg = when (response.code()) {
                        409  -> "Email or National ID already registered"
                        400  -> "Please check all fields"
                        else -> "Registration failed. Try again."
                    }
                    _registerState.value = AuthState.Error(msg)
                }
            } catch (e: Exception) {
                _registerState.value = AuthState.Error("No internet connection")
            }
        }
    }

    fun resetRegisterState() { _registerState.value = AuthState.Idle }

    // ── Farmer profile (for farmer dashboard) ───────────────────────────────
    // Wraps GET /api/farmer/profile, which returns the same FarmerResponse
    // shape used by the clerk endpoints. Used to replace hardcoded placeholder
    // data ("John Kamau" etc.) in DashboardScreen with the real logged-in
    // farmer's details.
    private val _farmerProfile = MutableStateFlow<UiState<FarmerResponse>>(UiState.Idle)
    val farmerProfile: StateFlow<UiState<FarmerResponse>> = _farmerProfile.asStateFlow()

    fun loadFarmerProfile() {
        _farmerProfile.value = UiState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.getFarmerProfile()
                if (response.isSuccessful && response.body() != null) {
                    val profile = response.body()!!
                    _farmerProfile.value = UiState.Success(profile)
                    // Keep the session's cached status in sync with the
                    // latest server value, in case it changed since login
                    // (e.g. clerk approved/rejected while farmer was logged in).
                    session.updateStatus(profile.status)
                } else {
                    _farmerProfile.value = UiState.Error("Could not load profile")
                }
            } catch (e: Exception) {
                _farmerProfile.value = UiState.Error("No internet connection")
            }
        }
    }

    // ── Logout ────────────────────────────────────────────────────────────────
    fun logout() {
        viewModelScope.launch {
            session.clearSession()
            RetrofitClient.setToken(null)
        }
    }
}