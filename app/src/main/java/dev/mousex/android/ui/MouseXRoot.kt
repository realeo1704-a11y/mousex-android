package dev.mousex.android.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mouse
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.mousex.android.MouseXApp
import dev.mousex.android.core.PointerDevices
import dev.mousex.android.core.ShizukuManager
import dev.mousex.android.core.ShizukuState
import dev.mousex.android.service.BridgeBus
import dev.mousex.android.service.isBridgeServiceEnabled
import dev.mousex.android.service.openAccessibilitySettings
import dev.mousex.android.service.openWriteSettings

enum class Screen(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Outlined.Home),
    BUTTONS("Tasti", Icons.Outlined.Mouse),
    POINTER("Puntatore", Icons.Outlined.Speed),
    PERSONALIZE("Aspetto", Icons.Outlined.Palette),
    SETUP("Setup", Icons.Outlined.Tune),
    DIAGNOSTICS("Diagnostica", Icons.Outlined.BugReport)
}

val BottomTabs = listOf(
    Screen.HOME,
    Screen.BUTTONS,
    Screen.POINTER,
    Screen.PERSONALIZE,
    Screen.SETUP
)

@Composable
fun MouseXRoot() {
    val prefs = MouseXApp.prefs
    val themeState by prefs.themes.collectAsStateWithLifecycle()
    MouseXTheme(themeState.selected) {
        MouseXContent(themeState)
    }
}

@Composable
private fun MouseXContent(themeState: dev.mousex.android.core.ThemeState) {
    val context = LocalContext.current
    val prefs = MouseXApp.prefs
    val config by prefs.config.collectAsStateWithLifecycle()
    val customCursors by prefs.customCursors.collectAsStateWithLifecycle()
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    var refresh by remember { mutableIntStateOf(0) }

    val shizuku by ShizukuManager.state.collectAsStateWithLifecycle()
    val connected by BridgeBus.connected.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        refresh++
        ShizukuManager.refresh()
    }

    val serviceEnabled = remember(refresh) { isBridgeServiceEnabled(context) }
    val mice = remember(refresh) { PointerDevices.list(context) }
    val speed = remember(refresh) { PointerDevices.currentSpeed(context) }
    val canWrite = remember(refresh) { PointerDevices.canWriteSpeed(context) }

    Scaffold(
        containerColor = Ink,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (screen != Screen.DIAGNOSTICS) {
                BottomBar(selected = screen) { screen = it }
            }
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (screen) {
                Screen.HOME -> HomeScreen(
                    config = config,
                    serviceEnabled = serviceEnabled,
                    bridgeConnected = connected,
                    miceCount = mice.size,
                    pointerSpeed = speed,
                    shizuku = shizuku,
                    onNavigate = { screen = it },
                    onToggleBridge = { enabled ->
                        prefs.update { it.copy(bridgeEnabled = enabled) }
                        if (enabled && !serviceEnabled) {
                            openAccessibilitySettings(context)
                        }
                    },
                    onEnableService = { openAccessibilitySettings(context) },
                    onOpenDiagnostics = { screen = Screen.DIAGNOSTICS },
                    onOpenUrl = { openUrl(context, it) }
                )

                Screen.BUTTONS -> ButtonsScreen(
                    config = config,
                    onUpdate = { prefs.update(it) },
                    onOpenUrl = { openUrl(context, it) }
                )

                Screen.POINTER -> PointerScreen(
                    mice = mice,
                    systemSpeed = speed,
                    canWriteSettings = canWrite,
                    shizuku = shizuku,
                    refreshKey = refresh,
                    onEnableWriteSettings = { openWriteSettings(context) }
                )

                Screen.PERSONALIZE -> PersonalizeScreen(
                    config = config,
                    themeState = themeState,
                    customCursors = customCursors,
                    onUpdate = { prefs.update(it) },
                    onSelectTheme = { prefs.selectTheme(it) },
                    onSaveTheme = { prefs.saveTheme(it) },
                    onDeleteTheme = { prefs.deleteTheme(it) },
                    onSaveCursor = { prefs.saveCursor(it) },
                    onDeleteCursor = { prefs.deleteCursor(it) }
                )

                Screen.SETUP -> SetupScreen(
                    serviceEnabled = serviceEnabled,
                    shizuku = shizuku,
                    canWriteSettings = canWrite,
                    onEnableService = { openAccessibilitySettings(context) },
                    onEnableWriteSettings = { openWriteSettings(context) },
                    onRequestShizuku = { ShizukuManager.requestPermission() },
                    onOpenShizuku = { openShizuku(context) },
                    onOpenUrl = { openUrl(context, it) }
                )

                Screen.DIAGNOSTICS -> DiagnosticsScreen(
                    serviceEnabled = serviceEnabled,
                    shizuku = shizuku,
                    onBack = { screen = Screen.HOME }
                )
            }
        }
    }
}

@Composable
private fun BottomBar(selected: Screen, onSelect: (Screen) -> Unit) {
    NavigationBar(
        containerColor = MxSurface,
        tonalElevation = 0.dp,
        modifier = Modifier.navigationBarsPadding()
    ) {
        BottomTabs.forEach { tab ->
            NavigationBarItem(
                selected = selected == tab,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MxOnAccent,
                    selectedTextColor = Lime,
                    indicatorColor = Lime,
                    unselectedIconColor = MxMuted,
                    unselectedTextColor = MxMuted
                )
            )
        }
    }
}

private fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

private fun openShizuku(context: Context) {
    val launch = context.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
    if (launch != null) {
        context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } else {
        openUrl(context, "https://shizuku.rikka.app/download/")
    }
}
