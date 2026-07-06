// ui/clerk/ClerkDashboardScreen.kt
package com.farmtrace.app.ui.clerk

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.farmtrace.app.ui.auth.AuthViewModel
import com.farmtrace.app.ui.theme.*
import kotlinx.coroutines.launch

// NOTE: RECORD and DETAIL routes removed for now.
//   - DETAIL needed GET /api/clerk/farmers/{id}, which doesn't exist on the
//     backend. Approve/reject now happen inline from the Pending list instead
//     (see FarmersListScreens.kt).
//   - RECORD (RecordCollectionScreen) needed a CollectionController that
//     doesn't exist on the backend yet. The screen file itself is untouched
//     on disk — just not reachable from the drawer until the backend exists.
//     Same reasoning applies to HISTORY (CollectionHistoryScreen), which is
//     also removed from the drawer for now.
object ClerkRoutes {
    const val PENDING = "clerk_pending"
    const val ALL      = "clerk_all"
    const val PROFILE  = "clerk_profile"
}

data class DrawerItem(val route: String, val label: String, val icon: ImageVector)

private val drawerItems = listOf(
    DrawerItem(ClerkRoutes.PENDING, "Pending Farmers", Icons.Default.PendingActions),
    DrawerItem(ClerkRoutes.ALL, "All Farmers", Icons.Default.Groups),
    DrawerItem(ClerkRoutes.PROFILE, "My Profile", Icons.Default.Person),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClerkDashboardScreen(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit
) {
    val clerkViewModel: ClerkViewModel = viewModel()
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val clerkName by authViewModel.session.name.collectAsState(initial = "Clerk")
    val clerkEmail by authViewModel.session.email.collectAsState(initial = "")

    var pendingCount by remember { mutableIntStateOf(0) }
    val pendingState by clerkViewModel.pendingFarmers.collectAsState()
    LaunchedEffect(pendingState) {
        if (pendingState is UiState.Success) {
            pendingCount = (pendingState as UiState.Success).data.size
        }
    }
    LaunchedEffect(Unit) { clerkViewModel.loadPendingFarmers() }

    val currentTitle = drawerItems.find { it.route == currentRoute }?.label ?: "FarmTrace"

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                // Drawer header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Green900, Green700)))
                        .padding(20.dp)
                ) {
                    Column {
                        Surface(shape = CircleShape, color = Green600, modifier = Modifier.size(56.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    (clerkName ?: "C").take(1).uppercase(),
                                    color = androidx.compose.ui.graphics.Color.White,
                                    fontSize = 22.sp, fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            clerkName ?: "Clerk",
                            color = androidx.compose.ui.graphics.Color.White,
                            fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            clerkEmail ?: "",
                            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                drawerItems.forEach { item ->
                    NavigationDrawerItem(
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(item.label) },
                        badge = {
                            if (item.route == ClerkRoutes.PENDING && pendingCount > 0) {
                                Badge(containerColor = ErrorRed) { Text("$pendingCount") }
                            }
                        },
                        selected = currentRoute == item.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(item.route) {
                                popUpTo(ClerkRoutes.PENDING) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = Green50,
                            selectedIconColor = Green800,
                            selectedTextColor = Green800
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }

                Spacer(Modifier.weight(1f))
                HorizontalDivider(color = Divider)

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Logout, contentDescription = null, tint = ErrorRed) },
                    label = { Text("Logout", color = ErrorRed) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        authViewModel.logout()
                        onLogout()
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(currentTitle, fontSize = 17.sp, fontWeight = FontWeight.Medium) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Green800,
                        titleContentColor = androidx.compose.ui.graphics.Color.White,
                        navigationIconContentColor = androidx.compose.ui.graphics.Color.White
                    )
                )
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                NavHost(navController = navController, startDestination = ClerkRoutes.PENDING) {

                    composable(ClerkRoutes.PENDING) {
                        PendingFarmersScreen(viewModel = clerkViewModel)
                    }

                    composable(ClerkRoutes.ALL) {
                        AllFarmersScreen(viewModel = clerkViewModel)
                    }

                    composable(ClerkRoutes.PROFILE) {
                        ClerkProfileScreen(
                            name = clerkName ?: "Clerk",
                            email = clerkEmail ?: "",
                            onLogout = { authViewModel.logout(); onLogout() }
                        )
                    }
                }
            }
        }
    }
}