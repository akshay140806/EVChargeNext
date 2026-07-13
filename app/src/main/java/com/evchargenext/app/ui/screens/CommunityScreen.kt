package com.evchargenext.app.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.evchargenext.app.data.model.CommunityPost
import com.evchargenext.app.data.model.ContactCategory
import com.evchargenext.app.data.repository.TamilNaduData
import com.evchargenext.app.ui.viewmodel.AuthViewModel
import java.text.SimpleDateFormat
import java.util.*

// Local community posts
private val defaultPosts = listOf(
    CommunityPost(
        id = "local_1",
        authorId = "seed_1", authorName = "Rajesh Kumar",
        authorRole = "Mechanic", category = "Mechanic",
        content = "Tata Nexon EV battery health check tip: Always charge between 20-80% for longer battery life. Avoid frequent 100% charges unless needed for long trips. 🔋",
        likes = 24, timestamp = System.currentTimeMillis() - 3_600_000
    ),
    CommunityPost(
        id = "local_2",
        authorId = "seed_2", authorName = "Priya Devi",
        authorRole = "Showroom", category = "Showroom",
        content = "MG ZS EV 2024 now available at our Trichy showroom! Special EMI offers this month. DM for test drive booking. 🚗⚡",
        likes = 18, timestamp = System.currentTimeMillis() - 7_200_000
    ),
    CommunityPost(
        id = "local_3",
        authorId = "seed_3", authorName = "Vijay EV Owner",
        authorRole = "EV Owner", category = "EV Owner",
        content = "Just completed Chennai → Madurai trip in my Nexon EV! Stopped at ChargeZone Krishnagiri for 35 mins. Total cost ₹820. Smooth ride! 🛣️",
        likes = 41, timestamp = System.currentTimeMillis() - 86_400_000
    ),
    CommunityPost(
        id = "local_4",
        authorId = "seed_4", authorName = "Deepa M",
        authorRole = "EV Owner", category = "EV Owner",
        content = "Anyone know a good EV mechanic in Coimbatore? My MG ZS EV is showing a charging port error. Need urgent help! 🙏",
        likes = 7, timestamp = System.currentTimeMillis() - 172_800_000
    ),
    CommunityPost(
        id = "local_5",
        authorId = "seed_5", authorName = "Murugan S",
        authorRole = "Mechanic", category = "Mechanic",
        content = "Free EV health camp this Sunday at Madurai! Bring your EV for free battery diagnostics and software update check. 10AM-4PM. 🔧",
        likes = 56, timestamp = System.currentTimeMillis() - 259_200_000
    ),
    CommunityPost(
        id = "local_6",
        authorId = "seed_6", authorName = "Anand V",
        authorRole = "Showroom", category = "Showroom",
        content = "Mahindra XUV400 EV now with ₹50,000 cashback + free home charger installation in Salem. Limited period offer! ⚡🎉",
        likes = 33, timestamp = System.currentTimeMillis() - 345_600_000
    )
)

