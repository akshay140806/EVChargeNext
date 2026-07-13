package com.evchargenext.app.ui.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evchargenext.app.ui.viewmodel.AuthState
import com.evchargenext.app.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(vm: AuthViewModel, onSuccess: () -> Unit, onCreateAccount: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as Activity

    var tab by remember { mutableStateOf(0) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }

    LaunchedEffect(state) {
        if (state is AuthState.Success) { vm.resetState(); onSuccess() }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF9FAFB))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Modern Header with subtle gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF10B981), Color(0xFF059669))
                        )
                    )
                    .statusBarsPadding()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Modern app icon
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "EV Charge Next",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("EV Charge Next", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("India's EV Network", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                }
            }

            Spacer(Modifier.height(32.dp))

            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                Text("Welcome Back!", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                Text("Sign in to your account", fontSize = 15.sp, color = Color(0xFF6B7280))
                Spacer(Modifier.height(28.dp))

                // Modern Tab selector
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF3F4F6)
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf("Email", "Phone").forEachIndexed { i, label ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (tab == i) Color(0xFF10B981) else Color.Transparent)
                                    .clickable { tab = i; vm.resetState() }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label,
                                    color = if (tab == i) Color.White else Color(0xFF6B7280),
                                    fontWeight = if (tab == i) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 14.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                if (tab == 0) {
                    // Email login with modern styling
                    ModernTextField(
                        value = email,
                        onChange = { email = it },
                        label = "Email Address",
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = Color(0xFF6B7280)) },
                        keyboardType = KeyboardType.Email
                    )
                    Spacer(Modifier.height(16.dp))
                    ModernTextField(
                        value = password,
                        onChange = { password = it },
                        label = "Password",
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color(0xFF6B7280)) },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailing = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    null,
                                    tint = Color(0xFF6B7280)
                                )
                            }
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Forgot password?",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                        color = Color(0xFF10B981),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(24.dp))
                    ModernButton(
                        text = "Sign In",
                        loading = state is AuthState.Loading,
                        enabled = email.isNotBlank() && password.isNotBlank()
                    ) { vm.signInWithEmail(email, password) }

                } else {
                    // Phone login
                    if (state !is AuthState.CodeSent) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(72.dp)
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF9FAFB)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("+91", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF111827))
                            }
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { if (it.length <= 10) phone = it },
                                label = { Text("Phone Number") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF10B981),
                                    focusedLabelColor = Color(0xFF10B981)
                                )
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Phone, null, tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Phone OTP is not available in this version. Use email login.",
                                    fontSize = 12.sp, color = Color(0xFF059669))
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                        ModernButton(
                            text = "Send OTP",
                            loading = state is AuthState.Loading,
                            enabled = phone.length == 10
                        ) { vm.sendOtp("+91$phone", activity) }

                    } else {
                        Text("Enter the 6-digit OTP sent to +91 $phone",
                            color = Color(0xFF6B7280), fontSize = 14.sp, textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(16.dp))
                        ModernTextField(
                            value = otp,
                            onChange = { if (it.length <= 6) otp = it },
                            label = "OTP Code",
                            leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color(0xFF6B7280)) },
                            keyboardType = KeyboardType.NumberPassword
                        )
                        Spacer(Modifier.height(24.dp))
                        ModernButton(
                            text = "Verify & Sign In",
                            loading = state is AuthState.Loading,
                            enabled = otp.length == 6
                        ) { vm.verifyOtp(otp) }
                        TextButton(
                            onClick = { vm.sendOtp("+91$phone", activity); otp = "" },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Resend OTP", color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold) }
                    }
                }

                if (state is AuthState.Error) {
                    Spacer(Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                        shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, null, tint = Color(0xFFEF4444), modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text((state as AuthState.Error).msg, color = Color(0xFFEF4444), fontSize = 13.sp)
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("New to EV Charge Next? ", color = Color(0xFF6B7280), fontSize = 14.sp)
                    TextButton(onClick = { vm.resetState(); onCreateAccount() }) {
                        Text("Create Account", color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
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
    trailing: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        label = { Text(label, color = Color(0xFF6B7280)) },
        leadingIcon = leadingIcon,
        trailingIcon = trailing,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = visualTransformation,
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF10B981),
            unfocusedBorderColor = Color(0xFFE5E7EB),
            focusedLabelColor = Color(0xFF10B981),
            unfocusedLabelColor = Color(0xFF9CA3AF)
        )
    )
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
