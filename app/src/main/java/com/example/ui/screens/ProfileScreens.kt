package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.UserEntity
import com.example.ui.components.OgAvatar
import com.example.ui.components.OgMediaImage
import com.example.ui.components.ProfileQrDialog
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.IgBlue
import com.example.ui.theme.LikeRed
import com.example.ui.theme.LocalOgColors
import com.example.ui.viewmodel.OgViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    viewModel: OgViewModel,
    targetUserId: String?,
    onOpenEditProfile: () -> Unit,
    onOpenProfileStudio: () -> Unit,
    onOpenFollowers: (String, Boolean) -> Unit,
    onOpenPostDetails: (String) -> Unit,
    onOpenStoryViewer: (String) -> Unit,
    onOpenCreatePost: () -> Unit,
    onOpenMenuRoute: (String) -> Unit,
    onOpenDirectChat: (String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val ogColors = LocalOgColors.current
    val me by viewModel.currentUser.collectAsStateWithLifecycle()
    val effectiveId = targetUserId ?: me?.id ?: "user_me"
    val profileUser by viewModel.observeUser(effectiveId).collectAsStateWithLifecycle(me)
    val user = profileUser ?: me
    val isOwnProfile = user?.id == me?.id

    val userPosts by viewModel.observePostsByAuthor(effectiveId).collectAsStateWithLifecycle(emptyList())
    val allPosts by viewModel.feedPosts.collectAsStateWithLifecycle()
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    val highlights by viewModel.observeHighlights(effectiveId).collectAsStateWithLifecycle(emptyList())

    var selectedTab by remember { mutableIntStateOf(0) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showMenuSheet by remember { mutableStateOf(false) }
    var translateBio by remember { mutableStateOf(false) }

    if (user == null) return

    val accentColor = remember(user.profileAccentHex) {
        runCatching { Color(android.graphics.Color.parseColor(user.profileAccentHex)) }.getOrDefault(ElectricPurple)
    }
    val coverBrush = when (user.coverGradientId) {
        1 -> Brush.horizontalGradient(listOf(ElectricPurple.copy(0.35f), ElectricBlue.copy(0.25f)))
        2 -> Brush.horizontalGradient(listOf(Color(0xFFE1306C).copy(0.32f), Color(0xFFFCAF45).copy(0.22f)))
        else -> Brush.horizontalGradient(listOf(ogColors.cardSurface, ogColors.cardSurface))
    }

    val taggedPosts = remember(allPosts, user.username) {
        allPosts.filter { it.taggedUsersCsv.contains(user.username, true) || it.mentionsCsv.contains(user.username, true) }
    }
    val userReels = remember(reels, user.id) { reels.filter { it.authorId == user.id } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Instagram Profile Top Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            }
            if (user.isPrivate) {
                Icon(Icons.Filled.Lock, contentDescription = "Private account", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(user.username, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (user.isVerified) {
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = IgBlue, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.weight(1f))
            if (isOwnProfile) {
                IconButton(onClick = onOpenCreatePost) {
                    Icon(Icons.Filled.AddBox, contentDescription = "Create")
                }
                IconButton(onClick = { showMenuSheet = true }, modifier = Modifier.testTag("profile_menu_button")) {
                    Icon(Icons.Filled.Menu, contentDescription = "Profile menu")
                }
            } else {
                IconButton(onClick = { viewModel.toggleRestrictUser(user.id) }) {
                    Icon(Icons.Filled.Security, contentDescription = "Restrict")
                }
                IconButton(onClick = { viewModel.toggleBlockUser(user.id) }) {
                    Icon(Icons.Filled.Block, contentDescription = "Block", tint = if (user.isBlocked) LikeRed else MaterialTheme.colorScheme.onBackground)
                }
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(coverBrush)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    // Avatar + Stats Row (Instagram standard)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OgAvatar(
                            avatarUri = user.avatarUri,
                            avatarResName = user.avatarResName,
                            contentDescription = user.username,
                            size = 82.dp,
                            hasStoryRing = true,
                            animatedRing = user.profileRingStyle == "Gradient Pulse",
                            customRingColor = accentColor,
                            onClick = { onOpenStoryViewer(user.id) }
                        )
                        Spacer(Modifier.width(18.dp))
                        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceEvenly) {
                            ProfileStatColumn(formatCompactCount(userPosts.size), "Posts") {}
                            ProfileStatColumn(formatCompactCount(user.followersCount), "Followers") {
                                onOpenFollowers(user.id, true)
                            }
                            ProfileStatColumn(formatCompactCount(user.followingCount), "Following") {
                                onOpenFollowers(user.id, false)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(user.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (user.bioBadge.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(accentColor.copy(alpha = 0.22f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(user.bioBadge, style = MaterialTheme.typography.labelSmall, color = accentColor)
                            }
                        }
                    }
                    if (user.bio.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (translateBio) "[Translated] ${user.bio}" else user.bio,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            if (translateBio) "See original" else "See translation",
                            style = MaterialTheme.typography.labelSmall,
                            color = ogColors.secondaryText,
                            modifier = Modifier.clickable { translateBio = !translateBio }
                        )
                    }
                    if (user.website.isNotBlank()) {
                        Text(user.website, color = ElectricBlue, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 2.dp))
                    }

                    Spacer(Modifier.height(12.dp))
                    if (isOwnProfile) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = onOpenEditProfile,
                                modifier = Modifier.weight(1f).height(36.dp),
                                contentPadding = PaddingValues(0.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Edit profile", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = { showQrDialog = true },
                                modifier = Modifier.weight(1f).height(36.dp),
                                contentPadding = PaddingValues(0.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Share profile", style = MaterialTheme.typography.labelLarge)
                            }
                            Button(
                                onClick = onOpenProfileStudio,
                                modifier = Modifier.height(36.dp).testTag("open_profile_studio"),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Filled.Brush, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { viewModel.toggleFollow(user.id) },
                                modifier = Modifier.weight(1f).height(36.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (user.isFollowing) ogColors.border else IgBlue
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    when {
                                        user.isFollowing -> "Following"
                                        user.isFollowRequested -> "Requested"
                                        else -> "Follow"
                                    },
                                    color = Color.White
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.openDirectChat(user) { threadId -> onOpenDirectChat(threadId) }
                                },
                                modifier = Modifier.weight(1f).height(36.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Message")
                            }
                        }
                    }
                }
            }

            // Story Highlights Row
            if (highlights.isNotEmpty()) {
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(highlights, key = { it.id }) { h ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { onOpenStoryViewer(user.id) }
                            ) {
                                OgAvatar(h.mediaUri, h.mediaResName, h.highlightTitle, size = 56.dp, hasStoryRing = true, isViewed = true)
                                Spacer(Modifier.height(4.dp))
                                Text(h.highlightTitle, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // Profile Tabs (Grid / Reels / Tagged)
            item {
                TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.background) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, icon = { Icon(Icons.Filled.GridOn, "Posts grid") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, icon = { Icon(Icons.Filled.VideoLibrary, "Reels") })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, icon = { Icon(Icons.Filled.PersonPin, "Tagged") })
                }
            }

            item {
                val gridItems = when (selectedTab) {
                    0 -> userPosts.map { Triple(it.id, it.mediaUrisCsv.split(",").firstOrNull().orEmpty(), it.mediaResCsv.split(",").firstOrNull().orEmpty()) }
                    1 -> userReels.map { Triple(it.id, it.videoUri, it.coverResName) }
                    else -> taggedPosts.map { Triple(it.id, it.mediaUrisCsv.split(",").firstOrNull().orEmpty(), it.mediaResCsv.split(",").firstOrNull().orEmpty()) }
                }
                if (gridItems.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                        Text("No posts here yet", color = ogColors.secondaryText)
                    }
                } else {
                    val rows = gridItems.chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        rows.forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.fillMaxWidth()) {
                                row.forEach { (id, uri, res) ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clickable { if (selectedTab != 1) onOpenPostDetails(id) }
                                    ) {
                                        OgMediaImage(uri, res, null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                    }
                                }
                                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQrDialog) {
        ProfileQrDialog(username = user.username, displayName = user.displayName, onDismiss = { showQrDialog = false })
    }

    if (showMenuSheet) {
        ModalBottomSheet(onDismissRequest = { showMenuSheet = false }, containerColor = ogColors.cardSurface) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("OG Creator & Account Hub", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 8.dp))
                ProfileMenuRow(Icons.Filled.Settings, "Settings & Privacy") { showMenuSheet = false; onOpenMenuRoute("settings") }
                ProfileMenuRow(Icons.Filled.Brush, "OG Profile Studio") { showMenuSheet = false; onOpenMenuRoute("profile_studio") }
                ProfileMenuRow(Icons.Filled.Insights, "Creator Dashboard") { showMenuSheet = false; onOpenMenuRoute("creator_dashboard") }
                ProfileMenuRow(Icons.Filled.AutoAwesome, "OG AI Assistant") { showMenuSheet = false; onOpenMenuRoute("ai_assistant") }
                ProfileMenuRow(Icons.Filled.Bookmark, "Saved Collections") { showMenuSheet = false; onOpenMenuRoute("collections") }
                ProfileMenuRow(Icons.Filled.Save, "Draft Vault") { showMenuSheet = false; onOpenMenuRoute("draft_vault") }
                ProfileMenuRow(Icons.Filled.Schedule, "Time Capsule (Scheduled)") { showMenuSheet = false; onOpenMenuRoute("scheduled_posts") }
                ProfileMenuRow(Icons.Filled.Star, "Close Friends") { showMenuSheet = false; onOpenMenuRoute("close_friends") }
                ProfileMenuRow(Icons.Filled.Security, "OG Safety Center") { showMenuSheet = false; onOpenMenuRoute("safety_center") }
                ProfileMenuRow(Icons.Filled.QrCode2, "QR Code") { showMenuSheet = false; showQrDialog = true }
            }
        }
    }
}

