package com.evchargenext.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.evchargenext.app.data.repository.TamilNaduData
import com.evchargenext.app.ui.viewmodel.AuthViewModel

@Composable
fun ProfileScreen(vm: AuthViewModel, onBack: () -> Unit, onLogout: () -> Unit) {
    val user by vm.currentUser.collectAsStateWithLifecycle()
    var showAbout by remember { mutableStateOf(false) }
    var showCarPicker by remember { mutableStateOf(false) }
    var uploadStatus by remember { mutableStateOf("") }

    val licensePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { vm.uploadVerificationDoc(it, "license") { ok, msg -> uploadStatus = if (ok) "✅ License uploaded" else "❌ $msg" } }
    }
    val rcPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { vm.uploadVerificationDoc(it, "rc") { ok, msg -> uploadStatus = if (ok) "✅ RC uploaded" else "❌ $msg" } }
    }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { vm.uploadVerificationDoc(it, "profile") { ok, msg -> uploadStatus = if (ok) "✅ Photo updated" else "❌ $msg" } }
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("EV Charge Next", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column {
                    Text("Version 2.0.0", fontSize = 13.sp, color = Color(0xFF6B7280))
                    Spacer(Modifier.height(8.dp))
                    Text("A unified EV charging platform for Tamil Nadu & India.", fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Aggregates Tata Power, Statiq, ChargeZone, Zeon & Relux Electric.", fontSize = 13.sp, color = Color(0xFF6B7280))
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Text("Developed by", fontSize = 12.sp, color = Color(0xFF6B7280))
                    Text("Akshay", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                    Spacer(Modifier.height(4.dp))
                    Text("© 2025 EV Charge Next", fontSize = 12.sp, color = Color(0xFF6B7280))
                }
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) {
                    Text("Close", color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (showCarPicker) {
        CarPickerSheet(
            onDismiss = { showCarPicker = false },
            onSelect = { brand, model -> vm.updateCar(model, brand); showCarPicker = false }
        )
        return
    }

    var editMode by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf(user?.name ?: "") }
    var editEmail by remember { mutableStateOf(user?.email ?: "") }
    var editPhone by remember { mutableStateOf(user?.phone ?: "") }

    LaunchedEffect(user) {
        if (!editMode) {
            editName = user?.name ?: ""
            editEmail = user?.email ?: ""
            editPhone = user?.phone ?: ""
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF9FAFB)),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Modern Header with green gradient
        item {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF10B981), Color(0xFF059669))))
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                        }
                        Text("My Profile", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Avatar
                        Box(
                            modifier = Modifier.size(72.dp).clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable { photoPicker.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            if (user?.profilePhotoUrl?.isNotBlank() == true) {
                                AsyncImage(model = user?.profilePhotoUrl, contentDescription = null,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    contentScale = ContentScale.Crop)
                            } else {
                                Text(user?.name?.firstOrNull()?.toString() ?: "?",
                                    color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(user?.name ?: "EV Owner", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(user?.email?.ifBlank { user?.phone } ?: "", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VerifiedBadge("License", user?.licenseUrl?.isNotBlank() == true)
                                VerifiedBadge("RC", user?.rcUrl?.isNotBlank() == true)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        ProfileStat("0", "Trips")
                        ProfileStat("0", "Charges")
                        ProfileStat("0 km", "Driven")
                    }
                }
            }
        }

        // Upload status
        if (uploadStatus.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (uploadStatus.startsWith("✅")) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
                    )
                ) {
                    Text(uploadStatus, modifier = Modifier.padding(12.dp), fontSize = 13.sp,
                        color = if (uploadStatus.startsWith("✅")) Color(0xFF059669) else Color(0xFFEF4444))
                }
            }
        }

        // My Car
        item {
            ProfileSection("My EV") {
                if (user?.carModel?.isNotBlank() == true) {
                    val car = TamilNaduData.evCars.find { it.model == user?.carModel }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(car?.emoji ?: "🚗", fontSize = 36.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("${user?.carBrand} ${user?.carModel}",
                                fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF111827))
                            if (car != null) {
                                Text("Range: ~${car.rangeKm} km", fontSize = 12.sp, color = Color(0xFF6B7280))
                                Text("Battery: ${car.batteryKwh} kWh", fontSize = 12.sp, color = Color(0xFF6B7280))
                            }
                        }
                        TextButton(onClick = { showCarPicker = true }) {
                            Text("Change", color = Color(0xFF10B981), fontSize = 13.sp)
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(16.dp).clickable { showCarPicker = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🚗", fontSize = 36.sp)
                            Spacer(Modifier.height(6.dp))
                            Text("Add Your EV", fontWeight = FontWeight.SemiBold, color = Color(0xFF10B981))
                            Text("Tap to select your car", fontSize = 12.sp, color = Color(0xFF6B7280))
                        }
                    }
                }
            }
        }

        // Verification
        item {
            ProfileSection("Verification") {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModernVerificationRow(
                        icon = "📋", title = "Driving License",
                        uploaded = user?.licenseUrl?.isNotBlank() == true,
                        onUpload = { licensePicker.launch("image/*") }
                    )
                    HorizontalDivider(color = Color(0xFFF3F4F6))
                    ModernVerificationRow(
                        icon = "🚗", title = "RC Copy",
                        uploaded = user?.rcUrl?.isNotBlank() == true,
                        onUpload = { rcPicker.launch("image/*") }
                    )
                    HorizontalDivider(color = Color(0xFFF3F4F6))
                    ModernVerificationRow(
                        icon = "🪪", title = "Profile Photo",
                        uploaded = user?.profilePhotoUrl?.isNotBlank() == true,
                        onUpload = { photoPicker.launch("image/*") }
                    )
                }
            }
        }

        // Account details
        item {
            ProfileSection("Account Details") {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Personal Info", fontSize = 13.sp, color = Color(0xFF6B7280))
                        TextButton(onClick = {
                            if (editMode) vm.updateProfile(editName, editEmail, editPhone)
                            editMode = !editMode
                        }) {
                            Text(if (editMode) "Save" else "Edit",
                                color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                        }
                    }

                    if (editMode) {
                        OutlinedTextField(value = editName, onValueChange = { editName = it },
                            label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF10B981)))
                        OutlinedTextField(value = editEmail, onValueChange = { editEmail = it },
                            label = { Text("Email") }, modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF10B981)))
                        OutlinedTextField(value = editPhone, onValueChange = { editPhone = it },
                            label = { Text("Phone") }, modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF10B981)))
                    } else {
                        ModernInfoRow("Name", user?.name ?: "")
                        ModernInfoRow("Email", user?.email ?: "")
                        ModernInfoRow("Phone", user?.phone ?: "")
                        ModernInfoRow("Aadhaar", "[Aadhaar Verification Integration Omitted / Redacted for Privacy Requirements]")
                    }
                }
            }
        }

        // Settings
        item {
            ProfileSection("Settings") {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    ModernSettingsRow("Notifications") {}
                    ModernSettingsRow("About App") { showAbout = true }
                }
            }
        }

        // Logout
        item {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { vm.signOut(); onLogout() },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Text("Sign Out", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CarPickerSheet(onDismiss: () -> Unit, onSelect: (String, String) -> Unit) {
    val brands = TamilNaduData.evCars.map { it.brand }.distinct()
    var selectedBrand by remember { mutableStateOf(brands.first()) }
    val carsForBrand = TamilNaduData.evCars.filter { it.brand == selectedBrand }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF9FAFB))) {
        Box(
            modifier = Modifier.fillMaxWidth().background(Color(0xFF10B981))
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                    Text("Select Your EV", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Brand selector
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(brands) { brand ->
                Surface(
                    selected = selectedBrand == brand,
                    onClick = { selectedBrand = brand },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selectedBrand == brand) Color(0xFF10B981) else Color.White,
                    border = if (selectedBrand != brand) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)) else null
                ) {
                    Text(brand,
                        color = if (selectedBrand == brand) Color.White else Color(0xFF111827),
                        fontWeight = if (selectedBrand == brand) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(carsForBrand) { car ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSelect(car.brand, car.model) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(60.dp).clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFECFDF5)),
                            contentAlignment = Alignment.Center
                        ) { Text(car.emoji, fontSize = 32.sp) }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(car.model, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF111827))
                            Text(car.brand, fontSize = 13.sp, color = Color(0xFF10B981))
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CarSpec("🔋 ${car.batteryKwh} kWh")
                                CarSpec("📍 ~${car.rangeKm} km")
                            }
                        }
                        Text("›", fontSize = 22.sp, color = Color(0xFF6B7280))
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun CarSpec(text: String) {
    Box(
        modifier = Modifier.background(Color(0xFFECFDF5), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) { Text(text, fontSize = 11.sp, color = Color(0xFF10B981)) }
}

@Composable
private fun ModernVerificationRow(icon: String, title: String, uploaded: Boolean, onUpload: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 20.sp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF111827))
                Text(if (uploaded) "Uploaded ✅" else "Not uploaded", fontSize = 12.sp,
                    color = if (uploaded) Color(0xFF10B981) else Color(0xFF6B7280))
            }
        }
        Button(
            onClick = onUpload,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (uploaded) Color(0xFFECFDF5) else Color(0xFF10B981),
                contentColor = if (uploaded) Color(0xFF10B981) else Color.White
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            elevation = ButtonDefaults.buttonElevation(0.dp)
        ) { Text(if (uploaded) "Re-upload" else "Upload", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun VerifiedBadge(label: String, verified: Boolean) {
    Box(
        modifier = Modifier.background(
            if (verified) Color(0xFF10B981).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.15f),
            RoundedCornerShape(6.dp)
        ).padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(label, fontSize = 10.sp, color = if (verified) Color(0xFFD1FAE5) else Color(0xFFBBF7D0))
    }
}

@Composable
private fun ProfileSection(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF111827),
                modifier = Modifier.padding(start = 14.dp, top = 14.dp, end = 14.dp, bottom = 4.dp))
            content()
        }
    }
}

@Composable
private fun ProfileStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
    }
}

@Composable
private fun ModernInfoRow(label: String, value: String) {
    if (value.isBlank()) return
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column {
            Text(label, fontSize = 11.sp, color = Color(0xFF6B7280))
            Text(value, fontSize = 14.sp, color = Color(0xFF111827), fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun ModernSettingsRow(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFECFDF5)),
                contentAlignment = Alignment.Center
            ) { Text("⚙️", fontSize = 16.sp) }
            Spacer(Modifier.width(12.dp))
            Text(label, fontSize = 14.sp, color = Color(0xFF111827))
        }
        Text("›", fontSize = 20.sp, color = Color(0xFF6B7280))
    }
}
