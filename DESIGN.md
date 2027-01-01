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

<!-- impeccable:design-map -->
Name: Shield Remote
Colors: primary: accent #76B900; neutral: canvas-dark #141414; error: error-dark #E5484D; primary: accent-light #3A6100; primary: on-accent #0C1600; neutral: canvas-light #E2E2E2 (+15 more in the sidecar)
Fonts: Roboto (display, headline, title, body, label)
Type sizes: display 36sp, headline 24sp, title 16sp, body 14sp, label 14sp
Spacing: xs 2dp, sm 4dp, md 8dp, lg 12dp, xl 20dp
Radius: none 0dp, sm 4dp, md 6dp, lg 8dp, xl 12dp
North Star: "The Flat SHIELD Panel."** The pad is the page. There are no cards, decorative headers, shadows, or gradients; structure comes from a 1dp hairline and a small stack of greys. Green is the only accent and marks live or primary state. Screenshots live in docs/screens.
Don't:
- Don't add shadows, gradients, bevels, or rounded cards.
- Don't use green on settings toggles or the mute key; they stay neutral ink.
- Don't replace drawn navigation/transport glyphs with arrow-with-shaft Material icons.
- Don't stretch phone layouts onto tablets; adapt with the 560dp console and landscape side-pane rules.
- Don't make any state colour-only or reduce press feedback below a subtle shrink/ripple tick.
Do:
- Do keep the pad as the page; no cards, decorative headers, or chrome above it.
- Do reserve green for live/primary states: connected dot, selected outline, active press, pairing focus, primary action.
- Do express state beyond colour: announce connection status, expose toggle on/off, keep five focusable D-pad zones, and support trackpad keyboard/custom actions.
- Do keep touch targets at least `48dp` (`48dp` bar keys, `72×56dp` deck keys, `48dp` tiles, `72/96dp` D-pad zones).
- Do use 1dp hairlines and boundaries at 3:1 or better; mirror Back, Rewind and Forward glyphs in RTL.
- Do use the saved light/dark preference for the launch window (`#141414` dark, `#E2E2E2` light).
Components (11): Trackpad, D-pad, Control deck, Settings rows, Sheets, dialogs, fields, Primary Button, Tonal Button, Icon Key, Deck Key, App Tile, Square Toggle
Map: docs/screens/
Map: app/src/main/java/com/shieldremote/app/ui/theme/Color.kt
Map: app/src/main/java/com/shieldremote/app/ui/theme/Type.kt
Map: app/src/main/java/com/shieldremote/app/ui/theme/Theme.kt
Map: app/src/main/java/com/shieldremote/app/ui/theme/Motion.kt
Map: app/src/main/java/com/shieldremote/app/ui/components/Glyphs.kt
Full: .impeccable/design-full.md (read a section when you need its detail)