@Composable
private fun ProfileStatColumn(value: String, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ProfileMenuRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun EditProfileScreen(
    viewModel: OgViewModel,
    onBack: () -> Unit
) {
    val me by viewModel.currentUser.collectAsStateWithLifecycle()
    val user = me ?: return
    var displayName by remember(user.id) { mutableStateOf(user.displayName) }
    var username by remember(user.id) { mutableStateOf(user.username) }
    var bio by remember(user.id) { mutableStateOf(user.bio) }
    var website by remember(user.id) { mutableStateOf(user.website) }
    var avatarUri by remember(user.id) { mutableStateOf(user.avatarUri) }
    var isPrivate by remember(user.id) { mutableStateOf(user.isPrivate) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) avatarUri = uri.toString()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Edit Profile", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = {
                viewModel.updateProfile(displayName, username, bio, website, avatarUri, isPrivate)
                onBack()
            }) {
                Text("Save", color = IgBlue, fontWeight = FontWeight.Bold)
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            OgAvatar(avatarUri, user.avatarResName, "Avatar", size = 86.dp, hasStoryRing = true)
            TextButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                Text("Edit picture or avatar", color = IgBlue)
            }
        }

        OutlinedTextField(value = displayName, onValueChange = { displayName = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("Links") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Private account")
            Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
        }
    }
}

