package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.CollectionEntity
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.OgAvatar
import com.example.ui.components.OgMediaImage
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.CloseFriendsGreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.IgBlue
import com.example.ui.theme.LikeRed
import com.example.ui.theme.LocalOgColors
import com.example.ui.viewmodel.OgViewModel

@Composable
fun NotificationsScreen(
    viewModel: OgViewModel,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPost: (String) -> Unit
) {
    val ogColors = LocalOgColors.current
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.markNotificationsRead()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Notifications", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            IconButton(onClick = onOpenSettings) { Icon(Icons.Filled.Settings, "Notification settings") }
        }

        if (notifications.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("You're all caught up", color = ogColors.secondaryText)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(notifications, key = { it.id }) { notif ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ogColors.cardSurface.copy(alpha = 0.6f))
                            .clickable { if (notif.targetPostId.isNotBlank()) onOpenPost(notif.targetPostId) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OgAvatar("", notif.actorAvatarRes, notif.actorUsername, size = 40.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("@${notif.actorUsername} ${notif.message}", style = MaterialTheme.typography.bodyLarge)
                            Text(formatRelativeTime(notif.createdAt), style = MaterialTheme.typography.labelSmall, color = ogColors.secondaryText)
                        }
                        if (notif.isActionableRequest) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = {
                                        if (notif.type == "FOLLOW_REQUEST") viewModel.handleFollowRequest(notif.actorUsername, true, notif.id)
                                        else if (notif.type == "COLLAB") viewModel.handleCollabInvite(notif.targetPostId, true, notif.id)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = IgBlue)
                                ) { Text("Accept", color = Color.White) }
                                OutlinedButton(onClick = {
                                    if (notif.type == "FOLLOW_REQUEST") viewModel.handleFollowRequest(notif.actorUsername, false, notif.id)
                                    else if (notif.type == "COLLAB") viewModel.handleCollabInvite(notif.targetPostId, false, notif.id)
                                }) { Text("Decline") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreatorDashboardScreen(
    viewModel: OgViewModel,
    onBack: () -> Unit
) {
    val ogColors = LocalOgColors.current
    val me by viewModel.currentUser.collectAsStateWithLifecycle()
    val posts by viewModel.feedPosts.collectAsStateWithLifecycle()
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    var range by remember { mutableStateOf("7d") }

    val multiplier = when (range) {
        "30d" -> 3
        "90d" -> 8
        else -> 1
    }
    val myPosts = remember(posts, me) { posts.filter { it.authorId == me?.id } }
    val myReels = remember(reels, me) { reels.filter { it.authorId == me?.id } }

    val totalReach = (myPosts.sumOf { it.reachCount } + myReels.sumOf { it.viewsCount } + 8400) * multiplier
    val totalImpressions = (myPosts.sumOf { it.impressionsCount } + 12100) * multiplier
    val totalLikes = (myPosts.sumOf { it.likesCount } + myReels.sumOf { it.likesCount }) * multiplier
    val totalComments = (myPosts.sumOf { it.commentsCount } + myReels.sumOf { it.commentsCount }) * multiplier
    val totalShares = (myPosts.sumOf { it.sharesCount } + myReels.sumOf { it.sharesCount }) * multiplier
    val totalSaves = myPosts.sumOf { it.savesCount } * multiplier

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Creator Dashboard", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("7d", "30d", "90d").forEach { r ->
                    FilterChip(selected = range == r, onClick = { range = r }, label = { Text(r) })
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricKpiCard("Accounts Reached", formatCompactCount(totalReach), "+18.4%", Modifier.weight(1f))
                    MetricKpiCard("Impressions", formatCompactCount(totalImpressions), "+14.2%", Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricKpiCard("Likes & Saves", formatCompactCount(totalLikes + totalSaves), "$totalSaves saves", Modifier.weight(1f))
                    MetricKpiCard("Comments & Shares", formatCompactCount(totalComments + totalShares), "High engagement", Modifier.weight(1f))
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = ogColors.cardSurface), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Weekly Activity & Reach", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        val bars = listOf(0.45f, 0.72f, 0.58f, 0.88f, 0.67f, 0.95f, 0.81f)
                        Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                            val barW = size.width / (bars.size * 2f)
                            bars.forEachIndexed { idx, v ->
                                val barH = size.height * v
                                drawRoundRect(
                                    brush = Brush.verticalGradient(listOf(ElectricPurple, ElectricBlue)),
                                    topLeft = Offset(idx * barW * 2f + barW * 0.4f, size.height - barH),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach {
                                Text(it, style = MaterialTheme.typography.labelSmall, color = ogColors.secondaryText)
                            }
                        }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = ogColors.cardSurface), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Follower Growth (${formatCompactCount(me?.followersCount ?: 0)})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        val points = listOf(0.25f, 0.32f, 0.44f, 0.50f, 0.68f, 0.79f, 0.94f)
                        Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
                            val path = Path()
                            val stepX = size.width / (points.size - 1)
                            points.forEachIndexed { idx, p ->
                                val x = idx * stepX
                                val y = size.height * (1f - p)
                                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(path, color = CloseFriendsGreen, style = Stroke(width = 6f))
                        }
                        Text("Audience Insights: 62% Photography • 24% Reels • 14% Design", style = MaterialTheme.typography.labelSmall, color = ogColors.secondaryText)
                    }
                }
            }

            item { Text("Post & Reel Performance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(myPosts.ifEmpty { posts.take(3) }, key = { it.id }) { p ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ogColors.cardSurface)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OgMediaImage("", p.mediaResCsv.split(",").firstOrNull().orEmpty(), null, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.caption.take(44), maxLines = 1, fontWeight = FontWeight.SemiBold)
                        Text("Reach ${formatCompactCount(p.reachCount)} • ${p.likesCount} likes • ${p.savesCount} saves", style = MaterialTheme.typography.labelSmall, color = ogColors.secondaryText)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricKpiCard(title: String, value: String, subtitle: String, modifier: Modifier = Modifier) {
    val ogColors = LocalOgColors.current
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = ogColors.cardSurface), shape = RoundedCornerShape(14.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = ogColors.secondaryText)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = CloseFriendsGreen)
        }
    }
}

