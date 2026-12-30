package com.saralhome.launcher.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.saralhome.launcher.ui.theme.AccentGreen
import com.saralhome.launcher.ui.theme.AccentRed
import com.saralhome.launcher.ui.theme.BorderSubtle
import com.saralhome.launcher.ui.theme.SurfaceDark
import com.saralhome.launcher.ui.theme.SurfaceElevated
import com.saralhome.launcher.ui.theme.TextMuted
import com.saralhome.launcher.ui.theme.TextPrimary
import com.saralhome.launcher.ui.theme.TextSecondary
import com.saralhome.launcher.util.VoiceGuide

@Composable
fun PinDialog(
    title: String = "Family Settings PIN",
    subtitle: String = "Enter 4-digit PIN (default: 1234)",
    verifyPin: (String) -> Boolean,
    onSuccess: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var entered by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        VoiceGuide.speak(context, "Family Settings. Enter your 4 digit PIN.")
    }

    fun handleDigit(digit: String) {
        if (entered.length >= 4) return
        errorMessage = ""
        val next = entered + digit
        entered = next
        if (next.length == 4) {
            if (verifyPin(next)) {
                VoiceGuide.speak(context, "PIN correct.")
                onSuccess(next)
            } else {
                errorMessage = "Wrong PIN. Please try again."
                entered = ""
                VoiceGuide.speak(context, "Wrong PIN. Please try again.")
            }
        } else {
            VoiceGuide.speak(context, "$digit. ${next.length} of 4 digits entered.")
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = SurfaceDark,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    color = TextMuted,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 4 PIN dots
                Row(
                    modifier = Modifier.clearAndSetSemantics {
                        contentDescription = "${entered.length} of 4 PIN digits entered"
                    },
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { index ->
                        val filled = index < entered.length
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(if (filled) AccentGreen else Color.Transparent)
                                .border(
                                    width = 2.dp,
                                    color = when {
                                        errorMessage.isNotEmpty() -> AccentRed
                                        filled -> AccentGreen
                                        else -> TextMuted
                                    },
                                    shape = CircleShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(modifier = Modifier.height(20.dp), contentAlignment = Alignment.Center) {
                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = AccentRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.semantics {
                                liveRegion = LiveRegionMode.Assertive
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("CANCEL", "0", "DEL")
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            row.forEach { key ->
                                val keyDescription = when (key) {
                                    "CANCEL" -> "Cancel"
                                    "DEL" -> "Delete last digit"
                                    else -> key
                                }
                                Surface(
                                    color = if (key.length == 1) SurfaceElevated else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp),
                                    border = if (key.length == 1) BorderStroke(1.dp, BorderSubtle) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(58.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .semantics(mergeDescendants = true) {
                                            contentDescription = keyDescription
                                        }
                                        .clickable(role = Role.Button) {
                                            when (key) {
                                                "CANCEL" -> {
                                                    VoiceGuide.speak(context, "Cancelled.")
                                                    onDismiss()
                                                }
                                                "DEL" -> if (entered.isNotEmpty()) {
                                                    entered = entered.dropLast(1)
                                                    errorMessage = ""
                                                    VoiceGuide.speak(context, "Deleted.")
                                                }
                                                else -> handleDigit(key)
                                            }
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = key,
                                            color = if (key.length == 1) TextPrimary else TextSecondary,
                                            fontSize = if (key.length == 1) 24.sp else 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
