package com.saralhome.launcher.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.saralhome.launcher.ui.theme.AccentGreen
import com.saralhome.launcher.ui.theme.BorderSubtle
import com.saralhome.launcher.ui.theme.SurfaceDark
import com.saralhome.launcher.ui.theme.SurfaceElevated
import com.saralhome.launcher.ui.theme.TextMuted
import com.saralhome.launcher.ui.theme.TextPrimary
import com.saralhome.launcher.ui.theme.TextSecondary
import com.saralhome.launcher.util.AppHelper

const val PRIVATE_DNS_HOST = "dns.adguard-dns.com"

@Composable
fun SetupTipDialog(
    onRequestDefaultLauncher: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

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
                .padding(horizontal = 18.dp)
                .heightIn(max = 680.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = "Welcome to Saral Home",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Quick one-time setup for family members. 100% offline — zero ads, zero tracking.",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                TipCard(
                    number = "1",
                    title = "Family Settings PIN",
                    body = "Tap the small Settings button in the top-left corner and enter default PIN 1234. Change it inside Settings so only family can edit buttons or open all apps."
                )

                Spacer(modifier = Modifier.height(12.dp))

                TipCard(
                    number = "2",
                    title = "Ad Blocking with Private DNS",
                    body = "For system-wide ad blocking in browsers & free apps:\nSettings → Network & internet → Private DNS → Private DNS provider hostname → enter:\n$PRIVATE_DNS_HOST"
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                AppHelper.copyToClipboard(context, "Private DNS", PRIVATE_DNS_HOST)
                            },
                            border = BorderStroke(1.dp, BorderSubtle)
                        ) {
                            Text("Copy DNS", color = TextPrimary, fontSize = 13.sp)
                        }
                        OutlinedButton(
                            onClick = { AppHelper.openNetworkSettings(context) },
                            border = BorderStroke(1.dp, BorderSubtle)
                        ) {
                            Text("Open Network", color = TextPrimary, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TipCard(
                    number = "3",
                    title = "App Pinning (Stop Accidental Exits)",
                    body = "Turn on App Pinning / Screen Pinning so your elder stays inside the chosen app:\nSettings → Security → App pinning (or Screen pinning) → turn ON."
                ) {
                    OutlinedButton(
                        onClick = { AppHelper.openSecuritySettings(context) },
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Text("Open Security", color = TextPrimary, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TipCard(
                    number = "4",
                    title = "Set as Default Home Screen",
                    body = "Make Saral Home open whenever the Home button is pressed. You can switch back anytime inside Android Settings → Apps → Default apps."
                ) {
                    OutlinedButton(
                        onClick = onRequestDefaultLauncher,
                        border = BorderStroke(1.dp, AccentGreen)
                    ) {
                        Text("Set Default Launcher", color = AccentGreen, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentGreen,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = "Got It — Start Saral Home",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TipCard(
    number: String,
    title: String,
    body: String,
    actions: (@Composable () -> Unit)? = null
) {
    Surface(
        color = SurfaceElevated,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "$number. $title",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = body,
                color = TextMuted,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
            if (actions != null) {
                Spacer(modifier = Modifier.height(10.dp))
                actions()
            }
        }
    }
}
