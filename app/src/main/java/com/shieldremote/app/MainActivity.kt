package com.shieldremote.app

import com.shieldremote.app.ui.theme.launchDarkTheme
import com.shieldremote.app.ui.ThemeMode
import com.shieldremote.app.protocol.KeyDirection
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Arrangement
import android.content.res.Configuration
import com.shieldremote.app.ui.components.VoicePanel
import com.shieldremote.app.ui.VoiceUi
import androidx.compose.runtime.key
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import kotlinx.coroutines.flow.collect
import com.shieldremote.app.apps.AppShortcut
import com.shieldremote.app.protocol.ConnectionStatus
import com.shieldremote.app.protocol.RemoteKey
import com.shieldremote.app.ui.ControlMode
import com.shieldremote.app.ui.MainViewModel
import com.shieldremote.app.ui.components.AddAppSheet
import com.shieldremote.app.ui.components.AppStrip
import com.shieldremote.app.ui.components.ConnectionStage
import com.shieldremote.app.ui.components.ControlDeck
import com.shieldremote.app.ui.components.DPad
import com.shieldremote.app.ui.components.DevicePickerSheet
import com.shieldremote.app.ui.components.LocalHapticsEnabled
import com.shieldremote.app.ui.components.ModeBar
import com.shieldremote.app.ui.components.PairingSheet
import com.shieldremote.app.ui.components.SettingsSheet
import com.shieldremote.app.ui.components.SwipePad
import com.shieldremote.app.ui.components.TopBar
import com.shieldremote.app.ui.components.TutorialSheet
import com.shieldremote.app.ui.components.TypePanel
import com.shieldremote.app.ui.components.UpdateDialog
import com.shieldremote.app.ui.theme.Motion
import com.shieldremote.app.ui.theme.TVRemoteTheme
import com.shieldremote.app.ui.theme.isDarkTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val launchPrefs = getSharedPreferences(MainViewModel.PREFS_NAME, MODE_PRIVATE)
        val savedThemeMode = launchPrefs.getString(MainViewModel.KEY_THEME_MODE, null)
        val systemInDark =
            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
        if (!launchDarkTheme(savedThemeMode, systemInDark)) {
            setTheme(R.style.Theme_TVRemote_Light)
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleDebugExtras(intent)

        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            val pureBlack by viewModel.isAmoledMode.collectAsState()
            val dynamicColor by viewModel.dynamicColor.collectAsState()
            val haptics by viewModel.hapticsEnabled.collectAsState()

            // Status and navigation bar icons follow the app's theme, not the system's.
            val dark = isDarkTheme(themeMode)
            DisposableEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                val bars = WindowCompat.getInsetsController(window, window.decorView)
                bars.isAppearanceLightStatusBars = !dark
                bars.isAppearanceLightNavigationBars = !dark
                onDispose { }
            }

            TVRemoteTheme(themeMode = themeMode, pureBlack = pureBlack, dynamicColor = dynamicColor) {
                CompositionLocalProvider(LocalHapticsEnabled provides haptics) {
                    TVRemoteScreen(viewModel)
                }
            }
        }
    }

    private fun handleDebugExtras(intent: Intent) {
        if (!BuildConfig.DEBUG) return
        viewModel.setDemo(intent.getStringExtra("demo"))
        viewModel.debugOpen(intent.getStringExtra("open"))
    }

    override fun onStart() {
        super.onStart()
        viewModel.onForeground()
    }

    override fun onStop() {
        super.onStop()
        viewModel.onBackground()
    }

    /** Phone volume buttons drive the TV volume while connected (can be turned off in Settings). */
    private fun volumeKeyFor(keyCode: Int): RemoteKey? = when (keyCode) {
        KeyEvent.KEYCODE_VOLUME_UP -> RemoteKey.VOLUME_UP
        KeyEvent.KEYCODE_VOLUME_DOWN -> RemoteKey.VOLUME_DOWN
        else -> null
    }

    private fun interceptsVolume(): Boolean =
        viewModel.volumeKeysControlTv.value && viewModel.connectionStatus.value is ConnectionStatus.Connected

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val key = volumeKeyFor(keyCode)
        if (key != null && interceptsVolume()) {
            viewModel.sendKey(key)
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (volumeKeyFor(keyCode) != null && interceptsVolume()) return true
        return super.onKeyUp(keyCode, event)
    }
}

