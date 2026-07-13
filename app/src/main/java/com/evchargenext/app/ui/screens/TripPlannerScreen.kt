package com.evchargenext.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evchargenext.app.data.model.TripResult
import com.evchargenext.app.data.repository.TamilNaduData
import com.evchargenext.app.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripPlannerScreen(onBack: () -> Unit, authVm: AuthViewModel? = null) {
    val cities = TamilNaduData.cities.drop(1)
    val allVehicles = TamilNaduData.evCars

    // Try to match account vehicle
    val accountUser by (authVm?.currentUser ?: kotlinx.coroutines.flow.MutableStateFlow(null)).collectAsState()
    val accountVehicle = remember(accountUser) {
        val brand = accountUser?.carBrand?.trim() ?: ""
        val model = accountUser?.carModel?.trim() ?: ""
        if (brand.isNotBlank() && model.isNotBlank())
            allVehicles.find { it.brand.equals(brand, ignoreCase = true) && it.model.equals(model, ignoreCase = true) }
        else null
    }

    var fromExpanded    by remember { mutableStateOf(false) }
    var toExpanded      by remember { mutableStateOf(false) }
    var vehicleExpanded by remember { mutableStateOf(false) }
    var fromCity  by remember { mutableStateOf("Chennai") }
    var toCity    by remember { mutableStateOf("Coimbatore") }
    var battery   by remember { mutableStateOf(80f) }
    var selectedVehicle by remember(accountVehicle) {
        mutableStateOf(accountVehicle ?: TamilNaduData.defaultVehicle)
    }
    var tripResult by remember { mutableStateOf<TripResult?>(null) }
    var noRoute    by remember { mutableStateOf(false) }

    // Recalculate whenever battery or vehicle changes (live update)
    LaunchedEffect(fromCity, toCity, battery, selectedVehicle) {
        if (fromCity != toCity) {
            tripResult = TamilNaduData.planTrip(fromCity, toCity, battery.toInt(), selectedVehicle)
            noRoute = false
        } else {
            tripResult = null
            noRoute = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF9FAFB))) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF10B981), Color(0xFF059669))))
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Column {
                Text("Trip Planner", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Plan your EV journey", fontSize = 12.sp, color = Color(0xFFBBDEFB))
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Plan Your Journey", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF111827))
                    Spacer(Modifier.height(14.dp))

                    // Vehicle picker
                    ExposedDropdownMenuBox(expanded = vehicleExpanded, onExpandedChange = { vehicleExpanded = it }) {
                        OutlinedTextField(
                            value = "${selectedVehicle.emoji} ${selectedVehicle.displayName}",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Vehicle") },
                            supportingText = {
                                Text(
                                    "${selectedVehicle.batteryKwh} kWh · ~${selectedVehicle.rangeKm} km range",
                                    fontSize = 11.sp, color = Color(0xFF10B981)
                                )
                            },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = vehicleExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF10B981),
                                unfocusedBorderColor = Color(0xFFE5E7EB)
                            )
                        )
                        ExposedDropdownMenu(expanded = vehicleExpanded, onDismissRequest = { vehicleExpanded = false }) {
                            // Group by brand
                            val brands = allVehicles.map { it.brand }.distinct()
                            brands.forEach { brand ->
                                val brandVehicles = allVehicles.filter { it.brand == brand }
                                DropdownMenuItem(
                                    text = {
                                        Text(brand, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF10B981))
                                    },
                                    onClick = {},
                                    enabled = false
                                )
                                brandVehicles.forEach { v ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text("${v.emoji} ${v.model}", fontSize = 13.sp)
                                                Text("${v.batteryKwh} kWh · ~${v.rangeKm} km", fontSize = 11.sp, color = Color.Gray)
                                            }
                                        },
                                        onClick = { selectedVehicle = v; vehicleExpanded = false },
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (accountVehicle != null && accountVehicle == selectedVehicle) {
                        Text(
                            "✓ Using vehicle from your account",
                            fontSize = 11.sp, color = Color(0xFF10B981),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // From dropdown
                    ExposedDropdownMenuBox(expanded = fromExpanded, onExpandedChange = { fromExpanded = it }) {
                        OutlinedTextField(
                            value = fromCity, onValueChange = {},
                            readOnly = true,
                            label = { Text("From") },
                            leadingIcon = {
                                Box(Modifier.size(24.dp).background(Color(0xFF10B981), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center) { Text("●", color = Color.White, fontSize = 10.sp) }
                            },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fromExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF10B981),
                                unfocusedBorderColor = Color(0xFFE5E7EB)
                            )
                        )
                        ExposedDropdownMenu(expanded = fromExpanded, onDismissRequest = { fromExpanded = false }) {
                            cities.forEach { city ->
                                DropdownMenuItem(text = { Text(city) }, onClick = { fromCity = city; fromExpanded = false })
                            }
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        IconButton(onClick = { val t = fromCity; fromCity = toCity; toCity = t }) {
                            Box(Modifier.size(36.dp).background(Color(0xFF10B981), RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center) { Text("⇅", color = Color.White, fontSize = 16.sp) }
                        }
                    }

                    // To dropdown
                    ExposedDropdownMenuBox(expanded = toExpanded, onExpandedChange = { toExpanded = it }) {
                        OutlinedTextField(
                            value = toCity, onValueChange = {},
                            readOnly = true,
                            label = { Text("To") },
                            leadingIcon = {
                                Box(Modifier.size(24.dp).background(Color(0xFFEF4444), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center) { Text("●", color = Color.White, fontSize = 10.sp) }
                            },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = toExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF10B981),
                                unfocusedBorderColor = Color(0xFFE5E7EB)
                            )
                        )
                        ExposedDropdownMenu(expanded = toExpanded, onDismissRequest = { toExpanded = false }) {
                            cities.forEach { city ->
                                DropdownMenuItem(text = { Text(city) }, onClick = { toCity = city; toExpanded = false })
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Battery slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔋", fontSize = 18.sp)
                            Spacer(Modifier.width(6.dp))
                            Text("Battery Level", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                Modifier.background(Color(0xFFECFDF5), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("${battery.toInt()}%", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            // Show available kWh
                            val availKwh = selectedVehicle.batteryKwh * battery / 100.0
                            Text("(%.1f kWh)".format(availKwh), fontSize = 11.sp, color = Color(0xFF6B7280))
                        }
                    }
                    Slider(
                        value = battery,
                        onValueChange = { battery = it },
                        valueRange = 5f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF10B981),
                            activeTrackColor = Color(0xFF10B981),
                            inactiveTrackColor = Color(0xFFE5E7EB)
                        )
                    )
                }
            }

            if (noRoute && fromCity != toCity) {
                Spacer(Modifier.height(16.dp))
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2))) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("⚠️", fontSize = 20.sp)
                        Spacer(Modifier.width(10.dp))
                        Text("No route data for this trip yet.", color = Color(0xFFEF4444), fontSize = 13.sp)
                    }
                }
            }

            tripResult?.let { result ->
                Spacer(Modifier.height(16.dp))

                // Summary card
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF7B1FA2))), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("FROM", color = Color(0xFFBBDEFB), fontSize = 11.sp)
                                Text(result.from, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                            Text("→", color = Color.White, fontSize = 22.sp)
                            Column(horizontalAlignment = Alignment.End) {
                                Text("TO", color = Color(0xFFBBDEFB), fontSize = 11.sp)
                                Text(result.to, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        // Vehicle info strip
                        Text(
                            "${selectedVehicle.emoji} ${selectedVehicle.displayName} · ${selectedVehicle.batteryKwh} kWh",
                            color = Color(0xFFBBDEFB), fontSize = 11.sp,
                            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            TripStat("📍", "${result.distanceKm} km", "Distance")
                            TripStat("⏱️", "${result.durationMin / 60}h ${result.durationMin % 60}m", "Duration")
                            TripStat("₹", if (result.estimatedCostRs == 0) "₹0" else "₹${result.estimatedCostRs}", "Charge Cost")
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            TripStat("⚡", "${result.stops.size}", "Stops")
                            TripStat("🔋", "${result.batteryAfter}%", "On Arrival")
                            TripStat("⚡", "${result.energyKwh} kWh", "Energy Used")
                        }
                        if (result.estimatedCostRs == 0) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "✓ Battery sufficient — no charging stop needed",
                                color = Color(0xFF81C784), fontSize = 11.sp,
                                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                if (result.stops.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Text("Charging Stops", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF111827))
                    Spacer(Modifier.height(8.dp))
                    result.stops.forEachIndexed { idx, stop ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(44.dp).background(Color(0xFF10B981), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) { Text("${idx + 1}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(stop.stationName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text("${stop.distanceFromStartKm} km from start · ${stop.chargeTimeMin} min charge",
                                        fontSize = 12.sp, color = Color(0xFF6B7280))
                                }
                                Text("₹${stop.costRs}", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TripStat(icon: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 16.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(label, color = Color(0xFFBBDEFB), fontSize = 11.sp)
    }
}