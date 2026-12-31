package com.iqra.deenlipi.services

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.iqra.deenlipi.config.AppConfig

enum class FeedbackCategory(val id: String, val labelBn: String, val emailTag: String) {
    BUG("bug", "ভুল বা সমস্যা", "Bug Report"),
    FEATURE("feature", "নতুন ফিচার চাই", "Feature Request"),
    UPDATE("update", "আপডেট পরামর্শ", "Update Suggestion"),
    OTHER("other", "মতামত ও অন্যান্য", "General Feedback")
}

enum class FeedbackRoute {
    PLAY_STORE,
    PRIVATE_EMAIL
}

data class FeedbackPromptState(
    val firstLaunchMs: Long,
    val launchCount: Int,
    val lastPromptShownMs: Long,
    val lastFeedbackSentMs: Long,
    val hasRatedOnPlayStore: Boolean
)

/**
 * Production-ready smart periodic feedback & conditional rating controller:
 * - Waits 2+ days & 3+ sessions before first gentle prompt (never nags on day 1).
 * - Occasionally checks in afterwards (every 3 days if deferred, 14 days after feedback,
 *   21 days after Play Store rating) to capture bugs, update wishes, or feature ideas.
 * - Never gates reviews: the Play Store option is offered for every star value, and a private
 *   bug/feature email channel (iqrauserhelp@gmail.com) is always available.
 */
object FeedbackAndRatingService {

    private const val PREFS_NAME = "deenlipi_feedback_rating_prefs"
    private const val KEY_FIRST_LAUNCH_MS = "first_launch_ms"
    private const val KEY_LAUNCH_COUNT = "launch_count"
    private const val KEY_LAST_PROMPT_MS = "last_prompt_shown_ms"
    private const val KEY_LAST_FEEDBACK_MS = "last_feedback_sent_ms"
    private const val KEY_HAS_RATED_PLAYSTORE = "has_rated_playstore"

    const val ONE_DAY_MS: Long = 24L * 60L * 60L * 1000L
    const val INITIAL_WAIT_MS: Long = 2L * ONE_DAY_MS       // After 2-3 days of real use
    const val MIN_LAUNCHES_BEFORE_PROMPT: Int = 3
    const val DEFER_COOLDOWN_MS: Long = 3L * ONE_DAY_MS     // Every ~3 days if skipped
    const val FEEDBACK_COOLDOWN_MS: Long = 14L * ONE_DAY_MS // After user sends feedback
    const val RATED_COOLDOWN_MS: Long = 21L * ONE_DAY_MS    // Occasional check-in after Play Store rating

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun recordAppLaunch(context: Context, nowMillis: Long = System.currentTimeMillis()): FeedbackPromptState {
        val p = prefs(context)
        val first = p.getLong(KEY_FIRST_LAUNCH_MS, 0L).let { if (it <= 0L) nowMillis else it }
        val launches = p.getInt(KEY_LAUNCH_COUNT, 0) + 1
        p.edit()
            .putLong(KEY_FIRST_LAUNCH_MS, first)
            .putInt(KEY_LAUNCH_COUNT, launches)
            .apply()
        return getState(context)
    }

    fun getState(context: Context): FeedbackPromptState {
        val p = prefs(context)
        return FeedbackPromptState(
            firstLaunchMs = p.getLong(KEY_FIRST_LAUNCH_MS, 0L),
            launchCount = p.getInt(KEY_LAUNCH_COUNT, 0),
            lastPromptShownMs = p.getLong(KEY_LAST_PROMPT_MS, 0L),
            lastFeedbackSentMs = p.getLong(KEY_LAST_FEEDBACK_MS, 0L),
            hasRatedOnPlayStore = p.getBoolean(KEY_HAS_RATED_PLAYSTORE, false)
        )
    }

    /**
     * Pure testable scheduling decision for periodic feedback & rating check-in.
     */
    fun shouldShowPeriodicPrompt(
        state: FeedbackPromptState,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (state.firstLaunchMs <= 0L) return false
        if (state.launchCount < MIN_LAUNCHES_BEFORE_PROMPT) return false
        val ageSinceInstall = nowMillis - state.firstLaunchMs
        if (ageSinceInstall < INITIAL_WAIT_MS) return false

        val lastInteractionMs = maxOf(state.lastPromptShownMs, state.lastFeedbackSentMs)
        if (lastInteractionMs <= 0L) {
            return true
        }
        val elapsedSinceLast = nowMillis - lastInteractionMs
        val requiredCooldown = when {
            state.hasRatedOnPlayStore -> RATED_COOLDOWN_MS
            state.lastFeedbackSentMs >= state.lastPromptShownMs && state.lastFeedbackSentMs > 0L -> FEEDBACK_COOLDOWN_MS
            else -> DEFER_COOLDOWN_MS
        }
        return elapsedSinceLast >= requiredCooldown
    }

