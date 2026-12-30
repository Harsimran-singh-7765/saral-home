package com.saralhome.launcher.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saralhome.launcher.R
import com.saralhome.launcher.data.BuiltInIcon
import com.saralhome.launcher.data.FastDialContact
import com.saralhome.launcher.data.TileSlot
import com.saralhome.launcher.data.TileType
import com.saralhome.launcher.ui.theme.AccentAmber
import com.saralhome.launcher.ui.theme.AccentGreen
import com.saralhome.launcher.ui.theme.AccentRed
import com.saralhome.launcher.ui.theme.BgDark
import com.saralhome.launcher.ui.theme.BorderSubtle
import com.saralhome.launcher.ui.theme.SurfaceDark
import com.saralhome.launcher.ui.theme.SurfaceElevated
import com.saralhome.launcher.ui.theme.TextMuted
import com.saralhome.launcher.ui.theme.TextPrimary
import com.saralhome.launcher.ui.theme.TextSecondary
import com.saralhome.launcher.util.AppHelper
import com.saralhome.launcher.util.BatteryInfo
import com.saralhome.launcher.util.ClockInfo
import com.saralhome.launcher.util.ContactHelper
import com.saralhome.launcher.util.rememberBatteryInfo
import com.saralhome.launcher.util.rememberClockInfo