@Composable
fun CommunityScreen(vm: AuthViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val user by vm.currentUser.collectAsStateWithLifecycle()

    var posts by remember { mutableStateOf<List<CommunityPost>>(defaultPosts) }
    var selectedPost by remember { mutableStateOf<CommunityPost?>(null) }
    var showNewPost by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = listOf("All", "General", "Mechanic", "Showroom", "EV Owner")
    val filtered = if (selectedCategory == "All") posts else posts.filter { it.category == selectedCategory }

    if (selectedPost != null) {
        PostDetailScreen(post = selectedPost!!, onBack = { selectedPost = null })
        return
    }

    if (showNewPost) {
        NewPostSheet(
            vm = vm,
            onDismiss = { showNewPost = false },
            onPost = { content, imageUri, category ->
                val post = CommunityPost(
                    id = "local_${System.currentTimeMillis()}",
                    authorId = user?.uid ?: "",
                    authorName = user?.name ?: "EV User",
                    authorPhone = user?.phone ?: "",
                    authorRole = category,
                    content = content,
                    category = category,
                    timestamp = System.currentTimeMillis()
                )
                posts = listOf(post) + posts
                showNewPost = false
            }
        )
        return
    }

    Scaffold(
        containerColor = Color(0xFFF9FAFB),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewPost = true },
                containerColor = Color(0xFF10B981),
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(6.dp)
            ) { Text("✏️", fontSize = 22.sp) }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            // Top bar
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(Color(0xFF10B981))
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                    Column {
                        Text("Community", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("${posts.size} posts", fontSize = 12.sp, color = Color(0xFFBBDEFB))
                    }
                }
            }

            // Category chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selectedCategory == cat) Color(0xFF10B981) else Color.White)
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            cat,
                            color = if (selectedCategory == cat) Color.White else Color(0xFF1A1A1A),
                            fontSize = 13.sp,
                            fontWeight = if (selectedCategory == cat) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("💬", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("No posts yet", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A1A1A))
                        Text("Be the first to post!", fontSize = 13.sp, color = Color.Gray)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { showNewPost = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Create Post") }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { post ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 4 }
                        ) {
                            PostCard(
                                post = post,
                                isOwner = post.authorId == (user?.uid ?: ""),
                                onClick = { selectedPost = post },
                                onDelete = {
                                    posts = posts.filter { it.id != post.id }
                                }
                            )
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun PostCard(
    post: CommunityPost,
    isOwner: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Post", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete this post?") },
            confirmButton = {
                TextButton(onClick = { onDelete(); showDeleteDialog = false }) {
                    Text("Delete", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Author row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape)
                        .background(categoryColor(post.category)),
                    contentAlignment = Alignment.Center
                ) {
                    if (post.authorPhotoUrl.isNotBlank()) {
                        AsyncImage(
                            model = post.authorPhotoUrl, contentDescription = null,
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            post.authorName.firstOrNull()?.toString() ?: "?",
                            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(post.authorName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1A1A1A))
                    Text(post.authorRole, fontSize = 12.sp, color = Color(0xFF10B981))
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .background(categoryColor(post.category).copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(post.category, fontSize = 10.sp, color = categoryColor(post.category), fontWeight = FontWeight.Bold)
                    }
                    Text(timeAgo(post.timestamp), fontSize = 10.sp, color = Color.Gray)
                    // Delete button for own posts
                    if (isOwner) {
                        Text(
                            "🗑️ Delete",
                            fontSize = 10.sp,
                            color = Color(0xFFE53935),
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clickable { showDeleteDialog = true }
                                .background(Color(0xFFFFEBEE), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(post.content, fontSize = 14.sp, color = Color(0xFF1A1A1A), lineHeight = 20.sp)

            if (post.imageUrl.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                AsyncImage(
                    model = post.imageUrl, contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFF0F0F0))
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("❤️ ${post.likes}", fontSize = 13.sp, color = Color.Gray)
                    Text("💬 Comment", fontSize = 13.sp, color = Color.Gray)
                }
                Text("Tap to contact →", fontSize = 12.sp, color = Color(0xFF10B981), fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun PostDetailScreen(post: CommunityPost, onBack: () -> Unit) {
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF9FAFB))) {
        Box(
            modifier = Modifier.fillMaxWidth().background(Color(0xFF10B981))
                .padding(horizontal = 4.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
                Text("Post Details", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(52.dp).clip(CircleShape)
                                    .background(categoryColor(post.category)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (post.authorPhotoUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = post.authorPhotoUrl, contentDescription = null,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Text(
                                        post.authorName.firstOrNull()?.toString() ?: "?",
                                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(post.authorName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1A1A1A))
                                Text(post.authorRole, fontSize = 13.sp, color = Color(0xFF10B981))
                                Text(timeAgo(post.timestamp), fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(post.content, fontSize = 15.sp, color = Color(0xFF1A1A1A), lineHeight = 22.sp)
                        if (post.imageUrl.isNotBlank()) {
                            Spacer(Modifier.height(12.dp))
                            AsyncImage(
                                model = post.imageUrl, contentDescription = null,
                                modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }

            if (post.authorPhone.isNotBlank()) {
                item {
                    Text("Contact ${post.authorName}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1A1A1A))
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ContactButton("📞", "Call", Color(0xFF2E7D32), Color(0xFFE8F5E9), Modifier.weight(1f)) {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${post.authorPhone}")))
                        }
                        ContactButton("💬", "Message", Color(0xFF7B1FA2), Color(0xFFF3E5F5), Modifier.weight(1f)) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("sms:${post.authorPhone}")))
                        }
                        ContactButton("📱", "WhatsApp", Color(0xFF1B5E20), Color(0xFFE8F5E9), Modifier.weight(1f)) {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/91${post.authorPhone}")))
                            } catch (e: Exception) {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${post.authorPhone}")))
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text("Connect with Experts", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1A1A1A))
            }
            items(TamilNaduData.communityContacts.take(5)) { contact ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape)
                                .background(categoryColor(contact.category.name)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(contact.name.first().toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(contact.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color(0xFF1A1A1A))
                            Text(contact.role, fontSize = 12.sp, color = Color(0xFF10B981))
                            Text("📍 ${contact.city}", fontSize = 11.sp, color = Color.Gray)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SmallContactBtn("📞") {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phone}")))
                            }
                            SmallContactBtn("💬") {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("sms:${contact.phone}")))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactButton(icon: String, label: String, textColor: Color, bgColor: Color, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick, modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bgColor, contentColor = textColor),
        contentPadding = PaddingValues(vertical = 12.dp),
        elevation = ButtonDefaults.buttonElevation(0.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(icon, fontSize = 20.sp)
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SmallContactBtn(icon: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(36.dp).clip(CircleShape)
            .background(Color(0xFFECFDF5)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(icon, fontSize = 16.sp) }
}

@Composable
fun NewPostSheet(
    vm: AuthViewModel,
    onDismiss: () -> Unit,
    onPost: (String, android.net.Uri?, String) -> Unit
) {
    val user by vm.currentUser.collectAsStateWithLifecycle()
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }
    var selectedImageUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        selectedImageUri = uri
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF9FAFB))) {
        Box(
            modifier = Modifier.fillMaxWidth().background(Color(0xFF10B981))
                .padding(horizontal = 4.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
                    Text("New Post", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                TextButton(
                    onClick = { if (content.isNotBlank()) onPost(content, selectedImageUri, category) },
                    enabled = content.isNotBlank()
                ) { Text("Post", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF10B981)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(user?.name?.firstOrNull()?.toString() ?: "?", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(user?.name ?: "EV User", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1A1A1A))
                    Text("Posting as $category", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Category", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("General", "Mechanic", "Showroom", "EV Owner")) { cat ->
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(20.dp))
                            .background(if (category == cat) Color(0xFF10B981) else Color.White)
                            .clickable { category = cat }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(cat, color = if (category == cat) Color.White else Color(0xFF1A1A1A), fontSize = 13.sp)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = content, onValueChange = { content = it },
                placeholder = { Text("Share your experience, tips, or ask for help...") },
                modifier = Modifier.fillMaxWidth().height(140.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 6,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF10B981),
                    unfocusedBorderColor = Color(0xFFE0E0E0)
                )
            )

            Spacer(Modifier.height(12.dp))
            if (selectedImageUri != null) {
                AsyncImage(
                    model = selectedImageUri, contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { selectedImageUri = null }) {
                    Text("Remove image", color = Color.Red)
                }
            } else {
                OutlinedButton(
                    onClick = { imagePicker.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFF10B981)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF10B981))
                ) {
                    Text("📷  Add Photo", fontSize = 14.sp)
                }
            }
        }
    }
}

private fun categoryColor(category: String): Color = when (category) {
    "Mechanic", "MECHANIC" -> Color(0xFFE65100)
    "Showroom", "SHOWROOMSTAFF", "ShowroomStaff" -> Color(0xFF1565C0)
    "EV Owner", "EVOWNER", "EVOwner" -> Color(0xFF2E7D32)
    else -> Color(0xFF455A64)
}

private fun timeAgo(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60_000 -> "Just now"
        diff < 3_600_000 -> "${diff / 60_000}m ago"
        diff < 86_400_000 -> "${diff / 3_600_000}h ago"
        else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(timestamp))
    }
}