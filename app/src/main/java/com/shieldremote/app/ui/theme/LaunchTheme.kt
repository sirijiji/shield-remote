package com.shieldremote.app.ui.theme

/**
 * Resolves the launch window theme before Compose starts. Unknown or absent preferences keep the
 * product's default dark appearance.
 */
fun launchDarkTheme(themeModeName: String?, systemInDark: Boolean): Boolean = when (themeModeName) {
    "LIGHT" -> false
    "SYSTEM" -> systemInDark
    else -> true
}
