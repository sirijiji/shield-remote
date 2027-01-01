---
name: Shield Remote
description: Flat, hairlined Android TV remote modelled on NVIDIA's SHIELD app.
colors:
  accent: "#76B900"
  accent-light: "#3A6100"
  on-accent: "#0C1600"
  canvas-dark: "#141414"
  canvas-light: "#E2E2E2"
  surface-dark: "#1E1E1E"
  surface-light: "#FFFFFF"
  surface-low-dark: "#1A1A1A"
  surface-low-light: "#F4F4F4"
  surface-high-dark: "#2B2B2B"
  surface-high-light: "#C9C9C9"
  ink-dark: "#FFFFFF"
  ink-light: "#121212"
  muted-dark: "#9E9E9E"
  muted-light: "#4E4E4E"
  outline-dark: "#767676"
  outline-light: "#6A6A6A"
  hairline-dark: "#6A6A6A"
  hairline-light: "#808080"
  error-dark: "#E5484D"
  error-light: "#C62828"
typography:
  display:
    fontFamily: "Roboto, sans-serif"
    fontSize: "36sp"
    fontWeight: 300
    letterSpacing: "0sp"
  headline:
    fontFamily: "Roboto, sans-serif"
    fontSize: "24sp"
    fontWeight: 400
    letterSpacing: "0sp"
  title:
    fontFamily: "Roboto, sans-serif"
    fontSize: "16sp"
    fontWeight: 400
    letterSpacing: "0.1sp"
  body:
    fontFamily: "Roboto, sans-serif"
    fontSize: "14sp"
    fontWeight: 400
    letterSpacing: "0.15sp"
  label:
    fontFamily: "Roboto, sans-serif"
    fontSize: "14sp"
    fontWeight: 500
    letterSpacing: "0.3sp"
rounded:
  none: "0dp"
  sm: "4dp"
  md: "6dp"
  lg: "8dp"
  xl: "12dp"
spacing:
  xs: "2dp"
  sm: "4dp"
  md: "8dp"
  lg: "12dp"
  xl: "20dp"
components:
  button-primary:
    backgroundColor: "{colors.accent}"
    textColor: "{colors.on-accent}"
    rounded: "{rounded.none}"
    height: "52dp"
    padding: "0 20dp"
  button-tonal:
    backgroundColor: "transparent"
    textColor: "{colors.ink-dark}"
    rounded: "{rounded.none}"
    height: "52dp"
    padding: "0 20dp"
  deck-key:
    backgroundColor: "transparent"
    textColor: "{colors.ink-dark}"
    width: "72dp"
    height: "56dp"
  app-tile:
    backgroundColor: "{colors.surface-high-dark}"
    textColor: "{colors.ink-dark}"
    rounded: "{rounded.sm}"
    size: "48dp"
  icon-key:
    backgroundColor: "transparent"
    textColor: "{colors.ink-dark}"
    size: "48dp"
---

# Design System: Shield Remote

## Overview

The visual language follows **NVIDIA's official SHIELD TV remote app** (`com.nvidia.shield.remote`), rebuilt from scratch in Compose. No assets, icons, or fonts were copied: the three flat bars, grey stack, hairline structure, and drawn glyph geometry are original code.

**Creative North Star: "The Flat SHIELD Panel."** The pad is the page. There are no cards, decorative headers, shadows, or gradients; structure comes from a 1dp hairline and a small stack of greys. Green is the only accent and marks live or primary state. Screenshots live in `docs/screens/` (trackpad, D-pad, apps, settings, schedule, light).

**Key Characteristics:**
- Flat near-black/light-grey surfaces with tonal separation only.
- One green signal: `#76B900` dark, `#3A6100` light.
- Square controls (`0dp`) except tiles (`4dp`), trackpad (`6dp`), and circular D-pad.
- Native Compose structure with intentional SHIELD styling; light theme is designed, not inverted.

## Colors

The palette is a neutral grey stack with one NVIDIA-green accent and red reserved for failure. Dark defaults to `#141414`; light uses `#E2E2E2`. Settings toggles use neutral ink blocks, never green; mute stays ink whether muted or not.

### Primary
- **Shield Green** (`#76B900` dark, `#3A6100` light): connected status, selected segment outline, active pad press, pairing focus, primary action. `on-accent` is `#0C1600` dark.

### Neutral
- **Canvas** (`#141414` dark, `#E2E2E2` light): app background and pad surround.
- **Surface bars** (`#1E1E1E` dark, `#FFFFFF` light): top bar, mode bar, settings rows.
- **Surface low** (`#1A1A1A` dark, `#F4F4F4` light): control deck, sheets.
- **Surface high** (`#2B2B2B` dark, `#C9C9C9` light): trackpad, D-pad, tracks, tiles.
- **Ink** (`#FFFFFF` dark, `#121212` light) and **Muted** (`#9E9E9E` dark, `#4E4E4E` light): primary and secondary text.
- **Outline / hairline** (`#767676` / `#6A6A6A` dark; `#6A6A6A` / `#808080` light): strong boundaries and 1dp row rules.
- **Error** (`#E5484D` dark, `#C62828` light): failure iconography and destructive intent.

