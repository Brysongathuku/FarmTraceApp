// ui/dashboard/DashboardScreen.kt
package com.farmtrace.app.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.farmtrace.app.ui.auth.AuthViewModel
import com.farmtrace.app.ui.theme.BgCard
import com.farmtrace.app.ui.theme.BgPrimary
import com.farmtrace.app.ui.theme.Divider
import com.farmtrace.app.ui.theme.ErrorRed
import com.farmtrace.app.ui.theme.Green50
import com.farmtrace.app.ui.theme.Green600
import com.farmtrace.app.ui.theme.Green700
import com.farmtrace.app.ui.theme.Green800
import com.farmtrace.app.ui.theme.Green900
import com.farmtrace.app.ui.theme.StatusApproved
import com.farmtrace.app.ui.theme.StatusApprovedBg
import com.farmtrace.app.ui.theme.StatusPending
import com.farmtrace.app.ui.theme.StatusPendingBg
import com.farmtrace.app.ui.theme.StatusRejected
import com.farmtrace.app.ui.theme.StatusRejectedBg
import com.farmtrace.app.ui.theme.TextHint
import com.farmtrace.app.ui.theme.TextPrimary
import com.farmtrace.app.ui.theme.TextSecondary

@Composable
fun DashboardScreen(
    viewModel: AuthViewModel,
    onLogout: () -> Unit
) {
    val name   by viewModel.session.name.collectAsState(initial = "Farmer")
    val status by viewModel.session.status.collectAsState(initial = "PENDING")
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = BgCard) {
                listOf(
                    Triple("Home",       Icons.Default.Home,          0),
                    Triple("Deliveries", Icons.Default.LocalShipping, 1),
                    Triple("Profile",    Icons.Default.Person,        2)
                ).forEach { (label, icon, idx) ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick  = { selectedTab = idx },
                        icon     = { Icon(icon, contentDescription = label) },
                        label    = { Text(label, fontSize = 11.sp) },
                        colors   = NavigationBarItemDefaults.colors(
                            selectedIconColor   = Green800,
                            selectedTextColor   = Green800,
                            unselectedIconColor = TextHint,
                            unselectedTextColor = TextHint,
                            indicatorColor      = Green50
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> HomeTab(name = name ?: "Farmer", status = status ?: "PENDING")
                1 -> DeliveriesTab(status = status ?: "PENDING")
                2 -> ProfileTab(
                    name    = name ?: "Farmer",
                    onLogout = { viewModel.logout(); onLogout() }
                )
            }
        }
    }
}

