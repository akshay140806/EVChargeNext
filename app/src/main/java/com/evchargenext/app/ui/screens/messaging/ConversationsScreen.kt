package com.evchargenext.app.ui.screens.messaging

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.evchargenext.app.R
import com.evchargenext.app.data.model.Conversation
import com.evchargenext.app.data.remote.ApiClient
import com.evchargenext.app.ui.viewmodel.MessageViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationsScreen(onBack: () -> Unit) {
    val vm: MessageViewModel = viewModel()
    val conversations by vm.conversations.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val dateFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dayFormat = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }

    Scaffold(
        containerColor = Color(0xFFF9FAFB),
        topBar = {
            TopAppBar(
                title = { Text("Messages", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF111827)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color(0xFF111827))
                    }
                },
                actions = {
                    IconButton(onClick = { /* New conversation */ }) {
                        Icon(Icons.Default.Add, null, tint = Color(0xFF10B981))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        if (conversations.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("💬", fontSize = 56.sp)
                    Spacer(Modifier.height(16.dp))
                    Text("No conversations yet", style = MaterialTheme.typography.titleMedium, color = Color(0xFF6B7280))
                    Text("Start a chat with nearby EV owners", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF6B7280))
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = { /* Navigate to connections */ },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Find People", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(conversations, key = { it.id }) { convo ->
                    ConversationItem(
                        conversation = convo,
                        dateFormat = dateFormat,
                        dayFormat = dayFormat,
                        onClick = { vm.openConversation(convo.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun ConversationItem(
    conversation: Conversation,
    dateFormat: SimpleDateFormat,
    dayFormat: SimpleDateFormat,
    onClick: () -> Unit
) {
    val currentUserId = ApiClient.getCurrentUserId()
    val otherUserId = conversation.participantIds.firstOrNull { it != currentUserId } ?: ""
    val otherUserName = conversation.participantNames[otherUserId] ?: "Unknown"
    val otherUserPhoto = conversation.participantPhotos[otherUserId] ?: ""
    val unreadCount = conversation.unreadCount[currentUserId] ?: 0
    val isOnline = conversation.lastMessageSenderId != currentUserId

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clickable(onClick = onClick)
            .background(Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(56.dp).clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (otherUserPhoto.isNotBlank()) {
                    AsyncImage(
                        model = otherUserPhoto,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                } else {
                    Text(otherUserName.firstOrNull()?.uppercase() ?: "?",
                        color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                if (isOnline) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981))
                            .align(Alignment.BottomEnd)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(otherUserName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                    Text(
                        formatTime(conversation.lastMessageTime, dateFormat, dayFormat),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF6B7280)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        conversation.lastMessage.ifEmpty { "Tap to start chatting" },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF6B7280),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF10B981), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("$unreadCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Text("›", fontSize = 20.sp, color = Color(0xFF9CA3AF))
        }
    }
}

private fun formatTime(timestamp: Long, timeFormat: SimpleDateFormat, dayFormat: SimpleDateFormat): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    return if (diff < 24 * 60 * 60 * 1000L) {
        timeFormat.format(Date(timestamp))
    } else if (diff < 7 * 24 * 60 * 60 * 1000L) {
        dayFormat.format(Date(timestamp))
    } else {
        SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date(timestamp))
    }
}