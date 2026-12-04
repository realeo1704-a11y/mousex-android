package dev.mousex.android.core

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.VolumeDown
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.ui.graphics.vector.ImageVector

/** Physical buttons exposed by Android's MotionEvent API. */
enum class MouseButton(val id: Int, val title: String, val subtitle: String) {
    PRIMARY(1, "Tasto sinistro", "Clic principale"),
    SECONDARY(2, "Tasto destro", "Menu contestuale"),
    MIDDLE(4, "Rotella", "Clic centrale"),
    BACK(8, "Laterale 1", "Indietro"),
    FORWARD(16, "Laterale 2", "Avanti");

    companion object {
        fun fromId(id: Int): MouseButton? = entries.firstOrNull { it.id == id }
    }
}

enum class ActionGroup(val title: String) {
    PUNTATORE("Puntatore"),
    SISTEMA("Sistema"),
    MEDIA("Volume e media"),
    AVANZATE("Avanzate")
}

enum class MouseAction(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val group: ActionGroup
) {
    NONE("Nessuna azione", "Il tasto viene ignorato", Icons.Outlined.Block, ActionGroup.PUNTATORE),
    TAP("Tap", "Tocca il punto sotto il cursore", Icons.Outlined.TouchApp, ActionGroup.PUNTATORE),
    LONG_PRESS("Pressione lunga", "Tieni premuto sotto il cursore", Icons.Outlined.Timer, ActionGroup.PUNTATORE),
    BACK("Indietro", "Naviga alla schermata precedente", Icons.Outlined.ArrowBack, ActionGroup.SISTEMA),
    HOME("Home", "Torna alla schermata iniziale", Icons.Outlined.Home, ActionGroup.SISTEMA),
    RECENTS("App recenti", "Apri il selettore delle app", Icons.Outlined.History, ActionGroup.SISTEMA),
    NOTIFICATIONS("Notifiche", "Apri il pannello delle notifiche", Icons.Outlined.Notifications, ActionGroup.SISTEMA),
    QUICK_SETTINGS("Impostazioni rapide", "Apri il pannello dei quick settings", Icons.Outlined.Settings, ActionGroup.SISTEMA),
    VOLUME_UP("Alza volume", "Aumenta il volume multimediale", Icons.Outlined.VolumeUp, ActionGroup.MEDIA),
    VOLUME_DOWN("Abbassa volume", "Riduci il volume multimediale", Icons.Outlined.VolumeDown, ActionGroup.MEDIA),
    MEDIA_PLAY_PAUSE("Play / Pausa", "Controlla la riproduzione", Icons.Outlined.PlayArrow, ActionGroup.MEDIA),
    MEDIA_NEXT("Brano successivo", "Salta al brano successivo", Icons.Outlined.SkipNext, ActionGroup.MEDIA),
    MEDIA_PREV("Brano precedente", "Torna al brano precedente", Icons.Outlined.SkipPrevious, ActionGroup.MEDIA),
    LAUNCH_APP("Apri app", "Avvia un'app scelta da te", Icons.Outlined.Apps, ActionGroup.AVANZATE),
    SHELL_COMMAND("Comando shell", "Esegue un comando tramite Shizuku", Icons.Outlined.Terminal, ActionGroup.AVANZATE);

    companion object {
        fun fromName(name: String?): MouseAction = entries.firstOrNull { it.name == name } ?: NONE
    }
}

data class MappingPreset(
    val name: String,
    val mapping: Map<MouseButton, MouseAction>
)

object MappingPresets {
    val default = MappingPreset(
        "Default",
        mapOf(
            MouseButton.PRIMARY to MouseAction.TAP,
            MouseButton.SECONDARY to MouseAction.LONG_PRESS,
            MouseButton.MIDDLE to MouseAction.HOME,
            MouseButton.BACK to MouseAction.BACK,
            MouseButton.FORWARD to MouseAction.RECENTS
        )
    )

    val media = MappingPreset(
        "Media",
        mapOf(
            MouseButton.PRIMARY to MouseAction.TAP,
            MouseButton.SECONDARY to MouseAction.MEDIA_PLAY_PAUSE,
            MouseButton.MIDDLE to MouseAction.MEDIA_NEXT,
            MouseButton.BACK to MouseAction.MEDIA_PREV,
            MouseButton.FORWARD to MouseAction.VOLUME_UP
        )
    )

    val presentation = MappingPreset(
        "Presentazione",
        mapOf(
            MouseButton.PRIMARY to MouseAction.TAP,
            MouseButton.SECONDARY to MouseAction.LONG_PRESS,
            MouseButton.MIDDLE to MouseAction.MEDIA_NEXT,
            MouseButton.BACK to MouseAction.MEDIA_PREV,
            MouseButton.FORWARD to MouseAction.NOTIFICATIONS
        )
    )

    val navigation = MappingPreset(
        "Navigazione",
        mapOf(
            MouseButton.PRIMARY to MouseAction.TAP,
            MouseButton.SECONDARY to MouseAction.BACK,
            MouseButton.MIDDLE to MouseAction.HOME,
            MouseButton.BACK to MouseAction.BACK,
            MouseButton.FORWARD to MouseAction.RECENTS
        )
    )

    val all = listOf(default, media, presentation, navigation)
}
