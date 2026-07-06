// ui/clerk/FarmersListScreens.kt
package com.farmtrace.app.ui.clerk

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.farmtrace.app.data.model.FarmerResponse
import com.farmtrace.app.ui.components.EmptyState
import com.farmtrace.app.ui.components.ErrorState
import com.farmtrace.app.ui.components.LoadingState
import com.farmtrace.app.ui.theme.BgCard
import com.farmtrace.app.ui.theme.ErrorRed
import com.farmtrace.app.ui.theme.Green700
import com.farmtrace.app.ui.theme.Green800

// ── Pending Farmers Screen ──────────────────────────────────────────────────────
// NOTE: previously navigated to a farmer detail screen on tap. That screen
// needs GET /api/clerk/farmers/{id}, which doesn't exist on the backend yet.
// Approve/reject now happen inline, directly from this list.
@Composable
fun PendingFarmersScreen(
    viewModel: ClerkViewModel
) {
    val state by viewModel.pendingFarmers.collectAsState()
    val actionState by viewModel.actionState.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadPendingFarmers() }

    // Refresh the list after a successful approve/reject.
    LaunchedEffect(actionState) {
        if (actionState is UiState.Success) {
            viewModel.loadPendingFarmers()
            viewModel.resetActionState()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        when (val s = state) {
            is UiState.Loading -> LoadingState()
            is UiState.Error -> ErrorState(s.message) { viewModel.loadPendingFarmers() }
            is UiState.Success -> {
                if (s.data.isEmpty()) {
                    EmptyState("No farmers waiting for approval")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(s.data) { farmer ->
                            PendingFarmerCard(
                                farmer = farmer,
                                isBusy = actionState is UiState.Loading,
                                onApprove = { viewModel.approveFarmer(farmer.farmerId) },
                                onReject = { reason -> viewModel.rejectFarmer(farmer.farmerId, reason) }
                            )
                        }
                    }
                }
            }
            else -> {}
        }
    }
}

// ── All Farmers Screen (with filter chips) ──────────────────────────────────────
@Composable
fun AllFarmersScreen(
    viewModel: ClerkViewModel
) {
    val state by viewModel.allFarmers.collectAsState()
    var selectedFilter by remember { mutableStateOf("All") }

    LaunchedEffect(Unit) { viewModel.loadAllFarmers() }

    Column(modifier = Modifier.fillMaxSize()) {

        // Filter chips
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Pending", "Approved", "Rejected").forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter, fontSize = 13.sp) },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Green700,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        when (val s = state) {
            is UiState.Loading -> LoadingState()
            is UiState.Error -> ErrorState(s.message) { viewModel.loadAllFarmers() }
            is UiState.Success -> {
                val filtered = when (selectedFilter) {
                    "Pending"  -> s.data.filter { it.status == "PENDING" }
                    "Approved" -> s.data.filter { it.status == "APPROVED" }
                    "Rejected" -> s.data.filter { it.status == "REJECTED" }
                    else       -> s.data
                }
                if (filtered.isEmpty()) {
                    EmptyState("No farmers found")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp, end = 16.dp, bottom = 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered) { farmer ->
                            ReadOnlyFarmerCard(farmer = farmer)
                        }
                    }
                }
            }
            else -> {}
        }
    }
}

// ── Pending farmer card with inline approve/reject ──────────────────────────────
@Composable
private fun PendingFarmerCard(
    farmer: FarmerResponse,
    isBusy: Boolean,
    onApprove: () -> Unit,
    onReject: (reason: String) -> Unit
) {
    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectReason by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(farmer.fullName, fontSize = 16.sp)
            Text("${farmer.cropType} • ${farmer.farmSizeAcres} acres • ${farmer.county}", fontSize = 13.sp)
            Text(farmer.phone, fontSize = 13.sp)

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showRejectDialog = true },
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reject", color = ErrorRed)
                }
                Button(
                    onClick = onApprove,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = Green800),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Approve")
                }
            }
        }
    }

    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("Reject ${farmer.fullName}?") },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = { Text("Reason") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onReject(rejectReason)
                        showRejectDialog = false
                        rejectReason = ""
                    },
                    enabled = rejectReason.isNotBlank()
                ) { Text("Reject", color = ErrorRed) }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// ── Read-only card for All Farmers screen ───────────────────────────────────────
@Composable
private fun ReadOnlyFarmerCard(farmer: FarmerResponse) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(farmer.fullName, fontSize = 16.sp)
            Text("${farmer.cropType} • ${farmer.farmSizeAcres} acres • ${farmer.county}", fontSize = 13.sp)
            Text("Status: ${farmer.status}", fontSize = 13.sp)
        }
    }
}