package com.example.data.repository

import android.content.Context
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatThreadEntity
import com.example.data.local.CollectionEntity
import com.example.data.local.CommentEntity
import com.example.data.local.NoteEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OgAppPreferences
import com.example.data.local.OgDatabase
import com.example.data.local.OgSeeder
import com.example.data.local.PostEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.ReelEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.StoryEntity
import com.example.data.local.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class OgRepository(
    private val context: Context,
    private val db: OgDatabase,
    private val prefs: PreferencesManager
) {
    val preferencesFlow: Flow<OgAppPreferences> = prefs.preferencesFlow
    val allUsersFlow: Flow<List<UserEntity>> = db.userDao().observeAllUsers()
    val feedPostsFlow: Flow<List<PostEntity>> = db.postDao().observeFeedPosts()
    val draftPostsFlow: Flow<List<PostEntity>> = db.postDao().observeDraftPosts()
    val scheduledPostsFlow: Flow<List<PostEntity>> = db.postDao().observeScheduledPosts()
    val bookmarkedPostsFlow: Flow<List<PostEntity>> = db.postDao().observeBookmarkedPosts()
    val storiesFlow: Flow<List<StoryEntity>> = db.storyDao().observeActiveStories()
    val draftStoriesFlow: Flow<List<StoryEntity>> = db.storyDao().observeDraftStories()
    val reelsFlow: Flow<List<ReelEntity>> = db.reelDao().observeReels()
    val draftReelsFlow: Flow<List<ReelEntity>> = db.reelDao().observeDraftReels()
    val scheduledReelsFlow: Flow<List<ReelEntity>> = db.reelDao().observeScheduledReels()
    val notesFlow: Flow<List<NoteEntity>> = db.noteDao().observeActiveNotes()
    val chatThreadsFlow: Flow<List<ChatThreadEntity>> = db.chatDao().observeThreads()
    val collectionsFlow: Flow<List<CollectionEntity>> = db.collectionDao().observeCollections()
    val notificationsFlow: Flow<List<NotificationEntity>> = db.notificationDao().observeNotifications()
    val searchHistoryFlow: Flow<List<SearchHistoryEntity>> = db.searchHistoryDao().observeHistory()

    suspend fun initialize() {
        OgSeeder.seedIfEmpty(db)
    }

    fun observeUser(userId: String): Flow<UserEntity?> = db.userDao().observeUserById(userId)
    fun observePost(postId: String): Flow<PostEntity?> = db.postDao().observePostById(postId)
    fun observePostsByAuthor(authorId: String): Flow<List<PostEntity>> = db.postDao().observePostsByAuthor(authorId)
    fun observeComments(postId: String): Flow<List<CommentEntity>> = db.commentDao().observeCommentsForPost(postId)
    fun observeHighlights(authorId: String): Flow<List<StoryEntity>> = db.storyDao().observeHighlights(authorId)
    fun observeThread(threadId: String): Flow<ChatThreadEntity?> = db.chatDao().observeThread(threadId)
    fun observeMessages(threadId: String): Flow<List<ChatMessageEntity>> = db.chatDao().observeMessages(threadId)

    // Session & Auth
    suspend fun setOnboardingSeen(seen: Boolean) = prefs.setOnboardingSeen(seen)

    suspend fun login(usernameOrEmail: String, password: String): Result<UserEntity> {
        val trimmed = usernameOrEmail.trim()
        if (trimmed.isBlank() || password.length < 6) {
            return Result.failure(IllegalArgumentException("Enter username/email and at least 6 password characters."))
        }
        val users = db.userDao().observeAllUsers().first()
        val match = users.firstOrNull {
            it.username.equals(trimmed, ignoreCase = true) ||
                it.email.equals(trimmed, ignoreCase = true)
        }
        if (match == null) {
            return Result.failure(IllegalArgumentException("Account not found. Try @alex.og or create a new account."))
        }
        if (match.passwordHash.isNotBlank() && match.passwordHash != password.hashCode().toString()) {
            return Result.failure(IllegalArgumentException("Incorrect password."))
        }
        prefs.setLoggedInSession(match.id, true)
        return Result.success(match)
    }

    suspend fun signup(username: String, displayName: String, email: String, password: String): Result<UserEntity> {
        val cleanHandle = username.trim().lowercase().replace(" ", "")
        if (cleanHandle.length < 3) {
            return Result.failure(IllegalArgumentException("Username must be at least 3 characters."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (db.userDao().getUserByUsername(cleanHandle) != null) {
            return Result.failure(IllegalArgumentException("Username @$cleanHandle is already taken."))
        }
        val newUser = UserEntity(
            id = "user_${UUID.randomUUID().toString().take(8)}",
            username = cleanHandle,
            displayName = displayName.trim().ifBlank { cleanHandle },
            email = email.trim(),
            bio = "New on OG Instagram",
            avatarResName = "img_creator_portrait",
            passwordHash = password.hashCode().toString()
        )
        db.userDao().upsertUser(newUser)
        prefs.setLoggedInSession(newUser.id, true)
        return Result.success(newUser)
    }

    suspend fun logout() {
        val current = prefs.preferencesFlow.first()
        prefs.setLoggedInSession(current.loggedInUserId, false)
    }

    suspend fun deleteAccount(userId: String) {
        db.userDao().deleteUserById(userId)
        prefs.setLoggedInSession("user_me", false)
    }

    // Preferences
    suspend fun updateBooleanPref(key: String, value: Boolean) = prefs.updateBoolean(key, value)
    suspend fun updateStringPref(key: String, value: String) = prefs.updateString(key, value)
    suspend fun updateTextScale(scale: Float) = prefs.updateTextScale(scale)
    suspend fun updateScreenTime(minutes: Int) = prefs.updateScreenTimeMinutes(minutes)

    // Posts
    suspend fun toggleLikePost(postId: String) {
        val post = db.postDao().getPostById(postId) ?: return
        val liked = !post.isLiked
        db.postDao().upsertPost(
            post.copy(
                isLiked = liked,
                likesCount = (post.likesCount + if (liked) 1 else -1).coerceAtLeast(0)
            )
        )
    }

    suspend fun toggleBookmarkPost(postId: String, collectionName: String = "All Posts") {
        val post = db.postDao().getPostById(postId) ?: return
        val saved = !post.isBookmarked
        db.postDao().upsertPost(
            post.copy(
                isBookmarked = saved,
                collectionName = if (saved) collectionName else "All Posts",
                savesCount = (post.savesCount + if (saved) 1 else -1).coerceAtLeast(0)
            )
        )
    }

    suspend fun movePostToCollection(postId: String, collectionName: String) {
        val post = db.postDao().getPostById(postId) ?: return
        db.postDao().upsertPost(post.copy(isBookmarked = true, collectionName = collectionName))
    }

    suspend fun incrementPostShare(postId: String) {
        val post = db.postDao().getPostById(postId) ?: return
        db.postDao().upsertPost(post.copy(sharesCount = post.sharesCount + 1))
    }

    suspend fun markPostNotInterested(postId: String) {
        val post = db.postDao().getPostById(postId) ?: return
        db.postDao().upsertPost(post.copy(isNotInterested = true))
    }

    suspend fun resetRecommendations() {
        db.postDao().resetNotInterested()
        db.reelDao().resetNotInterested()
    }

    suspend fun saveOrPublishPost(post: PostEntity) {
        db.postDao().upsertPost(post)
        if (!post.isDraft && !post.isScheduled) {
            val author = db.userDao().getUserById(post.authorId)
            if (author != null) {
                db.userDao().upsertUser(author.copy(postsCount = author.postsCount + 1))
            }
        }
    }

    suspend fun publishScheduledPostNow(postId: String) {
        val post = db.postDao().getPostById(postId) ?: return
        db.postDao().upsertPost(
            post.copy(
                isScheduled = false,
                isDraft = false,
                publishStatus = "PUBLISHED",
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deletePost(postId: String) = db.postDao().deletePostById(postId)

    // Comments
    suspend fun addComment(postId: String, author: UserEntity, text: String, parentCommentId: String = "") {
        val clean = text.trim()
        if (clean.isBlank()) return
        val comment = CommentEntity(
            id = "c_${UUID.randomUUID().toString().take(8)}",
            postId = postId,
            parentCommentId = parentCommentId,
            authorId = author.id,
            authorUsername = author.username,
            authorAvatarRes = author.avatarResName,
            text = clean
        )
        db.commentDao().upsertComment(comment)
        val post = db.postDao().getPostById(postId)
        if (post != null) {
            db.postDao().upsertPost(post.copy(commentsCount = post.commentsCount + 1))
        }
    }

    suspend fun toggleCommentLike(comment: CommentEntity) {
        val liked = !comment.isLiked
        db.commentDao().upsertComment(
            comment.copy(
                isLiked = liked,
                likesCount = (comment.likesCount + if (liked) 1 else -1).coerceAtLeast(0)
            )
        )
    }

    suspend fun togglePinComment(comment: CommentEntity) {
        db.commentDao().upsertComment(comment.copy(isPinned = !comment.isPinned))
    }

    suspend fun toggleHideComment(comment: CommentEntity) {
        db.commentDao().upsertComment(comment.copy(isHidden = !comment.isHidden))
    }

    suspend fun deleteComment(comment: CommentEntity) {
        db.commentDao().deleteCommentById(comment.id)
        val post = db.postDao().getPostById(comment.postId)
        if (post != null) {
            db.postDao().upsertPost(post.copy(commentsCount = (post.commentsCount - 1).coerceAtLeast(0)))
        }
    }

    // Stories
    suspend fun upsertStory(story: StoryEntity) = db.storyDao().upsertStory(story)
    suspend fun deleteStory(storyId: String) = db.storyDao().deleteStoryById(storyId)

    suspend fun voteStoryPoll(story: StoryEntity, chooseA: Boolean) {
        db.storyDao().upsertStory(
            story.copy(
                pollVotesA = story.pollVotesA + if (chooseA) 1 else 0,
                pollVotesB = story.pollVotesB + if (!chooseA) 1 else 0
            )
        )
    }

    // Reels
    suspend fun toggleLikeReel(reelId: String) {
        val reel = db.reelDao().getReelById(reelId) ?: return
        val liked = !reel.isLiked
        db.reelDao().upsertReel(
            reel.copy(
                isLiked = liked,
                likesCount = (reel.likesCount + if (liked) 1 else -1).coerceAtLeast(0)
            )
        )
    }

    suspend fun toggleSaveReel(reelId: String) {
        val reel = db.reelDao().getReelById(reelId) ?: return
        db.reelDao().upsertReel(reel.copy(isSaved = !reel.isSaved))
    }

    suspend fun toggleFollowReelAuthor(reelId: String) {
        val reel = db.reelDao().getReelById(reelId) ?: return
        db.reelDao().upsertReel(reel.copy(isFollowingAuthor = !reel.isFollowingAuthor))
        toggleFollowUser(reel.authorId)
    }

    suspend fun markReelNotInterested(reelId: String) {
        val reel = db.reelDao().getReelById(reelId) ?: return
        db.reelDao().upsertReel(reel.copy(isNotInterested = true))
    }

    suspend fun upsertReel(reel: ReelEntity) = db.reelDao().upsertReel(reel)
    suspend fun deleteReel(reelId: String) = db.reelDao().deleteReelById(reelId)

    // Users / Follow / Close Friends / Safety / Profile Studio
    suspend fun upsertUser(user: UserEntity) = db.userDao().upsertUser(user)

    suspend fun toggleFollowUser(targetUserId: String) {
        val target = db.userDao().getUserById(targetUserId) ?: return
        if (target.isPrivate && !target.isFollowing) {
            db.userDao().upsertUser(target.copy(isFollowRequested = !target.isFollowRequested))
        } else {
            val nowFollowing = !target.isFollowing
            db.userDao().upsertUser(
                target.copy(
                    isFollowing = nowFollowing,
                    isFollowRequested = false,
                    followersCount = (target.followersCount + if (nowFollowing) 1 else -1).coerceAtLeast(0)
                )
            )
        }
    }

    suspend fun toggleCloseFriend(targetUserId: String) {
        val target = db.userDao().getUserById(targetUserId) ?: return
        db.userDao().upsertUser(target.copy(isCloseFriend = !target.isCloseFriend))
    }

    suspend fun toggleBlockUser(targetUserId: String) {
        val target = db.userDao().getUserById(targetUserId) ?: return
        val blocked = !target.isBlocked
        db.userDao().upsertUser(
            target.copy(
                isBlocked = blocked,
                isFollowing = if (blocked) false else target.isFollowing
            )
        )
    }

    suspend fun toggleRestrictUser(targetUserId: String) {
        val target = db.userDao().getUserById(targetUserId) ?: return
        db.userDao().upsertUser(target.copy(isRestricted = !target.isRestricted))
    }

    suspend fun handleIncomingFollowRequest(username: String, accept: Boolean, notifId: String? = null) {
        val user = db.userDao().getUserByUsername(username)
        if (user != null) {
            db.userDao().upsertUser(
                user.copy(
                    isPendingIncomingRequest = false,
                    isFollower = accept || user.isFollower
                )
            )
        }
        if (notifId != null) db.notificationDao().deleteById(notifId)
    }

    suspend fun handleCollabInvite(postId: String, accept: Boolean, notifId: String) {
        val post = db.postDao().getPostById(postId)
        if (post != null) {
            db.postDao().upsertPost(
                post.copy(
                    collabAccepted = accept,
                    collaboratorUsername = if (accept) post.collaboratorUsername else ""
                )
            )
        }
        db.notificationDao().deleteById(notifId)
    }

    // Notes
    suspend fun upsertNote(note: NoteEntity) = db.noteDao().upsertNote(note)
    suspend fun deleteNote(noteId: String) = db.noteDao().deleteNoteById(noteId)

    // Chat & Groups
    suspend fun sendMessage(
        threadId: String,
        senderUsername: String,
        text: String,
        mediaUri: String = "",
        mediaType: String = "TEXT",
        replyToId: String = "",
        replyPreview: String = ""
    ) {
        val msg = ChatMessageEntity(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            threadId = threadId,
            senderUsername = senderUsername,
            text = text,
            mediaUri = mediaUri,
            mediaType = mediaType,
            replyToMessageId = replyToId,
            replyPreviewText = replyPreview
        )
        db.chatDao().upsertMessage(msg)
        val thread = db.chatDao().getThread(threadId)
        if (thread != null) {
            db.chatDao().upsertThread(
                thread.copy(
                    lastMessage = if (mediaType == "VOICE") "Voice note (0:06)" else if (mediaType == "IMAGE") "Sent a photo" else text,
                    lastMessageAt = msg.createdAt,
                    unreadCount = 0
                )
            )
        }
    }

    suspend fun reactToMessage(message: ChatMessageEntity, emoji: String) {
        db.chatDao().upsertMessage(message.copy(reactionEmoji = if (message.reactionEmoji == emoji) "" else emoji))
    }

    suspend fun unsendMessage(message: ChatMessageEntity) {
        db.chatDao().upsertMessage(message.copy(isUnsent = true, text = "Message unsent"))
    }

    suspend fun updateThread(thread: ChatThreadEntity) = db.chatDao().upsertThread(thread)

    suspend fun createOrOpenDirectChat(meUsername: String, target: UserEntity): String {
        val existing = db.chatDao().observeThreads().first().firstOrNull {
            !it.isGroup && it.title.equals(target.username, ignoreCase = true)
        }
        if (existing != null) return existing.id
        val newId = "thread_${UUID.randomUUID().toString().take(8)}"
        db.chatDao().upsertThread(
            ChatThreadEntity(
                id = newId,
                title = target.username,
                isGroup = false,
                memberUsernamesCsv = "$meUsername,${target.username}",
                avatarResName = target.avatarResName,
                lastMessage = "Say hi to @${target.username}",
                lastMessageAt = System.currentTimeMillis()
            )
        )
        return newId
    }

    suspend fun createGroupChat(title: String, adminUsername: String, members: List<String>): String {
        val newId = "group_${UUID.randomUUID().toString().take(8)}"
        val allMembers = (listOf(adminUsername) + members).distinct().joinToString(",")
        db.chatDao().upsertThread(
            ChatThreadEntity(
                id = newId,
                title = title.trim().ifBlank { "OG Group" },
                isGroup = true,
                memberUsernamesCsv = allMembers,
                adminUsername = adminUsername,
                avatarResName = "img_feed_coffee_studio",
                lastMessage = "$adminUsername created the group",
                lastMessageAt = System.currentTimeMillis()
            )
        )
        return newId
    }

    suspend fun deleteThread(threadId: String) {
        db.chatDao().deleteMessagesForThread(threadId)
        db.chatDao().deleteThreadById(threadId)
    }

    // Collections
    suspend fun createCollection(name: String, isPrivate: Boolean = true) {
        val clean = name.trim()
        if (clean.isBlank()) return
        db.collectionDao().upsertCollection(
            CollectionEntity(
                id = "col_${UUID.randomUUID().toString().take(8)}",
                name = clean,
                isPrivate = isPrivate
            )
        )
    }

    suspend fun renameCollection(collection: CollectionEntity, newName: String) {
        val clean = newName.trim()
        if (clean.isBlank()) return
        db.collectionDao().upsertCollection(collection.copy(name = clean))
    }

    suspend fun deleteCollection(id: String) = db.collectionDao().deleteCollectionById(id)

    // Notifications & Search History
    suspend fun markAllNotificationsRead() = db.notificationDao().markAllRead()
    suspend fun addNotification(notification: NotificationEntity) = db.notificationDao().upsertNotification(notification)
    suspend fun recordSearch(query: String) {
        val clean = query.trim()
        if (clean.isNotBlank()) {
            db.searchHistoryDao().upsertQuery(SearchHistoryEntity(query = clean))
        }
    }
    suspend fun deleteSearchQuery(query: String) = db.searchHistoryDao().deleteQuery(query)
    suspend fun clearSearchHistory() = db.searchHistoryDao().clearAll()

    fun resolveDrawableId(resName: String): Int {
        val id = context.resources.getIdentifier(resName, "drawable", context.packageName)
        return if (id != 0) id else context.resources.getIdentifier("img_feed_neon_city", "drawable", context.packageName)
    }
}
