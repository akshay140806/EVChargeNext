package com.evchargenext.app.ui.screens.messaging

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evchargenext.app.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    authVm: AuthViewModel,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onClearData: () -> Unit
) {
    var showClearDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showDeleteAccount by remember { mutableStateOf(false) }
    var deleteConfirmText by remember { mutableStateOf("") }
    var isDeleting by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear All Data", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("This will remove all local preferences and reset the app. Your account will remain active.", color = Color(0xFF6B7280))
                    Text("⚠️ This action cannot be undone.", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        onClearData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(10.dp)
                ) { Text("Clear", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = Color(0xFF6B7280))
                }
            }
        )
    }

    if (showDeleteAccount) {
        AlertDialog(
            onDismissRequest = { showDeleteAccount = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Delete Account", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("This permanently deletes your account and all associated data.", color = Color(0xFFEF4444))
                    Text("Type DELETE to confirm:", fontWeight = FontWeight.Medium)
                    OutlinedTextField(
                        value = deleteConfirmText,
                        onValueChange = { deleteConfirmText = it },
                        placeholder = { Text("Type DELETE") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        isError = deleteConfirmText.isNotEmpty() && deleteConfirmText != "DELETE",
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFEF4444),
                            unfocusedBorderColor = Color(0xFFE5E7EB),
                            errorBorderColor = Color(0xFFEF4444)
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isDeleting = true
                        authVm.deleteAccount()
                        isDeleting = false
                        showDeleteAccount = false
                        onLogout()
                    },
                    enabled = deleteConfirmText == "DELETE" && !isDeleting,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (isDeleting) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
                    else Text("Permanently Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccount = false }) {
                    Text("Cancel", color = Color(0xFF6B7280))
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            title = { Text("EV Charge Next", fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.size(72.dp).clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFFECFDF5)),
                        contentAlignment = Alignment.Center
                    ) { Text("⚡", fontSize = 36.sp, color = Color(0xFF10B981)) }
                    Spacer(Modifier.height(12.dp))
                    Text("Version 2.0.0", color = Color(0xFF6B7280), fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("India's most comprehensive EV charging aggregator.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF6B7280))
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Text("Built with ❤️ for Tamil Nadu EV Community", fontSize = 13.sp, color = Color(0xFF10B981))
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Close", color = Color(0xFF10B981), fontWeight = FontWeight.Bold) }
            }
        )
    }

    Scaffold(
        containerColor = Color(0xFFF9FAFB),
        topBar = {
            TopAppBar(
                title = { Text("Settings", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF111827)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color(0xFF111827))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Account Section
            item {
                Text("Account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
            }
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column {
                        SettingsRow("👤", "Edit Profile", "Update your personal information") {
                            // Navigate to profile
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFE5E7EB))
                        SettingsRow("🔐", "Change Password", "Update your login credentials") {
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFE5E7EB))
                        SettingsRow("🚗", "My Vehicle", "Change your EV model") {}
                    }
                }
            }

            // Data Section
            item {
                Text("Data & Privacy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
            }
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column {
                        SettingsRow("🗑️", "Clear Local Data", "Reset app preferences and cache") {
                            showClearDialog = true
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFE5E7EB))
                        SettingsRow("📥", "Export My Data", "Download your charging history") {}
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFE5E7EB))
                        SettingsRow("⚠️", "Delete Account", "Permanently delete account & data", Color(0xFFEF4444)) {
                            showDeleteAccount = true
                        }
                    }
                }
            }

            // Support Section
            item {
                Text("Support", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
            }
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column {
                        SettingsRow("❓", "Help & FAQ", "Get answers to common questions") {}
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFE5E7EB))
                        SettingsRow("💬", "Send Feedback", "Help us improve the app") {}
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFE5E7EB))
                        SettingsRow("ℹ️", "About", "Version 2.0.0") { showAboutDialog = true }
                    }
                }
            }

            // Logout
            item {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        authVm.signOut()
                        onLogout()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    elevation = ButtonDefaults.buttonElevation(0.dp)
                ) {
                    Text("Sign Out", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                }
            }
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: String,
    title: String,
    subtitle: String,
    titleColor: Color = Color(0xFF111827),
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFECFDF5)),
            contentAlignment = Alignment.Center
        ) { Text(icon, fontSize = 18.sp) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = titleColor)
            Text(subtitle, fontSize = 12.sp, color = Color(0xFF6B7280))
        }
        Text("›", fontSize = 20.sp, color = Color(0xFF9CA3AF))
    }
}