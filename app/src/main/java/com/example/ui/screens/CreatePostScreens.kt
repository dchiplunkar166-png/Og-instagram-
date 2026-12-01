package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.PostEntity
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.InstagramPostCard
import com.example.ui.components.ShareAndCollectionsSheet
import com.example.ui.components.buildFilterColorMatrix
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.IgBlue
import com.example.ui.theme.LikeRed
import com.example.ui.theme.LocalOgColors
import com.example.ui.viewmodel.OgViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CreatePostScreen(
    viewModel: OgViewModel,
    draftPostId: String? = null,
    onClose: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenStoryStudio: () -> Unit,
    onOpenReelEditor: () -> Unit
) {
    val ogColors = LocalOgColors.current
    val context = LocalContext.current
    val draftPosts by viewModel.draftPosts.collectAsStateWithLifecycle()
    val pendingAi by viewModel.pendingAiCaption.collectAsStateWithLifecycle()
    val existingDraft = remember(draftPosts, draftPostId) { draftPosts.firstOrNull { it.id == draftPostId } }

    val selectedUris = remember { mutableStateListOf<String>() }
    var fallbackRes by remember { mutableStateOf("img_feed_neon_city") }
    var rotationDegrees by remember { mutableFloatStateOf(0f) }
    var aspectRatioLabel by remember { mutableStateOf("1:1") }
    var selectedFilter by remember { mutableStateOf("Original") }
    var brightness by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(1f) }
    var saturation by remember { mutableFloatStateOf(1f) }
    var caption by remember { mutableStateOf(existingDraft?.caption.orEmpty()) }
    var hashtags by remember { mutableStateOf(existingDraft?.hashtagsCsv.orEmpty()) }
    var mentions by remember { mutableStateOf(existingDraft?.mentionsCsv.orEmpty()) }
    var location by remember { mutableStateOf(existingDraft?.locationTag.orEmpty()) }
    var taggedPeople by remember { mutableStateOf(existingDraft?.taggedUsersCsv.orEmpty()) }
    var collaborator by remember { mutableStateOf(existingDraft?.collaboratorUsername.orEmpty()) }
    var altText by remember { mutableStateOf(existingDraft?.altText.orEmpty()) }
    var audience by remember { mutableStateOf("Everyone") }
    var scheduleEnabled by remember { mutableStateOf(false) }
    var scheduleHoursAhead by remember { mutableFloatStateOf(24f) }
    var showPreview by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableFloatStateOf(0f) }
    var uploadFailed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(pendingAi) {
        if (pendingAi.isNotBlank()) {
            caption = viewModel.consumePendingAiCaption()
        }
    }

    val multiPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            selectedUris.clear()
            selectedUris.addAll(uris.map { it.toString() })
        }
    }

    fun triggerPublish() {
        scope.launch {
            isUploading = true
            uploadFailed = false
            for (step in 1..5) {
                uploadProgress = step / 5f
                delay(90)
            }
            viewModel.publishOrSavePost(
                existingId = existingDraft?.id,
                mediaUris = selectedUris.toList(),
                caption = caption.ifBlank { "Captured on OG Instagram ✨" },
                hashtags = hashtags,
                mentions = mentions,
                location = location,
                taggedUsers = taggedPeople,
                collaborator = collaborator,
                altText = altText,
                audience = audience,
                filterName = selectedFilter,
                brightness = brightness,
                contrast = contrast,
                saturation = saturation,
                isDraft = false,
                scheduledForMillis = if (scheduleEnabled) System.currentTimeMillis() + (scheduleHoursAhead.toLong() * 3_600_000L) else null
            )
            isUploading = false
            onClose()
        }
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
            Text("New Post", style = MaterialTheme.typography.titleLarge)
            Row {
                TextButton(onClick = { showPreview = !showPreview }) { Text(if (showPreview) "Edit" else "Preview") }
                Button(
                    enabled = !isUploading,
                    onClick = { triggerPublish() },
                    colors = ButtonDefaults.buttonColors(containerColor = IgBlue),
                    modifier = Modifier.testTag("publish_post_button")
                ) {
                    Text(if (scheduleEnabled) "Schedule" else "Share", color = Color.White)
                }
            }
        }

        if (isUploading) LinearProgressIndicator(progress = { uploadProgress }, modifier = Modifier.fillMaxWidth())

        if (uploadFailed) {
            Row(
                modifier = Modifier.fillMaxWidth().background(LikeRed.copy(0.2f)).padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Upload interrupted", color = LikeRed)
                TextButton(onClick = { triggerPublish() }) { Text("Retry", color = IgBlue) }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Switch between Post / Story Studio / Reel Editor quickly (like Instagram Create bar)
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = true, onClick = {}, label = { Text("Post") })
                    FilterChip(selected = false, onClick = onOpenStoryStudio, label = { Text("Story Studio") })
                    FilterChip(selected = false, onClick = onOpenReelEditor, label = { Text("Reel") })
                }
            }

            // Media Preview with Crop Ratio, Rotation & ColorMatrix Filter
            item {
                val ratio = when (aspectRatioLabel) {
                    "4:5" -> 0.8f
                    "16:9" -> 1.77f
                    else -> 1f
                }
                val colorFilter = buildFilterColorMatrix(selectedFilter, brightness, contrast, saturation)
                val firstUri = selectedUris.firstOrNull().orEmpty()
                val resId = context.resources.getIdentifier(fallbackRes, "drawable", context.packageName)
                    .let { if (it != 0) it else R.drawable.img_feed_neon_city }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ogColors.cardSurface),
                    contentAlignment = Alignment.Center
                ) {
                    if (firstUri.isNotBlank()) {
                        AsyncImage(
                            model = firstUri,
                            contentDescription = "Selected post media",
                            modifier = Modifier.fillMaxSize().rotate(rotationDegrees),
                            contentScale = ContentScale.Crop,
                            colorFilter = colorFilter
                        )
                    } else {
                        Image(
                            painter = painterResource(resId),
                            contentDescription = "Post media preview",
                            modifier = Modifier.fillMaxSize().rotate(rotationDegrees),
                            contentScale = ContentScale.Crop,
                            colorFilter = colorFilter
                        )
                    }
                    Row(
                        modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                multiPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(0.7f))
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (selectedUris.isEmpty()) "Gallery / Carousel" else "${selectedUris.size} selected", color = Color.White)
                        }
                        IconButton(
                            onClick = { rotationDegrees = (rotationDegrees + 90f) % 360f },
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color.Black.copy(0.7f))
                        ) {
                            Icon(Icons.Filled.RotateRight, contentDescription = "Rotate 90°", tint = Color.White)
                        }
                    }
                }
            }

            if (!showPreview) {
                item {
                    Text("Crop & Filters", style = MaterialTheme.typography.titleMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                        items(listOf("1:1", "4:5", "16:9")) { r ->
                            FilterChip(selected = aspectRatioLabel == r, onClick = { aspectRatioLabel = r }, label = { Text(r) })
                        }
                        items(listOf("Original", "Vivid", "Violet OG", "Noir", "Warm", "Cool")) { f ->
                            FilterChip(selected = selectedFilter == f, onClick = { selectedFilter = f }, label = { Text(f) })
                        }
                    }
                }
                item {
                    Text("Brightness / Contrast / Saturation", style = MaterialTheme.typography.labelLarge, color = ogColors.secondaryText)
                    Slider(value = brightness, onValueChange = { brightness = it }, valueRange = -0.5f..0.5f)
                    Slider(value = contrast, onValueChange = { contrast = it }, valueRange = 0.6f..1.5f)
                    Slider(value = saturation, onValueChange = { saturation = it }, valueRange = 0f..1.8f)
                }
                item {
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        label = { Text("Write a caption...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("create_post_caption_input")
                    )
                    TextButton(onClick = onOpenAiAssistant) {
                        Icon(Icons.Filled.AutoAwesome, null, tint = ElectricPurple, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Write or improve with OG AI Assistant", color = ElectricPurple)
                    }
                }
                item {
                    OutlinedTextField(value = hashtags, onValueChange = { hashtags = it }, label = { Text("Hashtags (e.g. #neon,#travel)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = mentions, onValueChange = { mentions = it }, label = { Text("Mentions (@username)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Add location") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = taggedPeople, onValueChange = { taggedPeople = it }, label = { Text("Tag people") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = collaborator, onValueChange = { collaborator = it }, label = { Text("Invite collaborator (@username)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = altText, onValueChange = { altText = it }, label = { Text("Alt text (Accessibility description)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Everyone", "Followers", "Close Friends").forEach { aud ->
                            FilterChip(selected = audience == aud, onClick = { audience = aud }, label = { Text(aud) })
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Schedule, null, tint = ElectricPurple)
                            Spacer(Modifier.width(8.dp))
                            Text("Time Capsule (Schedule Post)")
                        }
                        Switch(checked = scheduleEnabled, onCheckedChange = { scheduleEnabled = it })
                    }
                    if (scheduleEnabled) {
                        Text("Publish in ${scheduleHoursAhead.toInt()} hours", style = MaterialTheme.typography.labelSmall, color = ogColors.secondaryText)
                        Slider(value = scheduleHoursAhead, onValueChange = { scheduleHoursAhead = it }, valueRange = 1f..168f)
                    }
                }
                item {
                    OutlinedButton(
                        onClick = {
                            viewModel.publishOrSavePost(
                                existingId = existingDraft?.id,
                                mediaUris = selectedUris.toList(),
                                caption = caption,
                                hashtags = hashtags,
                                mentions = mentions,
                                location = location,
                                taggedUsers = taggedPeople,
                                collaborator = collaborator,
                                altText = altText,
                                audience = audience,
                                filterName = selectedFilter,
                                brightness = brightness,
                                contrast = contrast,
                                saturation = saturation,
                                isDraft = true,
                                scheduledForMillis = null
                            )
                            onClose()
                        },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                    ) {
                        Icon(Icons.Filled.Save, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Save to Draft Vault")
                    }
                }
            }
        }
    }
}

@Composable
fun PostDetailsScreen(
    viewModel: OgViewModel,
    postId: String,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenComments: (String) -> Unit,
    onSearchHashtag: (String) -> Unit
) {
    val post by viewModel.repository.observePost(postId).collectAsStateWithLifecycle(null)
    val me by viewModel.currentUser.collectAsStateWithLifecycle()
    val threads by viewModel.chatThreads.collectAsStateWithLifecycle()
    val collections by viewModel.collections.collectAsStateWithLifecycle()
    var showShare by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("Post", style = MaterialTheme.typography.titleLarge)
        }
        val currentPost = post
        if (currentPost == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Post not found")
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item {
                    InstagramPostCard(
                        post = currentPost,
                        onAuthorClick = onOpenProfile,
                        onLikeToggle = { viewModel.toggleLikePost(currentPost.id) },
                        onDoubleTapLike = { if (!currentPost.isLiked) viewModel.toggleLikePost(currentPost.id) },
                        onCommentClick = { onOpenComments(currentPost.id) },
                        onShareClick = { showShare = true },
                        onBookmarkClick = { viewModel.toggleBookmarkPost(currentPost.id) },
                        onMoreClick = { showShare = true },
                        onHashtagClick = onSearchHashtag
                    )
                }
            }
        }
    }

    val currentPost = post
    if (showShare && currentPost != null) {
        ShareAndCollectionsSheet(
            post = currentPost,
            threads = threads,
            collections = collections,
            isOwnPost = currentPost.authorId == me?.id,
            onDismiss = { showShare = false },
            onSendToThread = { thread ->
                viewModel.sendChatMessage(thread.id, "Shared a post by @${currentPost.authorUsername}")
                showShare = false
            },
            onSaveToCollection = { col ->
                viewModel.movePostToCollection(currentPost.id, col)
                showShare = false
            },
            onNotInterested = {
                viewModel.markPostNotInterested(currentPost.id)
                showShare = false
                onBack()
            },
            onReportPost = {
                viewModel.emitToast("Post reported")
                showShare = false
            },
            onDeleteOwnPost = {
                viewModel.deletePost(currentPost.id)
                showShare = false
                onBack()
            }
        )
    }
}

@Composable
fun CommentsScreen(
    viewModel: OgViewModel,
    postId: String,
    onBack: () -> Unit
) {
    val post by viewModel.repository.observePost(postId).collectAsStateWithLifecycle(null)
    val comments by viewModel.observeComments(postId).collectAsStateWithLifecycle(emptyList())
    val me by viewModel.currentUser.collectAsStateWithLifecycle()

    val currentPost = post ?: PostEntity(id = postId, authorId = "user_me", authorUsername = "alex.og")
    CommentsBottomSheet(
        post = currentPost,
        comments = comments,
        currentUsername = me?.username ?: "alex.og",
        isPostOwner = currentPost.authorId == me?.id,
        onDismiss = onBack,
        onAddComment = { text, parentId -> viewModel.addComment(postId, text, parentId) },
        onToggleLike = { viewModel.toggleCommentLike(it) },
        onTogglePin = { viewModel.togglePinComment(it) },
        onToggleHide = { viewModel.toggleHideComment(it) },
        onDeleteComment = { viewModel.deleteComment(it) },
        onReportComment = { viewModel.emitToast("Comment reported") }
    )
}
