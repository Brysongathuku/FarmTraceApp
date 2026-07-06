// ui/clerk/ClerkViewModel.kt
package com.farmtrace.app.ui.clerk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmtrace.app.data.model.FarmerResponse
import com.farmtrace.app.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

// NOTE: getFarmerDetail(), getApprovedFarmers(), recordCollection(), and
// getCollectionHistory() were removed — no matching backend controller
// exists yet (confirmed: ClerkController only has pending/all/approve/reject,
// FarmerController only has profile/notification-acknowledge). Re-add these
// once the backend supports them. Approve/reject now happens directly from
// the farmer list (no detail screen) per your earlier decision.
class ClerkViewModel : ViewModel() {

    // ── Pending farmers list ─────────────────────────────────────────────────
    private val _pendingFarmers = MutableStateFlow<UiState<List<FarmerResponse>>>(UiState.Idle)
    val pendingFarmers: StateFlow<UiState<List<FarmerResponse>>> = _pendingFarmers.asStateFlow()

    fun loadPendingFarmers() {
        _pendingFarmers.value = UiState.Loading
        viewModelScope.launch {
            try {
                val res = RetrofitClient.apiService.getPendingFarmers()
                if (res.isSuccessful) {
                    _pendingFarmers.value = UiState.Success(res.body() ?: emptyList())
                } else {
                    _pendingFarmers.value = UiState.Error("Could not load pending farmers")
                }
            } catch (e: Exception) {
                _pendingFarmers.value = UiState.Error("No internet connection")
            }
        }
    }

    // ── All farmers list ──────────────────────────────────────────────────────
    private val _allFarmers = MutableStateFlow<UiState<List<FarmerResponse>>>(UiState.Idle)
    val allFarmers: StateFlow<UiState<List<FarmerResponse>>> = _allFarmers.asStateFlow()

    fun loadAllFarmers() {
        _allFarmers.value = UiState.Loading
        viewModelScope.launch {
            try {
                val res = RetrofitClient.apiService.getAllFarmers()
                if (res.isSuccessful) {
                    _allFarmers.value = UiState.Success(res.body() ?: emptyList())
                } else {
                    _allFarmers.value = UiState.Error("Could not load farmers")
                }
            } catch (e: Exception) {
                _allFarmers.value = UiState.Error("No internet connection")
            }
        }
    }

    // ── Approve / Reject ──────────────────────────────────────────────────────
    // After a successful approve/reject, callers should re-call
    // loadPendingFarmers() / loadAllFarmers() to refresh the list — this
    // ViewModel doesn't auto-refresh, to keep the action state isolated
    // and let the screen decide which list(s) to reload.
    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    fun approveFarmer(farmerId: String) {
        _actionState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val res = RetrofitClient.apiService.approveFarmer(farmerId)
                if (res.isSuccessful) {
                    _actionState.value = UiState.Success("Farmer approved")
                } else {
                    _actionState.value = UiState.Error("Failed to approve farmer")
                }
            } catch (e: Exception) {
                _actionState.value = UiState.Error("No internet connection")
            }
        }
    }

    // Backend takes reason as a query param (@RequestParam), not a JSON body.
    fun rejectFarmer(farmerId: String, reason: String) {
        _actionState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val res = RetrofitClient.apiService.rejectFarmer(farmerId, reason)
                if (res.isSuccessful) {
                    _actionState.value = UiState.Success("Farmer rejected")
                } else {
                    _actionState.value = UiState.Error("Failed to reject farmer")
                }
            } catch (e: Exception) {
                _actionState.value = UiState.Error("No internet connection")
            }
        }
    }

    fun resetActionState() { _actionState.value = UiState.Idle }
}