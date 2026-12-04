package dev.mousex.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.mousex.android.core.ShizukuState
import dev.mousex.android.service.BridgeBus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DiagnosticsScreen(
    serviceEnabled: Boolean,
    shizuku: ShizukuState,
    onBack: () -> Unit
) {
    val events by BridgeBus.events.collectAsStateWithLifecycle()
    val connected by BridgeBus.connected.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 20.dp, top = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Outlined.ArrowBack,
                    contentDescription = "Indietro",
                    tint = MxText
                )
            }
            Text("Diagnostica", style = MaterialTheme.typography.headlineMedium)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                MxCard {
                    Text("Stato del sistema", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    StatusRow(
                        "Servizio accessibilità",
                        if (serviceEnabled) "Attivo" else "Disattivato",
                        serviceEnabled
                    )
                    StatusRow(
                        "Bridge",
                        if (connected) "Connesso" else "Non connesso",
                        connected
                    )
                    StatusRow(
                        "Shizuku",
                        when (shizuku) {
                            ShizukuState.READY -> "Connesso"
                            ShizukuState.NOT_INSTALLED -> "Non installato"
                            ShizukuState.NOT_RUNNING -> "Non attivo"
                            ShizukuState.PERMISSION_REQUIRED -> "Permesso mancante"
                        },
                        shizuku == ShizukuState.READY
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionTitle("Eventi recenti")
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { BridgeBus.clear() }) {
                        Text("Pulisci", color = MxMuted)
                    }
                }
            }

            if (events.isEmpty()) {
                item {
                    EmptyHint(
                        "Nessun evento. Abilita il Bridge e usa il mouse per vedere i tasti e la rotella."
                    )
                }
            } else {
                items(events, key = { it.id }) { entry ->
                    EventRow(
                        time = entry.time,
                        kind = entry.kind,
                        detail = entry.detail
                    )
                }
            }

            item { Spacer(Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun StatusRow(label: String, value: String, active: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatusDot(active = active)
        Spacer(Modifier.width(10.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) Lime else MxMuted
        )
    }
}

@Composable
private fun EventRow(time: Long, kind: String, detail: String) {
    val formatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val color = when (kind) {
        "tasto" -> Lime
        "scroll" -> Teal
        "errore" -> MxDanger
        "cursore" -> MxMuted
        "shell" -> Teal
        else -> MxText
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MxSurface)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            formatter.format(Date(time)),
            style = MaterialTheme.typography.labelMedium,
            color = MxMuted
        )
        Spacer(Modifier.width(12.dp))
        Text(
            kind.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.width(74.dp)
        )
        Text(
            detail,
            style = MaterialTheme.typography.bodyMedium,
            color = MxText
        )
    }
}
