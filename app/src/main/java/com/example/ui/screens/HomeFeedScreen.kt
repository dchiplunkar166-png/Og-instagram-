package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PostEntity
import com.example.data.local.StoryEntity
import com.example.data.local.UserEntity
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.InstagramPostCard
import com.example.ui.components.OgAvatar
import com.example.ui.components.OgShimmerBox
import com.example.ui.components.OgWordmark
import com.example.ui.components.ShareAndCollectionsSheet
import com.example.ui.theme.IgBlue
import com.example.ui.theme.LikeRed
import com.example.ui.theme.LocalOgColors
import com.example.ui.viewmodel.FeedFilterMode
import com.example.ui.viewmodel.OgViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFeedScreen(
    viewModel: OgViewModel,
    onOpenNotifications: () -> Unit,
    onOpenMessages: () -> Unit,
    onOpenStoryViewer: (String) -> Unit,
    onOpenStoryCreator: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenPostDetails: (String) -> Unit,
    onSearchHashtag: (String) -> Unit,
    onOpenCreatePost: () -> Unit
) {
    val ogColors = LocalOgColors.current
    val isLoading by viewModel.isInitialLoading.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val feedError by viewModel.feedError.collectAsStateWithLifecycle()
    val feedFilter by viewModel.feedFilter.collectAsStateWithLifecycle()
    val posts by viewModel.feedPosts.collectAsStateWithLifecycle()
    val stories by viewModel.activeStories.collectAsStateWithLifecycle()
    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    val me by viewModel.currentUser.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val threads by viewModel.chatThreads.collectAsStateWithLifecycle()
    val collections by viewModel.collections.collectAsStateWithLifecycle()

    var showFeedMenu by remember { mutableStateOf(false) }
    var activeCommentPost by remember { mutableStateOf<PostEntity?>(null) }
    var activeSharePost by remember { mutableStateOf<PostEntity?>(null) }
    var visibleLimit by remember { mutableIntStateOf(6) }

    val listState = rememberLazyListState()
    val reachedBottom by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= (visibleLimit - 1) && posts.size > visibleLimit
        }
    }
    LaunchedEffect(reachedBottom) {
        if (reachedBottom) visibleLimit += 5
    }

    val unreadNotifs = notifications.count { !it.isRead }
    val unreadChats = threads.sumOf { it.unreadCount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Instagram Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { showFeedMenu = true }
                        .testTag("home_feed_filter_button")
                ) {
                    OgWordmark(text = "OG Instagram", fontSizeSp = 28f)
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Feed mode",
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(expanded = showFeedMenu, onDismissRequest = { showFeedMenu = false }) {
                    FeedFilterMode.entries.forEach { mode ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    mode.label,
                                    fontWeight = if (feedFilter == mode) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                viewModel.setFeedFilter(mode)
                                showFeedMenu = false
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Test Retry State") },
                        onClick = {
                            showFeedMenu = false
                            viewModel.simulateFeedErrorForRetryDemo()
                        }
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier.testTag("home_notifications_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadNotifs > 0) {
                            Badge(containerColor = LikeRed) { Text("$unreadNotifs", color = Color.White) }
                        }
                    }
                ) {
                    Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Notifications")
                }
            }

            IconButton(
                onClick = onOpenMessages,
                modifier = Modifier.testTag("home_messages_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadChats > 0) {
                            Badge(containerColor = LikeRed) { Text("$unreadChats", color = Color.White) }
                        }
                    }
                ) {
                    Icon(Icons.Outlined.Forum, contentDescription = "Direct Messages")
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refreshFeed() },
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                isLoading -> {
                    FeedSkeletonLoader()
                }
                feedError != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Couldn't refresh feed", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(feedError.orEmpty(), color = ogColors.secondaryText)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.retryFeed() },
                            colors = ButtonDefaults.buttonColors(containerColor = IgBlue)
                        ) {
                            Text("Retry", color = Color.White)
                        }
                    }
                }
                else -> {
                    val displayedPosts = posts.take(visibleLimit)
                    val storyByUser = remember(stories) {
                        stories.filter { it.highlightTitle.isBlank() }.groupBy { it.authorId }
                    }
                    val suggestedCreators = remember(users, me) {
                        users.filter { it.id != me?.id && !it.isBlocked }
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        // Stories Row
                        item(key = "stories_row") {
                            StoriesStrip(
                                me = me,
                                storyGroups = storyByUser,
                                onAddStory = onOpenStoryCreator,
                                onOpenStory = onOpenStoryViewer
                            )
                            HorizontalDivider(color = ogColors.border, thickness = 0.5.dp)
                        }

                        if (displayedPosts.isEmpty()) {
                            item(key = "empty_feed") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(40.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Filled.PhotoCamera,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp),
                                        tint = ogColors.secondaryText
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Text("No posts in ${feedFilter.label}", style = MaterialTheme.typography.titleLarge)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "Follow more creators or share your own moment.",
                                        color = ogColors.secondaryText
                                    )
                                    Spacer(Modifier.height(14.dp))
                                    Button(
                                        onClick = onOpenCreatePost,
                                        colors = ButtonDefaults.buttonColors(containerColor = IgBlue)
                                    ) {
                                        Text("Create Post", color = Color.White)
                                    }
                                }
                            }
                        } else {
                            displayedPosts.forEachIndexed { idx, post ->
                                item(key = post.id) {
                                    InstagramPostCard(
                                        post = post,
                                        onAuthorClick = onOpenProfile,
                                        onLikeToggle = { viewModel.toggleLikePost(post.id) },
                                        onDoubleTapLike = { if (!post.isLiked) viewModel.toggleLikePost(post.id) },
                                        onCommentClick = { activeCommentPost = post },
                                        onShareClick = { activeSharePost = post },
                                        onBookmarkClick = { viewModel.toggleBookmarkPost(post.id) },
                                        onMoreClick = { activeSharePost = post },
                                        onHashtagClick = onSearchHashtag,
                                        onPostClick = { onOpenPostDetails(post.id) }
                                    )
                                }
                                if (idx == 1 && suggestedCreators.isNotEmpty()) {
                                    item(key = "suggested_creators") {
                                        SuggestedCreatorsStrip(
                                            creators = suggestedCreators,
                                            onOpenProfile = onOpenProfile,
                                            onToggleFollow = { viewModel.toggleFollow(it) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeCommentPost?.let { post ->
        val comments by viewModel.observeComments(post.id).collectAsStateWithLifecycle(emptyList())
        CommentsBottomSheet(
            post = post,
            comments = comments,
            currentUsername = me?.username ?: "alex.og",
            isPostOwner = post.authorId == me?.id,
            onDismiss = { activeCommentPost = null },
            onAddComment = { text, parentId -> viewModel.addComment(post.id, text, parentId) },
            onToggleLike = { viewModel.toggleCommentLike(it) },
            onTogglePin = { viewModel.togglePinComment(it) },
            onToggleHide = { viewModel.toggleHideComment(it) },
            onDeleteComment = { viewModel.deleteComment(it) },
            onReportComment = { viewModel.emitToast("Comment reported to OG Safety") }
        )
    }

    activeSharePost?.let { post ->
        ShareAndCollectionsSheet(
            post = post,
            threads = threads,
            collections = collections,
            isOwnPost = post.authorId == me?.id,
            onDismiss = { activeSharePost = null },
            onSendToThread = { thread ->
                viewModel.sendChatMessage(thread.id, "Shared a post by @${post.authorUsername}: ${post.caption.take(48)}")
                viewModel.incrementShare(post.id)
                viewModel.emitToast("Sent to ${thread.title}")
                activeSharePost = null
            },
            onSaveToCollection = { colName ->
                viewModel.movePostToCollection(post.id, colName)
                activeSharePost = null
            },
            onNotInterested = {
                viewModel.markPostNotInterested(post.id)
                activeSharePost = null
            },
            onReportPost = {
                viewModel.emitToast("Post reported for safety review")
                activeSharePost = null
            },
            onDeleteOwnPost = {
                viewModel.deletePost(post.id)
                activeSharePost = null
            }
        )
    }
}

@Composable
private fun StoriesStrip(
    me: UserEntity?,
    storyGroups: Map<String, List<StoryEntity>>,
    onAddStory: () -> Unit,
    onOpenStory: (String) -> Unit
) {
    val ogColors = LocalOgColors.current
    val myStories = storyGroups[me?.id.orEmpty()].orEmpty()

    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "my_story") {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(72.dp)
                    .clickable {
                        if (myStories.isNotEmpty()) onOpenStory(me?.id.orEmpty()) else onAddStory()
                    }
                    .testTag("your_story_button")
            ) {
                Box {
                    OgAvatar(
                        avatarUri = me?.avatarUri.orEmpty(),
                        avatarResName = me?.avatarResName ?: "img_creator_portrait",
                        contentDescription = "Your story",
                        size = 64.dp,
                        hasStoryRing = myStories.isNotEmpty(),
                        isCloseFriends = myStories.any { it.audience == "Close Friends" }
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(IgBlue)
                            .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                            .clickable(onClick = onAddStory),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add story", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Your story",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        val otherGroups = storyGroups.entries.filter { it.key != me?.id }
        items(otherGroups, key = { it.key }) { (authorId, list) ->
            val first = list.first()
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(72.dp)
                    .clickable { onOpenStory(authorId) }
                    .testTag("story_avatar_$authorId")
            ) {
                OgAvatar(
                    avatarUri = "",
                    avatarResName = first.authorAvatarRes,
                    contentDescription = "${first.authorUsername} story",
                    size = 64.dp,
                    hasStoryRing = true,
                    isCloseFriends = list.any { it.audience == "Close Friends" },
                    isViewed = list.all { it.isViewed }
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = first.authorUsername,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (list.all { it.isViewed }) ogColors.secondaryText else MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SuggestedCreatorsStrip(
    creators: List<UserEntity>,
    onOpenProfile: (String) -> Unit,
    onToggleFollow: (String) -> Unit
) {
    val ogColors = LocalOgColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ogColors.cardSurface.copy(alpha = 0.45f))
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Suggested for you", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Creators", style = MaterialTheme.typography.labelSmall, color = IgBlue)
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(creators, key = { it.id }) { creator ->
                Card(
                    modifier = Modifier
                        .width(150.dp)
                        .clickable { onOpenProfile(creator.id) },
                    colors = CardDefaults.cardColors(containerColor = ogColors.cardSurface),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OgAvatar(
                            avatarUri = creator.avatarUri,
                            avatarResName = creator.avatarResName,
                            contentDescription = creator.username,
                            size = 56.dp,
                            hasStoryRing = true
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            creator.username,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            creator.bioBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = ogColors.secondaryText,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { onToggleFollow(creator.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (creator.isFollowing) ogColors.border else IgBlue
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = when {
                                    creator.isFollowing -> "Following"
                                    creator.isFollowRequested -> "Requested"
                                    else -> "Follow"
                                },
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedSkeletonLoader() {
    Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(5) { OgShimmerBox(modifier = Modifier.size(64.dp).clip(CircleShape)) }
        }
        repeat(2) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OgShimmerBox(modifier = Modifier.size(36.dp).clip(CircleShape))
                Spacer(Modifier.width(10.dp))
                OgShimmerBox(modifier = Modifier.width(140.dp).height(16.dp))
            }
            OgShimmerBox(modifier = Modifier.fillMaxWidth().height(300.dp))
        }
    }
}
