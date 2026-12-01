package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ogDataStore by preferencesDataStore(name = "og_instagram_prefs")

data class OgAppPreferences(
    val loggedInUserId: String = "user_me",
    val isLoggedIn: Boolean = true,
    val hasSeenOnboarding: Boolean = false,
    val darkModeEnabled: Boolean = true,
    val dataSaverEnabled: Boolean = false,
    val wifiOnlyUploads: Boolean = false,
    val autoplayVideos: Boolean = true,
    val videoQuality: String = "Auto",
    val textScale: Float = 1.0f,
    val reducedMotion: Boolean = false,
    val autoVideoCaptions: Boolean = true,
    val notesEnabled: Boolean = true,
    val showActivityStatus: Boolean = true,
    val readReceipts: Boolean = true,
    val isPrivateAccount: Boolean = false,
    val hiddenWordsCsv: String = "spam,giveaway,crypto-scam",
    val commentFilterEnabled: Boolean = true,
    val spamProtectionEnabled: Boolean = true,
    val sensitiveContentLevel: String = "Standard",
    val quietModeEnabled: Boolean = false,
    val screenTimeReminderMinutes: Int = 60,
    val pushNotificationsEnabled: Boolean = true,
    val muteLikesNotifs: Boolean = false,
    val muteCommentsNotifs: Boolean = false,
    val quietHoursRange: String = "11:00 PM - 7:00 AM",
    val aiAssistantEnabled: Boolean = true,
    val aiTonePreference: String = "Creative",
    val messageRequestControl: String = "Followers & Requests",
    val mentionPermission: String = "Everyone"
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val DATA_SAVER = booleanPreferencesKey("data_saver")
        val WIFI_ONLY_UPLOADS = booleanPreferencesKey("wifi_only_uploads")
        val AUTOPLAY_VIDEOS = booleanPreferencesKey("autoplay_videos")
        val VIDEO_QUALITY = stringPreferencesKey("video_quality")
        val TEXT_SCALE = floatPreferencesKey("text_scale")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val AUTO_VIDEO_CAPTIONS = booleanPreferencesKey("auto_video_captions")
        val NOTES_ENABLED = booleanPreferencesKey("notes_enabled")
        val SHOW_ACTIVITY_STATUS = booleanPreferencesKey("show_activity_status")
        val READ_RECEIPTS = booleanPreferencesKey("read_receipts")
        val IS_PRIVATE_ACCOUNT = booleanPreferencesKey("is_private_account")
        val HIDDEN_WORDS = stringPreferencesKey("hidden_words")
        val COMMENT_FILTER = booleanPreferencesKey("comment_filter")
        val SPAM_PROTECTION = booleanPreferencesKey("spam_protection")
        val SENSITIVE_CONTENT = stringPreferencesKey("sensitive_content")
        val QUIET_MODE = booleanPreferencesKey("quiet_mode")
        val SCREEN_TIME_MINUTES = intPreferencesKey("screen_time_minutes")
        val PUSH_NOTIFS = booleanPreferencesKey("push_notifs")
        val MUTE_LIKES = booleanPreferencesKey("mute_likes")
        val MUTE_COMMENTS = booleanPreferencesKey("mute_comments")
        val QUIET_HOURS = stringPreferencesKey("quiet_hours")
        val AI_ENABLED = booleanPreferencesKey("ai_enabled")
        val AI_TONE = stringPreferencesKey("ai_tone")
        val MESSAGE_REQ_CTRL = stringPreferencesKey("message_req_ctrl")
        val MENTION_PERM = stringPreferencesKey("mention_perm")
    }

    val preferencesFlow: Flow<OgAppPreferences> = context.ogDataStore.data.map { prefs ->
        OgAppPreferences(
            loggedInUserId = prefs[Keys.LOGGED_IN_USER_ID] ?: "user_me",
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: true,
            hasSeenOnboarding = prefs[Keys.HAS_SEEN_ONBOARDING] ?: false,
            darkModeEnabled = prefs[Keys.DARK_MODE] ?: true,
            dataSaverEnabled = prefs[Keys.DATA_SAVER] ?: false,
            wifiOnlyUploads = prefs[Keys.WIFI_ONLY_UPLOADS] ?: false,
            autoplayVideos = prefs[Keys.AUTOPLAY_VIDEOS] ?: true,
            videoQuality = prefs[Keys.VIDEO_QUALITY] ?: "Auto",
            textScale = prefs[Keys.TEXT_SCALE] ?: 1.0f,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            autoVideoCaptions = prefs[Keys.AUTO_VIDEO_CAPTIONS] ?: true,
            notesEnabled = prefs[Keys.NOTES_ENABLED] ?: true,
            showActivityStatus = prefs[Keys.SHOW_ACTIVITY_STATUS] ?: true,
            readReceipts = prefs[Keys.READ_RECEIPTS] ?: true,
            isPrivateAccount = prefs[Keys.IS_PRIVATE_ACCOUNT] ?: false,
            hiddenWordsCsv = prefs[Keys.HIDDEN_WORDS] ?: "spam,giveaway,crypto-scam",
            commentFilterEnabled = prefs[Keys.COMMENT_FILTER] ?: true,
            spamProtectionEnabled = prefs[Keys.SPAM_PROTECTION] ?: true,
            sensitiveContentLevel = prefs[Keys.SENSITIVE_CONTENT] ?: "Standard",
            quietModeEnabled = prefs[Keys.QUIET_MODE] ?: false,
            screenTimeReminderMinutes = prefs[Keys.SCREEN_TIME_MINUTES] ?: 60,
            pushNotificationsEnabled = prefs[Keys.PUSH_NOTIFS] ?: true,
            muteLikesNotifs = prefs[Keys.MUTE_LIKES] ?: false,
            muteCommentsNotifs = prefs[Keys.MUTE_COMMENTS] ?: false,
            quietHoursRange = prefs[Keys.QUIET_HOURS] ?: "11:00 PM - 7:00 AM",
            aiAssistantEnabled = prefs[Keys.AI_ENABLED] ?: true,
            aiTonePreference = prefs[Keys.AI_TONE] ?: "Creative",
            messageRequestControl = prefs[Keys.MESSAGE_REQ_CTRL] ?: "Followers & Requests",
            mentionPermission = prefs[Keys.MENTION_PERM] ?: "Everyone"
        )
    }

    suspend fun setOnboardingSeen(seen: Boolean) {
        context.ogDataStore.edit { it[Keys.HAS_SEEN_ONBOARDING] = seen }
    }

    suspend fun setLoggedInSession(userId: String, isLoggedIn: Boolean) {
        context.ogDataStore.edit {
            it[Keys.LOGGED_IN_USER_ID] = userId
            it[Keys.IS_LOGGED_IN] = isLoggedIn
        }
    }

    suspend fun updateBoolean(keyName: String, value: Boolean) {
        context.ogDataStore.edit { prefs ->
            when (keyName) {
                "darkMode" -> prefs[Keys.DARK_MODE] = value
                "dataSaver" -> prefs[Keys.DATA_SAVER] = value
                "wifiOnlyUploads" -> prefs[Keys.WIFI_ONLY_UPLOADS] = value
                "autoplayVideos" -> prefs[Keys.AUTOPLAY_VIDEOS] = value
                "reducedMotion" -> prefs[Keys.REDUCED_MOTION] = value
                "autoVideoCaptions" -> prefs[Keys.AUTO_VIDEO_CAPTIONS] = value
                "notesEnabled" -> prefs[Keys.NOTES_ENABLED] = value
                "showActivityStatus" -> prefs[Keys.SHOW_ACTIVITY_STATUS] = value
                "readReceipts" -> prefs[Keys.READ_RECEIPTS] = value
                "isPrivateAccount" -> prefs[Keys.IS_PRIVATE_ACCOUNT] = value
                "commentFilter" -> prefs[Keys.COMMENT_FILTER] = value
                "spamProtection" -> prefs[Keys.SPAM_PROTECTION] = value
                "quietMode" -> prefs[Keys.QUIET_MODE] = value
                "pushNotifs" -> prefs[Keys.PUSH_NOTIFS] = value
                "muteLikes" -> prefs[Keys.MUTE_LIKES] = value
                "muteComments" -> prefs[Keys.MUTE_COMMENTS] = value
                "aiEnabled" -> prefs[Keys.AI_ENABLED] = value
            }
        }
    }

    suspend fun updateString(keyName: String, value: String) {
        context.ogDataStore.edit { prefs ->
            when (keyName) {
                "videoQuality" -> prefs[Keys.VIDEO_QUALITY] = value
                "hiddenWords" -> prefs[Keys.HIDDEN_WORDS] = value
                "sensitiveContent" -> prefs[Keys.SENSITIVE_CONTENT] = value
                "quietHours" -> prefs[Keys.QUIET_HOURS] = value
                "aiTone" -> prefs[Keys.AI_TONE] = value
                "messageReqCtrl" -> prefs[Keys.MESSAGE_REQ_CTRL] = value
                "mentionPerm" -> prefs[Keys.MENTION_PERM] = value
            }
        }
    }

    suspend fun updateTextScale(scale: Float) {
        context.ogDataStore.edit { it[Keys.TEXT_SCALE] = scale }
    }

    suspend fun updateScreenTimeMinutes(minutes: Int) {
        context.ogDataStore.edit { it[Keys.SCREEN_TIME_MINUTES] = minutes }
    }
}
