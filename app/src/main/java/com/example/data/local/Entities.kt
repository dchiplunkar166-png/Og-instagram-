package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String,
    val bio: String = "",
    val website: String = "",
    val email: String = "",
    val avatarUri: String = "",
    val avatarResName: String = "img_creator_portrait",
    val isPrivate: Boolean = false,
    val isVerified: Boolean = false,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val postsCount: Int = 0,
    val isFollowing: Boolean = false,
    val isFollower: Boolean = false,
    val isFollowRequested: Boolean = false,
    val isPendingIncomingRequest: Boolean = false,
    val isCloseFriend: Boolean = false,
    val isBlocked: Boolean = false,
    val isRestricted: Boolean = false,
    val profileTheme: String = "Midnight OG",
    val profileAccentHex: String = "#8A3FFC",
    val profileRingStyle: String = "Gradient Pulse",
    val coverGradientId: Int = 0,
    val profileLayoutStyle: String = "Classic Grid",
    val bioBadge: String = "Creator",
    val isOnline: Boolean = true,
    val lastActiveText: String = "Active now",
    val passwordHash: String = ""
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorUsername: String,
    val authorAvatarRes: String = "img_creator_portrait",
    val authorAvatarUri: String = "",
    val mediaUrisCsv: String = "",
    val mediaResCsv: String = "img_feed_neon_city",
    val isCarousel: Boolean = false,
    val isVideo: Boolean = false,
    val caption: String = "",
    val hashtagsCsv: String = "",
    val mentionsCsv: String = "",
    val locationTag: String = "",
    val taggedUsersCsv: String = "",
    val collaboratorUsername: String = "",
    val collabAccepted: Boolean = false,
    val altText: String = "",
    val audience: String = "Everyone",
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val savesCount: Int = 0,
    val reachCount: Int = 1240,
    val impressionsCount: Int = 1890,
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false,
    val collectionName: String = "All Posts",
    val filterName: String = "Original",
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val createdAt: Long = System.currentTimeMillis(),
    val isScheduled: Boolean = false,
    val scheduledForMillis: Long = 0L,
    val isDraft: Boolean = false,
    val publishStatus: String = "PUBLISHED",
    val isNotInterested: Boolean = false,
    val category: String = "Photography"
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val parentCommentId: String = "",
    val authorId: String,
    val authorUsername: String,
    val authorAvatarRes: String = "img_creator_portrait",
    val text: String,
    val likesCount: Int = 0,
    val isLiked: Boolean = false,
    val isPinned: Boolean = false,
    val isHidden: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorUsername: String,
    val authorAvatarRes: String = "img_creator_portrait",
    val mediaUri: String = "",
    val mediaResName: String = "img_feed_neon_city",
    val backgroundHex: String = "#1A0B2E",
    val textOverlay: String = "",
    val textColorHex: String = "#FFFFFF",
    val fontStyle: String = "Modern",
    val stickerType: String = "",
    val stickerTitle: String = "",
    val pollOptionA: String = "",
    val pollOptionB: String = "",
    val pollVotesA: Int = 0,
    val pollVotesB: Int = 0,
    val musicTrack: String = "",
    val audience: String = "Everyone",
    val hiddenFromCsv: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + 86_400_000L,
    val viewsCount: Int = 14,
    val isViewed: Boolean = false,
    val isDraft: Boolean = false,
    val highlightTitle: String = ""
)

@Entity(tableName = "reels")
data class ReelEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorUsername: String,
    val authorAvatarRes: String = "img_creator_portrait",
    val videoUri: String = "",
    val coverResName: String = "img_feed_neon_city",
    val caption: String = "",
    val soundTitle: String = "Original Audio • OG Studio",
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val viewsCount: Int = 3400,
    val retentionPercent: Int = 78,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val isFollowingAuthor: Boolean = false,
    val durationSeconds: Int = 18,
    val trimStartSec: Int = 0,
    val trimEndSec: Int = 18,
    val qualityMode: String = "Auto",
    val createdAt: Long = System.currentTimeMillis(),
    val isDraft: Boolean = false,
    val isScheduled: Boolean = false,
    val scheduledForMillis: Long = 0L,
    val isNotInterested: Boolean = false
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorUsername: String,
    val authorAvatarRes: String = "img_creator_portrait",
    val text: String,
    val moodEmoji: String = "✨",
    val musicTitle: String = "",
    val audience: String = "Followers",
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + 86_400_000L
)

@Entity(tableName = "chat_threads")
data class ChatThreadEntity(
    @PrimaryKey val id: String,
    val title: String,
    val isGroup: Boolean = false,
    val memberUsernamesCsv: String = "",
    val adminUsername: String = "",
    val avatarResName: String = "img_creator_portrait",
    val lastMessage: String = "",
    val lastMessageAt: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val isRequest: Boolean = false,
    val themeId: String = "OG Violet",
    val isBlocked: Boolean = false
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val threadId: String,
    val senderUsername: String,
    val text: String,
    val mediaUri: String = "",
    val mediaType: String = "TEXT",
    val replyToMessageId: String = "",
    val replyPreviewText: String = "",
    val reactionEmoji: String = "",
    val isRead: Boolean = true,
    val isUnsent: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val coverResName: String = "img_feed_coffee_studio",
    val isPrivate: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val type: String,
    val actorUsername: String,
    val actorAvatarRes: String = "img_creator_portrait",
    val targetPostId: String = "",
    val message: String,
    val isRead: Boolean = false,
    val isActionableRequest: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val searchedAt: Long = System.currentTimeMillis()
)
