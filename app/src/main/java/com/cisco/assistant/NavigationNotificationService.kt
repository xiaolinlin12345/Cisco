package com.cisco.assistant

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Reads only navigation notifications posted by Amap.
 * Android requires the user to explicitly grant Notification Access in system settings.
 */
class NavigationNotificationService : NotificationListenerService() {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var lastSpoken = ""
    private var lastSpokenAt = 0L

    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) tts?.language = Locale.SIMPLIFIED_CHINESE
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != AMAP_PACKAGE) return
        val n = sbn.notification ?: return
        val extras = n.extras ?: return
        val parts = listOf(
            extras.getCharSequence(Notification.EXTRA_TITLE),
            extras.getCharSequence(Notification.EXTRA_TEXT),
            extras.getCharSequence(Notification.EXTRA_BIG_TEXT),
            extras.getCharSequence(Notification.EXTRA_SUB_TEXT)
        ).mapNotNull { it?.toString()?.trim()?.takeIf(String::isNotBlank) }.distinct()
        val message = parts.joinToString("，")
            .replace(Regex("\\s+"), " ")
            .take(180)
        if (message.isBlank()) return

        val now = System.currentTimeMillis()
        if (message == lastSpoken && now - lastSpokenAt < DUPLICATE_WINDOW_MS) return
        // Ignore generic, non-navigation Amap notifications.
        if (!NAVIGATION_HINT.containsMatchIn(message)) return

        lastSpoken = message
        lastSpokenAt = now
        if (ready) tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "amap-$now")
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }

    companion object {
        private const val AMAP_PACKAGE = "com.autonavi.minimap"
        private const val DUPLICATE_WINDOW_MS = 12_000L
        private val NAVIGATION_HINT = Regex(
            "(导航|前方|米后|公里后|左转|右转|直行|掉头|到达|偏航|重新规划|路线|出口|保持)",
            RegexOption.IGNORE_CASE
        )
    }
}
