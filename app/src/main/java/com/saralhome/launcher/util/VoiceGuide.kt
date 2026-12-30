package com.saralhome.launcher.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.view.accessibility.AccessibilityManager
import com.saralhome.launcher.data.LauncherPrefs
import java.util.Locale

/**
 * In-app "Voice Guide" used by Saral Home itself.
 *
 * Android does not let a regular app toggle the system TalkBack service from code, so Saral Home
 * ships its own screen reader: it uses the phone's built-in offline TextToSpeech engine to read
 * screens, buttons, fast dials and PIN keys aloud whenever the user switches Voice Guide
 * on from the Home screen or Family Settings.
 *
 * All speech is skipped automatically when the real system screen reader (TalkBack) is active, so
 * the two never talk over each other. No internet permission is needed: only locally installed TTS
 * voices are used.
 */
object VoiceGuide {

    private var tts: TextToSpeech? = null
    private var initStatus: Int? = null
    private var ready: Boolean = false
    private var pendingText: String? = null

    /** Speaks [text] only when Voice Guide is enabled and system TalkBack is off. */
    fun speak(context: Context, text: String) {
        val appContext = context.applicationContext
        if (!LauncherPrefs(appContext).isVoiceGuideEnabled()) return
        speakForce(appContext, text)
    }

    /**
     * Speaks [text] even if the Voice Guide setting is being switched off right now (used for the
     * "Voice guide off" confirmation).
     */
    fun speakForce(context: Context, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val appContext = context.applicationContext
        if (isSystemScreenReaderActive(appContext)) return

        ensureInit(appContext)
        val engine = tts
        if (ready && engine != null) {
            engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "saral_${System.nanoTime()}")
        } else if (ready) {
            return
        } else {
            pendingText = clean
        }
    }

    /** Stops any speech currently in progress (for example when Voice Guide is turned off). */
    fun stop() {
        tts?.stop()
        pendingText = null
    }

    /** Stops speech and releases the TextToSpeech engine. */
    fun shutdown() {
        pendingText = null
        ready = false
        initStatus = null
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    /** True when Android's TalkBack (or another touch-exploration screen reader) is running. */
    fun isSystemScreenReaderActive(context: Context): Boolean {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
            ?: return false
        return am.isEnabled && am.isTouchExplorationEnabled
    }

    private fun ensureInit(context: Context) {
        if (tts != null) return
        val appContext = context.applicationContext
        tts = TextToSpeech(appContext) { status ->
            initStatus = status
            val engine = tts
            if (engine != null) configure(engine, status)
        }
        // Some TTS engines call onInit synchronously, before the constructor returns.
        val engine = tts
        val status = initStatus
        if (engine != null && status != null) configure(engine, status)
    }

    private fun configure(engine: TextToSpeech, status: Int) {
        if (ready) return
        if (status == TextToSpeech.SUCCESS) {
            val languageResult = engine.setLanguage(Locale.US)
            if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
                languageResult == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                engine.setLanguage(Locale.getDefault())
            }
            engine.setSpeechRate(0.92f)
            ready = true
            val queued = pendingText
            pendingText = null
            if (!queued.isNullOrBlank()) {
                engine.speak(queued, TextToSpeech.QUEUE_FLUSH, null, "saral_pending")
            }
        } else {
            ready = false
            pendingText = null
        }
    }
}
