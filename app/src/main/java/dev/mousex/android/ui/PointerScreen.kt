package dev.mousex.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Mouse
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.mousex.android.core.PointerDevice
import dev.mousex.android.core.PointerDevices
import dev.mousex.android.core.ShizukuManager
import dev.mousex.android.core.ShizukuState
import kotlinx.coroutines.launch

@Composable
fun PointerScreen(
    mice: List<PointerDevice>,
    systemSpeed: Int,
    canWriteSettings: Boolean,
    shizuku: ShizukuState,
    refreshKey: Int,
    onEnableWriteSettings: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var speed by remember(systemSpeed, refreshKey) { mutableIntStateOf(systemSpeed) }
    var message by remember { mutableStateOf<String?>(null) }

    fun applySpeed() {
        val written = PointerDevices.writeSpeed(context, speed)
        if (written) {
            message = "Velocità applicata"
            return
        }
        if (shizuku == ShizukuState.READY) {
            scope.launch {
                val result = ShizukuManager.exec(
                    "settings put system " + PointerDevices.POINTER_SPEED_KEY + " " + speed
                )
                message = if (result.code == 0) {
                    "Velocità applicata con Shizuku"
                } else {
                    "Shizuku: " + result.summary
                }
            }
        } else {
            message = "Serve il permesso per modificare le impostazioni di sistema"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenHeader(
                title = "Puntatore",
                subtitle = "Sensibilità, dispositivi collegati e test live."
            )
        }

        item {
            MxCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Velocità di sistema", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Valore Android per mouse e touchpad",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MxMuted
                        )
                    }
                    Text(
                        text = if (speed > 0) "+" + speed else speed.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Lime,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                Slider(
                    value = speed.toFloat(),
                    onValueChange = { speed = it.toInt() },
                    valueRange = PointerDevices.MIN_SPEED.toFloat()..PointerDevices.MAX_SPEED.toFloat(),
                    steps = 13,
                    colors = SliderDefaults.colors(
                        thumbColor = Lime,
                        activeTrackColor = Lime,
                        inactiveTrackColor = MxOutline,
                        activeTickColor = MxOnAccent,
                        inactiveTickColor = MxOutline
                    )
                )
                Row {
                    Text("Lenta", style = MaterialTheme.typography.labelMedium, color = MxMuted)
                    Spacer(Modifier.weight(1f))
                    Text("Veloce", style = MaterialTheme.typography.labelMedium, color = MxMuted)
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { applySpeed() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = MxOnAccent)
                ) {
                    Text("Applica", fontWeight = FontWeight.SemiBold)
                }

                message?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = Teal)
                }

                if (!canWriteSettings) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MxSurfaceHigh)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = null,
                            tint = Teal,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "MouseX non può scrivere le impostazioni di sistema.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MxMuted,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onEnableWriteSettings) {
                            Text("Consenti", color = Lime)
                        }
                    }
                }
            }
        }

        item { SectionTitle("Dispositivi") }

        if (mice.isEmpty()) {
            item {
                EmptyHint(
                    "Nessun mouse rilevato. Collega un mouse USB, Bluetooth o un touchpad e riprova."
                )
            }
        } else {
            mice.forEach { device ->
                item(key = device.id) { DeviceRow(device) }
            }
        }

        item { SectionTitle("Test del puntatore") }

        item { PointerPlayground() }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun DeviceRow(device: PointerDevice) {
    MxCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Outlined.Mouse)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(device.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    device.hardwareId,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MxMuted
                )
            }
            Badge(if (device.isExternal) "ESTERNO" else device.kind.uppercase())
        }
    }
}

@Composable
private fun PointerPlayground() {
    var lastEvent by remember { mutableStateOf("Passa il mouse qui") }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(MxSurfaceHigh)
            .border(1.dp, MxOutline, RoundedCornerShape(22.dp))
            .pointerHoverIcon(PointerIcon.Crosshair)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull() ?: continue
                        val x = change.position.x.toInt()
                        val y = change.position.y.toInt()
                        lastEvent = when (event.type) {
                            PointerEventType.Enter -> "Enter · x " + x + " · y " + y
                            PointerEventType.Move -> "Move · x " + x + " · y " + y
                            PointerEventType.Press -> "Clic · x " + x + " · y " + y
                            PointerEventType.Release -> "Rilascio · x " + x + " · y " + y
                            PointerEventType.Exit -> "Il mouse è uscito"
                            else -> event.type.toString() + " · x " + x + " · y " + y
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Outlined.Mouse,
                contentDescription = null,
                tint = Lime,
                modifier = Modifier.size(34.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                lastEvent,
                style = MaterialTheme.typography.titleMedium,
                color = MxText
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Eventi grezzi ricevuti da questa area",
                style = MaterialTheme.typography.labelMedium,
                color = MxMuted
            )
        }
    }
}
