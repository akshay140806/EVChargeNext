package com.evchargenext.app.ui.screens.messaging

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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evchargenext.app.data.model.ConnectionType
import com.evchargenext.app.data.model.ContactCategory
import com.evchargenext.app.data.repository.TamilNaduData
import com.evchargenext.app.ui.viewmodel.MessageViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionsScreen(
    vm: MessageViewModel,
    userName: String,
    onBack: () -> Unit,
    onStartChat: (String, String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All") + TamilNaduData.communityContacts.map { it.category.name }.distinct()

    val allPeople = TamilNaduData.communityContacts

    val filteredPeople = if (selectedCategory == "All") allPeople
    else allPeople.filter { it.category.name == selectedCategory }

    Scaffold(
        containerColor = Color(0xFFF9FAFB),
        topBar = {
            TopAppBar(
                title = { Text("EV Community Network", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF111827)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color(0xFF111827)) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    ModernFilterChip(
                        label = cat.replace("_", " "),
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredPeople, key = { it.id }) { contact ->
                    ConnectionCard(
                        name = contact.name,
                        role = contact.role,
                        city = contact.city,
                        category = contact.category.name,
                        isAvailable = contact.available,
                        onMessage = {
                            scope.launch {
                                onStartChat(contact.phone, contact.name)
                            }
                        },
                        onConnect = {
                            scope.launch {
                                vm.sendConnectionRequest(
                                    contact.phone,
                                    ConnectionType.FRIEND
                                )
                            }
                        }
                    )
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
fun ConnectionCard(
    name: String,
    role: String,
    city: String,
    category: String,
    isAvailable: Boolean,
    onMessage: () -> Unit,
    onConnect: () -> Unit
) {
    val catColor = when (category) {
        "Mechanic" -> Color(0xFFE65100)
        "ShowroomStaff" -> Color(0xFF1565C0)
        "EVOwner" -> Color(0xFF2E7D32)
        else -> Color(0xFF455A64)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(52.dp).clip(CircleShape).background(catColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(name.firstOrNull()?.uppercase() ?: "?", fontWeight = FontWeight.Bold,
                    fontSize = 20.sp, color = catColor)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(catColor.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(role, fontSize = 10.sp, color = catColor, fontWeight = FontWeight.Medium)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text("📍 $city", fontSize = 11.sp, color = Color(0xFF6B7280))
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (isAvailable) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFECFDF5), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("Online", fontSize = 10.sp, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                    }
                }
                Button(
                    onClick = onMessage,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFECFDF5), contentColor = Color(0xFF10B981))
                ) {
                    Text("💬", fontSize = 12.sp)
                    Spacer(Modifier.width(4.dp))
                    Text("Chat", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ModernFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = when {
            selected -> Color(0xFF10B981)
            else -> Color.White
        },
        border = if (!selected) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)) else null
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = when {
                selected -> Color.White
                else -> Color(0xFF111827)
            }
        )
    }
}