Tokens live in `app/src/main/java/com/shieldremote/app/ui/theme/Color.kt`; pure-black OLED overrides keep the grey stack in `Color.kt::asPureBlack`.

## Typography

Platform face **Roboto** at calm sizes and mostly regular weight. Medium is reserved for device names and button labels; display and headline styles use zero tracking, body and labels use slight positive tracking. Tokens live in `app/src/main/java/com/shieldremote/app/ui/theme/Type.kt`.

### Hierarchy
- **Display / Headline** (Light 36sp / Regular 24sp, 0sp tracking): screen and sheet titles.
- **Title** (Regular 16sp, 0.1sp): device name, mode label, row titles.
- **Body / Small** (Regular 14sp / 12sp): descriptions, settings subtitles, connection copy.
- **Label** (Medium 14sp, 0.3sp / Regular 11sp, 0.5sp): button labels, section labels, compact metadata.
- **Pairing code** (Monospace headline 28sp, Light): six pairing cells only.

## Layout

Three flat bars, one slab, two key rows: top bar `56dp` (device switcher, voice, mute, settings, power), mode bar `48dp`, filling pad, nav row `64dp`, transport row `56dp`. Spacing follows `2 / 4 / 6 / 8 / 12 / 20dp`; controls keep at least `48dp` targets with `8dp` gaps.

The page is edge-to-edge with status, navigation, and IME insets applied. Expanded portrait windows centre the remote in a `560dp` console; wide, short windows (`>= 600dp` wide and wider than tall) move the control deck into a `260dp` side pane. Form and drawer state survive configuration changes with `rememberSaveable`.

## Elevation & Depth

Flat by doctrine: no shadows, no gradients, no cards. Depth is tonal layering between `surfaceContainerLow`, `surfaceContainer`, and `surfaceContainerHighest`, separated by 1dp `outlineVariant` rules. Strong boundaries and hairlines meet at least 3:1 against their surface. The optional pure-black mode uses `#000000` canvas with the same grey chrome.

## Shapes

`app/src/main/java/com/shieldremote/app/ui/theme/Theme.kt` defines the geometry tokens: `0dp` (`extraSmall`) for square sheets, fields, pairing cells, buttons and time picker; `4dp` (`small`) for tiles and segmented selector; `6dp` (`medium`) for the trackpad; `8dp`/`12dp` (`large`/`extraLarge`) for rare containers; the D-pad is a true circle.

## Components

Motion lives in `app/src/main/java/com/shieldremote/app/ui/theme/Motion.kt`: critically damped 180–260ms springs with no overshoot. Shared press behavior in `Expressive.kt` (`PressSurface`) gives a 3% shrink, ripple, and optional haptics.

- **Top bar / mode bar**: flat grey bars with `48dp` ghost icon keys, Material rounded icons for system actions, and drawn glyphs for app grid/keyboard in `app/src/main/java/com/shieldremote/app/ui/components/Glyphs.kt`.
- **Trackpad**: `surfaceContainerHighest` slab with `6dp` radius, 1dp divider and caret; swipe steps ~`76dp`, tap selects, hold is long-press. It exposes keyboard arrows and custom accessibility actions.
- **D-pad**: large circle with inner OK ring, four chevrons and diagonal hairlines; five focusable semantic zones (`72dp` arrows, `96dp` OK), repeat on hold.
- **Control deck**: transparent `72×56dp` deck keys with drawn back/home/menu and rewind/play-pause/forward glyphs, separated by 1dp rules.
- **Settings rows**: `Group` of flat `surfaceContainer` rows with 1dp hairlines, 18dp leading icons, title/subtitle, and square `46×26dp` toggle with ink thumb; full row is the toggle target.
- **Buttons / chips**: `ExpressiveButton` is square, `52dp` tall, primary green or tonal hairline outline; segmented pills use an ink track with green selected outline.
- **Sheets, dialogs, fields**: Material `ModalBottomSheet`, `AlertDialog`, `TimePicker`, `OutlinedTextField`, and `DropdownMenu` restyled square; app tiles are `48dp` monochrome glyphs in `surfaceContainerHigh`.

## Do's and Don'ts

### Do:
- **Do** keep the pad as the page; no cards, decorative headers, or chrome above it.
- **Do** reserve green for live/primary states: connected dot, selected outline, active press, pairing focus, primary action.
- **Do** express state beyond colour: announce connection status, expose toggle on/off, keep five focusable D-pad zones, and support trackpad keyboard/custom actions.
- **Do** keep touch targets at least `48dp` (`48dp` bar keys, `72×56dp` deck keys, `48dp` tiles, `72/96dp` D-pad zones).
- **Do** use 1dp hairlines and boundaries at 3:1 or better; mirror Back, Rewind and Forward glyphs in RTL.
- **Do** use the saved light/dark preference for the launch window (`#141414` dark, `#E2E2E2` light).

### Don't:
- **Don't** add shadows, gradients, bevels, or rounded cards.
- **Don't** use green on settings toggles or the mute key; they stay neutral ink.
- **Don't** replace drawn navigation/transport glyphs with arrow-with-shaft Material icons.
- **Don't** stretch phone layouts onto tablets; adapt with the 560dp console and landscape side-pane rules.
- **Don't** make any state colour-only or reduce press feedback below a subtle shrink/ripple tick.
