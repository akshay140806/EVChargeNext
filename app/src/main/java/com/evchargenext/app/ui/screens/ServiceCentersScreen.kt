package com.evchargenext.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evchargenext.app.data.model.ServiceCenter
import com.evchargenext.app.data.repository.TamilNaduData

@Composable
fun ServiceCentersScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val brands = listOf("All", "Tata", "MG", "Hyundai", "Mahindra", "Ola")
    var selectedBrand by remember { mutableStateOf("All") }
    var selectedCity by remember { mutableStateOf("All") }

    val filtered = TamilNaduData.serviceCenters.filter { s ->
        (selectedBrand == "All" || s.brand == selectedBrand) &&
        (selectedCity == "All" || s.city == selectedCity)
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
                    Text("Service Centers", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("${filtered.size} centers · Tamil Nadu", fontSize = 12.sp, color = Color(0xFFBBDEFB))
                }
            }
        }

        // Brand filter
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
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
                    Text(
                        brand,
                        color = if (selectedBrand == brand) Color.White else Color(0xFF111827),
                        fontSize = 13.sp,
                        fontWeight = if (selectedBrand == brand) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // City filter
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(TamilNaduData.cities) { city ->
                Surface(
                    selected = selectedCity == city,
                    onClick = { selectedCity = city },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selectedCity == city) Color(0xFFECFDF5) else Color(0xFFECFDF5),
                    border = if (selectedCity != city) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD1FAE5)) else null
                ) {
                    Text(
                        city,
                        color = if (selectedCity == city) Color(0xFF10B981) else Color(0xFF10B981),
                        fontSize = 12.sp,
                        fontWeight = if (selectedCity == city) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔧", fontSize = 48.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("No service centers found", fontSize = 16.sp, color = Color(0xFF6B7280))
                    TextButton(onClick = { selectedBrand = "All"; selectedCity = "All" }) {
                        Text("Clear filters", color = Color(0xFF10B981))
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered) { center ->
                    ServiceCenterCard(
                        center = center,
                        onCall = {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${center.phone}")))
                        },
                        onNavigate = {
                            val uri = Uri.parse("geo:${center.lat},${center.lng}?q=${Uri.encode(center.name)}")
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ServiceCenterCard(center: ServiceCenter, onCall: () -> Unit, onNavigate: () -> Unit) {
    val color = brandColor(center.brand)
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Brand color top strip
            Box(
                modifier = Modifier.fillMaxWidth().height(4.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(color)
            )
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(color.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(brandEmoji(center.brand), fontSize = 26.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            center.name, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                            color = Color(0xFF1A1A1A), maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            center.city, fontSize = 12.sp, color = color, fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            center.address, fontSize = 11.sp, color = Color.Gray,
                            maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Services chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    center.services.take(3).forEach { service ->
                        Box(
                            modifier = Modifier
                                .background(color.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(service, fontSize = 10.sp, color = color, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⏰", fontSize = 12.sp)
                        Spacer(Modifier.width(4.dp))
                        Text(center.hours, fontSize = 11.sp, color = Color(0xFF6B7280))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onCall,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF10B981)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("📞 Call", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onNavigate,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = color),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("Navigate", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun brandColor(brand: String): Color = when (brand) {
    "Tata"      -> Color(0xFF1565C0)
    "MG"        -> Color(0xFFC62828)
    "Hyundai"   -> Color(0xFF1A237E)
    "Mahindra"  -> Color(0xFF1B5E20)
    "Ola"       -> Color(0xFF4A148C)
    else        -> Color(0xFF455A64)
}

private fun brandEmoji(brand: String): String = when (brand) {
    "Tata"     -> "🔵"
    "MG"       -> "🔴"
    "Hyundai"  -> "🔷"
    "Mahindra" -> "🟢"
    "Ola"      -> "🟣"
    else       -> "🔧"
}