package com.example

import com.example.data.local.PostEntity
import com.example.data.local.UserEntity
import com.example.data.repository.AiTaskType
import com.example.data.repository.PlaceholderAiRepository
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatRelativeTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun compactCountFormatsLargeNumbers() {
        assertEquals("945", formatCompactCount(945))
        assertEquals("14.8K", formatCompactCount(14820))
        assertEquals("1.5M", formatCompactCount(1500000))
    }

    @Test
    fun relativeTimeFormatsMinutesAndHours() {
        val now = System.currentTimeMillis()
        assertEquals("Just now", formatRelativeTime(now - 5_000L))
        assertEquals("5m ago", formatRelativeTime(now - 5 * 60_000L))
        assertEquals("3h ago", formatRelativeTime(now - 3 * 3_600_000L))
    }

    @Test
    fun aiPlaceholderReturnsClearlyLabeledResponsesForAllTasks() = runTest {
        val repo = PlaceholderAiRepository()
        assertTrue(repo.requiresFirebaseSetupNotice.contains("Firebase"))
        AiTaskType.entries.forEach { task ->
            val result = repo.generate(task, "Tokyo night walk", "Creative")
            assertTrue(result.contains("Sample AI Preview"))
        }
    }

    @Test
    fun postAndUserEntitiesHoldExpectedDefaults() {
        val user = UserEntity(id = "u1", username = "alex.og", displayName = "Alex")
        val post = PostEntity(id = "p1", authorId = "u1", authorUsername = "alex.og")
        assertEquals("Midnight OG", user.profileTheme)
        assertEquals("PUBLISHED", post.publishStatus)
    }
}
