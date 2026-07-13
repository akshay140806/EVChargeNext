package com.evchargenext.app.ui.screens.dashboard

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.evchargenext.app.data.model.ChargingStation
import com.evchargenext.app.data.model.StationStatus
import com.evchargenext.app.data.model.StationType
import com.evchargenext.app.ui.screens.nearestCity
import com.evchargenext.app.ui.screens.networkBgColor
import com.evchargenext.app.ui.screens.networkFgColor
import com.evchargenext.app.ui.screens.networkLogoEmoji
import com.evchargenext.app.ui.viewmodel.DashboardViewModel
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    userName: String,
    onProfile: () -> Unit,
    onAnalytics: () -> Unit,
    onMessages: () -> Unit,
    onConnections: () -> Unit,
    onSettings: () -> Unit
) {
    val vm: DashboardViewModel = viewModel()
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val stations by vm.filteredStations.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val selectedCity by vm.selectedCity.collectAsStateWithLifecycle()
    val selectedNetwork by vm.selectedNetwork.collectAsStateWithLifecycle()
    val cities by vm.cities.collectAsStateWithLifecycle()
    val networks by vm.networks.collectAsStateWithLifecycle()
    val totalAvailablePorts by vm.totalAvailablePorts.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var detectedCity by remember { mutableStateOf("") }
    var showCrowdDialog by remember { mutableStateOf<String?>(null) }
    var showBottomSheet by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val fusedClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fusedClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    detectedCity = nearestCity(loc.latitude, loc.longitude)
                    vm.setCity(detectedCity)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {
            fusedClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    detectedCity = nearestCity(loc.latitude, loc.longitude)
                    vm.setCity(detectedCity)
                }
            }
        } else {
            locationPermLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    if (showCrowdDialog != null) {
        CrowdStatusDialog(
            stationId = showCrowdDialog!!,
            userName = userName,
            onDismiss = { showCrowdDialog = null },
            onBroadcast = { id, msg -> vm.broadcastStatus(id, msg, userName); showCrowdDialog = null }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "EV Charge Next",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            if (detectedCity.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "📍 $detectedCity",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "${stations.size} stations",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                Text(
                                    "Tamil Nadu EV Network",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = onAnalytics) {
                            Icon(Icons.Default.Assessment, null, tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = onMessages) {
                            Icon(Icons.Default.Chat, null, tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onProfile() }) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    userName.firstOrNull()?.toString()?.uppercase() ?: "?",
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        bottomBar = {
            Surface(
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(64.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavBarItem("Home", true) {}
                    NavBarItem("Messages", false) { onMessages() }
                    NavBarItem("Community", false) { onConnections() }
                    NavBarItem("Settings", false) { onSettings() }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Stats bar
            if (!uiState.isLoading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    QuickStat("${uiState.stations.size}", "Stations", MaterialTheme.colorScheme.primary)
                    QuickStat("$totalAvailablePorts", "Free", Color(0xFF10B981))
                    QuickStat(selectedTab.name, "Type", MaterialTheme.colorScheme.secondary)
                }
            }

            // Tabs
            TabRow(
                selectedTabIndex = if (selectedTab == StationType.City) 0 else 1,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == StationType.City,
                    onClick = { vm.setTab(StationType.City) },
                    text = {
                        Text(
                            "City",
                            fontWeight = if (selectedTab == StationType.City) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
                Tab(
                    selected = selectedTab == StationType.Highway,
                    onClick = { vm.setTab(StationType.Highway) },
                    text = {
                        Text(
                            "Highway",
                            fontWeight = if (selectedTab == StationType.Highway) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }

            // City filter
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(cities) { city ->
                    ModernFilterChip(
                        label = city,
                        selected = selectedCity == city,
                        onClick = { vm.setCity(city) }
                    )
                }
            }

            // Network filter
            if (networks.size > 1) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(networks) { network ->
                        ModernFilterChip(
                            label = network,
                            selected = selectedNetwork == network,
                            onClick = { vm.setNetwork(network) },
                            isSecondary = true
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            // Station list
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (stations.isEmpty()) {
                EmptyState()
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(stations, key = { it.id }) { station ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 4 }
                        ) {
                            StationCard(
                                station = station,
                                onNavigate = {
                                    val uri = Uri.parse("geo:${station.lat},${station.lng}?q=${Uri.encode(station.name)}")
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                },
                                onDeepLink = {
                                    openOperatorApp(context, station.network, station.lat, station.lng)
                                },
                                onCrowdSource = { showCrowdDialog = station.id }
                            )
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }
}

@Composable
private fun NavBarItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val iconColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        when (label) {
            "Home" -> Icon(Icons.Default.Home, null, tint = iconColor)
            "Messages" -> Icon(Icons.Default.Chat, null, tint = iconColor)
            "Community" -> Icon(Icons.Default.Assessment, null, tint = iconColor)
            "Settings" -> Icon(Icons.Default.Settings, null, tint = iconColor)
        }
        Text(
            label,
            fontSize = 11.sp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun QuickStat(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = color
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ModernFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    isSecondary: Boolean = false
) {
    Surface(
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = when {
            selected && !isSecondary -> MaterialTheme.colorScheme.primary
            selected && isSecondary -> MaterialTheme.colorScheme.secondaryContainer
            else -> MaterialTheme.colorScheme.surface
        },
        border = if (!selected) androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        ) else null
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = when {
                selected && !isSecondary -> MaterialTheme.colorScheme.onPrimary
                selected && isSecondary -> MaterialTheme.colorScheme.onSecondaryContainer
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
    }
}

@Composable
private fun EmptyState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("⚡", fontSize = 56.sp)
            Spacer(Modifier.height(12.dp))
            Text(
                "No stations found",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { /* Reset filters */ }) {
                Text("Reset filters", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// StationCard and CrowdStatusDialog remain the same

@Composable
private fun CrowdStatusDialog(
    stationId: String,
    userName: String,
    onDismiss: () -> Unit,
    onBroadcast: (String, String) -> Unit
) {
    var selectedMessage by remember { mutableStateOf("Station is Occupied") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                "Broadcast Live Status",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Help other EV owners:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                listOf(
                    "Station is Occupied",
                    "About to complete charging - 10 mins remaining",
                    "Station Available - Just arrived",
                    "Queue of 1-2 vehicles ahead",
                    "Charger not working - Avoid this station"
                ).forEach { msg ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedMessage = msg }
                            .background(
                                if (selectedMessage == msg) MaterialTheme.colorScheme.primaryContainer
                                else Color.Transparent
                            )
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedMessage == msg,
                            onClick = { selectedMessage = msg },
                            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            msg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onBroadcast(stationId, selectedMessage) },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Broadcast", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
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

// StationCard component with modern design
@Composable
fun StationCard(
    station: ChargingStation,
    onNavigate: () -> Unit,
    onDeepLink: () -> Unit,
    onCrowdSource: () -> Unit
) {
    val fgColor = networkFgColor(station.network)
    val bgColor = networkBgColor(station.network)
    val statusColor = when (station.stationStatus) {
        StationStatus.AVAILABLE -> Color(0xFF10B981)
        StationStatus.OCCUPIED -> Color(0xFFEF4444)
        StationStatus.COMPLETING_SOON -> Color(0xFFF59E0B)
    }
    val statusLabel = when (station.stationStatus) {
        StationStatus.AVAILABLE -> "Available"
        StationStatus.OCCUPIED -> "Occupied"
        StationStatus.COMPLETING_SOON -> "Completing Soon"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(networkLogoEmoji(station.network), fontSize = 24.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(station.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(2.dp))
                    Text(station.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(station.network, fontSize = 10.sp, color = fgColor, fontWeight = FontWeight.Bold,
                            modifier = Modifier.background(bgColor, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
                        Text(if (station.type == StationType.Highway) "Highway" else "City",
                            fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(statusColor.copy(alpha = 0.12f)).padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("${station.availablePorts}/${station.totalPorts}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = statusColor)
                    }
                    Text(statusLabel, fontSize = 9.sp, color = statusColor, fontWeight = FontWeight.Medium)
                    Text("★ ${"%.1f".format(station.rating)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (station.crowdStatus.isNotBlank() && System.currentTimeMillis() - station.crowdTimestamp < 30 * 60 * 1000L) {
                Spacer(Modifier.height(8.dp))
                Card(colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.08f)), shape = RoundedCornerShape(8.dp)) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("📢", fontSize = 14.sp)
                        Spacer(Modifier.width(6.dp))
                        Text(station.crowdStatus, fontSize = 12.sp, color = statusColor, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                station.chargers.forEach { charger ->
                    Column(
                        modifier = Modifier.background(bgColor, RoundedCornerShape(8.dp)).padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(charger.power, color = fgColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(charger.price, color = fgColor.copy(alpha = 0.7f), fontSize = 10.sp)
                    }
                }
            }
            if (station.amenities.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    station.amenities.take(4).forEach { amenity ->
                        Text(amenity, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onNavigate, modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = fgColor)) {
                    Text("Navigate", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Button(onClick = onDeepLink, modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.buttonColors(containerColor = fgColor)) {
                    Text("Charge", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                OutlinedButton(onClick = onCrowdSource, modifier = Modifier.height(42.dp),
                    shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)) {
                    Text("📢", fontSize = 16.sp)
                }
            }
        }
    }
}

private fun openOperatorApp(context: android.content.Context, network: String, lat: Double, lng: Double) {
    val pkg = when (network) {
        "Tata Power" -> "com.tatapower.ev"
        "Statiq" -> "com.statiq.app"
        "ChargeZone" -> "com.chargezone.app"
        "Zeon Charging" -> "com.zeon.charging"
        "Relux Electric" -> "com.relux.electric"
        else -> ""
    }
    if (pkg.isNotBlank()) {
        try {
            val intent = context.packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                context.startActivity(intent)
                return
            }
        } catch (_: Exception) {
        }
    }
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:$lat,$lng?q=$lat,$lng")))
}
