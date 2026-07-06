// ui/auth/LoginScreen.kt
package com.farmtrace.app.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.farmtrace.app.ui.theme.*

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    // status is nullable: backend's AuthResponse.status is null for CLERK/ADMIN,
    // only populated (PENDING/APPROVED/REJECTED) for FARMER.
    onLoginSuccess: (role: String, status: String?) -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val loginState   by viewModel.loginState.collectAsState()
    val focusManager = LocalFocusManager.current

    var email           by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var emailError      by remember { mutableStateOf("") }
    var passwordError   by remember { mutableStateOf("") }

    LaunchedEffect(loginState) {
        if (loginState is AuthState.Success) {
            val s = loginState as AuthState.Success
            onLoginSuccess(s.role, s.status)
            viewModel.resetLoginState()
        }
    }

    val isLoading = loginState is AuthState.Loading
    val apiError  = if (loginState is AuthState.Error)
        (loginState as AuthState.Error).message else ""

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary)
            .verticalScroll(rememberScrollState())
    ) {
        // ── Green header ──────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(Brush.linearGradient(listOf(Green900, Green700))),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector        = Icons.Default.Park,
                    contentDescription = null,
                    tint               = Color.White,
                    modifier           = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text("FarmTrace", fontSize = 32.sp,
                    fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(4.dp))
                Text("Sign in to your account", fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.75f))
            }
        }

        // ── Card ──────────────────────────────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .offset(y = (-24).dp),
            shape     = RoundedCornerShape(20.dp),
            colors    = CardDefaults.cardColors(containerColor = BgCard),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {

                FarmTraceTextField(
                    value         = email,
                    onValueChange = { email = it; emailError = "" },
                    label         = "Email address",
                    leadingIcon   = Icons.Default.Email,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction    = ImeAction.Next),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    errorMessage = emailError,
                    enabled      = !isLoading
                )

                Spacer(Modifier.height(14.dp))

                FarmTraceTextField(
                    value         = password,
                    onValueChange = { password = it; passwordError = "" },
                    label         = "Password",
                    leadingIcon   = Icons.Default.Lock,
                    visualTransformation = if (passwordVisible)
                        VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction    = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible)
                                    Icons.Default.VisibilityOff
                                else Icons.Default.Visibility,
                                contentDescription = null,
                                tint = Green700
                            )
                        }
                    },
                    errorMessage = passwordError,
                    enabled      = !isLoading
                )

                Box(modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd) {
                    TextButton(onClick = { }) {
                        Text("Forgot Password?", color = Green700, fontSize = 13.sp)
                    }
                }

                AnimatedVisibility(visible = apiError.isNotEmpty()) {
                    Text(
                        text      = apiError,
                        color     = ErrorRed,
                        fontSize  = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier  = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )
                }

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        var valid = true
                        if (email.isBlank()) {
                            emailError = "Email is required"; valid = false
                        } else if (!android.util.Patterns.EMAIL_ADDRESS
                                .matcher(email).matches()) {
                            emailError = "Enter a valid email"; valid = false
                        }
                        if (password.isBlank()) {
                            passwordError = "Password is required"; valid = false
                        } else if (password.length < 6) {
                            passwordError = "Minimum 6 characters"; valid = false
                        }
                        if (valid) viewModel.login(email, password)
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape    = RoundedCornerShape(12.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = Green800),
                    enabled  = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color       = Color.White,
                            strokeWidth = 2.dp,
                            modifier    = Modifier.size(22.dp)
                        )
                    } else {
                        Text("Sign In", fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            text = buildAnnotatedString {
                append("Don't have an account? ")
                withStyle(SpanStyle(color = Green800,
                    fontWeight = FontWeight.SemiBold)) {
                    append("Register")
                }
            },
            fontSize  = 14.sp,
            color     = TextSecondary,
            modifier  = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToRegister() }
                .padding(bottom = 32.dp),
            textAlign = TextAlign.Center
        )
    }
}
// ✅ FarmTraceTextField lives in RegisterScreen.kt only — NOT here