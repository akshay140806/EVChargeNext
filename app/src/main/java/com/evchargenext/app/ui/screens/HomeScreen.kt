package com.evchargenext.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.evchargenext.app.data.repository.StationRepository
import com.evchargenext.app.data.repository.TamilNaduData
import com.evchargenext.app.ui.viewmodel.AuthViewModel
import com.google.android.gms.location.LocationServices

@Composable
fun HomeScreen(
    authVm: AuthViewModel,
    stationRepo: StationRepository = viewModel(),
    onChargingStations: () -> Unit,
    onNetworks: () -> Unit,
    onTripPlanner: () -> Unit,
    onServiceCenters: () -> Unit,
    onCommunity: () -> Unit,
    onProfile: () -> Unit
) {
    val context = LocalContext.current
    val user by authVm.currentUser.collectAsStateWithLifecycle()
    val stations by stationRepo.stations.collectAsStateWithLifecycle()
    var nearbyCity by remember { mutableStateOf("Chennai") }
    var selectedNav by remember { mutableStateOf(0) }

    val fusedClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fusedClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) nearbyCity = nearestCity(loc.latitude, loc.longitude)
            }
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {
            fusedClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) nearbyCity = nearestCity(loc.latitude, loc.longitude)
            }
        } else {
            locationPermLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        stationRepo.fetchStations()
    }

    val nearbyStations = stations.filter { it.city == nearbyCity }.take(5)
        .ifEmpty { stations.take(5) }

    Scaffold(
        containerColor = Color(0xFFF9FAFB),
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = Color.White) {
                Row(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().height(60.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavItem("Home", selectedNav == 0) { selectedNav = 0 }
                    BottomNavItem("Stations", selectedNav == 1) { selectedNav = 1; onChargingStations() }
                    BottomNavItem("Trip", selectedNav == 2) { selectedNav = 2; onTripPlanner() }
                    BottomNavItem("Community", selectedNav == 3) { selectedNav = 3; onCommunity() }
                    BottomNavItem("Profile", selectedNav == 4) { selectedNav = 4; onProfile() }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(Color(0xFFF9FAFB)),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Hi, ${user?.name?.split(" ")?.firstOrNull() ?: "EV Owner"} 👋",
                            fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                        Text("Tamil Nadu EV Network", fontSize = 13.sp, color = Color(0xFF6B7280))
                    }
                    Box(
                        modifier = Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF10B981)).clickable { onProfile() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(user?.name?.firstOrNull()?.toString()?.uppercase() ?: "?",
                            color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(12.dp)).background(Color(0xFFF3F4F6))
                        .clickable { onChargingStations() }.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Search charging stations...", fontSize = 14.sp, color = Color(0xFF9CA3AF))
                }
                Spacer(Modifier.height(20.dp))
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(16.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF059669)))).padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatItem("${stations.size}", "Stations")
                    Box(Modifier.width(1.dp).height(32.dp).background(Color.White.copy(alpha = 0.2f)))
                    StatItem("${stations.sumOf { it.availablePorts }}", "Available")
                    Box(Modifier.width(1.dp).height(32.dp).background(Color.White.copy(alpha = 0.2f)))
                    StatItem("${TamilNaduData.cities.size - 1}", "Cities")
                    Box(Modifier.width(1.dp).height(32.dp).background(Color.White.copy(alpha = 0.2f)))
                    StatItem("${TamilNaduData.networks.size}", "Networks")
                }
                Spacer(Modifier.height(24.dp))
            }

            item {
                Text("Quick Actions", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827),
                    modifier = Modifier.padding(horizontal = 20.dp))
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActionTile("Charging\nStations", Color(0xFFECFDF5), Color(0xFF10B981), Icons.Default.Home, Modifier.weight(1f), onChargingStations)
                    ActionTile("Networks", Color(0xFFECFDF5), Color(0xFF10B981), Icons.Default.Map, Modifier.weight(1f), onNetworks)
                    ActionTile("Trip\nPlanner", Color(0xFFECFDF5), Color(0xFF10B981), Icons.Default.Map, Modifier.weight(1f), onTripPlanner)
                    ActionTile("Service\nCenters", Color(0xFFECFDF5), Color(0xFF10B981), Icons.Default.Person, Modifier.weight(1f), onServiceCenters)
                }
                Spacer(Modifier.height(28.dp))
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Nearby Stations", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                        Text("📍 $nearbyCity", fontSize = 12.sp, color = Color(0xFF10B981))
                    }
                    Text("See all", fontSize = 13.sp, color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onChargingStations() })
                }
                Spacer(Modifier.height(12.dp))
            }

            items(nearbyStations) { station ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)
                        .clickable { onChargingStations() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(networkBgColor(station.network)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(networkLogoEmoji(station.network), fontSize = 22.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(station.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                            color = Color(0xFF111827), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(station.address, fontSize = 12.sp, color = Color(0xFF6B7280),
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            station.chargers.take(2).forEach { c ->
                                Text("${c.power} · ${c.price}", fontSize = 10.sp, color = networkFgColor(station.network),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.background(networkBgColor(station.network), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        val available = station.availablePorts > 0
                        Text("${station.availablePorts}/${station.totalPorts}", fontSize = 13.sp, fontWeight = FontWeight.Bold,
                            color = if (available) Color(0xFF10B981) else Color(0xFFEF4444),
                            modifier = Modifier.background(
                                if (available) Color(0xFFECFDF5) else Color(0xFFFEF2F2), RoundedCornerShape(6.dp)
                            ).padding(horizontal = 8.dp, vertical = 4.dp))
                        Spacer(Modifier.height(2.dp))
                        Text(if (available) "Available" else "Occupied",
                            fontSize = 9.sp, color = if (available) Color(0xFF10B981) else Color(0xFFEF4444))
                        Spacer(Modifier.height(2.dp))
                        Text("★ ${"%.1f".format(station.rating)}", fontSize = 11.sp, color = Color(0xFF9CA3AF))
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = Color(0xFFE5E7EB))
            }

            item {
                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(16.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF7B1FA2))))
                        .clickable { onCommunity() }.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("EV Community", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("Connect with mechanics, showroom staff & EV owners",
                            color = Color(0xFFBBDEFB), fontSize = 12.sp, lineHeight = 18.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val iconColor = if (selected) Color(0xFF10B981) else Color(0xFF9CA3AF)
        when (label) {
            "Home" -> Icon(Icons.Default.Home, null, tint = iconColor, modifier = Modifier.size(22.dp))
            "Stations" -> Icon(Icons.Default.Map, null, tint = iconColor, modifier = Modifier.size(22.dp))
            "Trip" -> Icon(Icons.Default.Map, null, tint = iconColor, modifier = Modifier.size(22.dp))
            "Community" -> Icon(Icons.Default.Person, null, tint = iconColor, modifier = Modifier.size(22.dp))
            "Profile" -> Icon(Icons.Default.Person, null, tint = iconColor, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(3.dp))
        Text(label, fontSize = 10.sp, color = if (selected) Color(0xFF10B981) else Color(0xFF9CA3AF),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun StatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, color = Color(0xFFBBDEFB), fontSize = 11.sp)
    }
}

@Composable
private fun ActionTile(label: String, bg: Color, fg: Color, iconRes: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(14.dp)).background(bg).clickable(onClick = onClick).padding(12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(fg.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) { Icon(iconRes, null, tint = fg, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.height(8.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF111827), lineHeight = 15.sp)
    }
}

fun networkBgColor(network: String): Color = when (network) {
    "Tata Power" -> Color(0xFFE8F0FE)
    "Statiq" -> Color(0xFFE8F5E9)
    "ChargeZone" -> Color(0xFFFFF3E0)
    "Zeon Charging" -> Color(0xFFF3E5F5)
    "Relux Electric" -> Color(0xFFFFEBEE)
    else -> Color(0xFFF5F5F5)
}

fun networkFgColor(network: String): Color = when (network) {
    "Tata Power" -> Color(0xFF1565C0)
    "Statiq" -> Color(0xFF2E7D32)
    "ChargeZone" -> Color(0xFFE65100)
    "Zeon Charging" -> Color(0xFF6A1B9A)
    "Relux Electric" -> Color(0xFFC62828)
    else -> Color(0xFF455A64)
}

fun networkLogoEmoji(network: String): String = when (network) {
    "Tata Power"     -> "⚡"
    "Statiq"         -> "🔋"
    "ChargeZone"     -> "🟠"
    "Zeon Charging"  -> "🔌"
    "Relux Electric" -> "⚡"
    else -> "🔌"
}