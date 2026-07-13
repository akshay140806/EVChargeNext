package com.evchargenext.app.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.evchargenext.app.data.model.StationType
import com.evchargenext.app.data.repository.StationRepository
import com.evchargenext.app.data.repository.TamilNaduData
import com.google.android.gms.location.LocationServices

// Maps lat/lng to nearest Tamil Nadu city
internal fun nearestCity(lat: Double, lng: Double): String {
    val cityCoords = mapOf(
        "Chennai"     to Pair(13.0827, 80.2707),
        "Coimbatore"  to Pair(11.0168, 76.9558),
        "Madurai"     to Pair(9.9252,  78.1198),
        "Trichy"      to Pair(10.7905, 78.7047),
        "Salem"       to Pair(11.6643, 78.1460),
        "Tirunelveli" to Pair(8.7139,  77.7567),
        "Vellore"     to Pair(12.9165, 79.1325),
        "Erode"       to Pair(11.3410, 77.7172),
        "Thanjavur"   to Pair(10.7870, 79.1378),
        "Dindigul"    to Pair(10.3673, 77.9803)
    )
    var best = "Chennai"
    var bestDist = Double.MAX_VALUE
    cityCoords.forEach { (city, coord) ->
        val d = Math.sqrt(Math.pow(lat - coord.first, 2.0) + Math.pow(lng - coord.second, 2.0))
        if (d < bestDist) { bestDist = d; best = city }
    }
    return best
}

// Network payment info
private fun networkPayUrl(network: String): String = when (network) {
    "Tata Power" -> "https://www.tatapower-ez.com/"
    "Statiq"     -> "https://www.statiq.in/"
    "ChargeZone" -> "https://chargezone.in/"
    "Zeon Charging" -> "https://www.zeoncharging.com/"
    "Relux Electric" -> "https://reluxelectric.com/"
    else -> "https://evchargenext.com/"
}

private fun networkAppPackage(network: String): String = when (network) {
    "Tata Power"    -> "com.tatapower.ev"
    "Statiq"        -> "com.statiq.app"
    "ChargeZone"    -> "com.chargezone.app"
    "Zeon Charging" -> "com.zeon.charging"
    "Relux Electric"-> "com.relux.electric"
    else -> ""
}

