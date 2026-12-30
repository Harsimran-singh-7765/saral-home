package com.saralhome.launcher.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.saralhome.launcher.util.PinHasher
import org.json.JSONArray
import org.json.JSONObject

class LauncherPrefs(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    init {
        if (!prefs.contains(KEY_PIN_HASH)) {
            prefs.edit().putString(KEY_PIN_HASH, PinHasher.hash(DEFAULT_PIN)).apply()
        }
    }

    fun verifyPin(pin: String): Boolean {
        val stored = prefs.getString(KEY_PIN_HASH, null) ?: return false
        return PinHasher.verify(pin, stored)
    }

    fun setPin(newPin: String) {
        prefs.edit().putString(KEY_PIN_HASH, PinHasher.hash(newPin)).apply()
    }

    fun loadConfig(): LauncherConfig {
        return LauncherConfig(
            bottomSlots = loadBottomSlots(),
            fastDials = loadFastDials(),
            setupTipShown = prefs.getBoolean(KEY_SETUP_TIP_SHOWN, false),
            autoReturnAfterCall = prefs.getBoolean(KEY_AUTO_RETURN_AFTER_CALL, true),
            voiceGuideEnabled = isVoiceGuideEnabled()
        )
    }

    fun saveBottomSlots(slots: List<TileSlot>) {
        val array = JSONArray()
        slots.take(BOTTOM_SLOT_COUNT).forEachIndexed { idx, slot ->
            val obj = JSONObject().apply {
                put("index", idx)
                put("type", slot.type.name)
                put("label", slot.label)
                put("subtitle", slot.subtitle)
                put("packageName", slot.packageName)
                put("phoneNumber", slot.phoneNumber)
                put("photoPath", slot.photoPath)
                put("colorPreset", slot.colorPreset.name)
                put("builtInIcon", slot.builtInIcon.name)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_BOTTOM_SLOTS, array.toString()).apply()
    }

    fun saveFastDials(contacts: List<FastDialContact>) {
        val array = JSONArray()
        contacts.take(MAX_FAST_DIALS).forEach { contact ->
            val obj = JSONObject().apply {
                put("id", contact.id)
                put("name", contact.name)
                put("phoneNumber", contact.phoneNumber)
                put("photoPath", contact.photoPath)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_FAST_DIALS, array.toString()).apply()
    }

    fun markSetupTipShown() {
        prefs.edit().putBoolean(KEY_SETUP_TIP_SHOWN, true).apply()
    }

    fun isAutoReturnAfterCallEnabled(): Boolean =
        prefs.getBoolean(KEY_AUTO_RETURN_AFTER_CALL, true)

    fun setAutoReturnAfterCallEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_RETURN_AFTER_CALL, enabled).apply()
    }

    fun isVoiceGuideEnabled(): Boolean =
        prefs.getBoolean(KEY_VOICE_GUIDE_ENABLED, false)

    fun setVoiceGuideEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VOICE_GUIDE_ENABLED, enabled).apply()
    }

    fun markCallStartedFromSaral() {
        prefs.edit()
            .putLong(KEY_RETURN_DEADLINE_MS, System.currentTimeMillis() + RETURN_WINDOW_MS)
            .apply()
    }

    fun shouldReturnOnIdle(): Boolean {
        val deadline = prefs.getLong(KEY_RETURN_DEADLINE_MS, 0L)
        return deadline > System.currentTimeMillis()
    }

    fun setCallActive(active: Boolean) {
        prefs.edit().putBoolean(KEY_CALL_ACTIVE, active).apply()
    }

    fun wasCallActive(): Boolean = prefs.getBoolean(KEY_CALL_ACTIVE, false)

    fun setLastCallState(state: String) {
        prefs.edit().putString(KEY_LAST_CALL_STATE, state).apply()
    }

    fun getLastCallState(): String = prefs.getString(KEY_LAST_CALL_STATE, "").orEmpty()

    fun clearCallTracking() {
        prefs.edit()
            .putBoolean(KEY_CALL_ACTIVE, false)
            .putLong(KEY_RETURN_DEADLINE_MS, 0L)
            .apply()
    }

    private fun loadBottomSlots(): List<TileSlot> {
        val raw = prefs.getString(KEY_BOTTOM_SLOTS, null)
        if (raw.isNullOrBlank()) {
            val defaults = createDefaultBottomSlots()
            saveBottomSlots(defaults)
            return defaults
        }
        return try {
            val array = JSONArray(raw)
            val parsed = MutableList(array.length()) { i ->
                val obj = array.getJSONObject(i)
                TileSlot(
                    index = obj.optInt("index", i),
                    type = runCatching { TileType.valueOf(obj.optString("type")) }
                        .getOrDefault(TileType.APP),
                    label = obj.optString("label", "APP"),
                    subtitle = obj.optString("subtitle", ""),
                    packageName = obj.optString("packageName", ""),
                    phoneNumber = obj.optString("phoneNumber", ""),
                    photoPath = obj.optString("photoPath", ""),
                    colorPreset = TileColorPreset.fromName(obj.optString("colorPreset")),
                    builtInIcon = runCatching { BuiltInIcon.valueOf(obj.optString("builtInIcon")) }
                        .getOrDefault(BuiltInIcon.AUTO)
                )
            }
            if (parsed.size == BOTTOM_SLOT_COUNT) {
                parsed.sortedBy { it.index }
            } else {
                createDefaultBottomSlots()
            }
        } catch (_: Exception) {
            createDefaultBottomSlots()
        }
    }

    private fun loadFastDials(): List<FastDialContact> {
        val raw = prefs.getString(KEY_FAST_DIALS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            List(array.length()) { i ->
                val obj = array.getJSONObject(i)
                FastDialContact(
                    id = obj.optString("id", i.toString()),
                    name = obj.optString("name", "Contact"),
                    phoneNumber = obj.optString("phoneNumber", ""),
                    photoPath = obj.optString("photoPath", "")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun createDefaultBottomSlots(): List<TileSlot> {
        val pm = appContext.packageManager
        val whatsappPkg = firstInstalledPackage(
            pm,
            listOf("com.whatsapp", "com.whatsapp.w4b")
        )
        val messagesPkg = firstInstalledPackage(
            pm,
            listOf("com.google.android.apps.messaging", "com.samsung.android.messaging", "com.android.mms")
        )

        val leftPkg = whatsappPkg ?: messagesPkg.orEmpty()
        val leftLabel = if (whatsappPkg != null) "WHATSAPP" else "MESSAGES"
        val leftSubtitle = when {
            whatsappPkg != null -> "Messages"
            messagesPkg != null -> "Texts"
            else -> "Set in Settings"
        }

        val dialerPkg = resolveDefaultPackage(
            Intent(Intent.ACTION_DIAL, Uri.parse("tel:"))
        ) ?: firstInstalledPackage(
            pm,
            listOf(
                "com.google.android.dialer",
                "com.samsung.android.dialer",
                "com.android.dialer"
            )
        )

        return listOf(
            TileSlot(
                index = 0,
                type = TileType.APP,
                label = leftLabel,
                subtitle = leftSubtitle,
                packageName = leftPkg,
                colorPreset = TileColorPreset.GREEN,
                builtInIcon = BuiltInIcon.CHAT
            ),
            TileSlot(
                index = 1,
                type = TileType.APP,
                label = "PHONE",
                subtitle = "Recent",
                packageName = dialerPkg.orEmpty(),
                colorPreset = TileColorPreset.TEAL,
                builtInIcon = BuiltInIcon.PHONE
            )
        )
    }

    private fun resolveDefaultPackage(intent: Intent): String? {
        return try {
            val info = appContext.packageManager.resolveActivity(intent, 0)
            val pkg = info?.activityInfo?.packageName
            if (pkg.isNullOrBlank() || pkg == "android") null else pkg
        } catch (_: Exception) {
            null
        }
    }

    private fun firstInstalledPackage(
        pm: android.content.pm.PackageManager,
        candidates: List<String>
    ): String? {
        for (pkg in candidates) {
            if (pm.getLaunchIntentForPackage(pkg) != null) return pkg
        }
        return null
    }

    companion object {
        private const val PREFS_NAME = "saral_home_prefs"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_BOTTOM_SLOTS = "bottom_slots_v2"
        private const val KEY_FAST_DIALS = "fast_dials"
        private const val KEY_SETUP_TIP_SHOWN = "setup_tip_shown"
        private const val KEY_AUTO_RETURN_AFTER_CALL = "auto_return_after_call"
        private const val KEY_VOICE_GUIDE_ENABLED = "voice_guide_enabled"
        private const val KEY_CALL_ACTIVE = "call_active"
        private const val KEY_LAST_CALL_STATE = "last_call_state"
        private const val KEY_RETURN_DEADLINE_MS = "return_deadline_ms"
        private const val RETURN_WINDOW_MS = 3L * 60L * 60L * 1000L // 3 hours safety window
        const val DEFAULT_PIN = "1234"
        const val BOTTOM_SLOT_COUNT = 2
        const val MAX_FAST_DIALS = 5
    }
}
