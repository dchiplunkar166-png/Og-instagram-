package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PostEntity
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IgBlue
import com.example.ui.theme.LikeRed
import com.example.ui.theme.LocalOgColors
import kotlinx.coroutines.delay

@Composable
fun InstagramPostCard(
    post: PostEntity,
    onAuthorClick: (String) -> Unit,
    onLikeToggle: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onMoreClick: () -> Unit,
    onHashtagClick: (String) -> Unit,
    onPostClick: (() -> Unit)? = null
) {
    val ogColors = LocalOgColors.current
    var showHeartOverlay by remember { mutableStateOf(false) }
    var showTranslation by remember { mutableStateOf(false) }
    var captionExpanded by remember { mutableStateOf(false) }

    val heartScale by animateFloatAsState(
        targetValue = if (showHeartOverlay) 1.15f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "doubleTapHeart"
    )
    val likeButtonScale by animateFloatAsState(
        targetValue = if (post.isLiked) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "likeBounce"
    )

    LaunchedEffect(showHeartOverlay) {
        if (showHeartOverlay) {
            delay(650)
            showHeartOverlay = false
        }
    }

    val mediaUris = remember(post.mediaUrisCsv) {
        post.mediaUrisCsv.split(",").filter { it.isNotBlank() }
    }
    val mediaResList = remember(post.mediaResCsv) {
        post.mediaResCsv.split(",").filter { it.isNotBlank() }.ifEmpty { listOf("img_feed_neon_city") }
    }
    val slideCount = maxOf(mediaUris.size, mediaResList.size).coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .testTag("post_card_${post.id}")
    ) {
        // Header row (Instagram standard 52dp bar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OgAvatar(
                avatarUri = post.authorAvatarUri,
                avatarResName = post.authorAvatarRes,
                contentDescription = "${post.authorUsername} profile photo",
                size = 34.dp,
                hasStoryRing = true,
                onClick = { onAuthorClick(post.authorId) }
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onAuthorClick(post.authorId) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = buildString {
                            append(post.authorUsername)
                            if (post.collaboratorUsername.isNotBlank() && post.collabAccepted) {
                                append(" and ")
                                append(post.collaboratorUsername)
                            }
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = "Verified creator",
                        tint = IgBlue,
                        modifier = Modifier.size(14.dp)
                    )
                }
                if (post.locationTag.isNotBlank()) {
                    Text(
                        text = post.locationTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = ogColors.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onMoreClick,
                modifier = Modifier.testTag("post_more_${post.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "Post options",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Post Media / Carousel with Double-Tap Like
        val pagerState = rememberPagerState(pageCount = { slideCount })
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(ogColors.cardSurface)
                .pointerInput(post.id) {
                    detectTapGestures(
                        onDoubleTap = {
                            showHeartOverlay = true
                            onDoubleTapLike()
                        },
                        onTap = { onPostClick?.invoke() }
                    )
                }
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val uri = mediaUris.getOrNull(page).orEmpty()
                val res = mediaResList.getOrNull(page) ?: mediaResList.first()
                OgMediaImage(
                    mediaUri = uri,
                    fallbackResName = res,
                    contentDescription = post.altText.ifBlank { "Post by ${post.authorUsername}" },
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            if (slideCount > 1) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.68f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1}/$slideCount",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            if (post.isVideo) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Video post",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            DoubleTapHeartOverlay(visible = showHeartOverlay, scale = heartScale)
        }

        // Action Bar (Like, Comment, Share, Carousel Dots, Bookmark)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onLikeToggle,
                modifier = Modifier.testTag("post_like_${post.id}")
            ) {
                Icon(
                    imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (post.isLiked) "Unlike" else "Like",
                    tint = if (post.isLiked) LikeRed else MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .size(26.dp)
                        .scale(likeButtonScale)
                )
            }
            IconButton(
                onClick = onCommentClick,
                modifier = Modifier.testTag("post_comment_${post.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Comment",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(
                onClick = onShareClick,
                modifier = Modifier.testTag("post_share_${post.id}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Send,
                    contentDescription = "Share post",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(24.dp)
                )
            }

            if (slideCount > 1) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(slideCount) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .size(if (active) 7.dp else 5.dp)
                                .clip(CircleShape)
                                .background(if (active) IgBlue else ogColors.secondaryText.copy(alpha = 0.5f))
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            IconButton(
                onClick = onBookmarkClick,
                modifier = Modifier.testTag("post_save_${post.id}")
            ) {
                Icon(
                    imageVector = if (post.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (post.isBookmarked) "Remove bookmark" else "Save post",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(25.dp)
                )
            }
        }

        // Likes, Caption, Translation, Comments, Timestamp
        Column(modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(
                text = "${formatCompactCount(post.likesCount)} likes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(3.dp))
            val displayedCaption = if (showTranslation) {
                "[Translated • ES] ${post.caption}"
            } else {
                post.caption
            }
            val annotatedCaption = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("${post.authorUsername} ")
                }
                displayedCaption.split(" ").forEachIndexed { idx, word ->
                    if (idx > 0) append(" ")
                    if (word.startsWith("#") || word.startsWith("@")) {
                        withStyle(SpanStyle(color = ElectricBlue, fontWeight = FontWeight.Medium)) {
                            append(word)
                        }
                    } else {
                        append(word)
                    }
                }
            }
            Text(
                text = annotatedCaption,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = if (captionExpanded) 10 else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable { captionExpanded = !captionExpanded }
            )

            if (post.hashtagsCsv.isNotBlank()) {
                val firstTag = post.hashtagsCsv.split(",").firstOrNull()?.trim().orEmpty()
                if (firstTag.isNotBlank()) {
                    Text(
                        text = "Explore $firstTag",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlue,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clickable { onHashtagClick(firstTag) }
                    )
                }
            }

            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (post.commentsCount > 0) {
                    Text(
                        text = "View all ${post.commentsCount} comments",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ogColors.secondaryText,
                        modifier = Modifier.clickable(onClick = onCommentClick)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Text(
                    text = if (showTranslation) "See original" else "See translation",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ogColors.secondaryText,
                    modifier = Modifier.clickable { showTranslation = !showTranslation }
                )
            }

            Text(
                text = formatRelativeTime(post.createdAt),
                style = MaterialTheme.typography.labelSmall,
                color = ogColors.secondaryText,
                modifier = Modifier.padding(top = 3.dp, bottom = 10.dp)
            )
        }
        HorizontalDivider(color = ogColors.border, thickness = 0.5.dp)
    }
}

fun formatCompactCount(count: Int): String = when {
    count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000f)
    count >= 10_000 -> String.format("%.1fK", count / 1_000f)
    else -> "%,d".format(count)
}

