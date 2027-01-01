package com.shieldremote.app.protocol

/** Lets the background power-off receiver reuse a live foreground session in the same process. */
object RemoteClientHolder {
    @Volatile
    var current: AndroidTvRemoteV2Client? = null
}