// ── Home Tab ───────────────────────────────────────────────────────────────────
@Composable
private fun HomeTab(name: String, status: String) {
    val initials = name.split(" ")
        .take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Green900, Green700)))
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .padding(top = 32.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Hello, $name 👋",
                        color = Color.White, fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Welcome to FarmTrace",
                        color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp
                    )
                }
                Surface(
                    shape    = CircleShape,
                    color    = Green600,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            initials, color = Color.White,
                            fontSize = 16.sp, fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Status card
        Card(
            modifier  = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .offset(y = (-16).dp),
            shape     = RoundedCornerShape(16.dp),
            colors    = CardDefaults.cardColors(containerColor = BgCard),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                val (bannerBg, bannerColor, bannerIcon, message) = when (status.uppercase()) {
                    "APPROVED" -> arrayOf(
                        StatusApprovedBg, StatusApproved,
                        Icons.Default.CheckCircle,
                        "Your account is active. You can now record deliveries."
                    )
                    "REJECTED" -> arrayOf(
                        StatusRejectedBg, StatusRejected,
                        Icons.Default.Cancel,
                        "Your registration was not approved. Please contact your cooperative."
                    )
                    else -> arrayOf(
                        StatusPendingBg, StatusPending,
                        Icons.Default.HourglassTop,
                        "A field officer will visit your farm to verify your details. You'll be notified once approved."
                    )
                }

                Card(
                    shape  = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = bannerBg as Color
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier          = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            bannerIcon as ImageVector,
                            contentDescription = null,
                            tint     = bannerColor as Color,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                when (status.uppercase()) {
                                    "APPROVED" -> "Approved"
                                    "REJECTED" -> "Application Rejected"
                                    else       -> "Pending approval"
                                },
                                color      = bannerColor,
                                fontSize   = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Submitted 1 Jun 2026",
                                color    = bannerColor,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    message as String,
                    color    = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 14.dp),
                    color    = Divider
                )

                Text(
                    "Your submitted details",
                    color      = TextPrimary,
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(10.dp))

                Card(
                    shape  = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF8FAF8)
                    ),
                    border = BorderStroke(1.dp, Divider)
                ) {
                    Column {
                        listOf(
                            "Name"        to "John Kamau",
                            "Farm"        to "Kamau Green Farm",
                            "Size"        to "7.5 acres",
                            "Cooperative" to "Kirinyaga Co-op"
                        ).forEachIndexed { idx, (label, value) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(label, color = TextSecondary, fontSize = 13.sp)
                                Text(
                                    value, color = TextPrimary,
                                    fontSize   = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            if (idx < 3) HorizontalDivider(color = Divider)
                        }
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 14.dp),
                    color    = Divider
                )

                Text(
                    "Status timeline",
                    color      = TextPrimary,
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(12.dp))

                listOf(
                    Triple(Icons.Default.CheckCircle, "Submitted",          StatusApproved to "1 Jun 2026"),
                    Triple(Icons.Default.HourglassTop, "Field visit pending", StatusPending  to ""),
                    Triple(Icons.Default.CheckCircle,  "Approved",           Divider        to "")
                ).forEach { (icon, label, colorDate) ->
                    val (color, date) = colorDate
                    Row(
                        modifier          = Modifier.padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint     = color,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            label,
                            color    = if (color == Divider) TextHint else TextPrimary,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (date.isNotEmpty())
                            Text(date, color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        }

        // Quick actions only when APPROVED
        if (status.uppercase() == "APPROVED") {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard("My Deliveries", Icons.Default.LocalShipping, Modifier.weight(1f))
                QuickActionCard("My Farm",       Icons.Default.Grass,         Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun QuickActionCard(label: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = BgCard),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier  = modifier.height(100.dp)
    ) {
        Column(
            modifier            = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = Green700, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(6.dp))
            Text(label, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

// ── Deliveries Tab ─────────────────────────────────────────────────────────────
@Composable
private fun DeliveriesTab(status: String) {
    Column(
        modifier            = Modifier.fillMaxSize().background(BgPrimary),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.LocalShipping,
            contentDescription = null,
            tint     = TextHint,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text("No deliveries yet", color = TextHint, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))
        Text(
            if (status.uppercase() == "APPROVED")
                "Your delivery history will appear here."
            else
                "Available after your account is approved.",
            color    = TextHint,
            fontSize = 13.sp
        )
    }
}

// ── Profile Tab ────────────────────────────────────────────────────────────────
@Composable
private fun ProfileTab(name: String, onLogout: () -> Unit) {
    val initials = name.split(" ")
        .take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title   = { Text("Logout") },
            text    = { Text("Are you sure you want to log out?") },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) {
                    Text("Logout", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary)
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier            = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Green900, Green700)))
                .padding(top = 52.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(shape = CircleShape, color = Green600, modifier = Modifier.size(80.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        initials, color = Color.White,
                        fontSize = 28.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text("Farmer", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
        }

        Card(
            modifier  = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .offset(y = (-16).dp),
            shape     = RoundedCornerShape(16.dp),
            colors    = CardDefaults.cardColors(containerColor = BgCard),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                listOf(
                    Icons.Default.Grass  to "My Farm Details",
                    Icons.Default.Lock   to "Change Password",
                    Icons.Default.Info   to "Registration Status"
                ).forEachIndexed { idx, (icon, label) ->
                    Row(
                        modifier          = Modifier
                            .fillMaxWidth()
                            .clickable { }
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icon, contentDescription = null, tint = Green700, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(14.dp))
                        Text(label, color = TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextHint)
                    }
                    if (idx < 2) HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color    = Divider
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick  = { showLogoutDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(52.dp),
            shape  = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, ErrorRed)
        ) {
            Icon(Icons.Default.Logout, contentDescription = null, tint = ErrorRed)
            Spacer(Modifier.width(8.dp))
            Text(
                "Logout", color = ErrorRed,
                fontSize = 15.sp, fontWeight = FontWeight.Medium
            )
        }
        Spacer(Modifier.height(32.dp))
    }
}