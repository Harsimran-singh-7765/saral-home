# Saral Home

A lightweight, **100% offline, ad-free** Android launcher built in **Kotlin** with **Jetpack Compose**, designed specifically for elderly users.

## Features

- **Single, non-scrollable home screen**: No swipe gestures, no automatic app drawer, and long-press actions disabled so nothing moves accidentally.
- **High-contrast, zero-clutter UI**: Solid dark background, oversized clock & date, extra-large battery percentage readout with charging indicator, and huge solid colored buttons.
- **2×2 grid of 4 huge buttons**: Each slot can be configured as:
  - **An App** (Phone, WhatsApp, YouTube, Camera, or any installed app)
  - **A Single Speed-Dial Contact** (photo or bold initial + name — **one tap calls directly**)
  - **Fast Dials List** (up to 5 pinned family contacts inside one big card — **one tap calls directly**)
- **4-digit PIN-protected Family Settings**: Default PIN is `1234` (salted SHA-256 hash stored locally). Change it inside Settings.
  - Edit any of the 4 buttons
  - Pick contacts straight from the phone's Contact Picker (photos are copied locally for offline speed)
  - Open the full searchable list of all installed apps
  - Set Saral Home as the default Home Launcher
- **Completely offline**: Zero `INTERNET` permission, zero ads, zero analytics, zero telemetry.
- **One-time setup tip**: Guides family through enabling Android **Private DNS** (`dns.adguard-dns.com`) for ad blocking and **App Pinning / Screen Pinning** to prevent accidental exits.

## Permissions Used

| Permission | Why |
|---|---|
| `CALL_PHONE` | Only so tapping a speed-dial contact places the call immediately (falls back to opening the dialer keypad if not granted). |
| `<queries>` (Launcher apps) | Lets family pick apps to pin and access the full app list inside PIN-protected Settings. |

No `INTERNET`, no `READ_CONTACTS`, no location, no storage permissions required.

## How to Install & Try on Your Phone

### Option 1: Download the ready-made APK from GitHub Actions (No Android Studio needed!)
1. Open this repo on GitHub → go to the **Actions** tab.
2. Click the latest green **Build Saral Home APK** workflow run.
3. Scroll to **Artifacts** and download **`SaralHome-debug-apk`**.
4. Unzip it on your phone (or computer and transfer `SaralHome-debug.apk` via USB/WhatsApp/Drive).
5. Tap `SaralHome-debug.apk` → allow **Install unknown apps** if prompted → tap **Install**.
6. Open **Saral Home** from your app drawer to test safely first!
7. When happy with it, tap **Settings** (top-left) → enter PIN **`1234`** → tap **Set as Default Home Screen**.

### Option 2: Run directly from Android Studio (USB cable)
1. Enable **Developer options** & **USB debugging** on your phone.
2. Open this folder in **Android Studio** and let Gradle sync.
3. Connect your phone via USB and click **Run ▶**.

### How to Switch Back to Your Normal Home Screen
- Go to **Android Settings → Apps → Default apps → Home app** and choose your original launcher (or uninstall Saral Home).