@Composable
fun CollectionsScreen(
    viewModel: OgViewModel,
    onBack: () -> Unit,
    onOpenPost: (String) -> Unit
) {
    val ogColors = LocalOgColors.current
    val collections by viewModel.collections.collectAsStateWithLifecycle()
    val bookmarked by viewModel.bookmarkedPosts.collectAsStateWithLifecycle()
    var activeCollectionName by remember { mutableStateOf("All Posts") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<CollectionEntity?>(null) }

    val filteredPosts = remember(bookmarked, activeCollectionName) {
        if (activeCollectionName == "All Posts") bookmarked
        else bookmarked.filter { it.collectionName == activeCollectionName }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Saved Collections", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            IconButton(onClick = { showCreateDialog = true }) { Icon(Icons.Filled.Add, "New collection") }
        }

        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(collections, key = { it.id }) { col ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (activeCollectionName == col.name) ElectricPurple.copy(0.22f) else ogColors.cardSurface)
                        .clickable { activeCollectionName = col.name }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Lock, null, modifier = Modifier.size(16.dp), tint = ogColors.secondaryText)
                    Spacer(Modifier.width(8.dp))
                    Text(col.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    if (col.name != "All Posts") {
                        IconButton(onClick = { renameTarget = col }) { Icon(Icons.Filled.Edit, "Rename", modifier = Modifier.size(18.dp)) }
                        IconButton(onClick = { viewModel.deleteCollection(col.id) }) { Icon(Icons.Filled.Delete, "Delete", tint = LikeRed, modifier = Modifier.size(18.dp)) }
                    }
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                Text("$activeCollectionName (${filteredPosts.size})", style = MaterialTheme.typography.titleMedium)
            }

            if (filteredPosts.isEmpty()) {
                item { Text("No saved posts in this collection yet.", color = ogColors.secondaryText) }
            } else {
                items(filteredPosts, key = { it.id }) { post ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ogColors.cardSurface)
                            .clickable { onOpenPost(post.id) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OgMediaImage(
                            post.mediaUrisCsv.split(",").firstOrNull().orEmpty(),
                            post.mediaResCsv.split(",").firstOrNull().orEmpty(),
                            null,
                            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("@${post.authorUsername}", fontWeight = FontWeight.Bold)
                            Text(post.caption.take(50), maxLines = 1, color = ogColors.secondaryText)
                        }
                        TextButton(onClick = { viewModel.toggleBookmarkPost(post.id) }) { Text("Remove", color = LikeRed) }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var newName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("New Private Collection") },
            text = { OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Collection name") }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.createCollection(newName, isPrivate = true)
                    showCreateDialog = false
                }) { Text("Create", color = IgBlue) }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } }
        )
    }

    renameTarget?.let { col ->
        var newName by remember(col.id) { mutableStateOf(col.name) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename Collection") },
            text = { OutlinedTextField(value = newName, onValueChange = { newName = it }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.renameCollection(col, newName)
                    renameTarget = null
                }) { Text("Save", color = IgBlue) }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun DraftVaultScreen(
    viewModel: OgViewModel,
    onBack: () -> Unit,
    onResumePostDraft: (String) -> Unit
) {
    val ogColors = LocalOgColors.current
    val draftPosts by viewModel.draftPosts.collectAsStateWithLifecycle()
    val draftReels by viewModel.draftReels.collectAsStateWithLifecycle()
    val draftStories by viewModel.draftStories.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Draft Vault", style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Text("Post Drafts (${draftPosts.size})", style = MaterialTheme.typography.titleMedium) }
            items(draftPosts, key = { it.id }) { p ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(ogColors.cardSurface).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(p.caption.ifBlank { "Untitled post draft" }, fontWeight = FontWeight.SemiBold)
                        Text(formatRelativeTime(p.createdAt), style = MaterialTheme.typography.labelSmall, color = ogColors.secondaryText)
                    }
                    TextButton(onClick = { onResumePostDraft(p.id) }) { Text("Resume", color = IgBlue) }
                    IconButton(onClick = { viewModel.deletePost(p.id) }) { Icon(Icons.Filled.Delete, "Delete draft", tint = LikeRed) }
                }
            }
            item { Text("Reel Drafts (${draftReels.size})", style = MaterialTheme.typography.titleMedium) }
            items(draftReels, key = { it.id }) { r ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(ogColors.cardSurface).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(r.caption.ifBlank { "Untitled reel draft" }, fontWeight = FontWeight.SemiBold)
                        Text("${r.durationSeconds}s", style = MaterialTheme.typography.labelSmall, color = ogColors.secondaryText)
                    }
                    IconButton(onClick = { viewModel.deleteReel(r.id) }) { Icon(Icons.Filled.Delete, "Delete draft", tint = LikeRed) }
                }
            }
            item { Text("Story Drafts (${draftStories.size})", style = MaterialTheme.typography.titleMedium) }
            items(draftStories, key = { it.id }) { s ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(ogColors.cardSurface).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(s.textOverlay.ifBlank { "Story draft" }, fontWeight = FontWeight.SemiBold)
                        Text(s.audience, style = MaterialTheme.typography.labelSmall, color = ogColors.secondaryText)
                    }
                    IconButton(onClick = { viewModel.deleteStory(s.id) }) { Icon(Icons.Filled.Delete, "Delete story draft", tint = LikeRed) }
                }
            }
        }
    }
}

