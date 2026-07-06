// MainActivity.kt
package com.farmtrace.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.farmtrace.app.ui.Routes
import com.farmtrace.app.ui.auth.AuthViewModel
import com.farmtrace.app.ui.auth.LoginScreen
import com.farmtrace.app.ui.auth.RegisterScreen
import com.farmtrace.app.ui.clerk.ClerkDashboardScreen
import com.farmtrace.app.ui.dashboard.DashboardScreen
import com.farmtrace.app.ui.theme.FarmTraceTheme

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FarmTraceTheme {
                FarmTraceApp(authViewModel)
            }
        }
    }
}

@Composable
fun FarmTraceApp(viewModel: AuthViewModel) {
    val navController = rememberNavController()

    val isLoggedIn by viewModel.session.isLoggedIn.collectAsState(initial = null)
    val role by viewModel.session.role.collectAsState(initial = null)

    if (isLoggedIn == null) return

    val startDestination = if (isLoggedIn == true) {
        if (role == "ROLE_CLERK") Routes.CLERK_DASHBOARD else Routes.DASHBOARD
    } else {
        Routes.LOGIN
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = { loginRole, _ ->
                    val destination = if (loginRole == "ROLE_CLERK")
                        Routes.CLERK_DASHBOARD else Routes.DASHBOARD
                    navController.navigate(destination) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = viewModel,
                onRegistrationSuccess = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                viewModel = viewModel,
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.DASHBOARD) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.CLERK_DASHBOARD) {
            ClerkDashboardScreen(
                authViewModel = viewModel,
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.CLERK_DASHBOARD) { inclusive = true }
                    }
                }
            )
        }
    }
}