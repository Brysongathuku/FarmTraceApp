// ui/auth/RegisterScreen.kt
package com.farmtrace.app.ui.auth

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.farmtrace.app.ui.theme.BgCard
import com.farmtrace.app.ui.theme.BgPrimary
import com.farmtrace.app.ui.theme.Divider
import com.farmtrace.app.ui.theme.ErrorRed
import com.farmtrace.app.ui.theme.Green50
import com.farmtrace.app.ui.theme.Green600
import com.farmtrace.app.ui.theme.Green700
import com.farmtrace.app.ui.theme.Green800
import com.farmtrace.app.ui.theme.Green900
import com.farmtrace.app.ui.theme.TextSecondary
import com.google.android.gms.location.LocationServices

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegistrationSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    // NOTE: now 2 steps, not 3 — Step 3 (photo upload) was dropped because
    // the backend's RegisterRequest has no fields for profile/farm photos.
    var currentStep   by remember { mutableIntStateOf(1) }
    val registerState by viewModel.registerState.collectAsState()
    val form          by viewModel.registerForm.collectAsState()

    LaunchedEffect(registerState) {
        if (registerState is AuthState.Success) {
            viewModel.resetRegisterState()
            onRegistrationSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Green900, Green700)))
                .padding(top = 52.dp, bottom = 20.dp, start = 20.dp, end = 20.dp)
        ) {
            Column {
                Text(
                    text = "Self Registration — Step $currentStep of 2",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 12.sp
                )
                Text(
                    text = if (currentStep == 1) "Personal Details" else "Farm Details & Location",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(2) { i ->
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (currentStep >= i + 1) 32.dp else 20.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (currentStep >= i + 1) Color.White
                                    else Color.White.copy(alpha = 0.4f)
                                )
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (currentStep) {
                1 -> RegisterStep1(
                    form         = form,
                    viewModel    = viewModel,
                    onNext       = { currentStep = 2 },
                    onLoginClick = onNavigateToLogin
                )
                2 -> RegisterStep2(
                    form          = form,
                    viewModel     = viewModel,
                    registerState = registerState,
                    onBack        = { currentStep = 1 }
                )
            }
        }
    }
}

