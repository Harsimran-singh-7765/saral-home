package com.saralhome.launcher.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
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
        val slots = loadSlots()
        val fastDials = loadFastDials()
        val setupTipShown = prefs.getBoolean(KEY_SETUP_TIP_SHOWN, false)
        return LauncherConfig(
            slots = slots,
            fastDials = fastDials,
            setupTipShown = setupTipShown
        )
    }

    fun saveSlots(slots: List<TileSlot>) {
        val array = JSONArray()
        slots.take(4).forEach { slot ->
            val obj = JSONObject().apply {
                put("index", slot.index)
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
        prefs.edit().putString(KEY_SLOTS, array.toString()).apply()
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

    private fun loadSlots(): List<TileSlot> {
        val raw = prefs.getString(KEY_SLOTS, null)
        if (raw.isNullOrBlank()) {
            val defaults = createDefaultSlots()
            saveSlots(defaults)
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
            if (parsed.size == 4) parsed.sortedBy { it.index } else createDefaultSlots()
        } catch (_: Exception) {
            createDefaultSlots()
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

    private fun createDefaultSlots(): List<TileSlot> {
        val pm = appContext.packageManager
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

        val whatsappPkg = firstInstalledPackage(
            pm,
            listOf("com.whatsapp", "com.whatsapp.w4b")
        )
        val youtubePkg = firstInstalledPackage(
            pm,
            listOf("com.google.android.youtube")
        )
        val messagesPkg = firstInstalledPackage(
            pm,
            listOf("com.google.android.apps.messaging", "com.samsung.android.messaging", "com.android.mms")
        )

        val slot3Pkg = whatsappPkg ?: messagesPkg ?: youtubePkg ?: ""
        val slot3Label = when {
            whatsappPkg != null -> "WHATSAPP"
            messagesPkg != null -> "MESSAGES"
            youtubePkg != null -> "YOUTUBE"
            else -> "MESSAGES"
        }
        val slot3Subtitle = when {
            whatsappPkg != null -> "Messages"
            messagesPkg != null -> "Texts"
            youtubePkg != null -> "Videos"
            else -> "Set in Settings"
        }
        val slot3Icon = if (youtubePkg != null && whatsappPkg == null && messagesPkg == null) {
            BuiltInIcon.VIDEO
        } else {
            BuiltInIcon.CHAT
        }
        val slot3Color = if (slot3Icon == BuiltInIcon.VIDEO) TileColorPreset.RED else TileColorPreset.GREEN

        val cameraPkg = resolveDefaultPackage(
            Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
        ) ?: firstInstalledPackage(
            pm,
            listOf(
                "com.google.android.GoogleCamera",
                "com.sec.android.app.camera",
                "com.android.camera2",
                "com.android.camera"
            )
        )

        return listOf(
            TileSlot(
                index = 0,
                type = TileType.APP,
                label = "PHONE",
                subtitle = "Recent",
                packageName = dialerPkg.orEmpty(),
                colorPreset = TileColorPreset.TEAL,
                builtInIcon = BuiltInIcon.PHONE
            ),
            TileSlot(
                index = 1,
                type = TileType.FAST_DIALS,
                label = "FAST DIALS",
                subtitle = "Tap to call",
                colorPreset = TileColorPreset.SLATE,
                builtInIcon = BuiltInIcon.PERSON
            ),
            TileSlot(
                index = 2,
                type = TileType.APP,
                label = slot3Label,
                subtitle = slot3Subtitle,
                packageName = slot3Pkg,
                colorPreset = slot3Color,
                builtInIcon = slot3Icon
            ),
            TileSlot(
                index = 3,
                type = TileType.APP,
                label = "CAMERA",
                subtitle = "Photos",
                packageName = cameraPkg.orEmpty(),
                colorPreset = TileColorPreset.BLUE,
                builtInIcon = BuiltInIcon.CAMERA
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
        private const val KEY_SLOTS = "tile_slots"
        private const val KEY_FAST_DIALS = "fast_dials"
        private const val KEY_SETUP_TIP_SHOWN = "setup_tip_shown"
        const val DEFAULT_PIN = "1234"
        const val MAX_FAST_DIALS = 5
    }
}
