package com.saralhome.launcher

import android.Manifest
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.saralhome.launcher.data.LauncherPrefs
import com.saralhome.launcher.ui.HomeScreen
import com.saralhome.launcher.ui.PinDialog
import com.saralhome.launcher.ui.SettingsScreen
import com.saralhome.launcher.ui.SetupTipDialog
import com.saralhome.launcher.ui.theme.BgDark
import com.saralhome.launcher.ui.theme.SaralHomeTheme
import com.saralhome.launcher.util.AppHelper
import com.saralhome.launcher.util.ContactHelper

class MainActivity : ComponentActivity() {

    private lateinit var prefs: LauncherPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = LauncherPrefs(this)

        val darkBar = BgDark.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(darkBar),
            navigationBarStyle = SystemBarStyle.dark(darkBar)
        )

        setContent {
            SaralHomeTheme {
                val context = LocalContext.current
                val lifecycleOwner = LocalLifecycleOwner.current

                var config by remember { mutableStateOf(prefs.loadConfig()) }
                var showPinDialog by remember { mutableStateOf(false) }
                var showSettings by remember { mutableStateOf(false) }
                var showSetupTip by remember { mutableStateOf(!config.setupTipShown) }
                var hasCallPermission by remember { mutableStateOf(ContactHelper.hasCallPermission(context)) }
                var isDefaultLauncher by remember { mutableStateOf(AppHelper.isDefaultLauncher(context)) }

                // Keep permission/default launcher flags fresh whenever returning to the app
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            hasCallPermission = ContactHelper.hasCallPermission(context)
                            isDefaultLauncher = AppHelper.isDefaultLauncher(context)
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                val callPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    hasCallPermission = granted
                    Toast.makeText(
                        context,
                        if (granted) "Direct calling enabled!" else "You can still dial with confirmation.",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                val defaultRoleLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) {
                    isDefaultLauncher = AppHelper.isDefaultLauncher(context)
                }

                fun requestDefaultLauncher() {
                    val roleIntent = AppHelper.createDefaultLauncherRequestIntent(context)
                    if (roleIntent != null) {
                        defaultRoleLauncher.launch(roleIntent)
                    } else {
                        AppHelper.openHomeSettings(context)
                    }
                }

                // Back button on the Home screen does nothing (standard launcher safety)
                BackHandler(enabled = true) {
                    if (showSettings) {
                        showSettings = false
                    } else if (showPinDialog) {
                        showPinDialog = false
                    }
                }

                if (showSettings) {
                    SettingsScreen(
                        slots = config.slots,
                        fastDials = config.fastDials,
                        hasCallPermission = hasCallPermission,
                        isDefaultLauncher = isDefaultLauncher,
                        onBack = { showSettings = false },
                        onUpdateSlot = { updatedSlot ->
                            val newSlots = config.slots.map {
                                if (it.index == updatedSlot.index) updatedSlot else it
                            }.sortedBy { it.index }
                            prefs.saveSlots(newSlots)
                            config = config.copy(slots = newSlots)
                        },
                        onUpdateFastDials = { newList ->
                            prefs.saveFastDials(newList)
                            config = config.copy(fastDials = newList)
                        },
                        onRequestCallPermission = {
                            callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                        },
                        onRequestDefaultLauncher = { requestDefaultLauncher() },
                        onChangePin = { newPin -> prefs.setPin(newPin) },
                        onShowSetupTip = { showSetupTip = true }
                    )
                } else {
                    HomeScreen(
                        slots = config.slots,
                        fastDials = config.fastDials,
                        onSettingsClick = { showPinDialog = true },
                        onLaunchApp = { slot ->
                            AppHelper.launchApp(context, slot.packageName, slot.builtInIcon)
                        },
                        onCallNumber = { number ->
                            ContactHelper.callNumber(context, number)
                        }
                    )
                }

                if (showPinDialog) {
                    PinDialog(
                        verifyPin = { prefs.verifyPin(it) },
                        onSuccess = {
                            showPinDialog = false
                            showSettings = true
                        },
                        onDismiss = { showPinDialog = false }
                    )
                }

                if (showSetupTip) {
                    SetupTipDialog(
                        onRequestDefaultLauncher = { requestDefaultLauncher() },
                        onDismiss = {
                            prefs.markSetupTipShown()
                            config = config.copy(setupTipShown = true)
                            showSetupTip = false
                        }
                    )
                }
            }
        }
    }
}