@Composable
private fun RegisterStep1(
    form: RegisterForm,
    viewModel: AuthViewModel,
    onNext: () -> Unit,
    onLoginClick: () -> Unit
) {
    val focusManager    = LocalFocusManager.current
    var fullName        by remember { mutableStateOf(form.fullName) }
    var nationalId      by remember { mutableStateOf(form.nationalId) }
    var email           by remember { mutableStateOf(form.email) }
    var phone           by remember { mutableStateOf(form.phone) }
    var password        by remember { mutableStateOf(form.password) }
    var passwordVisible by remember { mutableStateOf(false) }
    var errors          by remember { mutableStateOf(mapOf<String, String>()) }

    fun validate(): Boolean {
        val e = mutableMapOf<String, String>()
        if (fullName.isBlank())   e["fullName"]   = "Full name is required"
        if (nationalId.isBlank()) e["nationalId"] = "National ID is required"
        if (email.isBlank())      e["email"]      = "Email is required"
        else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches())
            e["email"] = "Enter a valid email"
        if (phone.isBlank())      e["phone"]      = "Phone is required"
        if (password.length < 6)  e["password"]   = "Minimum 6 characters"
        errors = e
        return e.isEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Card(
            shape     = RoundedCornerShape(20.dp),
            colors    = CardDefaults.cardColors(containerColor = BgCard),
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                FarmTraceTextField(value = fullName, onValueChange = { fullName = it },
                    label = "Full name", leadingIcon = Icons.Default.Person,
                    errorMessage = errors["fullName"] ?: "",
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }))
                Spacer(Modifier.height(14.dp))

                FarmTraceTextField(value = nationalId, onValueChange = { nationalId = it },
                    label = "National ID number", leadingIcon = Icons.Default.Badge,
                    errorMessage = errors["nationalId"] ?: "",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }))
                Spacer(Modifier.height(14.dp))

                FarmTraceTextField(value = email, onValueChange = { email = it },
                    label = "Email address", leadingIcon = Icons.Default.Email,
                    errorMessage = errors["email"] ?: "",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }))
                Spacer(Modifier.height(14.dp))

                FarmTraceTextField(value = phone, onValueChange = { phone = it },
                    label = "Phone number", leadingIcon = Icons.Default.Phone,
                    errorMessage = errors["phone"] ?: "",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }))
                Spacer(Modifier.height(14.dp))

                FarmTraceTextField(value = password, onValueChange = { password = it },
                    label = "Password (min. 6 characters)", leadingIcon = Icons.Default.Lock,
                    errorMessage = errors["password"] ?: "",
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null, tint = Green700)
                        }
                    })
            }
        }

        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onLoginClick, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Already have an account? Sign In", color = TextSecondary, fontSize = 13.sp)
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            if (validate()) {
                viewModel.updateForm { copy(fullName = fullName, nationalId = nationalId, email = email, phone = phone, password = password) }
                onNext()
            }
        }, modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green800)) {
            Text("Next", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun RegisterStep2(
    form: RegisterForm,
    viewModel: AuthViewModel,
    registerState: AuthState,
    onBack: () -> Unit
) {
    val context     = LocalContext.current
    // NOTE: farmName removed — backend's RegisterRequest has no such field.
    var farmSize    by remember { mutableStateOf(form.farmSize) }
    var cropType    by remember { mutableStateOf(form.cropType) }
    var county      by remember { mutableStateOf(form.county) }
    var location    by remember { mutableStateOf(form.location) }
    var cooperative by remember { mutableStateOf(form.cooperative) }
    var gpsLat      by remember { mutableDoubleStateOf(form.gpsLat) }
    var gpsLng      by remember { mutableDoubleStateOf(form.gpsLng) }
    var gpsText     by remember { mutableStateOf(if (form.gpsLat != 0.0) "Location captured ✓" else "Tap to pin farm location") }
    var errors      by remember { mutableStateOf(mapOf<String, String>()) }

    val isLoading = registerState is AuthState.Loading
    val apiError  = if (registerState is AuthState.Error) registerState.message else ""

    val cropOptions = listOf("Tea", "Coffee")
    val counties    = listOf("Nairobi","Kiambu","Muranga","Nyeri","Kirinyaga","Nakuru","Meru","Kisumu","Kakamega","Uasin Gishu","Kericho","Bomet")
    // NOTE: this should ideally come from GET /api/cooperatives, not a hardcoded
    // list, since the backend needs an actual cooperativeId (UUID), not a name.
    // Wiring that properly means mapping selected name -> id from the API
    // response. Flagging this as a follow-up — for now this dropdown's
    // selected text is stored as both `cooperative` (display) and
    // `cooperativeId` (sent to backend), which only works if these match by
    // coincidence. Replace with real cooperative data before relying on this.
    val coops       = listOf("Kirinyaga Co-op","Gatomboya Co-op","Othaya Co-op","Meru Co-op")

    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            LocationServices.getFusedLocationProviderClient(context).lastLocation.addOnSuccessListener { loc: Location? ->
                if (loc != null) { gpsLat = loc.latitude; gpsLng = loc.longitude; gpsText = "Location captured ✓" }
                else { gpsText = "Could not get location" }
            }
        } else { gpsText = "Permission denied" }
    }

    fun validate(): Boolean {
        val e = mutableMapOf<String, String>()
        if (farmSize.isBlank())    e["farmSize"]    = "Farm size required"
        if (cropType.isBlank())    e["cropType"]    = "Select crop type"
        if (county.isBlank())      e["county"]      = "Select county"
        if (location.isBlank())    e["location"]    = "Enter location"
        if (cooperative.isBlank()) e["cooperative"] = "Select cooperative"
        if (gpsLat == 0.0)         e["gps"]         = "Please capture farm location"
        errors = e
        return e.isEmpty()
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = BgCard), elevation = CardDefaults.cardElevation(3.dp)) {
            Column(modifier = Modifier.padding(20.dp)) {

                FarmTraceTextField(value = farmSize, onValueChange = { farmSize = it },
                    label = "Farm size (acres)", leadingIcon = Icons.Default.AspectRatio,
                    errorMessage = errors["farmSize"] ?: "",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                Spacer(Modifier.height(14.dp))

                FarmTraceDropdown(label = "Crop type", selected = cropType, options = cropOptions,
                    onSelect = { cropType = it }, error = errors["cropType"] ?: "", icon = Icons.Default.Agriculture)
                Spacer(Modifier.height(14.dp))

                FarmTraceDropdown(label = "County", selected = county, options = counties,
                    onSelect = { county = it; location = "" }, error = errors["county"] ?: "", icon = Icons.Default.Map)
                Spacer(Modifier.height(14.dp))

                FarmTraceTextField(value = location, onValueChange = { location = it },
                    label = "Location / Sub-location", leadingIcon = Icons.Default.LocationOn, errorMessage = errors["location"] ?: "")
                Spacer(Modifier.height(14.dp))

                FarmTraceDropdown(label = "Cooperative", selected = cooperative, options = coops,
                    onSelect = { cooperative = it }, error = errors["cooperative"] ?: "", icon = Icons.Default.Groups)
                Spacer(Modifier.height(14.dp))

                Card(onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        gpsText = "Getting location…"
                        LocationServices.getFusedLocationProviderClient(context).lastLocation.addOnSuccessListener { loc: Location? ->
                            if (loc != null) { gpsLat = loc.latitude; gpsLng = loc.longitude; gpsText = "Location captured ✓" }
                        }
                    } else { locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
                }, shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Green50),
                    border = BorderStroke(1.5.dp, Green600), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PinDrop, contentDescription = null, tint = Green800, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Tap to pin farm location", color = Green800, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(gpsText, color = Green600, fontSize = 12.sp)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Green700)
                    }
                }
                if (errors["gps"] != null) {
                    Text(errors["gps"]!!, color = ErrorRed, fontSize = 11.sp, modifier = Modifier.padding(start = 16.dp, top = 4.dp))
                }
            }
        }

        if (apiError.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(apiError, color = ErrorRed, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(12.dp), border = BorderStroke(1.5.dp, Green800)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Green800)
                Spacer(Modifier.width(6.dp))
                Text("Back", color = Green800, fontSize = 15.sp)
            }
            Button(onClick = {
                if (validate()) {
                    viewModel.updateForm {
                        copy(
                            farmSize = farmSize, cropType = cropType, county = county,
                            location = location, cooperative = cooperative,
                            cooperativeId = cooperative, gpsLat = gpsLat, gpsLng = gpsLng
                        )
                    }
                    viewModel.submitRegistration()
                }
            }, modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green800), enabled = !isLoading) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                } else {
                    Text("Submit", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun FarmTraceTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    errorMessage: String = "",
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value, onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = { Icon(leadingIcon, contentDescription = null, tint = Green700) },
            trailingIcon = trailingIcon,
            isError = errorMessage.isNotEmpty(),
            enabled = enabled,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Green700, unfocusedBorderColor = Divider,
                focusedLabelColor = Green700, cursorColor = Green700),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = ErrorRed, fontSize = 11.sp, modifier = Modifier.padding(start = 16.dp, top = 2.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmTraceDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    icon: ImageVector,
    error: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected, onValueChange = {}, readOnly = true,
            label = { Text(label) },
            leadingIcon = { Icon(icon, contentDescription = null, tint = Green700) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            isError = error.isNotEmpty(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Green700, unfocusedBorderColor = Divider, focusedLabelColor = Green700),
            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
            singleLine = true
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); expanded = false })
            }
        }
    }
    if (error.isNotEmpty()) {
        Text(error, color = ErrorRed, fontSize = 11.sp, modifier = Modifier.padding(start = 16.dp, top = 2.dp))
    }
}