@Composable
fun ChargingStationsScreen(networkFilter: String? = null, onBack: () -> Unit) {
    val context = LocalContext.current
    val stationRepo: StationRepository = viewModel()
    val stations by stationRepo.stations.collectAsStateWithLifecycle()
    val isLoading by stationRepo.isLoading.collectAsStateWithLifecycle()

    var selectedCity by remember { mutableStateOf("All") }
    var selectedType by remember { mutableStateOf("All") }
    var locationDetected by remember { mutableStateOf(false) }

    // Resolve network name from id
    val networkName = remember(networkFilter) {
        if (networkFilter == null) null
        else TamilNaduData.networks.find { it.id == networkFilter }?.name
    }
    var selectedNetwork by remember(networkName) { mutableStateOf(networkName ?: "All") }

    val fusedClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fusedClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null && !locationDetected) {
                    selectedCity = nearestCity(loc.latitude, loc.longitude)
                    locationDetected = true
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        stationRepo.fetchStations()
        stationRepo.fetchCities()
        stationRepo.fetchNetworks()
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {
            fusedClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null && !locationDetected) {
                    selectedCity = nearestCity(loc.latitude, loc.longitude)
                    locationDetected = true
                }
            }
        } else {
            locationPermLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val cities = listOf("All") + TamilNaduData.cities.drop(1)
    val networks = listOf("All") + stations.map { it.network }.distinct().sorted()

    val filtered = stations.filter { s ->
        (selectedCity == "All" || s.city == selectedCity) &&
        (selectedType == "All" || (selectedType == "City" && s.type == StationType.City) ||
            (selectedType == "Highway" && s.type == StationType.Highway)) &&
        (selectedNetwork == "All" || s.network == selectedNetwork)
    }

    val headerTitle = if (networkName != null) networkName else "Charging Stations"
    val headerColor = if (networkName != null) networkFgColor(networkName) else Color(0xFF10B981)

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF9FAFB))) {

        // Header
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(headerColor)
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(headerTitle, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "${filtered.size} stations · ${filtered.sumOf { it.availablePorts }} ports available",
                            fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f)
                        )
                        if (locationDetected && selectedCity != "All") {
                            Text(
                                "📍 $selectedCity",
                                fontSize = 11.sp, color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp).padding(end = 8.dp),
                        strokeWidth = 2.dp
                    )
                }
            }
        }

        HorizontalDivider(color = Color(0xFFF0F0F0))

        // City filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(cities) { city ->
                FilterPill(city, selectedCity == city, headerColor) { selectedCity = city }
            }
        }

        HorizontalDivider(color = Color(0xFFF0F0F0))

        // Type filter
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("All", "City", "Highway").forEach { t ->
                FilterPill(t, selectedType == t, Color(0xFF2E7D32)) { selectedType = t }
            }
            if (networkName == null) {
                Spacer(Modifier.width(4.dp))
                Box(Modifier.width(1.dp).height(24.dp).background(Color(0xFFE0E0E0)))
                Spacer(Modifier.width(4.dp))
                networks.drop(1).forEach { n ->
                    FilterPill(n, selectedNetwork == n, networkFgColor(n)) { selectedNetwork = n }
                }
            }
        }

        HorizontalDivider(color = Color(0xFFF0F0F0))
        Spacer(Modifier.height(4.dp))

        // Station list
        if (filtered.isEmpty() && !isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⚡", fontSize = 48.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("No stations found", fontSize = 16.sp, color = Color.Gray)
                    Spacer(Modifier.height(8.dp))
                    if (selectedCity != "All") {
                        TextButton(onClick = { selectedCity = "All" }) {
                            Text("Show all cities", color = headerColor)
                        }
                    }
                    if (selectedNetwork != "All") {
                        TextButton(onClick = { selectedNetwork = "All" }) {
                            Text("Show all networks", color = headerColor)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { station ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 4 }
                    ) {
                        StationCard(station,
                            onNavigate = {
                                val uri = Uri.parse("geo:${station.lat},${station.lng}?q=${Uri.encode(station.name)}")
                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                            },
                            onPay = {
                                val pkg = networkAppPackage(station.network)
                                val intent = if (pkg.isNotBlank()) context.packageManager.getLaunchIntentForPackage(pkg) else null
                                if (intent != null) context.startActivity(intent)
                                else context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(networkPayUrl(station.network))))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterPill(label: String, selected: Boolean, activeColor: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) activeColor else Color.White,
        border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDDDDDD)),
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Text(
            label,
            color = if (selected) Color.White else Color(0xFF555555),
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StationCard(station: ChargingStation, onNavigate: () -> Unit, onPay: () -> Unit) {
    val fgColor = networkFgColor(station.network)
    val bgColor = networkBgColor(station.network)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                // Network logo box
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(networkLogoEmoji(station.network), fontSize = 24.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        station.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF0D0D0D),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        station.address,
                        fontSize = 12.sp,
                        color = Color(0xFF757575),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            station.network,
                            fontSize = 10.sp,
                            color = fgColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(bgColor, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                        Text(
                            if (station.type == StationType.Highway) "🛣 Highway" else "🏙 City",
                            fontSize = 10.sp,
                            color = Color(0xFF757575),
                            modifier = Modifier
                                .background(Color(0xFFF5F5F5), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                // Port availability + rating
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val available = station.availablePorts > 0
                    Text(
                        "${station.availablePorts}/${station.totalPorts}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (available) Color(0xFF2E7D32) else Color(0xFFC62828),
                        modifier = Modifier
                            .background(
                                if (available) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                    Text(
                        if (available) "Available" else "Occupied",
                        fontSize = 9.sp,
                        color = if (available) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                    Text("★ ${"%.1f".format(station.rating)}", fontSize = 11.sp, color = Color(0xFF9E9E9E))
                }
            }

            Spacer(Modifier.height(10.dp))

            // Charger chips with price
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                station.chargers.forEach { charger ->
                    Column(
                        modifier = Modifier
                            .background(bgColor, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(charger.power, color = fgColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(charger.price, color = fgColor.copy(alpha = 0.7f), fontSize = 10.sp)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Action buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onNavigate,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = fgColor),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text("🗺", fontSize = 18.sp)
                    Spacer(Modifier.width(4.dp))
                    Text("Navigate", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onPay,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = fgColor),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text("Pay / Charge", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

fun networkLogoEmoji(network: String): String = when (network) {
    "Tata Power"     -> "⚡"
    "Statiq"         -> "🔋"
    "ChargeZone"     -> "🟠"
    "Zeon Charging"  -> "🔌"
    "Relux Electric" -> "⚡"
    else -> "🔌"
}

fun networkColor(network: String): Color = networkFgColor(network)
fun networkEmoji(network: String): String = networkLogoEmoji(network)