package dev.mousex.android.ui

import android.os.Build
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.mousex.android.BuildConfig
import dev.mousex.android.core.ShizukuState

@Composable
fun SetupScreen(
    serviceEnabled: Boolean,
    shizuku: ShizukuState,
    canWriteSettings: Boolean,
    onEnableService: () -> Unit,
    onEnableWriteSettings: () -> Unit,
    onRequestShizuku: () -> Unit,
    onOpenShizuku: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                title = "Setup",
                subtitle = "Due permessi per il Bridge, Shizuku per i comandi shell."
            )
        }

        item {
            StepCard(
                number = 1,
                title = "Servizio Accessibilità",
                description = "Permette a MouseX di leggere i movimenti e i tasti del mouse e di inviare tap. Non legge testi o contenuti delle app.",
                done = serviceEnabled,
                doneLabel = "Attivo",
                actionLabel = if (serviceEnabled) "Gestisci" else "Abilita",
                onAction = onEnableService
            )
        }

        item {
            StepCard(
                number = 2,
                title = "Modifica impostazioni di sistema",
                description = "Serve per regolare la velocità del puntatore con il cursore della schermata Puntatore.",
                done = canWriteSettings,
                doneLabel = "Consentito",
                actionLabel = if (canWriteSettings) "Gestisci" else "Consenti",
                onAction = onEnableWriteSettings
            )
        }

        item {
            StepCard(
                number = 3,
                title = "Shizuku (opzionale)",
                description = "Sblocca la velocità del puntatore senza il permesso di sistema e i comandi shell avanzati.",
                done = shizuku == ShizukuState.READY,
                doneLabel = "Connesso",
                actionLabel = null,
                onAction = null,
                optional = true
            )
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(MxSurfaceHigh)
                        .padding(14.dp)
                ) {
                    Icon(
                        Icons.Outlined.Warning,
                        contentDescription = null,
                        tint = MxDanger,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Questo dispositivo usa Android " + Build.VERSION.RELEASE + ". L'intercettazione del mouse richiede Android 14 (API 34) o successivo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MxMuted
                    )
                }
            }
        }

        item { ShizukuCard(shizuku, onRequestShizuku, onOpenShizuku) }

        item { SectionTitle("Come funziona") }

        item {
            MxCard {
                Text("Un solo servizio, nessun root", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "MouseX usa l'API MotionEvent di Android 14 per ricevere gli eventi del mouse, li interpreta e reinvia tap o gesti con AccessibilityService. Tutto resta sul dispositivo: nessun dato lascia il telefono.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MxMuted
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.Info,
                        contentDescription = null,
                        tint = Teal,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Quando è attivo, il Bridge consuma gli eventi del mouse: mettilo in pausa per le app con supporto mouse nativo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MxMuted
                    )
                }
            }
        }

        item { AboutCard(onOpenUrl) }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun StepCard(
    number: Int,
    title: String,
    description: String,
    done: Boolean,
    doneLabel: String,
    actionLabel: String?,
    onAction: (() -> Unit)?,
    optional: Boolean = false
) {
    MxCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (done) Lime else MxSurfaceHigh),
                contentAlignment = Alignment.Center
            ) {
                if (done) {
                    Icon(
                        Icons.Outlined.Check,
                        contentDescription = null,
                        tint = MxOnAccent,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text(
                        number.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MxMuted
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(2.dp))
                Text(
                    if (done) doneLabel else if (optional) "Opzionale" else "Da configurare",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (done) Lime else MxMuted
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(description, style = MaterialTheme.typography.bodyMedium, color = MxMuted)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (done) MxSurfaceHigh else Lime,
                    contentColor = if (done) MxText else MxOnAccent
                )
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun ShizukuCard(
    shizuku: ShizukuState,
    onRequest: () -> Unit,
    onOpenShizuku: () -> Unit
) {
    val label = when (shizuku) {
        ShizukuState.NOT_INSTALLED -> "Non installato"
        ShizukuState.NOT_RUNNING -> "Installato · non attivo"
        ShizukuState.PERMISSION_REQUIRED -> "Autorizzazione richiesta"
        ShizukuState.READY -> "Connesso"
    }
    val ready = shizuku == ShizukuState.READY

    MxCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(
                icon = Icons.Outlined.Terminal,
                tint = if (ready) Lime else Teal,
                background = if (ready) LimeSoft else MxSurfaceHigh
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Shizuku", style = MaterialTheme.typography.titleMedium)
                Text(
                    label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (ready) Lime else MxMuted
                )
            }
            Badge(if (ready) "PRONTO" else "OPZIONALE")
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Shizuku avvia i comandi con i permessi della shell, senza root. Installalo dall'app ufficiale e avvialo tramite wireless debugging o ADB.",
            style = MaterialTheme.typography.bodyMedium,
            color = MxMuted
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            when (shizuku) {
                ShizukuState.NOT_INSTALLED -> {
                    Button(
                        onClick = { onOpenShizuku() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Lime,
                            contentColor = MxOnAccent
                        )
                    ) { Text("Installa Shizuku") }
                }

                ShizukuState.NOT_RUNNING -> {
                    Button(
                        onClick = onOpenShizuku,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Lime,
                            contentColor = MxOnAccent
                        )
                    ) { Text("Apri Shizuku") }
                }

                ShizukuState.PERMISSION_REQUIRED -> {
                    Button(
                        onClick = onRequest,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Lime,
                            contentColor = MxOnAccent
                        )
                    ) { Text("Autorizza") }
                    OutlinedButton(
                        onClick = onOpenShizuku,
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Apri Shizuku", color = MxText) }
                }

                ShizukuState.READY -> {
                    Text(
                        "Comandi shell e impostazioni di sistema disponibili.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Teal
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutCard(onOpenUrl: (String) -> Unit) {
    MxCard {
        Text("MouseX", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(4.dp))
        Text(
            "Versione " + BuildConfig.VERSION_NAME + " · licenza MIT",
            style = MaterialTheme.typography.bodyMedium,
            color = MxMuted
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Codice sorgente, istruzioni e release su GitHub.",
            style = MaterialTheme.typography.bodyMedium,
            color = MxMuted
        )
        Spacer(Modifier.height(6.dp))
        TextButton(
            onClick = { onOpenUrl("https://github.com/realeo1704-a11y/mousex-android") },
            contentPadding = PaddingValues(0.dp)
        ) {
            Text(
                "github.com/realeo1704-a11y/mousex-android",
                color = Lime,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