@Composable
fun ScheduledPostsScreen(
    viewModel: OgViewModel,
    onBack: () -> Unit
) {
    val ogColors = LocalOgColors.current
    val scheduled by viewModel.scheduledPosts.collectAsStateWithLifecycle()
    var confirmPublishId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Time Capsule • Scheduled", style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.height(10.dp))
        if (scheduled.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No scheduled posts in Time Capsule", color = ogColors.secondaryText)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(scheduled, key = { it.id }) { post ->
                    Column(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(ogColors.cardSurface).padding(14.dp)
                    ) {
                        Text(post.caption, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("Status: ${post.publishStatus}", style = MaterialTheme.typography.labelSmall, color = ElectricPurple)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { confirmPublishId = post.id },
                                colors = ButtonDefaults.buttonColors(containerColor = IgBlue)
                            ) {
                                Icon(Icons.Filled.Publish, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Publish Now", color = Color.White)
                            }
                            OutlinedButton(onClick = { viewModel.deletePost(post.id) }) {
                                Text("Cancel", color = LikeRed)
                            }
                        }
                    }
                }
            }
        }
    }

    confirmPublishId?.let { id ->
        ConfirmActionDialog(
            title = "Publish Scheduled Post?",
            message = "This will immediately move the Time Capsule post to your public feed.",
            confirmLabel = "Publish",
            onConfirm = {
                viewModel.publishScheduledNow(id)
                confirmPublishId = null
            },
            onDismiss = { confirmPublishId = null }
        )
    }
}

@Composable
fun CloseFriendsScreen(
    viewModel: OgViewModel,
    onBack: () -> Unit
) {
    val ogColors = LocalOgColors.current
    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    val me by viewModel.currentUser.collectAsStateWithLifecycle()
    var search by remember { mutableStateOf("") }
    val list = remember(users, me, search) {
        users.filter { it.id != me?.id && !it.isBlocked && it.username.contains(search, true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Close Friends", style = MaterialTheme.typography.titleLarge)
        }
        Text("Only you can see who's on your Close Friends list.", style = MaterialTheme.typography.bodyMedium, color = ogColors.secondaryText)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("Search followers") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(list, key = { it.id }) { u ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    OgAvatar(u.avatarUri, u.avatarResName, u.username, size = 44.dp, hasStoryRing = true, isCloseFriends = u.isCloseFriend)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(u.username, fontWeight = FontWeight.Bold)
                        Text(u.displayName, color = ogColors.secondaryText)
                    }
                    Button(
                        onClick = { viewModel.toggleCloseFriend(u.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (u.isCloseFriend) CloseFriendsGreen else ogColors.border
                        )
                    ) {
                        Icon(Icons.Filled.Star, null, modifier = Modifier.size(16.dp), tint = if (u.isCloseFriend) Color.Black else Color.White)
                        Spacer(Modifier.width(4.dp))
                        Text(if (u.isCloseFriend) "Added" else "Add", color = if (u.isCloseFriend) Color.Black else Color.White)
                    }
                }
            }
        }
    }
}
