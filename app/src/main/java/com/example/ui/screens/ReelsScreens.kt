package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.ui.components.OgAvatar
import com.example.ui.components.OgMediaImage
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.IgBlue
import com.example.ui.theme.LikeRed
import com.example.ui.theme.LocalOgColors
import com.example.ui.viewmodel.OgViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ReelsFeedScreen(
    viewModel: OgViewModel,
    onOpenReelEditor: () -> Unit,
    onOpenProfile: (String) -> Unit
) {
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    var isMuted by remember { mutableStateOf(false) }

    if (reels.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("No Reels available", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                Button(onClick = onOpenReelEditor, colors = ButtonDefaults.buttonColors(containerColor = IgBlue)) {
                    Text("Create Reel", color = Color.White)
                }
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { reels.size })

    VerticalPager(
        state = pagerState,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) { page ->
        val reel = reels[page]
        var isPlaying by remember(reel.id) { mutableStateOf(prefs.autoplayVideos && !prefs.dataSaverEnabled) }
        var progress by remember(reel.id) { mutableFloatStateOf(0f) }
        var showMoreMenu by remember { mutableStateOf(false) }

        LaunchedEffect(reel.id, isPlaying, pagerState.currentPage) {
            if (pagerState.currentPage == page && isPlaying) {
                while (true) {
                    delay(80)
                    progress = (progress + (0.08f / reel.durationSeconds.coerceAtLeast(5))) % 1f
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { isPlaying = !isPlaying }
                .testTag("reel_page_${reel.id}")
        ) {
            OgMediaImage(
                mediaUri = reel.videoUri,
                fallbackResName = reel.coverResName,
                contentDescription = reel.caption,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(0.35f), Color.Transparent, Color.Black.copy(0.75f))
                        )
                    )
            )

            // Top Reels Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Reels", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                    val qualityLabel = if (prefs.dataSaverEnabled) "Data Saver" else prefs.videoQuality
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(0.55f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(qualityLabel, color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Row {
                    IconButton(onClick = { isMuted = !isMuted }) {
                        Icon(
                            if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Mute toggle",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = onOpenReelEditor, modifier = Modifier.testTag("create_reel_button")) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = "Create Reel", tint = Color.White)
                    }
                }
            }

            if (!isPlaying) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(0.55f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(38.dp))
                }
            }

            // Right Action Stack (Instagram Reels standard)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { viewModel.toggleLikeReel(reel.id) }) {
                        Icon(
                            if (reel.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like Reel",
                            tint = if (reel.isLiked) LikeRed else Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Text(formatCompactCount(reel.likesCount), color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { viewModel.emitToast("${reel.commentsCount} comments on @${reel.authorUsername}'s Reel") }) {
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comments", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Text(formatCompactCount(reel.commentsCount), color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { viewModel.emitToast("Reel share link copied") }) {
                        Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Share Reel", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Text(formatCompactCount(reel.sharesCount), color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
                IconButton(onClick = { viewModel.toggleSaveReel(reel.id) }) {
                    Icon(
                        if (reel.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save Reel",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Box {
                    IconButton(onClick = { showMoreMenu = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "More options", tint = Color.White)
                    }
                    DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Not Interested") },
                            leadingIcon = { Icon(Icons.Filled.VisibilityOff, null) },
                            onClick = {
                                showMoreMenu = false
                                viewModel.markReelNotInterested(reel.id)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Report Reel") },
                            leadingIcon = { Icon(Icons.Filled.Flag, null, tint = LikeRed) },
                            onClick = {
                                showMoreMenu = false
                                viewModel.emitToast("Reel reported to OG Safety")
                            }
                        )
                    }
                }
            }

            // Bottom-left Creator Info, Captions & Sound Pill
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.78f)
                    .padding(start = 14.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (prefs.autoVideoCaptions) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(0.62f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("[CC] ${reel.caption.take(55)}", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OgAvatar(
                        avatarUri = "",
                        avatarResName = reel.authorAvatarRes,
                        contentDescription = reel.authorUsername,
                        size = 34.dp,
                        onClick = { onOpenProfile(reel.authorId) }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        reel.authorUsername,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onOpenProfile(reel.authorId) }
                    )
                    Spacer(Modifier.width(10.dp))
                    OutlinedButton(
                        onClick = { viewModel.toggleFollowReelAuthor(reel.id) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (reel.isFollowingAuthor) "Following" else "Follow", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }

                Text(reel.caption, color = Color.White, style = MaterialTheme.typography.bodyMedium, maxLines = 2)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.MusicNote, null, tint = Color.White, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(reel.soundTitle, color = Color.White, style = MaterialTheme.typography.labelSmall)
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = Color.White,
                    trackColor = Color.White.copy(0.3f)
                )
            }
        }
    }
}

@Composable
fun ReelEditorScreen(
    viewModel: OgViewModel,
    onClose: () -> Unit
) {
    val ogColors = LocalOgColors.current
    var videoUri by remember { mutableStateOf("") }
    var coverRes by remember { mutableStateOf("img_feed_neon_city") }
    var caption by remember { mutableStateOf("") }
    var soundTitle by remember { mutableStateOf("Cyber Rain (Lo-Fi Edit) • Nova Beats") }
    var trimRange by remember { mutableStateOf(0f..18f) }
    var isUploading by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()

    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) videoUri = uri.toString()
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("New Reel", style = MaterialTheme.typography.titleLarge)
            Button(
                enabled = !isUploading,
                onClick = {
                    scope.launch {
                        isUploading = true
                        for (i in 1..5) {
                            uploadProgress = i / 5f
                            delay(100)
                        }
                        viewModel.publishReel(
                            videoUri = videoUri,
                            coverResName = coverRes,
                            caption = caption.ifBlank { "Fresh OG Reel drop ✨ #reels #oginstagram" },
                            soundTitle = soundTitle,
                            trimStartSec = trimRange.start.toInt(),
                            trimEndSec = trimRange.endInclusive.toInt(),
                            isDraft = false
                        )
                        isUploading = false
                        onClose()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = IgBlue),
                modifier = Modifier.testTag("publish_reel_button")
            ) {
                Text("Share", color = Color.White)
            }
        }

        if (isUploading) {
            LinearProgressIndicator(progress = { uploadProgress }, modifier = Modifier.fillMaxWidth())
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ogColors.cardSurface),
                    contentAlignment = Alignment.Center
                ) {
                    OgMediaImage(
                        mediaUri = videoUri,
                        fallbackResName = coverRes,
                        contentDescription = "Reel cover preview",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Button(
                        onClick = { videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(0.7f))
                    ) {
                        Icon(Icons.Filled.VideoLibrary, null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text(if (videoUri.isBlank()) "Pick Video from Device" else "Change Video", color = Color.White)
                    }
                }
            }
            item {
                Text("Cover Frame", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                    listOf("img_feed_neon_city", "img_feed_mountain_sunrise", "img_feed_coffee_studio").forEachIndexed { idx, res ->
                        FilterChip(
                            selected = coverRes == res,
                            onClick = { coverRes = res },
                            label = { Text("Cover ${idx + 1}") }
                        )
                    }
                }
            }
            item {
                Text("Trim Video (${trimRange.start.toInt()}s – ${trimRange.endInclusive.toInt()}s)", style = MaterialTheme.typography.titleMedium)
                RangeSlider(
                    value = trimRange,
                    onValueChange = { trimRange = it },
                    valueRange = 0f..60f
                )
            }
            item {
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Write a caption & hashtags...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
            item {
                OutlinedTextField(
                    value = soundTitle,
                    onValueChange = { soundTitle = it },
                    label = { Text("Audio Track") },
                    leadingIcon = { Icon(Icons.Filled.MusicNote, null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            item {
                OutlinedButton(
                    onClick = {
                        viewModel.publishReel(
                            videoUri = videoUri,
                            coverResName = coverRes,
                            caption = caption.ifBlank { "Reel draft" },
                            soundTitle = soundTitle,
                            trimStartSec = trimRange.start.toInt(),
                            trimEndSec = trimRange.endInclusive.toInt(),
                            isDraft = true
                        )
                        onClose()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Save, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Save Reel to Draft Vault")
                }
            }
        }
    }
}