@Composable
fun ProfileStudioScreen(
    viewModel: OgViewModel,
    onBack: () -> Unit
) {
    val me by viewModel.currentUser.collectAsStateWithLifecycle()
    val user = me ?: return
    var theme by remember(user.id) { mutableStateOf(user.profileTheme) }
    var accentHex by remember(user.id) { mutableStateOf(user.profileAccentHex) }
    var ringStyle by remember(user.id) { mutableStateOf(user.profileRingStyle) }
    var coverId by remember(user.id) { mutableIntStateOf(user.coverGradientId) }
    var layoutStyle by remember(user.id) { mutableStateOf(user.profileLayoutStyle) }
    var bioBadge by remember(user.id) { mutableStateOf(user.bioBadge) }

    val accentColor = runCatching { Color(android.graphics.Color.parseColor(accentHex)) }.getOrDefault(ElectricPurple)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("OG Profile Studio", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = {
                viewModel.updateProfileStudio(theme, accentHex, ringStyle, coverId, layoutStyle, bioBadge)
                onBack()
            }) {
                Text("Apply", color = IgBlue, fontWeight = FontWeight.Bold)
            }
        }

        // Live Profile Appearance Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.horizontalGradient(listOf(accentColor.copy(0.28f), ElectricBlue.copy(0.2f))))
                .border(1.dp, accentColor.copy(0.5f), RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OgAvatar(
                    user.avatarUri,
                    user.avatarResName,
                    user.username,
                    size = 64.dp,
                    hasStoryRing = true,
                    animatedRing = ringStyle == "Gradient Pulse",
                    customRingColor = accentColor
                )
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(user.displayName, style = MaterialTheme.typography.titleLarge)
                    Text("@${user.username} • $theme", style = MaterialTheme.typography.bodyMedium)
                    Text(bioBadge, color = accentColor, fontWeight = FontWeight.Bold)
                }
            }
        }

        Text("Theme Preset", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("Midnight OG", "Neon Violet", "Sunset Amber", "Minimal Slate")) { t ->
                FilterChip(selected = theme == t, onClick = { theme = t }, label = { Text(t) })
            }
        }

        Text("Accent Color", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("#8A3FFC", "#3B82F6", "#E1306C", "#1ED760", "#FCAF45").forEach { hex ->
                val c = Color(android.graphics.Color.parseColor(hex))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(if (accentHex == hex) 3.dp else 0.dp, Color.White, CircleShape)
                        .clickable { accentHex = hex }
                )
            }
        }

        Text("Animated Ring & Cover", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Gradient Pulse", "Static Glow").forEach { r ->
                FilterChip(selected = ringStyle == r, onClick = { ringStyle = r }, label = { Text(r) })
            }
            listOf(0 to "Clean", 1 to "Violet", 2 to "Sunset").forEach { (id, label) ->
                FilterChip(selected = coverId == id, onClick = { coverId = id }, label = { Text(label) })
            }
        }

        OutlinedTextField(
            value = bioBadge,
            onValueChange = { bioBadge = it },
            label = { Text("Custom Bio Badge") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedButton(
            onClick = {
                theme = "Midnight OG"
                accentHex = "#8A3FFC"
                ringStyle = "Gradient Pulse"
                coverId = 0
                layoutStyle = "Classic Grid"
                bioBadge = "Creator"
                viewModel.updateProfileStudio(theme, accentHex, ringStyle, coverId, layoutStyle, bioBadge)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reset to Default Theme")
        }
    }
}

@Composable
fun FollowersFollowingScreen(
    viewModel: OgViewModel,
    initialFollowersTab: Boolean,
    onOpenProfile: (String) -> Unit,
    onBack: () -> Unit
) {
    val ogColors = LocalOgColors.current
    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    val me by viewModel.currentUser.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(if (initialFollowersTab) 0 else 1) }
    var search by remember { mutableStateOf("") }

    val pendingRequests = remember(users) { users.filter { it.isPendingIncomingRequest } }
    val followers = remember(users, me, search) {
        users.filter { it.id != me?.id && it.isFollower && it.username.contains(search, true) }
    }
    val following = remember(users, me, search) {
        users.filter { it.id != me?.id && it.isFollowing && it.username.contains(search, true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text(me?.username ?: "Connections", style = MaterialTheme.typography.titleLarge)
        }
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Followers (${followers.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Following (${following.size})") })
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search users...") },
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            singleLine = true
        )
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (tab == 0 && pendingRequests.isNotEmpty()) {
                item { Text("Follow Requests", style = MaterialTheme.typography.titleMedium, color = ElectricPurple) }
                items(pendingRequests, key = { "req_${it.id}" }) { req ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        OgAvatar(req.avatarUri, req.avatarResName, req.username, size = 44.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(req.username, fontWeight = FontWeight.Bold)
                            Text(req.displayName, color = ogColors.secondaryText)
                        }
                        Button(onClick = { viewModel.handleFollowRequest(req.username, true) }, colors = ButtonDefaults.buttonColors(containerColor = IgBlue)) {
                            Text("Confirm", color = Color.White)
                        }
                        Spacer(Modifier.width(6.dp))
                        OutlinedButton(onClick = { viewModel.handleFollowRequest(req.username, false) }) {
                            Text("Delete")
                        }
                    }
                }
                item { HorizontalDivider(color = ogColors.border) }
            }
            val list = if (tab == 0) followers else following
            items(list, key = { it.id }) { u ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().clickable { onOpenProfile(u.id) }.padding(vertical = 4.dp)
                ) {
                    OgAvatar(u.avatarUri, u.avatarResName, u.username, size = 44.dp, hasStoryRing = true)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(u.username, fontWeight = FontWeight.Bold)
                        Text(u.displayName, color = ogColors.secondaryText)
                    }
                    Button(
                        onClick = { viewModel.toggleFollow(u.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = if (u.isFollowing) ogColors.border else IgBlue)
                    ) {
                        Text(if (u.isFollowing) "Following" else "Follow", color = Color.White)
                    }
                }
            }
        }
    }
}
