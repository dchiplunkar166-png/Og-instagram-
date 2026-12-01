package com.example.data.repository

import kotlinx.coroutines.delay

enum class AiTaskType(val label: String, val hint: String) {
    CAPTION_GENERATOR("Caption Generator", "Describe your photo or mood (e.g., Tokyo rain night walk)"),
    CAPTION_IMPROVE("Improve Caption", "Paste your draft caption to polish and elevate"),
    HASHTAG_SUGGEST("Hashtag Suggestions", "Enter topic or niche (e.g., street photography, espresso)"),
    TRANSLATION("Translate Text", "Enter text + target language (e.g., Spanish: Golden hour in the Alps)"),
    GRAMMAR_POLISH("Grammar Polish", "Paste text to fix grammar and flow"),
    STORY_IDEAS("Story Ideas", "Enter your niche or today's vibe"),
    POST_IDEAS("Post & Reel Ideas", "Enter content theme or audience goal"),
    ALT_TEXT("Accessibility Alt Text", "Describe what appears in your photo"),
    BIO_WRITER("Bio Writer", "Share your role, style & interests"),
    TOPIC_DISCOVERY("Discover Interests", "Enter a broad interest to find sub-topics")
}

interface AiRepository {
    val requiresFirebaseSetupNotice: String
    suspend fun generate(taskType: AiTaskType, input: String, tone: String): String
}

class PlaceholderAiRepository : AiRepository {
    override val requiresFirebaseSetupNotice: String =
        "Firebase is not enabled. These are clearly labeled local sample AI responses—enable Firebase AI Logic to connect live Gemini."

    override suspend fun generate(taskType: AiTaskType, input: String, tone: String): String {
        delay(350)
        val clean = input.trim().ifBlank { "creative visual storytelling" }
        return when (taskType) {
            AiTaskType.CAPTION_GENERATOR -> when (tone) {
                "Witty" -> "[Sample AI Preview • $tone]\nCaught $clean on camera before my battery tapped out. Worth every pixel."
                "Minimal" -> "[Sample AI Preview • $tone]\n$clean. Nothing extra."
                "Poetic" -> "[Sample AI Preview • $tone]\nWhere light meets shadow in $clean — holding onto the quiet frame."
                else -> "[Sample AI Preview • $tone]\nBringing $clean into focus with fresh energy and vivid contrast. What do you think?"
            }
            AiTaskType.CAPTION_IMPROVE ->
                "[Sample AI Preview • Improved ($tone)]\n\"${clean.replaceFirstChar { it.uppercase() }}\"\n\nRefined hook: Elevated $clean with punchier rhythm and a clear call-to-conversation for higher comment engagement."
            AiTaskType.HASHTAG_SUGGEST -> {
                val slug = clean.lowercase().replace(Regex("[^a-z0-9]+"), "").take(16).ifBlank { "creator" }
                "[Sample AI Preview • Hashtags]\n#$slug #oginstagram #visualstorytelling #creatorcommunity #photooftheday #aestheticfeed #reelsdaily #shootandshare"
            }
            AiTaskType.TRANSLATION ->
                "[Sample AI Preview • Translation]\nOriginal: \"$clean\"\nTranslated preview: \"Capturando momentos auténticos con luz y estilo propio.\""
            AiTaskType.GRAMMAR_POLISH ->
                "[Sample AI Preview • Grammar Polish]\n\"${clean.replaceFirstChar { it.uppercase() }.trimEnd('.')}.\"\n\nTip: Tightened phrasing and balanced punctuation while keeping your original voice intact."
            AiTaskType.STORY_IDEAS ->
                "[Sample AI Preview • Story Sequence]\n1. Hook frame: Close-up detail of $clean with a Poll sticker.\n2. Behind-the-scenes: 10s gear/lighting clip.\n3. Closer: Question sticker asking followers to rate the final look."
            AiTaskType.POST_IDEAS ->
                "[Sample AI Preview • Post & Reel Concepts]\n• Carousel: \"Before vs. After Color Grade\" for $clean\n• Reel: 15-second transition synced to beat drop\n• Collab Post: Split-frame perspective with a fellow creator"
            AiTaskType.ALT_TEXT ->
                "[Sample AI Preview • Alt Text]\nA well-lit photograph highlighting $clean, featuring balanced contrast, crisp foreground details, and atmospheric depth for screen-reader clarity."
            AiTaskType.BIO_WRITER ->
                "[Sample AI Preview • Profile Bio]\n✦ $clean\n✦ Visuals, Stories & Reels in $tone style\n✦ Collabs & creative drops below ↓"
            AiTaskType.TOPIC_DISCOVERY ->
                "[Sample AI Preview • Trending Topics]\nExplore around \"$clean\":\n• Low-light mobile framing\n• Micro-storytelling carousels\n• Color-matched Profile Studio themes\n• 15-second vertical sound transitions"
        }
    }
}
