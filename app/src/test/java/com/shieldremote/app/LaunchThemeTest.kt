package com.shieldremote.app

import com.shieldremote.app.ui.theme.launchDarkTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LaunchThemeTest {

    @Test
    fun savedPreferenceWinsOverSystemTheme() {
        assertTrue(launchDarkTheme("DARK", systemInDark = false))
        assertFalse(launchDarkTheme("LIGHT", systemInDark = true))
    }

    @Test
    fun systemModeFollowsTheSystemTheme() {
        assertTrue(launchDarkTheme("SYSTEM", systemInDark = true))
        assertFalse(launchDarkTheme("SYSTEM", systemInDark = false))
    }

    @Test
    fun missingOrUnknownPreferenceFallsBackToDark() {
        assertTrue(launchDarkTheme(null, systemInDark = false))
        assertTrue(launchDarkTheme("", systemInDark = false))
        assertTrue(launchDarkTheme("SOMETHING_ELSE", systemInDark = false))
    }
}
