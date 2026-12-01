package com.example.data.local

import kotlinx.coroutines.flow.first

object OgSeeder {
    suspend fun seedIfEmpty(db: OgDatabase) {
        val existingUsers = db.userDao().observeAllUsers().first()
        if (existingUsers.isNotEmpty()) return

        val now = System.currentTimeMillis()
        val hour = 3_600_000L

        val users = listOf(
            UserEntity(
                id = "user_me",
                username = "alex.og",
                displayName = "Alex Rivera",
                bio = "Visual storyteller & mobile creator.\nShooting neon nights & alpine mornings.",
                website = "https://oginstagram.social/alex",
                email = "alex@oginstagram.social",
                avatarResName = "img_creator_portrait",
                isVerified = true,
                followersCount = 12840,
                followingCount = 342,
                postsCount = 4,
                profileTheme = "Midnight OG",
                profileAccentHex = "#8A3FFC",
                profileRingStyle = "Gradient Pulse",
                coverGradientId = 1,
                bioBadge = "Visual Creator",
                passwordHash = "ogpass123".hashCode().toString()
            ),
            UserEntity(
                id = "user_aria",
                username = "aria.lenses",
                displayName = "Aria Chen",
                bio = "Tokyo & Kyoto street photographer.\n35mm film + night neon.",
                website = "https://ariachen.studio",
                avatarResName = "img_feed_neon_city",
                isVerified = true,
                followersCount = 48200,
                followingCount = 410,
                postsCount = 126,
                isFollowing = true,
                isFollower = true,
                isCloseFriend = true,
                bioBadge = "Street Lens"
            ),
            UserEntity(
                id = "user_kai",
                username = "kai.summit",
                displayName = "Kai Mercer",
                bio = "Chasing golden hour across the Dolomites & Alps.",
                avatarResName = "img_feed_mountain_sunrise",
                isVerified = true,
                followersCount = 29400,
                followingCount = 195,
                postsCount = 84,
                isFollowing = true,
                isFollower = true,
                bioBadge = "Alpine Explorer"
            ),
            UserEntity(
                id = "user_mira",
                username = "mira.atelier",
                displayName = "Mira Solis",
                bio = "Minimalist workspace design, specialty coffee & product shots.",
                avatarResName = "img_feed_coffee_studio",
                followersCount = 18500,
                followingCount = 520,
                postsCount = 63,
                isFollowing = true,
                isFollower = true,
                isCloseFriend = true,
                bioBadge = "Design & Brew"
            ),
            UserEntity(
                id = "user_leo",
                username = "leo.frames",
                displayName = "Leo Vance",
                bio = "Short-form filmmaker & colorist. Collab open!",
                avatarResName = "img_creator_portrait",
                isPrivate = true,
                followersCount = 9100,
                followingCount = 280,
                postsCount = 42,
                isPendingIncomingRequest = true,
                bioBadge = "Filmmaker"
            ),
            UserEntity(
                id = "user_nova",
                username = "nova.synth",
                displayName = "Nova Beats",
                bio = "Lo-fi synthwave & visual loops for Reels creators.",
                avatarResName = "img_feed_neon_city",
                isVerified = true,
                followersCount = 64100,
                followingCount = 150,
                postsCount = 112,
                isFollowing = false,
                isFollower = true,
                bioBadge = "Audio Artist"
            )
        )
        db.userDao().upsertUsers(users)

        val posts = listOf(
            PostEntity(
                id = "post_1",
                authorId = "user_aria",
                authorUsername = "aria.lenses",
                authorAvatarRes = "img_feed_neon_city",
                mediaResCsv = "img_feed_neon_city,img_creator_portrait",
                isCarousel = true,
                caption = "Midnight rain turns every Shibuya crosswalk into liquid violet neon. Swipe for the behind-the-scenes portrait! #neon #nightphotography #tokyo",
                hashtagsCsv = "#neon,#nightphotography,#tokyo",
                mentionsCsv = "@alex.og",
                locationTag = "Shibuya, Tokyo",
                collaboratorUsername = "alex.og",
                collabAccepted = true,
                altText = "Rainy Tokyo street reflecting purple and cyan neon signs at night",
                likesCount = 2481,
                commentsCount = 42,
                sharesCount = 118,
                savesCount = 310,
                reachCount = 19400,
                impressionsCount = 27800,
                createdAt = now - 2 * hour,
                category = "Photography"
            ),
            PostEntity(
                id = "post_2",
                authorId = "user_kai",
                authorUsername = "kai.summit",
                authorAvatarRes = "img_feed_mountain_sunrise",
                mediaResCsv = "img_feed_mountain_sunrise",
                caption = "5:12 AM above the glacial basin. Five minutes of pure amber & violet light before the clouds rolled in. #alpine #sunrise #travel",
                hashtagsCsv = "#alpine,#sunrise,#travel",
                locationTag = "Lago di Braies, Dolomites",
                altText = "Golden sunrise reflecting across a calm alpine mountain lake",
                likesCount = 4120,
                commentsCount = 68,
                sharesCount = 240,
                savesCount = 890,
                reachCount = 34200,
                impressionsCount = 49100,
                isBookmarked = true,
                collectionName = "Travel Inspo",
                createdAt = now - 5 * hour,
                category = "Travel"
            ),
            PostEntity(
                id = "post_3",
                authorId = "user_mira",
                authorUsername = "mira.atelier",
                authorAvatarRes = "img_feed_coffee_studio",
                mediaResCsv = "img_feed_coffee_studio",
                caption = "Morning espresso ritual before editing today's Reels batch. Minimal desk, violet rim light, zero distractions. #workspace #coffee #design",
                hashtagsCsv = "#workspace,#coffee,#design",
                locationTag = "Copenhagen Studio",
                altText = "Minimalist desk with latte art espresso and mirrorless camera",
                likesCount = 1690,
                commentsCount = 29,
                sharesCount = 54,
                savesCount = 412,
                reachCount = 14100,
                impressionsCount = 18500,
                isLiked = true,
                createdAt = now - 9 * hour,
                category = "Design"
            ),
            PostEntity(
                id = "post_4",
                authorId = "user_me",
                authorUsername = "alex.og",
                authorAvatarRes = "img_creator_portrait",
                mediaResCsv = "img_creator_portrait",
                caption = "Testing the new violet-blue rim lighting rig for our OG Studio creator portraits. Drop your favorite lens focal length below! #portrait #ogstudio #creator",
                hashtagsCsv = "#portrait,#ogstudio,#creator",
                locationTag = "OG Creator Loft",
                altText = "Studio portrait with purple and blue rim lighting and vintage camera",
                likesCount = 945,
                commentsCount = 31,
                sharesCount = 27,
                savesCount = 144,
                reachCount = 8600,
                impressionsCount = 12300,
                createdAt = now - 16 * hour,
                category = "Tech"
            ),
            PostEntity(
                id = "post_5",
                authorId = "user_me",
                authorUsername = "alex.og",
                authorAvatarRes = "img_creator_portrait",
                mediaResCsv = "img_feed_neon_city",
                caption = "Drafting an atmospheric night gallery drop for Friday.",
                hashtagsCsv = "#nightwalk,#draft",
                isDraft = true,
                publishStatus = "DRAFT",
                createdAt = now - 3 * hour,
                category = "Photography"
            ),
            PostEntity(
                id = "post_6",
                authorId = "user_me",
                authorUsername = "alex.og",
                authorAvatarRes = "img_creator_portrait",
                mediaResCsv = "img_feed_mountain_sunrise",
                caption = "Time Capsule drop: Dawn reflections from last week's ridge hike. #timecapsule #mountains",
                hashtagsCsv = "#timecapsule,#mountains",
                isScheduled = true,
                scheduledForMillis = now + 24 * hour,
                publishStatus = "SCHEDULED",
                createdAt = now - 1 * hour,
                category = "Travel"
            )
        )
        db.postDao().upsertPosts(posts)

        val comments = listOf(
            CommentEntity(
                id = "c_1",
                postId = "post_1",
                authorId = "user_kai",
                authorUsername = "kai.summit",
                authorAvatarRes = "img_feed_mountain_sunrise",
                text = "Those wet asphalt reflections look unreal! What aperture did you shoot at?",
                likesCount = 18,
                isPinned = true,
                createdAt = now - 90 * 60_000L
            ),
            CommentEntity(
                id = "c_2",
                postId = "post_1",
                parentCommentId = "c_1",
                authorId = "user_aria",
                authorUsername = "aria.lenses",
                authorAvatarRes = "img_feed_neon_city",
                text = "@kai.summit f/1.4 handheld at 1/125s!",
                likesCount = 9,
                createdAt = now - 80 * 60_000L
            ),
            CommentEntity(
                id = "c_3",
                postId = "post_1",
                authorId = "user_mira",
                authorUsername = "mira.atelier",
                authorAvatarRes = "img_feed_coffee_studio",
                text = "The purple-blue color grade fits OG Instagram so cleanly.",
                likesCount = 12,
                createdAt = now - 45 * 60_000L
            ),
            CommentEntity(
                id = "c_4",
                postId = "post_2",
                authorId = "user_me",
                authorUsername = "alex.og",
                authorAvatarRes = "img_creator_portrait",
                text = "Worth the 4 AM wake-up call every single time.",
                likesCount = 24,
                createdAt = now - 4 * hour
            )
        )
        db.commentDao().upsertComments(comments)

        val stories = listOf(
            StoryEntity(
                id = "story_1",
                authorId = "user_aria",
                authorUsername = "aria.lenses",
                authorAvatarRes = "img_feed_neon_city",
                mediaResName = "img_feed_neon_city",
                textOverlay = "Shibuya after midnight 🌧️",
                stickerType = "POLL",
                stickerTitle = "Best night lens?",
                pollOptionA = "35mm f/1.4",
                pollOptionB = "50mm f/1.2",
                pollVotesA = 64,
                pollVotesB = 36,
                musicTrack = "Midnight Drift — Nova Beats",
                audience = "Everyone",
                createdAt = now - 2 * hour,
                expiresAt = now + 22 * hour,
                viewsCount = 412
            ),
            StoryEntity(
                id = "story_2",
                authorId = "user_mira",
                authorUsername = "mira.atelier",
                authorAvatarRes = "img_feed_coffee_studio",
                mediaResName = "img_feed_coffee_studio",
                textOverlay = "Close Friends espresso lab ☕",
                stickerType = "QUESTION",
                stickerTitle = "Ask me anything about lighting!",
                audience = "Close Friends",
                createdAt = now - 3 * hour,
                expiresAt = now + 21 * hour,
                viewsCount = 28
            ),
            StoryEntity(
                id = "story_3",
                authorId = "user_kai",
                authorUsername = "kai.summit",
                authorAvatarRes = "img_feed_mountain_sunrise",
                mediaResName = "img_feed_mountain_sunrise",
                textOverlay = "First light hits the ridge",
                musicTrack = "Horizon Pulse — Synth Collective",
                audience = "Everyone",
                createdAt = now - 4 * hour,
                expiresAt = now + 20 * hour,
                viewsCount = 289
            ),
            StoryEntity(
                id = "story_h1",
                authorId = "user_me",
                authorUsername = "alex.og",
                authorAvatarRes = "img_creator_portrait",
                mediaResName = "img_feed_neon_city",
                textOverlay = "Tokyo Nights",
                highlightTitle = "Tokyo",
                createdAt = now - 48 * hour,
                expiresAt = now + 365 * 24 * hour,
                viewsCount = 620
            ),
            StoryEntity(
                id = "story_h2",
                authorId = "user_me",
                authorUsername = "alex.og",
                authorAvatarRes = "img_creator_portrait",
                mediaResName = "img_feed_coffee_studio",
                textOverlay = "Studio Desk",
                highlightTitle = "Gear",
                createdAt = now - 72 * hour,
                expiresAt = now + 365 * 24 * hour,
                viewsCount = 510
            )
        )
        db.storyDao().upsertStories(stories)

        val reels = listOf(
            ReelEntity(
                id = "reel_1",
                authorId = "user_aria",
                authorUsername = "aria.lenses",
                authorAvatarRes = "img_feed_neon_city",
                coverResName = "img_feed_neon_city",
                caption = "3 tips for crisp neon street reels without grain ✨ #reels #nightshoot #colorgrade",
                soundTitle = "Cyber Rain (Lo-Fi Edit) • Nova Beats",
                likesCount = 14820,
                commentsCount = 312,
                sharesCount = 920,
                viewsCount = 92400,
                retentionPercent = 84,
                isFollowingAuthor = true,
                durationSeconds = 22,
                trimEndSec = 22,
                createdAt = now - 3 * hour
            ),
            ReelEntity(
                id = "reel_2",
                authorId = "user_kai",
                authorUsername = "kai.summit",
                authorAvatarRes = "img_feed_mountain_sunrise",
                coverResName = "img_feed_mountain_sunrise",
                caption = "Time-lapse of sunrise over the alpine lake — wait for the reflection! #nature #reels",
                soundTitle = "Golden Dawn • Acoustic Loops",
                likesCount = 23400,
                commentsCount = 540,
                sharesCount = 1480,
                viewsCount = 154000,
                retentionPercent = 91,
                isFollowingAuthor = true,
                durationSeconds = 15,
                trimEndSec = 15,
                createdAt = now - 8 * hour
            ),
            ReelEntity(
                id = "reel_3",
                authorId = "user_mira",
                authorUsername = "mira.atelier",
                authorAvatarRes = "img_feed_coffee_studio",
                coverResName = "img_feed_coffee_studio",
                caption = "My 60-second flatlay lighting setup with a single violet key light 💜 #desksetup #creator",
                soundTitle = "Studio Espresso • Chillhop",
                likesCount = 8750,
                commentsCount = 142,
                sharesCount = 410,
                viewsCount = 48200,
                retentionPercent = 76,
                isFollowingAuthor = true,
                durationSeconds = 28,
                trimEndSec = 28,
                createdAt = now - 14 * hour
            )
        )
        db.reelDao().upsertReels(reels)

        val notes = listOf(
            NoteEntity(
                id = "note_me",
                authorId = "user_me",
                authorUsername = "alex.og",
                authorAvatarRes = "img_creator_portrait",
                text = "Editing new Tokyo reels tonight",
                moodEmoji = "🎬",
                musicTitle = "Midnight City Echo",
                createdAt = now - 30 * 60_000L,
                expiresAt = now + 23 * hour
            ),
            NoteEntity(
                id = "note_aria",
                authorId = "user_aria",
                authorUsername = "aria.lenses",
                authorAvatarRes = "img_feed_neon_city",
                text = "Who's down for a night photo walk?",
                moodEmoji = "📸",
                createdAt = now - 45 * 60_000L,
                expiresAt = now + 22 * hour
            ),
            NoteEntity(
                id = "note_mira",
                authorId = "user_mira",
                authorUsername = "mira.atelier",
                authorAvatarRes = "img_feed_coffee_studio",
                text = "Oat flat white #2 of the morning",
                moodEmoji = "☕",
                musicTitle = "Warm Tape",
                createdAt = now - 70 * 60_000L,
                expiresAt = now + 21 * hour
            )
        )
        db.noteDao().upsertNotes(notes)

        val threads = listOf(
            ChatThreadEntity(
                id = "thread_aria",
                title = "aria.lenses",
                isGroup = false,
                memberUsernamesCsv = "alex.og,aria.lenses",
                avatarResName = "img_feed_neon_city",
                lastMessage = "Sent the RAW neon frames for our collab post!",
                lastMessageAt = now - 12 * 60_000L,
                unreadCount = 2,
                isPinned = true,
                themeId = "OG Violet"
            ),
            ChatThreadEntity(
                id = "thread_group_creators",
                title = "OG Creators Lab",
                isGroup = true,
                memberUsernamesCsv = "alex.og,aria.lenses,kai.summit,mira.atelier",
                adminUsername = "alex.og",
                avatarResName = "img_feed_coffee_studio",
                lastMessage = "Kai: Dropping my Dolomites LUT pack tonight",
                lastMessageAt = now - 40 * 60_000L,
                unreadCount = 1,
                themeId = "Neon Blue"
            ),
            ChatThreadEntity(
                id = "thread_mira",
                title = "mira.atelier",
                isGroup = false,
                memberUsernamesCsv = "alex.og,mira.atelier",
                avatarResName = "img_feed_coffee_studio",
                lastMessage = "Love the new Profile Studio ring gradient!",
                lastMessageAt = now - 3 * hour,
                unreadCount = 0,
                themeId = "Midnight"
            ),
            ChatThreadEntity(
                id = "thread_request_nova",
                title = "nova.synth",
                isGroup = false,
                memberUsernamesCsv = "alex.og,nova.synth",
                avatarResName = "img_feed_neon_city",
                lastMessage = "Hey Alex! Want to use my new synthwave track in your next Reel?",
                lastMessageAt = now - 5 * hour,
                unreadCount = 1,
                isRequest = true,
                themeId = "OG Violet"
            )
        )
        db.chatDao().upsertThreads(threads)

        val messages = listOf(
            ChatMessageEntity(
                id = "msg_1",
                threadId = "thread_aria",
                senderUsername = "aria.lenses",
                text = "Hey! Just uploaded the Tokyo rain carousel.",
                createdAt = now - 30 * 60_000L
            ),
            ChatMessageEntity(
                id = "msg_2",
                threadId = "thread_aria",
                senderUsername = "alex.og",
                text = "Accepted the collab invite—looks insane in dark mode 🔥",
                reactionEmoji = "💜",
                createdAt = now - 20 * 60_000L
            ),
            ChatMessageEntity(
                id = "msg_3",
                threadId = "thread_aria",
                senderUsername = "aria.lenses",
                text = "Sent the RAW neon frames for our collab post!",
                replyToMessageId = "msg_2",
                replyPreviewText = "Accepted the collab invite—looks insane...",
                createdAt = now - 12 * 60_000L
            ),
            ChatMessageEntity(
                id = "msg_4",
                threadId = "thread_group_creators",
                senderUsername = "mira.atelier",
                text = "Anyone testing the new Story Studio poll stickers?",
                createdAt = now - 90 * 60_000L
            ),
            ChatMessageEntity(
                id = "msg_5",
                threadId = "thread_group_creators",
                senderUsername = "kai.summit",
                text = "Kai: Dropping my Dolomites LUT pack tonight",
                reactionEmoji = "🙌",
                createdAt = now - 40 * 60_000L
            ),
            ChatMessageEntity(
                id = "msg_6",
                threadId = "thread_request_nova",
                senderUsername = "nova.synth",
                text = "Hey Alex! Want to use my new synthwave track in your next Reel?",
                createdAt = now - 5 * hour
            )
        )
        db.chatDao().upsertMessages(messages)

        val collections = listOf(
            CollectionEntity(
                id = "col_all",
                name = "All Posts",
                coverResName = "img_feed_mountain_sunrise",
                isPrivate = true,
                createdAt = now - 10 * hour
            ),
            CollectionEntity(
                id = "col_travel",
                name = "Travel Inspo",
                coverResName = "img_feed_mountain_sunrise",
                isPrivate = true,
                createdAt = now - 8 * hour
            ),
            CollectionEntity(
                id = "col_lighting",
                name = "Neon & Lighting",
                coverResName = "img_feed_neon_city",
                isPrivate = true,
                createdAt = now - 6 * hour
            )
        )
        db.collectionDao().upsertCollections(collections)

        val notifications = listOf(
            NotificationEntity(
                id = "notif_1",
                type = "FOLLOW_REQUEST",
                actorUsername = "leo.frames",
                actorAvatarRes = "img_creator_portrait",
                message = "requested to follow you.",
                isActionableRequest = true,
                createdAt = now - 18 * 60_000L
            ),
            NotificationEntity(
                id = "notif_2",
                type = "COLLAB",
                actorUsername = "aria.lenses",
                actorAvatarRes = "img_feed_neon_city",
                targetPostId = "post_1",
                message = "invited you to collaborate on a post.",
                isActionableRequest = true,
                createdAt = now - 35 * 60_000L
            ),
            NotificationEntity(
                id = "notif_3",
                type = "LIKE",
                actorUsername = "mira.atelier",
                actorAvatarRes = "img_feed_coffee_studio",
                targetPostId = "post_4",
                message = "and 48 others liked your studio portrait.",
                createdAt = now - 2 * hour
            ),
            NotificationEntity(
                id = "notif_4",
                type = "COMMENT",
                actorUsername = "kai.summit",
                actorAvatarRes = "img_feed_mountain_sunrise",
                targetPostId = "post_4",
                message = "commented: \"Cleanest violet rim light!\"",
                createdAt = now - 3 * hour
            ),
            NotificationEntity(
                id = "notif_5",
                type = "STORY_REACTION",
                actorUsername = "aria.lenses",
                actorAvatarRes = "img_feed_neon_city",
                message = "reacted 🔥 to your story.",
                isRead = true,
                createdAt = now - 6 * hour
            )
        )
        db.notificationDao().upsertNotifications(notifications)
    }
}
