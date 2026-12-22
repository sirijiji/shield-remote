# Shield Remote — design notes

The visual language is modelled on **NVIDIA's official SHIELD TV remote app**
(`com.nvidia.shield.remote`), studied from its Play Store screenshots. No assets, icons or fonts
were copied — the layout, grey stack and icon geometry are reproduced from scratch in Compose.

| Trackpad | D-pad | Apps drawer | Settings | Schedule | Light |
| --- | --- | --- | --- | --- | --- |
| ![Trackpad screen, connected](docs/screens/01-trackpad.png) | ![D-pad screen, connected](docs/screens/02-dpad.png) | ![Apps drawer open](docs/screens/03-apps.png) | ![Settings sheet](docs/screens/04-settings.png) | ![Scheduled power-off in Settings](docs/screens/06-schedule.png) | ![Light theme D-pad](docs/screens/05-light.png) |

## What the reference looks like

Three flat bars, one slab, two key rows:

```text
┌───────────────────────────────────────┐
│ ⌄  ● Living Room TV    🎤 🔊 ⋮ ⏻      │  56dp, #1E1E1E
├───────────────────────────────────────┤
│ ▦            Trackpad ⌄          ⌨    │  44dp, #1E1E1E
├───────────────────────────────────────┤
│                                       │
│           #2B2B2B slab                │  fills, 6dp radius
│                                       │
│  ───────────────────────────────      │  click strip rule
│                 |                     │  caret
├───────────────────────────────────────┤
│      ◁        ◯        ☰              │  64dp nav row
├───────────────────────────────────────┤
│      ◀◀      ▶❙❙      ▶▶             │  56dp transport row
└───────────────────────────────────────┘
```

D-pad mode replaces the slab with a large circle: an inner ring for OK, four chevrons on the
cardinals, hairline separators on the diagonals.

## Tokens

`ui/theme/Color.kt`

| Role | Dark (default) | Light |
| --- | --- | --- |
| background | `#141414` | `#E2E2E2` |
| surfaceContainer (bars, settings rows) | `#1E1E1E` | `#FFFFFF` |
| surfaceContainerLow (key rows, sheets) | `#1A1A1A` | `#F4F4F4` |
| surfaceContainerHighest (trackpad, D-pad, tracks) | `#2B2B2B` | `#C9C9C9` |
| onSurface | `#FFFFFF` | `#121212` |
| onSurfaceVariant | `#9E9E9E` | `#4E4E4E` |
| outline (pad rules, strong boundaries) | `#767676` | `#6A6A6A` |
| outlineVariant (row and deck hairlines) | `#6A6A6A` | `#808080` |
| **accent (primary / tertiary)** | **`#76B900`** | `#3A6100` |
| error | `#E5484D` | `#C62828` |

`ui/theme/Type.kt` — the platform face (Roboto), regular weight for almost everything, medium only
for the device name and button labels. Small positive tracking, zero tracking on display and
headline styles.
`ui/theme/Theme.kt` — 2 / 4 / 6 / 8 / 12dp tokens; buttons, sheets, fields and pairing cells stay
square, the trackpad is 6dp, the segmented selector 4dp, and the D-pad is a circle.
`ui/theme/Motion.kt` — 180–260ms springs, no overshoot.

## Rules

1. **Three greys, no shadows, no gradients.** Everything is a flat surface from the stack above.
2. **Green means live or primary.** The connected dot, the selected segment outline, an active pad
   press, pairing focus and the primary action are green. Settings toggles are neutral ink blocks,
   never green; the mute key stays ink whether muted or not. Everything else is white, grey or
   red-for-failure.
3. **Hairlines carry the structure.** `Rule()` between deck rows, a 1dp `Group` hairline between
   settings rows, one divider inside the trackpad for its click strip. Structural lines and control
   boundaries meet 3:1 against the surface they sit on.
