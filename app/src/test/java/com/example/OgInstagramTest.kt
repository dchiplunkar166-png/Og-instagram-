package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.OgDatabase
import com.example.data.local.OgSeeder
import com.example.data.local.PreferencesManager
import com.example.data.repository.AiTaskType
import com.example.data.repository.OgRepository
import com.example.data.repository.PlaceholderAiRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OgInstagramTest {

    private lateinit var db: OgDatabase
    private lateinit var repository: OgRepository
    private lateinit var aiRepository: PlaceholderAiRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, OgDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = OgRepository(context, db, PreferencesManager(context))
        aiRepository = PlaceholderAiRepository()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun seederPopulatesInitialCreatorsPostsReelsAndStories() = runTest {
        OgSeeder.seedIfEmpty(db)
        val users = db.userDao().observeAllUsers().first()
        val posts = db.postDao().observeFeedPosts().first()
        val reels = db.reelDao().observeReels().first()
        val stories = db.storyDao().observeActiveStories().first()

        assertTrue(users.size >= 5)
        assertTrue(posts.size >= 4)
        assertTrue(reels.size >= 3)
        assertTrue(stories.isNotEmpty())
    }

    @Test
    fun likeAndBookmarkPostUpdatesState() = runTest {
        OgSeeder.seedIfEmpty(db)
        val initial = db.postDao().getPostById("post_1")!!
        val wasLiked = initial.isLiked
        repository.toggleLikePost("post_1")
        val afterLike = db.postDao().getPostById("post_1")!!
        assertEquals(!wasLiked, afterLike.isLiked)

        repository.toggleBookmarkPost("post_1", "Neon & Lighting")
        val afterSave = db.postDao().getPostById("post_1")!!
        assertTrue(afterSave.isBookmarked)
        assertEquals("Neon & Lighting", afterSave.collectionName)
    }

    @Test
    fun followAndCloseFriendsTogglesPersist() = runTest {
        OgSeeder.seedIfEmpty(db)
        val target = db.userDao().getUserById("user_nova")!!
        assertFalse(target.isFollowing)
        repository.toggleFollowUser("user_nova")
        assertTrue(db.userDao().getUserById("user_nova")!!.isFollowing)

        repository.toggleCloseFriend("user_nova")
        assertTrue(db.userDao().getUserById("user_nova")!!.isCloseFriend)
    }

    @Test
    fun placeholderAiReturnsLabeledPreviewWithoutFirebase() = runTest {
        val preview = aiRepository.generate(AiTaskType.CAPTION_GENERATOR, "Shibuya night", "Creative")
        assertTrue(preview.contains("Sample AI Preview"))
        assertTrue(aiRepository.requiresFirebaseSetupNotice.contains("Firebase"))
    }
}
