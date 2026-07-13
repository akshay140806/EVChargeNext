package com.evchargenext.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.evchargenext.app.data.repository.StationRepository
import com.evchargenext.app.data.repository.TamilNaduData

// Network payment deep-links / app package names
private data class NetworkInfo(
    val id: String,
    val name: String,
    val logo: String,          // emoji logo
    val bgColor: Color,
    val fgColor: Color,
    val appPackage: String,    // Play Store / app package
    val payUrl: String,        // deep-link or web URL
    val tagline: String
)

private val networkInfoList = listOf(
    NetworkInfo("tata", "Tata Power", "⚡", Color(0xFFE8F0FE), Color(0xFF1565C0),
        "com.tatapower.ev", "https://www.tatapower-ez.com/", "Fast & Ultra-fast DC"),
    NetworkInfo("statiq", "Statiq", "🔋", Color(0xFFE8F5E9), Color(0xFF2E7D32),
        "com.statiq.app", "https://www.statiq.in/", "City & Highway AC/DC"),
    NetworkInfo("chargezone", "ChargeZone", "🟠", Color(0xFFFFF3E0), Color(0xFFE65100),
        "com.chargezone.app", "https://chargezone.in/", "Ultra-fast 60kW DC"),
    NetworkInfo("zeon", "Zeon Charging", "🔌", Color(0xFFF3E5F5), Color(0xFF6A1B9A),
        "com.zeon.charging", "https://www.zeoncharging.com/", "Highway network"),
    NetworkInfo("relux", "Relux Electric", "⚡", Color(0xFFFFEBEE), Color(0xFFC62828),
        "com.relux.electric", "https://reluxelectric.com/", "Premium CCS2 stations")
)

@Composable
fun ChargingNetworksScreen(onBack: () -> Unit, onNetworkSelected: (String) -> Unit) {
    val stationRepo: StationRepository = viewModel()
    val allStations by stationRepo.stations.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        stationRepo.fetchStations()
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF9FAFB))) {
        // Header
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF10B981), Color(0xFF059669))))
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                }
                Column {
                    Text("Charging Networks", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("${networkInfoList.size} networks · ${allStations.size} stations in Tamil Nadu",
                        fontSize = 12.sp, color = Color(0xFFBBDEFB))
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(networkInfoList) { info ->
                val networkStations = allStations.filter { it.network == info.name }
                val totalPorts = networkStations.sumOf { it.totalPorts }
                val availablePorts = networkStations.sumOf { it.availablePorts }
                val stationCount = networkStations.size
                val minPrice = networkStations.flatMap { it.chargers }.mapNotNull {
                    it.price.replace("₹", "").replace("/kWh", "").trim().toDoubleOrNull()
                }.minOrNull()
                val maxPrice = networkStations.flatMap { it.chargers }.mapNotNull {
                    it.price.replace("₹", "").replace("/kWh", "").trim().toDoubleOrNull()
                }.maxOrNull()

                NetworkCard(
                    info = info,
                    stationCount = stationCount,
                    totalPorts = totalPorts,
                    availablePorts = availablePorts,
                    minPrice = minPrice,
                    maxPrice = maxPrice,
                    onViewStations = { onNetworkSelected(info.id) },
                    onPayNow = {
                        // Try to open the network's app, fall back to web
                        val intent = context.packageManager.getLaunchIntentForPackage(info.appPackage)
                        if (intent != null) {
                            context.startActivity(intent)
                        } else {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(info.payUrl)))
                        }
                    }
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun NetworkCard(
    info: NetworkInfo,
    stationCount: Int,
    totalPorts: Int,
    availablePorts: Int,
    minPrice: Double?,
    maxPrice: Double?,
    onViewStations: () -> Unit,
    onPayNow: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column {
            // Color top banner
            Box(
                modifier = Modifier.fillMaxWidth().height(5.dp)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                    .background(info.fgColor)
            )

            Column(modifier = Modifier.padding(16.dp)) {
                // Logo row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp))
                            .background(info.bgColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(info.logo, fontSize = 28.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(info.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1A1A1A))
                        Text(info.tagline, fontSize = 12.sp, color = Color(0xFF6B7280))
                        if (minPrice != null && maxPrice != null) {
                            val priceText = if (minPrice == maxPrice) "₹${"%.0f".format(minPrice)}/kWh"
                                else "₹${"%.0f".format(minPrice)}–${"%.0f".format(maxPrice)}/kWh"
                            Text(priceText, fontSize = 12.sp, color = info.fgColor, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(info.bgColor)
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    NetworkStatBox("$stationCount", "Stations", info.fgColor)
                    Box(Modifier.width(1.dp).height(32.dp).background(info.fgColor.copy(alpha = 0.2f)))
                    NetworkStatBox("$totalPorts", "Total Ports", info.fgColor)
                    Box(Modifier.width(1.dp).height(32.dp).background(info.fgColor.copy(alpha = 0.2f)))
                    NetworkStatBox(
                        "$availablePorts",
                        "Available",
                        if (availablePorts > 0) Color(0xFF10B981) else Color(0xFFEF4444)
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Action buttons
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onViewStations,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = info.fgColor),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, info.fgColor)
                    ) {
                        Text("View Stations", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onPayNow,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = info.fgColor),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("Pay / Open App", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun NetworkStatBox(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = color)
        Text(label, fontSize = 10.sp, color = color.copy(alpha = 0.7f))
    }
}