package com.evchargenext.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evchargenext.app.ui.viewmodel.AuthState
import com.evchargenext.app.ui.viewmodel.AuthViewModel

@Composable
fun CreateAccountScreen(vm: AuthViewModel, onSuccess: () -> Unit, onLogin: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }

    val passwordStrength = when {
        password.length >= 8 && password.any { it.isDigit() } && password.any { it.isUpperCase() } -> 3
        password.length >= 6 -> 2
        password.isNotEmpty() -> 1
        else -> 0
    }
    val strengthLabel = listOf("", "Weak", "Medium", "Strong")[passwordStrength]
    val strengthColor = listOf(Color.Transparent, Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981))[passwordStrength]

    LaunchedEffect(state) {
        if (state is AuthState.Success) { vm.resetState(); onSuccess() }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF9FAFB))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { vm.resetState(); onLogin() }) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color(0xFF111827))
                }
                Text("Create Account", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
            }
            Text("Join thousands of EV owners across India", fontSize = 13.sp, color = Color(0xFF6B7280),
                modifier = Modifier.padding(start = 8.dp, bottom = 20.dp))

            ModernFormField(name, { name = it }, "Full Name *", { Icon(Icons.Default.Person, null, tint = Color(0xFF6B7280)) })
            ModernFormField(email, { email = it }, "Email Address *", { Icon(Icons.Default.Email, null, tint = Color(0xFF6B7280)) }, KeyboardType.Email)
            ModernFormField(phone, { if (it.length <= 10) phone = it }, "Phone Number *", { Icon(Icons.Default.Phone, null, tint = Color(0xFF6B7280)) }, KeyboardType.Phone)

            // Aadhaar verification placeholder
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4F6))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🔒", fontSize = 22.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Identity Verification", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF111827))
                        Text("[Aadhaar Verification Integration Omitted / Redacted for Privacy Requirements]", fontSize = 11.sp, color = Color(0xFF6B7280), lineHeight = 16.sp)
                    }
                }
            }

            // Password
            ModernTextField(
                value = password, onChange = { password = it },
                label = "Password *",
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color(0xFF6B7280)) },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailing = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = Color(0xFF6B7280))
                    }
                }
            )
            if (password.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(3) { i ->
                        Box(
                            modifier = Modifier
                                .weight(1f).height(4.dp)
                                .padding(end = if (i < 2) 4.dp else 0.dp)
                                .background(
                                    if (i < passwordStrength) strengthColor else Color(0xFFE5E7EB),
                                    RoundedCornerShape(2.dp)
                                )
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(strengthLabel, fontSize = 12.sp, color = strengthColor, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(Modifier.height(12.dp))

            ModernTextField(
                value = confirmPassword, onChange = { confirmPassword = it },
                label = "Confirm Password *",
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color(0xFF6B7280)) },
                visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                isError = confirmPassword.isNotEmpty() && confirmPassword != password,
                trailing = {
                    IconButton(onClick = { showConfirm = !showConfirm }) {
                        Icon(if (showConfirm) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = Color(0xFF6B7280))
                    }
                }
            )
            if (confirmPassword.isNotEmpty() && confirmPassword != password) {
                Text("Passwords do not match", color = Color(0xFFEF4444), fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp))
            }

            Spacer(Modifier.height(20.dp))

            if (state is AuthState.Error) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                    shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Error, null, tint = Color(0xFFEF4444), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text((state as AuthState.Error).msg, color = Color(0xFFEF4444), fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            ModernButton(
                text = "Create Account",
                loading = state is AuthState.Loading,
                enabled = name.isNotBlank() && email.isNotBlank() && phone.isNotBlank()
                    && password.isNotBlank() && password == confirmPassword
                    && state !is AuthState.Loading
            ) { vm.createAccount(name, email, phone, password) }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Already have an account? ", color = Color(0xFF6B7280), fontSize = 14.sp)
                TextButton(onClick = { vm.resetState(); onLogin() }) {
                    Text("Login", color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun ModernTextField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    leadingIcon: @Composable (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    isError: Boolean = false,
    trailing: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        label = { Text(label, color = Color(0xFF6B7280)) },
        leadingIcon = leadingIcon,
        trailingIcon = trailing,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = visualTransformation,
        isError = isError,
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF10B981),
            unfocusedBorderColor = Color(0xFFE5E7EB),
            focusedLabelColor = Color(0xFF10B981),
            unfocusedLabelColor = Color(0xFF9CA3AF),
            errorBorderColor = Color(0xFFEF4444),
            errorLabelColor = Color(0xFFEF4444)
        )
    )
}

@Composable
fun ModernFormField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    leadingIcon: @Composable (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    ModernTextField(
        value = value, onChange = onChange,
        label = label,
        leadingIcon = leadingIcon,
        keyboardType = keyboardType
    )
    Spacer(Modifier.height(12.dp))
}

@Composable
fun ModernButton(text: String, loading: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF10B981),
            disabledContainerColor = Color(0xFFD1D5DB)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        if (loading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        else Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
    }
}