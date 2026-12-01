package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatThreadEntity
import com.example.data.local.CollectionEntity
import com.example.data.local.CommentEntity
import com.example.data.local.NoteEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OgAppPreferences
import com.example.data.local.PostEntity
import com.example.data.local.ReelEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.StoryEntity
import com.example.data.local.UserEntity
import com.example.data.repository.AiRepository
import com.example.data.repository.AiTaskType
import com.example.data.repository.OgRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Success(val result: String, val taskType: AiTaskType) : AiUiState
    data class Error(val message: String) : AiUiState
}

enum class FeedFilterMode(val label: String) {
    FOR_YOU("For You"),
    FOLLOWING("Following"),
    FAVORITES("Close Friends")
}

class OgViewModel(
    val repository: OgRepository,
    val aiRepository: AiRepository
) : ViewModel() {

    private val _isInitialLoading = MutableStateFlow(true)
    val isInitialLoading: StateFlow<Boolean> = _isInitialLoading.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _feedError = MutableStateFlow<String?>(null)
    val feedError: StateFlow<String?> = _feedError.asStateFlow()

    private val _feedFilter = MutableStateFlow(FeedFilterMode.FOR_YOU)
    val feedFilter: StateFlow<FeedFilterMode> = _feedFilter.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    // Pending AI draft injection so user can insert generated AI text directly into Create Post / Bio
    private val _pendingAiCaption = MutableStateFlow("")
    val pendingAiCaption: StateFlow<String> = _pendingAiCaption.asStateFlow()

    val preferences: StateFlow<OgAppPreferences> = repository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OgAppPreferences())

    val allUsers: StateFlow<List<UserEntity>> = repository.allUsersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUser: StateFlow<UserEntity?> = combine(preferences, allUsers) { prefs, users ->
        users.firstOrNull { it.id == prefs.loggedInUserId } ?: users.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val feedPosts: StateFlow<List<PostEntity>> = combine(
        repository.feedPostsFlow,
        allUsers,
        feedFilter
    ) { posts, users, filter ->
        val blockedIds = users.filter { it.isBlocked }.map { it.id }.toSet()
        val followingIds = users.filter { it.isFollowing }.map { it.id }.toSet()
        val closeFriendIds = users.filter { it.isCloseFriend }.map { it.id }.toSet()
        val meId = currentUser.value?.id ?: "user_me"
        posts.filter { post ->
            post.authorId !in blockedIds && when (filter) {
                FeedFilterMode.FOR_YOU -> true
                FeedFilterMode.FOLLOWING -> post.authorId in followingIds || post.authorId == meId
                FeedFilterMode.FAVORITES -> post.authorId in closeFriendIds || post.authorId == meId
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val draftPosts: StateFlow<List<PostEntity>> = repository.draftPostsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scheduledPosts: StateFlow<List<PostEntity>> = repository.scheduledPostsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedPosts: StateFlow<List<PostEntity>> = repository.bookmarkedPostsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeStories: StateFlow<List<StoryEntity>> = repository.storiesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val draftStories: StateFlow<List<StoryEntity>> = repository.draftStoriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reels: StateFlow<List<ReelEntity>> = repository.reelsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val draftReels: StateFlow<List<ReelEntity>> = repository.draftReelsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteEntity>> = repository.notesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatThreads: StateFlow<List<ChatThreadEntity>> = repository.chatThreadsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val collections: StateFlow<List<CollectionEntity>> = repository.collectionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.notificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = repository.searchHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.initialize()
            delay(350)
            _isInitialLoading.value = false
        }
    }

    fun emitToast(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    fun refreshFeed() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _feedError.value = null
            delay(500)
            _isRefreshing.value = false
        }
    }

    fun simulateFeedErrorForRetryDemo() {
        _feedError.value = "Unable to refresh feed. Check your connection and retry."
    }

    fun retryFeed() {
        _feedError.value = null
        refreshFeed()
    }

    fun setFeedFilter(mode: FeedFilterMode) {
        _feedFilter.value = mode
    }

    fun setOnboardingSeen() {
        viewModelScope.launch { repository.setOnboardingSeen(true) }
    }

    fun login(usernameOrEmail: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val res = repository.login(usernameOrEmail, password)
            res.onSuccess { onSuccess() }.onFailure { onError(it.message ?: "Login failed") }
        }
    }

    fun signup(username: String, displayName: String, email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val res = repository.signup(username, displayName, email, password)
            res.onSuccess { onSuccess() }.onFailure { onError(it.message ?: "Signup failed") }
        }
    }

    fun logout() {
        viewModelScope.launch { repository.logout() }
    }

    fun deleteAccount() {
        val me = currentUser.value ?: return
        viewModelScope.launch {
            repository.deleteAccount(me.id)
            emitToast("Account deleted locally")
        }
    }

    fun updateBoolPref(key: String, value: Boolean) {
        viewModelScope.launch { repository.updateBooleanPref(key, value) }
    }

    fun updateStringPref(key: String, value: String) {
        viewModelScope.launch { repository.updateStringPref(key, value) }
    }

    fun updateTextScale(scale: Float) {
        viewModelScope.launch { repository.updateTextScale(scale) }
    }

    fun updateScreenTime(minutes: Int) {
        viewModelScope.launch { repository.updateScreenTime(minutes) }
    }

    // Feed & Post Actions
    fun toggleLikePost(postId: String) {
        viewModelScope.launch { repository.toggleLikePost(postId) }
    }

    fun toggleBookmarkPost(postId: String, collectionName: String = "All Posts") {
        viewModelScope.launch {
            repository.toggleBookmarkPost(postId, collectionName)
            emitToast("Saved status updated")
        }
    }

    fun movePostToCollection(postId: String, collectionName: String) {
        viewModelScope.launch {
            repository.movePostToCollection(postId, collectionName)
            emitToast("Saved to $collectionName")
        }
    }

    fun incrementShare(postId: String) {
        viewModelScope.launch { repository.incrementPostShare(postId) }
    }

    fun markPostNotInterested(postId: String) {
        viewModelScope.launch {
            repository.markPostNotInterested(postId)
            emitToast("We'll show fewer posts like this")
        }
    }

    fun resetRecommendations() {
        viewModelScope.launch {
            repository.resetRecommendations()
            emitToast("Explore recommendations reset")
        }
    }

    fun publishOrSavePost(
        existingId: String?,
        mediaUris: List<String>,
        caption: String,
        hashtags: String,
        mentions: String,
        location: String,
        taggedUsers: String,
        collaborator: String,
        altText: String,
        audience: String,
        filterName: String,
        brightness: Float,
        contrast: Float,
        saturation: Float,
        isDraft: Boolean,
        scheduledForMillis: Long?
    ) {
        val me = currentUser.value ?: return
        viewModelScope.launch {
            val post = PostEntity(
                id = existingId ?: "post_${UUID.randomUUID().toString().take(8)}",
                authorId = me.id,
                authorUsername = me.username,
                authorAvatarRes = me.avatarResName,
                authorAvatarUri = me.avatarUri,
                mediaUrisCsv = mediaUris.joinToString(","),
                mediaResCsv = if (mediaUris.isEmpty()) "img_feed_neon_city" else "",
                isCarousel = mediaUris.size > 1,
                caption = caption.trim(),
                hashtagsCsv = hashtags.trim(),
                mentionsCsv = mentions.trim(),
                locationTag = location.trim(),
                taggedUsersCsv = taggedUsers.trim(),
                collaboratorUsername = collaborator.trim().removePrefix("@"),
                collabAccepted = collaborator.isBlank(),
                altText = altText.trim(),
                audience = audience,
                filterName = filterName,
                brightness = brightness,
                contrast = contrast,
                saturation = saturation,
                isDraft = isDraft,
                isScheduled = scheduledForMillis != null && !isDraft,
                scheduledForMillis = scheduledForMillis ?: 0L,
                publishStatus = when {
                    isDraft -> "DRAFT"
                    scheduledForMillis != null -> "SCHEDULED"
                    else -> "PUBLISHED"
                }
            )
            repository.saveOrPublishPost(post)
            if (collaborator.isNotBlank() && !isDraft) {
                repository.addNotification(
                    NotificationEntity(
                        id = "notif_${UUID.randomUUID().toString().take(8)}",
                        type = "COLLAB",
                        actorUsername = me.username,
                        actorAvatarRes = me.avatarResName,
                        targetPostId = post.id,
                        message = "invited @${collaborator.trim().removePrefix("@")} to collaborate.",
                        isActionableRequest = false
                    )
                )
            }
            emitToast(
                when {
                    isDraft -> "Saved to Draft Vault"
                    scheduledForMillis != null -> "Scheduled in Time Capsule"
                    else -> "Post published!"
                }
            )
        }
    }

    fun publishScheduledNow(postId: String) {
        viewModelScope.launch {
            repository.publishScheduledPostNow(postId)
            emitToast("Scheduled post published now")
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            repository.deletePost(postId)
            emitToast("Post removed")
        }
    }

    // Comments
    fun observeComments(postId: String): Flow<List<CommentEntity>> = repository.observeComments(postId)

    fun addComment(postId: String, text: String, parentCommentId: String = "") {
        val me = currentUser.value ?: return
        val hiddenWords = preferences.value.hiddenWordsCsv
            .split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
        if (preferences.value.commentFilterEnabled && hiddenWords.any { text.lowercase().contains(it) }) {
            emitToast("Comment held by Hidden Words filter")
            return
        }
        viewModelScope.launch {
            repository.addComment(postId, me, text, parentCommentId)
        }
    }

    fun toggleCommentLike(comment: CommentEntity) = viewModelScope.launch { repository.toggleCommentLike(comment) }
    fun togglePinComment(comment: CommentEntity) = viewModelScope.launch { repository.togglePinComment(comment) }
    fun toggleHideComment(comment: CommentEntity) = viewModelScope.launch { repository.toggleHideComment(comment) }
    fun deleteComment(comment: CommentEntity) = viewModelScope.launch { repository.deleteComment(comment) }

    // Stories
    fun publishStory(
        mediaUri: String,
        mediaResName: String,
        bgHex: String,
        textOverlay: String,
        textColorHex: String,
        fontStyle: String,
        stickerType: String,
        stickerTitle: String,
        pollOptionA: String,
        pollOptionB: String,
        musicTrack: String,
        audience: String,
        hiddenFromCsv: String,
        isDraft: Boolean,
        highlightTitle: String = ""
    ) {
        val me = currentUser.value ?: return
        viewModelScope.launch {
            repository.upsertStory(
                StoryEntity(
                    id = "story_${UUID.randomUUID().toString().take(8)}",
                    authorId = me.id,
                    authorUsername = me.username,
                    authorAvatarRes = me.avatarResName,
                    mediaUri = mediaUri,
                    mediaResName = mediaResName,
                    backgroundHex = bgHex,
                    textOverlay = textOverlay,
                    textColorHex = textColorHex,
                    fontStyle = fontStyle,
                    stickerType = stickerType,
                    stickerTitle = stickerTitle,
                    pollOptionA = pollOptionA,
                    pollOptionB = pollOptionB,
                    musicTrack = musicTrack,
                    audience = audience,
                    hiddenFromCsv = hiddenFromCsv,
                    isDraft = isDraft,
                    highlightTitle = highlightTitle
                )
            )
            emitToast(if (isDraft) "Story saved to Draft Vault" else "Story shared!")
        }
    }

    fun markStoryViewed(story: StoryEntity) {
        if (!story.isViewed) {
            viewModelScope.launch { repository.upsertStory(story.copy(isViewed = true, viewsCount = story.viewsCount + 1)) }
        }
    }

    fun voteStoryPoll(story: StoryEntity, chooseA: Boolean) {
        viewModelScope.launch { repository.voteStoryPoll(story, chooseA) }
    }

    fun reactToStory(story: StoryEntity, emoji: String) {
        val me = currentUser.value ?: return
        viewModelScope.launch {
            repository.addNotification(
                NotificationEntity(
                    id = "notif_${UUID.randomUUID().toString().take(8)}",
                    type = "STORY_REACTION",
                    actorUsername = me.username,
                    actorAvatarRes = me.avatarResName,
                    message = "reacted $emoji to @${story.authorUsername}'s story."
                )
            )
            emitToast("Sent $emoji reaction")
        }
    }

    fun deleteStory(storyId: String) = viewModelScope.launch { repository.deleteStory(storyId) }

    // Reels
    fun toggleLikeReel(reelId: String) = viewModelScope.launch { repository.toggleLikeReel(reelId) }
    fun toggleSaveReel(reelId: String) = viewModelScope.launch { repository.toggleSaveReel(reelId) }
    fun toggleFollowReelAuthor(reelId: String) = viewModelScope.launch { repository.toggleFollowReelAuthor(reelId) }
    fun markReelNotInterested(reelId: String) = viewModelScope.launch {
        repository.markReelNotInterested(reelId)
        emitToast("Reel hidden from your feed")
    }

    fun publishReel(
        videoUri: String,
        coverResName: String,
        caption: String,
        soundTitle: String,
        trimStartSec: Int,
        trimEndSec: Int,
        isDraft: Boolean
    ) {
        val me = currentUser.value ?: return
        viewModelScope.launch {
            repository.upsertReel(
                ReelEntity(
                    id = "reel_${UUID.randomUUID().toString().take(8)}",
                    authorId = me.id,
                    authorUsername = me.username,
                    authorAvatarRes = me.avatarResName,
                    videoUri = videoUri,
                    coverResName = coverResName,
                    caption = caption,
                    soundTitle = soundTitle,
                    trimStartSec = trimStartSec,
                    trimEndSec = trimEndSec,
                    durationSeconds = (trimEndSec - trimStartSec).coerceAtLeast(3),
                    isDraft = isDraft
                )
            )
            emitToast(if (isDraft) "Reel saved to Draft Vault" else "Reel published!")
        }
    }

    fun deleteReel(reelId: String) = viewModelScope.launch { repository.deleteReel(reelId) }

    // Users / Profile / Profile Studio / Safety
    fun observeUser(userId: String): Flow<UserEntity?> = repository.observeUser(userId)
    fun observePostsByAuthor(authorId: String): Flow<List<PostEntity>> = repository.observePostsByAuthor(authorId)
    fun observeHighlights(authorId: String): Flow<List<StoryEntity>> = repository.observeHighlights(authorId)

    fun updateProfile(displayName: String, username: String, bio: String, website: String, avatarUri: String, isPrivate: Boolean) {
        val me = currentUser.value ?: return
        viewModelScope.launch {
            repository.upsertUser(
                me.copy(
                    displayName = displayName.trim().ifBlank { me.displayName },
                    username = username.trim().lowercase().ifBlank { me.username },
                    bio = bio.trim(),
                    website = website.trim(),
                    avatarUri = avatarUri,
                    isPrivate = isPrivate
                )
            )
            repository.updateBooleanPref("isPrivateAccount", isPrivate)
            emitToast("Profile updated")
        }
    }

    fun updateProfileStudio(
        theme: String,
        accentHex: String,
        ringStyle: String,
        coverGradientId: Int,
        layoutStyle: String,
        bioBadge: String
    ) {
        val me = currentUser.value ?: return
        viewModelScope.launch {
            repository.upsertUser(
                me.copy(
                    profileTheme = theme,
                    profileAccentHex = accentHex,
                    profileRingStyle = ringStyle,
                    coverGradientId = coverGradientId,
                    profileLayoutStyle = layoutStyle,
                    bioBadge = bioBadge
                )
            )
            emitToast("Profile Studio applied")
        }
    }

    fun toggleFollow(userId: String) = viewModelScope.launch { repository.toggleFollowUser(userId) }
    fun toggleCloseFriend(userId: String) = viewModelScope.launch { repository.toggleCloseFriend(userId) }
    fun toggleBlockUser(userId: String) = viewModelScope.launch {
        repository.toggleBlockUser(userId)
        emitToast("Block status updated")
    }
    fun toggleRestrictUser(userId: String) = viewModelScope.launch {
        repository.toggleRestrictUser(userId)
        emitToast("Restriction status updated")
    }
    fun handleFollowRequest(username: String, accept: Boolean, notifId: String? = null) =
        viewModelScope.launch { repository.handleIncomingFollowRequest(username, accept, notifId) }
    fun handleCollabInvite(postId: String, accept: Boolean, notifId: String) =
        viewModelScope.launch { repository.handleCollabInvite(postId, accept, notifId) }

    // Notes
    fun saveNote(text: String, moodEmoji: String, musicTitle: String, audience: String) {
        val me = currentUser.value ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.upsertNote(
                NoteEntity(
                    id = "note_${me.id}",
                    authorId = me.id,
                    authorUsername = me.username,
                    authorAvatarRes = me.avatarResName,
                    text = text.trim().take(60),
                    moodEmoji = moodEmoji,
                    musicTitle = musicTitle.trim(),
                    audience = audience
                )
            )
            emitToast("OG Note shared for 24h")
        }
    }

    fun deleteMyNote() {
        val me = currentUser.value ?: return
        viewModelScope.launch { repository.deleteNote("note_${me.id}") }
    }

    // Chat & Messaging
    fun observeThread(threadId: String): Flow<ChatThreadEntity?> = repository.observeThread(threadId)
    fun observeMessages(threadId: String): Flow<List<ChatMessageEntity>> = repository.observeMessages(threadId)

    fun openDirectChat(target: UserEntity, onReady: (String) -> Unit) {
        val me = currentUser.value ?: return
        viewModelScope.launch {
            val threadId = repository.createOrOpenDirectChat(me.username, target)
            onReady(threadId)
        }
    }

    fun createGroupChat(title: String, selectedMembers: List<String>, onReady: (String) -> Unit) {
        val me = currentUser.value ?: return
        viewModelScope.launch {
            val id = repository.createGroupChat(title, me.username, selectedMembers)
            onReady(id)
        }
    }

    fun sendChatMessage(
        threadId: String,
        text: String,
        mediaUri: String = "",
        mediaType: String = "TEXT",
        replyToId: String = "",
        replyPreview: String = ""
    ) {
        val me = currentUser.value ?: return
        if (text.isBlank() && mediaUri.isBlank() && mediaType == "TEXT") return
        viewModelScope.launch {
            repository.sendMessage(threadId, me.username, text.trim(), mediaUri, mediaType, replyToId, replyPreview)
        }
    }

    fun reactToMessage(message: ChatMessageEntity, emoji: String) =
        viewModelScope.launch { repository.reactToMessage(message, emoji) }

    fun unsendMessage(message: ChatMessageEntity) =
        viewModelScope.launch { repository.unsendMessage(message) }

    fun updateThread(thread: ChatThreadEntity) =
        viewModelScope.launch { repository.updateThread(thread) }

    fun deleteThread(threadId: String) =
        viewModelScope.launch { repository.deleteThread(threadId) }

    // Collections, Notifications & Search
    fun createCollection(name: String, isPrivate: Boolean) = viewModelScope.launch { repository.createCollection(name, isPrivate) }
    fun renameCollection(col: CollectionEntity, newName: String) = viewModelScope.launch { repository.renameCollection(col, newName) }
    fun deleteCollection(id: String) = viewModelScope.launch { repository.deleteCollection(id) }
    fun markNotificationsRead() = viewModelScope.launch { repository.markAllNotificationsRead() }
    fun recordSearch(query: String) = viewModelScope.launch { repository.recordSearch(query) }
    fun deleteSearchQuery(query: String) = viewModelScope.launch { repository.deleteSearchQuery(query) }
    fun clearSearchHistory() = viewModelScope.launch { repository.clearSearchHistory() }

    // AI Assistant
    fun runAiTask(taskType: AiTaskType, input: String, tone: String) {
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            try {
                val output = aiRepository.generate(taskType, input, tone)
                _aiState.value = AiUiState.Success(output, taskType)
            } catch (e: Exception) {
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "AI generation error")
            }
        }
    }

    fun setPendingAiCaption(text: String) {
        _pendingAiCaption.value = text
    }

    fun consumePendingAiCaption(): String {
        val value = _pendingAiCaption.value
        _pendingAiCaption.value = ""
        return value
    }

    fun resetAiState() {
        _aiState.value = AiUiState.Idle
    }
}

class OgViewModelFactory(
    private val repository: OgRepository,
    private val aiRepository: AiRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return OgViewModel(repository, aiRepository) as T
    }
}
