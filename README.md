# Shield Remote

An Android remote for NVIDIA SHIELD / Android TV, over Wi-Fi. No ads, no tracking, no root, no ADB.

This is a personal fork of [souravkl11/android-tv-remote](https://github.com/souravkl11/android-tv-remote),
restyled to match **NVIDIA's own SHIELD TV remote app** and re-published under a new application id.
The protocol, pairing, discovery and key handling are the upstream implementation; the visual layer,
the app name and the package are not.

| Trackpad | D-pad | Apps | Settings | Schedule | Light |
| --- | --- | --- | --- | --- | --- |
| ![Trackpad mode, connected](docs/screens/01-trackpad.png) | ![D-pad mode, connected](docs/screens/02-dpad.png) | ![Apps drawer open](docs/screens/03-apps.png) | ![Settings sheet](docs/screens/04-settings.png) | ![Scheduled power-off in Settings](docs/screens/06-schedule.png) | ![Light theme D-pad](docs/screens/05-light.png) |

## Features

- **Android TV Remote Protocol v2** — Google's own TLS protocol, the one the Google TV app speaks.
  Standard on-screen PIN pairing; nothing to enable on the TV.
- **Network discovery** — TVs announce themselves over mDNS (`_androidtvremote2._tcp`). A manual
  **Connect by IP address** field covers static IPs and VLANs where mDNS does not cross.
- **Trackpad or D-pad** — a full-surface trackpad (swipe to move, tap to select, hold for a long
  press) or a circular D-pad, switched from the control in the middle bar. Long-press, key repeat
  and haptics work in both.
- **Navigation and transport rows** — back, home and menu above rewind, play/pause and forward.
- **Type on the TV** — text goes straight into TV search boxes and password fields, character by
  character, with backspace repeat.
- **Voice search** — 8 kHz PCM streamed to the TV.
- **App shortcuts** — one-tap launch for the apps installed on the TV, ordered and edited by hand,
  in a drawer behind the grid key so the main screen stays clean.
- **Volume** — mute from the top bar; volume up/down from the phone's hardware keys (on by default).
- **Quick Settings tile** — jump into the remote from the notification shade.
- **Themes** — dark, light, system, optional pure black for OLED, optional wallpaper colours.
- **Scheduled power-off** — pick a time in Settings → Schedule to send Power to the selected TV every day, even when the app is closed. The alarm is rescheduled after firing and after reboot; allow **Alarms & reminders** on Android 12+ for exact timing.
- **Updates** — manual check in Settings; automatic check once per app start is optional and off by default.

## Requirements

**Phone**

| | |
| --- | --- |
| Android | 7.0 (API 24) – 17 (API 37) |
| Network | Same Wi-Fi/LAN as the TV |

**TV**

The TV needs Google's **Android TV Remote Service** (`com.google.android.tv.remote.service`) with
protocol v2 support. It is preinstalled on most Android TV devices.

For NVIDIA SHIELD that means **SHIELD Experience 9 / Android 11 or newer** — SHIELD Experience 9.0
brought Android 11 to every SHIELD model, including the 2015 and 2017 units. On Experience 8.2.3
(Android 9) the service is v4 and v2 pairing will fail; force-stop that service and clear its
storage if it misbehaves, or reinstall it from the Play Store.

Fire TV devices do not work: they do not ship the Remote Service and it cannot be sideloaded.

## Install

Grab an APK from `app/build/outputs/apk/` after building, or from this repo's releases:

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

Then: open the app → pick the TV → type the 6-character code shown on the TV.

**The APKs in this repo are signed with the Android debug keystore.** They install and run fine for
personal use, but they are not Play Store builds. Generate a release keystore before publishing
anything.

On **Android 16 and newer** the first launch shows a system *Local network access* prompt. It is the
OS asking for permission to browse the LAN for the TV, not something the app invented — without it
only manual IP entry works.

## Build

Prerequisites: Android SDK with **platform 37**, and **JDK 17 or newer**. Android Studio's bundled
JBR works, which means no separate JDK install is needed.

```powershell
# Windows PowerShell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat assembleRelease
```

```bash
# macOS / Linux
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export ANDROID_HOME="$HOME/Android/Sdk"
./gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`. Use `assembleDebug` for the debug build,
which installs alongside the release one (`…​.debug` suffix) and exposes the UI-review hooks below.

Toolchain pinned in `gradle/libs.versions.toml` and the wrapper: Gradle 9.6.0, AGP 9.4.1,
Kotlin 2.2.10, Compose BOM 2026.02.01, `compileSdk` / `targetSdk` 37, `minSdk` 24, Java 11 target.

### UI review hooks (debug builds only)

```bash
adb shell am start -n com.shieldremote.app.debug/com.shieldremote.app.MainActivity \
  --es demo connected      # fake connected TV, volume 14/40
adb shell am start ... --es demo idle          # disconnected stage
adb shell am start ... --es demo connecting    # spinner + "Choose another TV"
adb shell am start ... --es demo pairing       # needs-pairing stage
adb shell am start ... --es open settings      # opens a sheet for UI review
```

## Package identity

```text
namespace       com.shieldremote.app
applicationId   com.shieldremote.app
debug id        com.shieldremote.app.debug
```

This fork is not a drop-in replacement for upstream: it installs as a separate app and does not
share pairing credentials with `com.ryzen.tvremote`.

## Design

The look follows NVIDIA's own SHIELD remote app: three flat grey bars, a large trackpad slab, and
two plain key rows. No shadows, no gradients, no cards. Structure comes from 1dp hairlines and a
stack of greys; **NVIDIA green** (`#76B900` dark, `#3A6100` light) marks live and primary states
only: connected status, the selected segment, an active pad press, pairing focus and the primary
action. Settings toggles are neutral ink blocks, and off states keep a visible boundary.

| Token | Dark | Light |
| --- | --- | --- |
| Canvas | `#141414` | `#E2E2E2` |
| Bars | `#1E1E1E` | `#FFFFFF` |
| Trackpad / D-pad | `#2B2B2B` | `#C9C9C9` |
| Ink | `#FFFFFF` | `#121212` |
| Accent | `#76B900` | `#3A6100` |
| Hairlines | `#6A6A6A` | `#808080` |

Surfaces stay square: buttons, sheets, fields and pairing cells use the shared 0dp shape token; the
trackpad and app tiles use 4–6dp tokens, the segmented selector 4dp, and the D-pad is the only
circle. The typeface is the platform face at regular weight, and the nav/transport glyphs are drawn
directly rather than pulled from an icon font. Connection status and toggle states are exposed to
accessibility services; the D-pad has five focusable zones, the trackpad exposes keyboard and custom
actions, and every key target is at least 48dp. Expanded portrait windows centre the remote in a
560dp console; wide, short landscape windows move the control deck to a side pane. The launch window
matches the saved dark (`#141414`) or light (`#E2E2E2`) theme, and release builds enable R8
minification and resource shrinking. The reference, the token tables, the deliberate deviations and
the pre-delivery checklist are in **[DESIGN.md](DESIGN.md)**.

## How it works

- **Discovery** — mDNS service `_androidtvremote2._tcp` on the LAN; the TV's name comes from the
  service, and `_adb._tcp` on port 5555 means network debugging is on.
- **Pairing** — TLS on port **6467** with the 6-character code from the TV. The phone generates a
  certificate once in the Android Keystore; the TV's certificate is pinned at pairing, so the
  pairing survives restarts until the TV forgets it.
- **Control** — TLS + protocol buffers on port **6466**: keys, text, app links, voice.
- No ADB, no root, no developer options required for any of the above.

Deep links are supported through the TV's own handlers, which is how app shortcuts launch.

## Project layout

```text
app/src/main/java/com/shieldremote/app/
  MainActivity.kt              screen composition, phone volume keys
  protocol/
    AndroidTvRemoteV2Client.kt pairing + remote channels, IME, voice
    DiscoveryManager.kt        mDNS/NsdManager discovery
    KeyManagerHelper.kt        TLS context, certificate storage
    RemoteKey.kt               key enum
  schedule/
    PowerOffSchedule.kt        daily alarm, next-time math, exact-alarm access
    PowerOffReceiver.kt        background Power key on alarm, boot reschedule
  ui/
    MainViewModel.kt           connection state, prefs, shortcuts
    components/                the visual layer (see DESIGN.md)
    theme/                     colour, type, shape, motion tokens
  apps/                        app shortcuts, brand glyph paths
  voice/                       MicRecorder → 8 kHz PCM
app/src/main/proto/            pairing + remote protocol definitions
```

## Troubleshooting

**No TV in the list.** Confirm both devices are on the same subnet and that mDNS is not blocked by
the router (client isolation / "AP isolation" breaks it). Type the TV's IP into *Connect by IP
address* instead. A SHIELD sometimes advertises a stale IP; the manual field bypasses that.

**Pairing fails or loops.** On the TV: Settings → Apps → Show system apps → **Android TV Remote
Service** → clear storage, then reboot the TV and pair again. Check the service exists at all — some
older SHIELD builds do not ship it.

**Power button does nothing, or the TV will not wake.** Key presses over the protocol often do not
wake a sleeping device. On a SHIELD, Settings → Remotes & accessories → **Simplified wake buttons**:
disable "wake on power and Netflix buttons only".

**Keyboard types into the wrong place.** Settings → turn off *Keyboard pops up*; some TVs show
"Use keyboard on mobile device screen" instead of their own keyboard.

**App shortcuts do nothing.** The TV only opens links its installed apps declare. Shortcuts added by
package name require the app to be installed on the TV.

**Scheduled power-off arrives late.** On Android 12+, allow **Alarms & reminders** for Shield Remote
(Settings → Apps → Shield Remote → Alarms & reminders). Without that grant Android falls back to an
inexact alarm that can be delayed while the phone is idle. The schedule sends the same **Power** key
as the top-bar button; if the TV is already off and wake-on-power is enabled, it may turn on instead.

## Privacy

No analytics, no ads, no third-party servers. The pairing key stays in the Android Keystore; TV
names, IPs and shortcuts stay in local SharedPreferences. The only network traffic is to your TV on
the local network plus a GitHub release check: automatic checking is off by default and can be
enabled or run manually in Settings.

## Credits

- Upstream app: [souravkl11/android-tv-remote](https://github.com/souravkl11/android-tv-remote)
  (Apache-2.0) — protocol client, discovery, voice and shortcut implementation.
- Protocol reference: [tronikos/androidtvremote2](https://github.com/tronikos/androidtvremote2),
  the library behind Home Assistant's Android TV Remote integration.
- Visual reference: NVIDIA's SHIELD TV remote app (`com.nvidia.shield.remote`), studied from its
  store screenshots. No assets were copied; the layout, palette and glyph geometry are original
  Compose code.
- Design review: [ui-ux-pro-max](https://github.com/nextlevelbuilder/ui-ux-pro-max-skill)
  (UX rules and the pre-delivery checklist used for the earlier pass).
- App logos used inside shortcut tiles are trademarks of their respective owners and are drawn only
  to label shortcuts.

## License

MIT + NO CLAUDE License (MITNC-1.0) — see [LICENSE](LICENSE). The upstream implementation this fork
is based on is Apache-2.0; the original copyright and license notices are retained in the credits
and source history.