4. **Navigation and transport glyphs are drawn.** `ui/components/Glyphs.kt` reproduces the bare
   triangles, hollow circle, three bars and double-triangles on a 24-unit grid, because Material's
   arrow-with-shaft icons clash with the reference. Top-bar system icons stay Material rounded.
5. **The pad is the page.** No cards, no headers above it, no decorative chrome.
6. **State is never colour-only.** Connection state is announced, toggles expose on/off, the D-pad
   has five focusable semantic zones, and the trackpad accepts keyboard and custom accessibility
   actions.
7. **Windows adapt, not stretch.** Expanded portrait windows centre the remote in a 560dp console;
   wide, short landscape windows move the control deck to a side pane. Form and drawer state survive
   configuration changes, and directional glyphs mirror in RTL.

## Deviations from the reference (deliberate)

| Change | Why |
| --- | --- |
| **Apps drawer** behind the ▦ key in the mode bar | Upstream feature the SHIELD app doesn't have; hidden by default so the screen stays identical when unused. |
| **Settings** as a `⋮` overflow in the top bar | The reference has no settings entry; the app needs one. |
| **Green status dot** next to the device name | Replaces a text state label; the reference shows none. |
| **TV input** moved into Settings | The reference has no input key and no on-screen volume rocker. |
| **Volume** left to the phone's hardware keys (setting is on by default) | The reference only exposes mute. |
| **Light theme** | The reference is dark-only; the palette is designed rather than inverted. |
| **Scheduled power-off** in Settings | Upstream has no daily timer; it uses the square Material time picker inside the existing settings sheet. |

## Pre-delivery checklist

- [x] Icons are vector/Compose paths, never emoji; nav and transport use the drawn glyphs
- [x] Touch targets at least 48dp (48dp bar keys and icon actions with 8dp gaps, 48dp segmented rows
      and menu items, 72dp D-pad focus zones, 72×56 deck keys, 48dp tiles, 56dp device switcher)
- [x] Body and secondary text contrast at least 4.5:1 (`#9E9E9E` on `#2B2B2B` ≈ 5.3:1; light
      `#4E4E4E` on `#C9C9C9` ≈ 5.0:1)
- [x] Structural hairlines and control boundaries at least 3:1 (`#6A6A6A` on `#1E1E1E` ≈ 3.1:1;
      `#767676` on `#2B2B2B` ≈ 3.1:1; light `#808080` on `#FFFFFF` ≈ 4.0:1; off-toggle border
      `#9E9E9E` on `#1E1E1E` ≈ 6.2:1, `#4E4E4E` on `#FFFFFF` ≈ 8.3:1)
- [x] Every press has feedback: a ripple or a 3% shrink, with haptics on remote keys when enabled
- [x] Async paths label themselves ("Connecting", 2dp progress rule)
- [x] Back gesture behaviour unchanged (typing/voice interception preserved)
- [x] Connection state and toggle state are exposed to accessibility services; the D-pad has five
      focusable zones, the trackpad accepts keyboard and custom accessibility actions, and the
      Type panel Delete key has semantic click, long-press and keyboard actions
- [x] Launch window matches the canvas (`#141414` dark, `#E2E2E2` light) and follows the saved light
      or dark preference before Compose draws
- [x] RTL: Back, Rewind and Forward glyphs mirror with layout direction
- [x] Release build runs R8 minification and resource shrinking (release APK ≈ 4.1 MB)
- [x] Scheduled power-off uses `AlarmManager` with next-day rescheduling, boot rescheduling,
      exact-alarm access when granted, an inexact idle-safe fallback, and a 48dp time picker
- [ ] Reduced motion: transitions use Compose `MotionDurationScale`, which observes Android's
      animator duration scale; an explicit "Remove animations" run on a device is still pending

## Debug hooks used for the screenshots

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.shieldremote.app.debug/com.shieldremote.app.MainActivity \
  --es demo connected      # fake connected TV
adb shell am start ... --es demo idle          # disconnected stage
adb shell am start ... --es demo pairing       # needs-pairing stage
adb shell am start ... --es open settings      # opens a sheet for UI review
```
