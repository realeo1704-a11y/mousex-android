package dev.mousex.android.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Mouse
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.mousex.android.BuildConfig
import dev.mousex.android.core.MouseConfig
import dev.mousex.android.core.ShizukuState

@Composable
fun HomeScreen(
    config: MouseConfig,
    serviceEnabled: Boolean,
    bridgeConnected: Boolean,
    miceCount: Int,
    pointerSpeed: Int,
    shizuku: ShizukuState,
    onNavigate: (Screen) -> Unit,
    onToggleBridge: (Boolean) -> Unit,
    onEnableService: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val shizukuLabel = when (shizuku) {
        ShizukuState.READY -> "OK"
        ShizukuState.NOT_INSTALLED -> "—"
        ShizukuState.NOT_RUNNING -> "OFF"
        ShizukuState.PERMISSION_REQUIRED -> "!"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Lime),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Mouse, contentDescription = null, tint = MxOnAccent)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("MouseX", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
                    Text(
                        "POINTER TOOLKIT",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = MxMuted
                    )
                }
                Badge(
                    text = if (config.bridgeEnabled && bridgeConnected) "LIVE" else "IDLE",
                    color = if (config.bridgeEnabled && bridgeConnected) Lime else MxMuted,
                    background = if (config.bridgeEnabled && bridgeConnected) LimeSoft else MxSurfaceHigh
                )
            }
        }

        item {
            Text(
                "Il tuo mouse,\nsenza limiti.",
                style = androidx.compose.material3.MaterialTheme.typography.displaySmall,
                color = MxText
            )
        }

        item {
            MxCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusDot(active = config.bridgeEnabled && bridgeConnected)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (config.bridgeEnabled) "Bridge attivo" else "Bridge in pausa",
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                        )
                        Text(
                            when {
                                !serviceEnabled -> "Servizio accessibilità non abilitato"
                                config.bridgeEnabled -> "Il mouse passa da MouseX"
                                else -> "Il mouse usa Android"
                            },
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                            color = MxMuted
                        )
                    }
                    Switch(
                        checked = config.bridgeEnabled,
                        onCheckedChange = onToggleBridge,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MxOnAccent,
                            checkedTrackColor = Lime,
                            uncheckedThumbColor = MxMuted,
                            uncheckedTrackColor = MxSurfaceHigh,
                            uncheckedBorderColor = MxOutline
                        )
                    )
                }

                if (!serviceEnabled) {
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onEnableService,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Lime,
                            contentColor = MxOnAccent
                        )
                    ) {
                        Text("Abilita il servizio", fontWeight = FontWeight.SemiBold)
                    }
                } else if (!config.bridgeEnabled) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Attiva il Bridge per usare le mappature dei tasti, la rotella e le azioni di sistema.",
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        color = MxMuted
                    )
                }

                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "L'intercettazione richiede Android 14 o successivo. Su questa versione restano disponibili diagnostica e velocità puntatore.",
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        color = MxDanger
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(miceCount.toString(), "Mouse", Modifier.weight(1f))
                StatTile(
                    value = if (pointerSpeed > 0) "+" + pointerSpeed else pointerSpeed.toString(),
                    label = "Puntatore",
                    modifier = Modifier.weight(1f)
                )
                StatTile(shizukuLabel, "Shizuku", Modifier.weight(1f))
            }
        }

        item { SectionTitle("Strumenti") }

        item {
            ToolRow(
                title = "Rimappa i tasti",
                subtitle = "5 pulsanti, azioni di sistema e media",
                icon = Icons.Outlined.Mouse
            ) { onNavigate(Screen.BUTTONS) }
        }

        item {
            ToolRow(
                title = "Velocità puntatore",
                subtitle = "Sensibilità di sistema e dispositivi",
                icon = Icons.Outlined.Speed
            ) { onNavigate(Screen.POINTER) }
        }

        item {
            ToolRow(
                title = "Temi e cursore",
                subtitle = "4 temi, crea il tuo, stile e colore puntatore",
                icon = Icons.Outlined.Palette
            ) { onNavigate(Screen.PERSONALIZE) }
        }

        item {
            ToolRow(
                title = "Diagnostica live",
                subtitle = "Guarda cosa arriva dal mouse",
                icon = Icons.Outlined.BugReport
            ) { onOpenDiagnostics() }
        }

        item {
            ToolRow(
                title = "Setup e permessi",
                subtitle = "Accessibilità, Shizuku, impostazioni",
                icon = Icons.Outlined.Tune
            ) { onNavigate(Screen.SETUP) }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text(
                "v" + BuildConfig.VERSION_NAME + "  ·  open source su GitHub  →",
                style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                color = MxMuted,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenUrl("https://github.com/realeo1704-a11y/mousex-android") }
                    .padding(vertical = 8.dp)
            )
        }
    }
}