@Composable
fun HomeScreen(
    slots: List<TileSlot>,
    fastDials: List<FastDialContact>,
    onSettingsClick: () -> Unit,
    onLaunchApp: (TileSlot) -> Unit,
    onCallNumber: (String) -> Unit
) {
    val clock = rememberClockInfo().value
    val battery = rememberBatteryInfo().value

    val safeSlots = remember(slots) {
        if (slots.size >= 4) slots.take(4) else slots
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        // Subtle Settings button in top-left corner (PIN-protected)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onSettingsClick)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_settings),
                        contentDescription = "Settings",
                        tint = TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Settings",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Oversized Clock + Extra-Large Battery Readout
        ClockAndBatteryHeader(clock = clock, battery = battery)

        Spacer(modifier = Modifier.height(16.dp))

        // Simple Divider with Brand Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = BorderSubtle, thickness = 1.dp)
            Text(
                text = "SARAL HOME",
                color = TextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = BorderSubtle, thickness = 1.dp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Non-scrollable 2x2 grid of four huge tiles
        if (safeSlots.size >= 4) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    HomeTile(
                        slot = safeSlots[0],
                        fastDials = fastDials,
                        onLaunchApp = onLaunchApp,
                        onCallNumber = onCallNumber,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    HomeTile(
                        slot = safeSlots[1],
                        fastDials = fastDials,
                        onLaunchApp = onLaunchApp,
                        onCallNumber = onCallNumber,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    HomeTile(
                        slot = safeSlots[2],
                        fastDials = fastDials,
                        onLaunchApp = onLaunchApp,
                        onCallNumber = onCallNumber,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    HomeTile(
                        slot = safeSlots[3],
                        fastDials = fastDials,
                        onLaunchApp = onLaunchApp,
                        onCallNumber = onCallNumber,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun ClockAndBatteryHeader(
    clock: ClockInfo,
    battery: BatteryInfo
) {
    val batteryColor = when {
        battery.isCharging -> AccentGreen
        battery.percent <= 15 -> AccentRed
        battery.percent <= 30 -> AccentAmber
        else -> AccentGreen
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = clock.timeText,
                    style = TextStyle(
                        color = TextPrimary,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                        lineHeight = 56.sp
                    ),
                    maxLines = 1
                )
                if (clock.amPmText.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = clock.amPmText,
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = clock.dateText,
                color = TextSecondary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Simple solid high-contrast battery indicator
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .height(34.dp)
                        .border(2.dp, TextSecondary, RoundedCornerShape(7.dp))
                        .padding(4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val fillFraction = (battery.percent / 100f).coerceIn(0.06f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fillFraction)
                            .clip(RoundedCornerShape(4.dp))
                            .background(batteryColor)
                    )
                    if (battery.isCharging) {
                        Icon(
                            painter = painterResource(R.drawable.ic_bolt),
                            contentDescription = "Charging",
                            tint = Color.Black,
                            modifier = Modifier
                                .size(18.dp)
                                .align(Alignment.Center)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .padding(start = 2.dp)
                        .width(4.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(topEnd = 3.dp, bottomEnd = 3.dp))
                        .background(TextSecondary)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${battery.percent}%",
                style = TextStyle(
                    color = if (battery.percent <= 15 && !battery.isCharging) AccentRed else TextPrimary,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                    lineHeight = 38.sp
                )
            )
            Text(
                text = if (battery.isCharging) "CHARGING" else "BATTERY",
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun HomeTile(
    slot: TileSlot,
    fastDials: List<FastDialContact>,
    onLaunchApp: (TileSlot) -> Unit,
    onCallNumber: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    when (slot.type) {
        TileType.APP -> AppTile(
            slot = slot,
            onClick = { onLaunchApp(slot) },
            modifier = modifier
        )
        TileType.CONTACT -> SingleContactTile(
            slot = slot,
            onClick = { onCallNumber(slot.phoneNumber) },
            modifier = modifier
        )
        TileType.FAST_DIALS -> FastDialsTile(
            slot = slot,
            contacts = fastDials,
            onCallNumber = onCallNumber,
            modifier = modifier
        )
    }
}

@Composable
private fun AppTile(
    slot: TileSlot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bgColor = Color(slot.colorPreset.background)
    val borderColor = Color(slot.colorPreset.border)

    val vectorRes = when (slot.builtInIcon) {
        BuiltInIcon.PHONE -> R.drawable.ic_phone
        BuiltInIcon.CHAT -> R.drawable.ic_chat
        BuiltInIcon.CAMERA -> R.drawable.ic_camera
        BuiltInIcon.VIDEO -> R.drawable.ic_video
        BuiltInIcon.PERSON -> R.drawable.ic_person
        BuiltInIcon.APPS -> R.drawable.ic_apps
        BuiltInIcon.AUTO -> null
    }

    val appBitmap = remember(slot.packageName, vectorRes) {
        if (vectorRes == null && slot.packageName.isNotBlank()) {
            AppHelper.getAppIcon(context, slot.packageName)
        } else {
            null
        }
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, borderColor),
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (vectorRes != null) {
                Icon(
                    painter = painterResource(vectorRes),
                    contentDescription = slot.label,
                    tint = Color.White,
                    modifier = Modifier.size(72.dp)
                )
            } else if (appBitmap != null) {
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = appBitmap,
                        contentDescription = slot.label,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_apps),
                    contentDescription = slot.label,
                    tint = Color.White,
                    modifier = Modifier.size(72.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = slot.label.uppercase(),
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 25.sp,
                overflow = TextOverflow.Ellipsis
            )

            if (slot.subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = slot.subtitle,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SingleContactTile(
    slot: TileSlot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = Color(slot.colorPreset.background)
    val borderColor = Color(slot.colorPreset.border)
    val photoBitmap = remember(slot.photoPath) {
        ContactHelper.loadSavedPhoto(slot.photoPath)
    }
    val initial = remember(slot.label) {
        slot.label.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, borderColor),
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f))
                    .border(3.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (photoBitmap != null) {
                    Image(
                        bitmap = photoBitmap,
                        contentDescription = slot.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = initial,
                        color = Color.White,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = slot.label.uppercase(),
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 25.sp,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_phone),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (slot.subtitle.isNotBlank()) slot.subtitle else "TAP TO CALL",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FastDialsTile(
    slot: TileSlot,
    contacts: List<FastDialContact>,
    onCallNumber: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = Color(slot.colorPreset.background)
    val borderColor = Color(slot.colorPreset.border)

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, borderColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 11.dp, vertical = 12.dp)
        ) {
            Text(
                text = if (slot.label.isNotBlank()) slot.label.uppercase() else "FAST DIALS",
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (contacts.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_phone),
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No contacts yet",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add in Settings",
                        color = TextMuted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    contacts.take(5).forEachIndexed { index, contact ->
                        FastDialRow(
                            position = index + 1,
                            contact = contact,
                            onClick = { onCallNumber(contact.phoneNumber) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FastDialRow(
    position: Int,
    contact: FastDialContact,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val photoBitmap = remember(contact.photoPath) {
        ContactHelper.loadSavedPhoto(contact.photoPath)
    }
    val initial = remember(contact.name) {
        contact.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: position.toString()
    }

    Surface(
        color = SurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(AccentGreen.copy(alpha = 0.25f))
                    .border(1.dp, AccentGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (photoBitmap != null) {
                    Image(
                        bitmap = photoBitmap,
                        contentDescription = contact.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = initial,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = contact.name,
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                painter = painterResource(R.drawable.ic_phone),
                contentDescription = "Call ${contact.name}",
                tint = AccentGreen,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