    fun shouldShowPeriodicPrompt(context: Context, nowMillis: Long = System.currentTimeMillis()): Boolean {
        return shouldShowPeriodicPrompt(getState(context), nowMillis)
    }

    fun markPromptShown(context: Context, nowMillis: Long = System.currentTimeMillis()) {
        prefs(context).edit().putLong(KEY_LAST_PROMPT_MS, nowMillis).apply()
    }

    fun markPlayStoreRatingOpened(context: Context, nowMillis: Long = System.currentTimeMillis()) {
        prefs(context).edit()
            .putBoolean(KEY_HAS_RATED_PLAYSTORE, true)
            .putLong(KEY_LAST_PROMPT_MS, nowMillis)
            .apply()
    }

    fun markPrivateFeedbackSubmitted(context: Context, nowMillis: Long = System.currentTimeMillis()) {
        prefs(context).edit()
            .putLong(KEY_LAST_FEEDBACK_MS, nowMillis)
            .putLong(KEY_LAST_PROMPT_MS, nowMillis)
            .apply()
    }

    /**
     * Suggests which card to show first (Google Play policy compliant - no review gating):
     * - 4-5 stars -> Play Store card first
     * - 1-3 stars -> private feedback form first
     * The Play Store rating option stays visible for every star value in the UI.
     */
    fun determineRoutingOutcome(ratingStars: Int): FeedbackRoute {
        return if (ratingStars >= 4) FeedbackRoute.PLAY_STORE else FeedbackRoute.PRIVATE_EMAIL
    }

    fun buildFeedbackEmailSubject(category: FeedbackCategory, ratingStars: Int): String {
        val ratingPart = if (ratingStars in 1..5) " [${ratingStars}/5★]" else ""
        return "Deenlipi v${AppConfig.APP_VERSION} - ${category.emailTag}$ratingPart"
    }

    fun buildFeedbackEmailBody(
        category: FeedbackCategory,
        ratingStars: Int,
        message: String,
        deviceLabel: String = "${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})"
    ): String {
        val cleanMsg = message.trim()
        val starLine = if (ratingStars in 1..5) "রেটিং: $ratingStars / 5" else "রেটিং: সরাসরি মতামত"
        return buildString {
            appendLine("আসসালামু আলাইকুম,")
            appendLine()
            appendLine("ক্যাটাগরি: ${category.labelBn} (${category.emailTag})")
            appendLine(starLine)
            appendLine()
            appendLine("বিস্তারিত মতামত / সমস্যা / ফিচারের অনুরোধ:")
            appendLine(cleanMsg)
            appendLine()
            appendLine("---")
            appendLine("অ্যাপ: ${AppConfig.APP_NAME} v${AppConfig.APP_VERSION}")
            appendLine("ডিভাইস: $deviceLabel")
        }
    }

    fun buildFeedbackMailtoUri(
        category: FeedbackCategory,
        ratingStars: Int,
        message: String
    ): Uri {
        val subject = buildFeedbackEmailSubject(category, ratingStars)
        val body = buildFeedbackEmailBody(category, ratingStars, message)
        val encodedSubject = Uri.encode(subject)
        val encodedBody = Uri.encode(body)
        return Uri.parse("mailto:${AppConfig.SUPPORT_EMAIL}?subject=$encodedSubject&body=$encodedBody")
    }

    fun openPlayStoreForRating(context: Context): Boolean {
        markPlayStoreRatingOpened(context)
        val openedMarket = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.PLAY_STORE_MARKET_URI)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
        if (openedMarket) return true

        return runCatching {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.PLAY_STORE_WEB_URL)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webIntent)
            true
        }.getOrDefault(false)
    }

    /**
     * Launches user's mail client prefilled to [AppConfig.SUPPORT_EMAIL].
     * Returns true if email app opened, or false if copied to clipboard as fallback.
     */
    fun sendPrivateFeedbackEmail(
        context: Context,
        category: FeedbackCategory,
        ratingStars: Int,
        message: String
    ): Boolean {
        markPrivateFeedbackSubmitted(context)
        val mailtoUri = buildFeedbackMailtoUri(category, ratingStars, message)
        val launched = runCatching {
            val emailIntent = Intent(Intent.ACTION_SENDTO, mailtoUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(emailIntent)
            true
        }.getOrDefault(false)
        if (launched) return true

        // Fallback: copy formatted feedback & support email to clipboard
        runCatching {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val fallbackText = "ইমেইল: ${AppConfig.SUPPORT_EMAIL}\n\n" +
                buildFeedbackEmailBody(category, ratingStars, message)
            cm?.setPrimaryClip(ClipData.newPlainText("Deenlipi Feedback", fallbackText))
        }
        return false
    }

    fun resetForTest(context: Context) {
        prefs(context).edit().clear().commit()
    }
}
