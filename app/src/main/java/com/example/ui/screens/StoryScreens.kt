package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.StoryEntity
import com.example.ui.components.OgAvatar
import com.example.ui.components.OgMediaImage
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.CloseFriendsGreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.GrandHotelFontFamily
import com.example.ui.theme.IgBlue
import com.example.ui.theme.LocalOgColors
import com.example.ui.viewmodel.OgViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryViewerScreen(
    viewModel: OgViewModel,
    initialAuthorId: String,
    onClose: () -> Unit,
    onOpenProfile: (String) -> Unit
) {
    val allStories by viewModel.activeStories.collectAsStateWithLifecycle()
    val me by viewModel.currentUser.collectAsStateWithLifecycle()
    val storiesByAuthor = remember(allStories) {
        allStories.filter { it.highlightTitle.isBlank() }.groupBy { it.authorId }.entries.toList()
    }
    val initialPage = remember(storiesByAuthor, initialAuthorId) {
        storiesByAuthor.indexOfFirst { it.key == initialAuthorId }.coerceAtLeast(0)
    }

    if (storiesByAuthor.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("No active stories", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                Button(onClick = onClose) { Text("Close") }
            }
        }
        return
    }

    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { storiesByAuthor.size })
    val scope = rememberCoroutineScope()
    var replyText by remember { mutableStateOf("") }
    var showViewersSheet by remember { mutableStateOf(false) }

    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize().background(Color.Black)) { groupIdx ->
        val (_, groupStories) = storiesByAuthor[groupIdx]
        var storyIdx by remember(groupIdx) { mutableIntStateOf(0) }
        val story = groupStories.getOrElse(storyIdx) { groupStories.first() }
        var isPaused by remember { mutableStateOf(false) }
        var progress by remember(story.id) { mutableStateOf(0f) }

        LaunchedEffect(story.id, isPaused) {
            viewModel.markStoryViewed(story)
            while (progress < 1f) {
                delay(50)
                if (!isPaused) progress += 0.01f
            }
            if (storyIdx < groupStories.lastIndex) {
                storyIdx++
            } else if (groupIdx < storiesByAuthor.lastIndex) {
                scope.launch { pagerState.animateScrollToPage(groupIdx + 1) }
            } else {
                onClose()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(story.id) {
                    detectTapGestures(
                        onPress = {
                            isPaused = true
                            tryAwaitRelease()
                            isPaused = false
                        },
                        onTap = { offset ->
                            if (offset.x < size.width * 0.35f) {
                                if (storyIdx > 0) storyIdx--
                            } else {
                                if (storyIdx < groupStories.lastIndex) storyIdx++
                                else if (groupIdx < storiesByAuthor.lastIndex) scope.launch { pagerState.animateScrollToPage(groupIdx + 1) }
                                else onClose()
                            }
                        }
                    )
                }
        ) {
            OgMediaImage(
                mediaUri = story.mediaUri,
                fallbackResName = story.mediaResName,
                contentDescription = "Story by ${story.authorUsername}",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.22f)))

            // Progress bars & Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    groupStories.forEachIndexed { idx, _ ->
                        LinearProgressIndicator(
                            progress = {
                                when {
                                    idx < storyIdx -> 1f
                                    idx == storyIdx -> progress
                                    else -> 0f
                                }
                            },
                            modifier = Modifier.weight(1f).height(2.5.dp).clip(CircleShape),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.35f)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    OgAvatar("", story.authorAvatarRes, story.authorUsername, size = 34.dp, onClick = { onOpenProfile(story.authorId) })
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(story.authorUsername, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(formatRelativeTime(story.createdAt), color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
                            if (story.audience == "Close Friends") {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CloseFriendsGreen)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("Close Friends", color = Color.Black, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        if (story.musicTrack.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.MusicNote, null, tint = Color.White, modifier = Modifier.size(13.dp))
                                Text(story.musicTrack, color = Color.White, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    if (story.authorId == me?.id) {
                        IconButton(onClick = { showViewersSheet = true }) {
                            Icon(Icons.Filled.Visibility, contentDescription = "Story viewers", tint = Color.White)
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("story_close_button")) {
                        Icon(Icons.Filled.Close, contentDescription = "Close story", tint = Color.White)
                    }
                }
            }

            // Text & Interactive Stickers Center Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (story.textOverlay.isNotBlank()) {
                    Text(
                        text = story.textOverlay,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = if (story.fontStyle == "Script") GrandHotelFontFamily else MaterialTheme.typography.titleLarge.fontFamily,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }

                if (story.stickerType == "POLL" && story.pollOptionA.isNotBlank()) {
                    val total = (story.pollVotesA + story.pollVotesB).coerceAtLeast(1)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.82f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.78f))
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(story.stickerTitle, color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.voteStoryPoll(story, true) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                            ) {
                                Text("${story.pollOptionA} (${story.pollVotesA * 100 / total}%)", color = Color.White, maxLines = 1)
                            }
                            Button(
                                onClick = { viewModel.voteStoryPoll(story, false) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                            ) {
                                Text("${story.pollOptionB} (${story.pollVotesB * 100 / total}%)", color = Color.White, maxLines = 1)
                            }
                        }
                    }
                } else if (story.stickerType.isNotBlank() && story.stickerTitle.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(ElectricPurple, ElectricBlue)))
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                    ) {
                        Text(story.stickerTitle, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Bottom Quick Reactions & Reply Bar
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("🔥", "💜", "😍", "🙌", "😂").forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 24.sp,
                            modifier = Modifier.clickable { viewModel.reactToStory(story, emoji) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        placeholder = { Text("Send message...", color = Color.White.copy(alpha = 0.7f)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (replyText.isNotBlank()) {
                                viewModel.emitToast("Replied to @${story.authorUsername}: $replyText")
                                replyText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IgBlue)
                    ) {
                        Text("Send", color = Color.White)
                    }
                }
            }
        }

        if (showViewersSheet) {
            ModalBottomSheet(onDismissRequest = { showViewersSheet = false }) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Story Viewers (${story.viewsCount})", style = MaterialTheme.typography.titleLarge)
                    listOf("aria.lenses", "kai.summit", "mira.atelier").forEach { viewer ->
                        Text("@$viewer • viewed recently", style = MaterialTheme.typography.bodyLarge)
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun StoryStudioScreen(
    viewModel: OgViewModel,
    onClose: () -> Unit
) {
    val ogColors = LocalOgColors.current
    var selectedMediaUri by remember { mutableStateOf("") }
    var selectedTemplateRes by remember { mutableStateOf("img_feed_neon_city") }
    var bgColorHex by remember { mutableStateOf("#1A0B2E") }
    var overlayText by remember { mutableStateOf("") }
    var fontStyle by remember { mutableStateOf("Modern") }
    var stickerType by remember { mutableStateOf("") }
    var stickerTitle by remember { mutableStateOf("") }
    var pollA by remember { mutableStateOf("Yes") }
    var pollB by remember { mutableStateOf("No") }
    var musicTrack by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf("Everyone") }
    var hiddenFrom by remember { mutableStateOf("") }
    var drawMode by remember { mutableStateOf(false) }
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var activeStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var showPreview by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) selectedMediaUri = uri.toString()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Studio Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "Close Story Studio") }
            Text("Story Studio", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { showPreview = !showPreview }) {
                    Text(if (showPreview) "Edit" else "Preview")
                }
                Button(
                    onClick = {
                        viewModel.publishStory(
                            mediaUri = selectedMediaUri,
                            mediaResName = selectedTemplateRes,
                            bgHex = bgColorHex,
                            textOverlay = overlayText,
                            textColorHex = "#FFFFFF",
                            fontStyle = fontStyle,
                            stickerType = stickerType,
                            stickerTitle = stickerTitle,
                            pollOptionA = pollA,
                            pollOptionB = pollB,
                            musicTrack = musicTrack,
                            audience = audience,
                            hiddenFromCsv = hiddenFrom,
                            isDraft = false
                        )
                        onClose()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IgBlue),
                    modifier = Modifier.testTag("story_publish_button")
                ) {
                    Text("Share", color = Color.White)
                }
            }
        }

        // Interactive Canvas Preview
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(android.graphics.Color.parseColor(bgColorHex)))
                .then(
                    if (drawMode) {
                        Modifier.pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { activeStroke = listOf(it) },
                                onDrag = { change, _ -> activeStroke = activeStroke + change.position },
                                onDragEnd = {
                                    if (activeStroke.isNotEmpty()) strokes.add(activeStroke)
                                    activeStroke = emptyList()
                                }
                            )
                        }
                    } else Modifier
                )
        ) {
            OgMediaImage(
                mediaUri = selectedMediaUri,
                fallbackResName = selectedTemplateRes,
                contentDescription = "Story canvas",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                (strokes + listOf(activeStroke)).forEach { pts ->
                    if (pts.size > 1) {
                        val path = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            pts.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(path, color = ElectricPurple, style = Stroke(width = 10f, cap = StrokeCap.Round))
                    }
                }
            }
            Column(
                modifier = Modifier.align(Alignment.Center).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (overlayText.isNotBlank()) {
                    Text(
                        text = overlayText,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = if (fontStyle == "Script") GrandHotelFontFamily else MaterialTheme.typography.titleLarge.fontFamily,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                if (stickerType.isNotBlank() && stickerTitle.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.75f))
                            .border(1.dp, ElectricBlue, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Text("$stickerType: $stickerTitle", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (musicTrack.isNotBlank()) {
                    Text("🎵 $musicTrack", color = Color.White, modifier = Modifier.background(Color.Black.copy(0.6f), RoundedCornerShape(8.dp)).padding(6.dp))
                }
            }
        }

        if (!showPreview) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) },
                                label = { Text("Gallery") },
                                leadingIcon = { Icon(Icons.Filled.PhotoLibrary, null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                        item {
                            FilterChip(
                                selected = drawMode,
                                onClick = { drawMode = !drawMode },
                                label = { Text(if (drawMode) "Drawing ON" else "Draw Pen") },
                                leadingIcon = { Icon(Icons.Filled.Brush, null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                        item {
                            FilterChip(
                                selected = stickerType == "POLL",
                                onClick = { stickerType = "POLL"; if (stickerTitle.isBlank()) stickerTitle = "Your vote?" },
                                label = { Text("Poll") },
                                leadingIcon = { Icon(Icons.Filled.Poll, null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                        item {
                            FilterChip(
                                selected = stickerType == "QUIZ",
                                onClick = { stickerType = "QUIZ"; if (stickerTitle.isBlank()) stickerTitle = "Quick Quiz!" },
                                label = { Text("Quiz") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = stickerType == "QUESTION",
                                onClick = { stickerType = "QUESTION"; if (stickerTitle.isBlank()) stickerTitle = "Ask me anything" },
                                label = { Text("Q&A") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = musicTrack.isNotBlank(),
                                onClick = { musicTrack = if (musicTrack.isBlank()) "Midnight Drift — Nova Beats" else "" },
                                label = { Text("Music") },
                                leadingIcon = { Icon(Icons.Filled.MusicNote, null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = overlayText,
                        onValueChange = { overlayText = it },
                        label = { Text("Story Text Overlay") },
                        leadingIcon = { Icon(Icons.Filled.TextFields, null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                if (stickerType.isNotBlank()) {
                    item {
                        OutlinedTextField(
                            value = stickerTitle,
                            onValueChange = { stickerTitle = it },
                            label = { Text("$stickerType Prompt") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf("Modern", "Script", "Bold").forEach { f ->
                            FilterChip(selected = fontStyle == f, onClick = { fontStyle = f }, label = { Text(f) })
                        }
                        listOf("Everyone", "Close Friends").forEach { aud ->
                            FilterChip(selected = audience == aud, onClick = { audience = aud }, label = { Text(aud) })
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf("img_feed_neon_city", "img_feed_mountain_sunrise", "img_feed_coffee_studio").forEachIndexed { i, res ->
                            FilterChip(
                                selected = selectedTemplateRes == res,
                                onClick = { selectedTemplateRes = res; selectedMediaUri = "" },
                                label = { Text("Template ${i + 1}") }
                            )
                        }
                        OutlinedButton(onClick = {
                            viewModel.publishStory(
                                mediaUri = selectedMediaUri,
                                mediaResName = selectedTemplateRes,
                                bgHex = bgColorHex,
                                textOverlay = overlayText,
                                textColorHex = "#FFFFFF",
                                fontStyle = fontStyle,
                                stickerType = stickerType,
                                stickerTitle = stickerTitle,
                                pollOptionA = pollA,
                                pollOptionB = pollB,
                                musicTrack = musicTrack,
                                audience = audience,
                                hiddenFromCsv = hiddenFrom,
                                isDraft = true
                            )
                            onClose()
                        }) {
                            Icon(Icons.Filled.Save, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Draft")
                        }
                    }
                }
            }
        }
    }
}