fun formatRelativeTime(timestampMillis: Long): String {
    val diff = (System.currentTimeMillis() - timestampMillis).coerceAtLeast(0L)
    val mins = diff / 60_000L
    val hours = diff / 3_600_000L
    val days = diff / 86_400_000L
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> "${days / 7}w ago"
    }
}

fun buildFilterColorMatrix(filterName: String, brightness: Float, contrast: Float, saturation: Float): ColorFilter {
    val matrix = ColorMatrix()
    when (filterName) {
        "Noir" -> matrix.setToSaturation(0f)
        "Vivid" -> matrix.setToSaturation(1.45f)
        "Violet OG" -> matrix.set(
            ColorMatrix(
                floatArrayOf(
                    1.08f, 0f, 0.08f, 0f, 8f,
                    0f, 0.94f, 0.04f, 0f, 0f,
                    0.08f, 0f, 1.22f, 0f, 14f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "Warm" -> matrix.set(
            ColorMatrix(
                floatArrayOf(
                    1.14f, 0f, 0f, 0f, 10f,
                    0f, 1.04f, 0f, 0f, 4f,
                    0f, 0f, 0.9f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "Cool" -> matrix.set(
            ColorMatrix(
                floatArrayOf(
                    0.92f, 0f, 0f, 0f, 0f,
                    0f, 1.02f, 0f, 0f, 4f,
                    0f, 0f, 1.18f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        else -> matrix.setToSaturation(saturation)
    }
    if (filterName == "Original") {
        val b = brightness * 60f
        val c = contrast
        val t = (1f - c) / 2f * 255f + b
        matrix.set(
            ColorMatrix(
                floatArrayOf(
                    c, 0f, 0f, 0f, t,
                    0f, c, 0f, 0f, t,
                    0f, 0f, c, 0f, t,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }
    return ColorFilter.colorMatrix(matrix)
}