@Composable
fun TVRemoteScreen(viewModel: MainViewModel) {
    val status by viewModel.connectionStatus.collectAsState()
    val volumeState by viewModel.volumeState.collectAsState()
    val deviceName by viewModel.currentName.collectAsState()
    val currentIp by viewModel.currentIp.collectAsState()
    val discoveredDevices by viewModel.discoveredDevices.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val pureBlack by viewModel.isAmoledMode.collectAsState()
    val dynamicColor by viewModel.dynamicColor.collectAsState()
    val controlMode by viewModel.controlMode.collectAsState()
    val hapticsEnabled by viewModel.hapticsEnabled.collectAsState()
    val volumeKeys by viewModel.volumeKeysControlTv.collectAsState()
    val autoKeyboard by viewModel.autoKeyboard.collectAsState()
    val autoUpdateCheck by viewModel.autoUpdateCheck.collectAsState()
    val powerOffEnabled by viewModel.powerOffEnabled.collectAsState()
    val powerOffMinute by viewModel.powerOffMinute.collectAsState()
    val typingField by viewModel.typingField.collectAsState()
    val voice by viewModel.voice.collectAsState()
    val shortcuts by viewModel.appShortcuts.collectAsState()

    val showPinDialog by viewModel.showPinDialog.collectAsState()
    val showDevicePicker by viewModel.showDevicePicker.collectAsState()
    val isTyping by viewModel.isTyping.collectAsState()
    val showSettings by viewModel.showSettings.collectAsState()
    val showTutorial by viewModel.showTutorial.collectAsState()
    val availableUpdate by viewModel.availableUpdate.collectAsState()

    var showAddApp by rememberSaveable { mutableStateOf(false) }
    var appsOpen by rememberSaveable { mutableStateOf(false) }
    var editingAppId by rememberSaveable { mutableStateOf<String?>(null) }
    val editingApp = editingAppId?.let { id -> shortcuts.firstOrNull { it.id == id } }

    val context = LocalContext.current
    val density = LocalDensity.current
    val scheme = MaterialTheme.colorScheme
    val connected = status is ConnectionStatus.Connected
    val hasTv = currentIp.isNotEmpty()
    val snackbar = remember { SnackbarHostState() }
    var foldingFeature by remember { mutableStateOf<FoldingFeature?>(null) }
    LaunchedEffect(context) {
        val activity = context as? Activity ?: return@LaunchedEffect
        try {
            WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity).collect { info ->
                foldingFeature = info.displayFeatures
                    .filterIsInstance<FoldingFeature>()
                    .firstOrNull { it.isSeparating }
            }
        } catch (_: Exception) {
            // Window tracking is best-effort; phone layouts continue without it.
        }
    }

    BackHandler(enabled = isTyping) { viewModel.closeTyping() }
    BackHandler(enabled = voice !is VoiceUi.Idle) { viewModel.stopVoice() }

    // Typing and voice only make sense while connected.
    LaunchedEffect(connected) {
        if (!connected) {
            viewModel.closeTyping()
            viewModel.stopVoice()
        }
    }

    val voicePermissionMessage = stringResource(R.string.voice_permission_needed)
    val browserErrorMessage = stringResource(R.string.couldnt_open_browser)
    val pairingError = (status as? ConnectionStatus.Error)?.message
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.startVoice() else viewModel.notify(voicePermissionMessage)
    }
    val startVoice = {
        if (viewModel.hasMicPermission()) viewModel.startVoice()
        else micPermission.launch(Manifest.permission.RECORD_AUDIO)
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { message ->
            launch {
                snackbar.currentSnackbarData?.dismiss()
                snackbar.showSnackbar(message)
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val expandedWidth = maxWidth >= 600.dp
        val hinge = foldingFeature
        val hingeVertical = hinge?.orientation == FoldingFeature.Orientation.VERTICAL
        val hingeHorizontal = hinge?.orientation == FoldingFeature.Orientation.HORIZONTAL
        val hingeGap = hinge?.let { feature ->
            with(density) {
                val span = if (hingeVertical) feature.bounds.width() else feature.bounds.height()
                span.toDp()
            } + 8.dp
        } ?: 0.dp
        val hingeFraction = hinge?.let { feature ->
            with(density) {
                val spanPx = if (hingeVertical) maxWidth.toPx() else maxHeight.toPx()
                val centerPx = if (hingeVertical) {
                    feature.bounds.centerX().toFloat()
                } else {
                    feature.bounds.centerY().toFloat()
                }
                (centerPx / spanPx).coerceIn(0.3f, 0.7f)
            }
        } ?: 0.5f
        // Wide, short windows (phone landscape, unfolded landscape) move the two key rows to a side pane.
        // A vertical fold hinge forces that split even in an expanded portrait window.
        val interactiveReady = connected && !isTyping && voice is VoiceUi.Idle
        val twoPane = interactiveReady && (
            (expandedWidth && maxWidth > maxHeight) ||
                (hingeVertical && expandedWidth)
            )
        val horizontalHingePane = interactiveReady && hingeHorizontal
        val contentModifier = when {
            twoPane || horizontalHingePane -> Modifier.fillMaxWidth()
            expandedWidth -> Modifier.widthIn(max = 560.dp).fillMaxWidth()
            else -> Modifier.fillMaxWidth()
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxHeight()
                .then(contentModifier),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopBar(
                status = status,
                deviceName = deviceName,
                hasTv = hasTv,
                isMuted = volumeState.isMuted,
                onDevicePickerClick = { viewModel.showDevicePicker.value = true },
                onPowerKey = { direction -> viewModel.sendKey(RemoteKey.POWER, direction) },
                onMuteClick = { viewModel.sendKey(RemoteKey.VOLUME_MUTE) },
                onSettingsClick = { viewModel.showSettings.value = true },
                onVoiceClick = startVoice
            )

            // The app dock lives in a drawer, as on the SHIELD app: hidden until asked for.
            AnimatedVisibility(
                visible = appsOpen && !isTyping,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                AppStrip(
                    shortcuts = shortcuts,
                    enabled = connected,
                    onLaunch = { viewModel.launchApp(it) },
                    onAdd = { editingAppId = null; showAddApp = true },
                    onEdit = { editingAppId = it.id; showAddApp = true },
                    onMove = { app, delta -> viewModel.moveShortcut(app.id, delta) },
                    onRemove = { viewModel.removeShortcut(it.id) },
                    modifier = Modifier
                        .background(scheme.surfaceContainer)
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                )
            }

            if (twoPane) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .weight(if (hingeVertical) hingeFraction else 1f)
                                .fillMaxHeight()
                        ) {
                            ModeBar(
                                mode = controlMode,
                                onModeChange = { viewModel.setControlMode(it) },
                                appsOpen = appsOpen,
                                onAppsClick = { appsOpen = !appsOpen },
                                onKeyboardClick = { viewModel.openTyping() },
                                enabled = connected
                            )
                            ControlSurface(
                                controlMode = controlMode,
                                onKey = { key, direction -> viewModel.sendKey(key, direction) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                        }
                        if (hingeVertical) {
                            Spacer(Modifier.width(hingeGap))
                        }
                        Column(
                            modifier = (if (hingeVertical) {
                                Modifier.weight(1f - hingeFraction)
                            } else {
                                Modifier.width(260.dp)
                            }).fillMaxHeight(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ControlDeck(
                                enabled = connected,
                                onKey = { key -> viewModel.sendKey(key) }
                            )
                        }
                    }
                    RemoteSnackbarHost(
                        snackbar = snackbar,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    )
                }
            } else if (horizontalHingePane) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .weight(hingeFraction)
                                .fillMaxWidth()
                        ) {
                            ModeBar(
                                mode = controlMode,
                                onModeChange = { viewModel.setControlMode(it) },
                                appsOpen = appsOpen,
                                onAppsClick = { appsOpen = !appsOpen },
                                onKeyboardClick = { viewModel.openTyping() },
                                enabled = connected
                            )
                            ControlSurface(
                                controlMode = controlMode,
                                onKey = { key, direction -> viewModel.sendKey(key, direction) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                        }
                        Spacer(Modifier.height(hingeGap))
                        Column(
                            modifier = Modifier
                                .weight(1f - hingeFraction)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ControlDeck(
                                enabled = connected,
                                onKey = { key -> viewModel.sendKey(key) }
                            )
                        }
                    }
                    RemoteSnackbarHost(
                        snackbar = snackbar,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    AnimatedContent(
                        targetState = connected,
                        transitionSpec = {
                            fadeIn(Motion.effects()) togetherWith fadeOut(Motion.effects())
                        },
                        label = "stage"
                    ) { isConnected ->
                        if (isConnected) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ModeBar(
                                    mode = controlMode,
                                    onModeChange = { viewModel.setControlMode(it) },
                                    appsOpen = appsOpen,
                                    onAppsClick = { appsOpen = !appsOpen },
                                    onKeyboardClick = { viewModel.openTyping() },
                                    enabled = connected
                                )
                                ControlSurface(
                                    controlMode = controlMode,
                                    onKey = { key, direction -> viewModel.sendKey(key, direction) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                )
                            }
                        } else {
                            ConnectionStage(
                                status = status,
                                deviceName = deviceName,
                                hasTv = hasTv,
                                isScanning = isScanning,
                                onRetry = { viewModel.reconnect() },
                                onChooseTv = { viewModel.showDevicePicker.value = true },
                                onRePair = { viewModel.rePair() },
                                onEnterCode = { viewModel.showPinDialog.value = true },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    RemoteSnackbarHost(
                        snackbar = snackbar,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    )
                }

                if (voice !is VoiceUi.Idle) {
                    VoicePanel(
                        state = voice,
                        onStop = { viewModel.stopVoice() },
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                } else if (isTyping) {
                    // Docked above the keyboard; the pad above stays usable. A new TV field starts fresh.
                    key(typingField) {
                        TypePanel(
                            initialText = typingField?.value.orEmpty(),
                            hint = typingField?.label,
                            onSendText = { viewModel.sendText(it) },
                            onKey = { viewModel.sendKey(it) },
                            onClose = { viewModel.closeTyping() },
                            modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
                        )
                    }
                } else {
                    ControlDeck(
                        enabled = connected,
                        onKey = { key -> viewModel.sendKey(key) }
                    )
                }
            }
        }
    }

    // ---- Sheets & dialogs --------------------------------------------------------------------

    if (showPinDialog) {
        PairingSheet(
            deviceName = deviceName,
            error = pairingError,
            onConfirm = { pin -> viewModel.finishPairing(pin) },
            onDismiss = { viewModel.showPinDialog.value = false }
        )
    }

    if (showDevicePicker) {
        DevicePickerSheet(
            currentIp = currentIp,
            connectedIp = (status as? ConnectionStatus.Connected)?.host,
            discoveredDevices = discoveredDevices,
            isScanning = isScanning,
            onScanClick = { viewModel.scanDevices() },
            onConnect = { ip, name -> viewModel.connectToTv(ip, name) },
            onDismiss = { viewModel.showDevicePicker.value = false }
        )
    }

    if (showSettings) {
        SettingsSheet(
            controlMode = controlMode,
            themeMode = themeMode,
            isDark = isDarkTheme(themeMode),
            pureBlack = pureBlack,
            dynamicColor = dynamicColor,
            hapticsEnabled = hapticsEnabled,
            volumeKeysControlTv = volumeKeys,
            autoKeyboard = autoKeyboard,
            autoUpdateCheck = autoUpdateCheck,
            hasTv = hasTv,
            powerOffEnabled = powerOffEnabled,
            powerOffMinute = powerOffMinute,
            versionName = viewModel.getAppVersion(),
            onControlModeChange = { viewModel.setControlMode(it) },
            onThemeModeChange = { viewModel.setThemeMode(it) },
            onPureBlackChange = { viewModel.setAmoledMode(it) },
            onDynamicColorChange = { viewModel.setDynamicColor(it) },
            onHapticsChange = { viewModel.setHapticsEnabled(it) },
            onVolumeKeysChange = { viewModel.setVolumeKeysControlTv(it) },
            onAutoKeyboardChange = { viewModel.setAutoKeyboard(it) },
            onAutoUpdateCheckChange = { viewModel.setAutoUpdateCheck(it) },
            onPowerOffEnabledChange = { viewModel.setPowerOffEnabled(it) },
            onPowerOffMinuteChange = { viewModel.setPowerOffMinute(it) },
            onAddApp = {
                viewModel.showSettings.value = false
                editingAppId = null
                showAddApp = true
            },
            onTvInput = { viewModel.sendKey(RemoteKey.TV_INPUT) },
            onSwitchTv = {
                viewModel.showSettings.value = false
                viewModel.showDevicePicker.value = true
            },
            onRePair = {
                viewModel.showSettings.value = false
                viewModel.rePair()
            },
            onTutorial = {
                viewModel.showSettings.value = false
                viewModel.openTutorial()
            },
            onCheckUpdate = {
                viewModel.showSettings.value = false
                viewModel.checkForUpdates(manual = true)
            },
            onDismiss = { viewModel.showSettings.value = false }
        )
    }

    if (showAddApp) {
        AddAppSheet(
            editing = editingApp,
            existing = shortcuts,
            onAddPreset = { viewModel.addShortcut(it.toShortcut()) },
            onSave = { app ->
                if (editingApp != null) viewModel.updateShortcut(app) else viewModel.addShortcut(app)
                showAddApp = false
                editingAppId = null
            },
            onDismiss = {
                showAddApp = false
                editingAppId = null
            }
        )
    }

    if (showTutorial) {
        TutorialSheet(onDismiss = { viewModel.dismissTutorial() })
    }

    availableUpdate?.let { update ->
        UpdateDialog(
            updateInfo = update,
            currentVersion = viewModel.getAppVersion(),
            onDownload = { url ->
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    context.startActivity(intent)
                } catch (e: Exception) {
                    viewModel.notify(browserErrorMessage)
                }
                viewModel.dismissUpdate(ignoreForNow = false)
            },
            onDismiss = { viewModel.dismissUpdate(ignoreForNow = true) }
        )
    }
}

@Composable
private fun ControlSurface(
    controlMode: ControlMode,
    onKey: (RemoteKey, KeyDirection) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = controlMode,
        transitionSpec = {
            fadeIn(Motion.effects()) togetherWith fadeOut(Motion.effects())
        },
        modifier = modifier,
        label = "controlMode"
    ) { mode ->
        when (mode) {
            ControlMode.SWIPE -> SwipePad(
                onKey = onKey,
                modifier = Modifier.fillMaxSize()
            )
            ControlMode.DPAD -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                DPad(
                    onKey = onKey,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun RemoteSnackbarHost(
    snackbar: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    SnackbarHost(
        hostState = snackbar,
        modifier = modifier
    ) { data ->
        Box(
            modifier = Modifier
                .clip(MaterialTheme.shapes.extraSmall)
                .background(scheme.inverseSurface)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = data.visuals.message,
                color = scheme.inverseOnSurface,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
