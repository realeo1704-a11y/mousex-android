package dev.mousex.android.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Mouse
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.mousex.android.core.ActionGroup
import dev.mousex.android.core.MappingPresets
import dev.mousex.android.core.MouseAction
import dev.mousex.android.core.MouseButton
import dev.mousex.android.core.MouseConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ButtonsScreen(
    config: MouseConfig,
    onUpdate: ((MouseConfig) -> MouseConfig) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    var pickerButton by remember { mutableStateOf<MouseButton?>(null) }
    var showAppPicker by remember { mutableStateOf(false) }

    val needsShell = config.mapping.values.any { it == MouseAction.SHELL_COMMAND }
    val needsApp = config.mapping.values.any { it == MouseAction.LAUNCH_APP }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                title = "Tasti",
                subtitle = "Assegna un'azione a ogni pulsante del mouse."
            )
        }

        item { PresetRow(config, onUpdate) }

        items(MouseButton.entries) { button ->
            val action = config.mapping[button] ?: MouseAction.NONE
            MxCard(onClick = { pickerButton = button }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Outlined.Mouse)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(button.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            button.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MxMuted
                        )
                    }
                    Badge(action.title)
                    Spacer(Modifier.width(8.dp))
                    Text("›", color = MxMuted, fontWeight = FontWeight.Bold)
                }
            }
        }

        item { SectionTitle("Comportamento") }

        item { BehaviorCard(config, onUpdate) }

        if (needsShell) {
            item { ShellCommandCard(config, onUpdate, onOpenUrl) }
        }

        if (needsApp) {
            item {
                LaunchAppCard(config) { showAppPicker = true }
            }
        }

        item { BridgeNotice() }

        item { Spacer(Modifier.height(10.dp)) }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val currentButton = pickerButton
    if (currentButton != null) {
        ModalBottomSheet(
            onDismissRequest = { pickerButton = null },
            sheetState = sheetState,
            containerColor = MxSurface
        ) {
            ActionPickerContent(
                button = currentButton,
                current = config.mapping[currentButton] ?: MouseAction.NONE,
                onSelect = { action ->
                    onUpdate { it.copy(mapping = it.mapping + (currentButton to action)) }
                    pickerButton = null
                    if (action == MouseAction.LAUNCH_APP && config.launchTarget.isBlank()) {
                        showAppPicker = true
                    }
                }
            )
        }
    }

    if (showAppPicker) {
        ModalBottomSheet(
            onDismissRequest = { showAppPicker = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MxSurface
        ) {
            AppPickerContent(
                onDismiss = { showAppPicker = false },
                onPick = { packageName, label ->
                    onUpdate { it.copy(launchTarget = packageName, launchTargetLabel = label) }
                    showAppPicker = false
                }
            )
        }
    }
}

@Composable
private fun PresetRow(config: MouseConfig, onUpdate: ((MouseConfig) -> MouseConfig) -> Unit) {
    Column {
        SectionTitle("Preset")
        Column(
            modifier = Modifier.padding(top = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MappingPresets.all.chunked(2).forEach { rowPresets ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowPresets.forEach { preset ->
                        FilterChip(
                            selected = config.mapping == preset.mapping,
                            onClick = { onUpdate { it.copy(mapping = preset.mapping) } },
                            modifier = Modifier.weight(1f),
                            label = {
                                Text(
                                    preset.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MxSurface,
                                labelColor = MxMuted,
                                selectedContainerColor = Lime,
                                selectedLabelColor = MxOnAccent
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = config.mapping == preset.mapping,
                                borderColor = MxOutline,
                                selectedBorderColor = Lime
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BehaviorCard(config: MouseConfig, onUpdate: ((MouseConfig) -> MouseConfig) -> Unit) {
    var longPress by remember(config.longPressMs) {
        mutableFloatStateOf(config.longPressMs.toFloat())
    }
    var scrollStep by remember(config.scrollStepDp) {
        mutableFloatStateOf(config.scrollStepDp.toFloat())
    }

    MxCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Pressione lunga", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.weight(1f))
            Badge(longPress.toInt().toString() + " ms")
        }
        Slider(
            value = longPress,
            onValueChange = { longPress = it },
            onValueChangeFinished = {
                onUpdate { it.copy(longPressMs = longPress.toInt()) }
            },
            valueRange = 300f..1200f,
            steps = 8,
            colors = sliderColors()
        )

        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Passo rotella", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.weight(1f))
            Badge(scrollStep.toInt().toString() + " dp")
        }
        Slider(
            value = scrollStep,
            onValueChange = { scrollStep = it },
            onValueChangeFinished = {
                onUpdate { it.copy(scrollStepDp = scrollStep.toInt()) }
            },
            valueRange = 24f..140f,
            steps = 14,
            colors = sliderColors()
        )

        Spacer(Modifier.height(6.dp))
        ToggleRow("Scrolling invertito", config.invertScroll) { value ->
            onUpdate { it.copy(invertScroll = value) }
        }
        ToggleRow("Feedback aptico", config.haptics) { value ->
            onUpdate { it.copy(haptics = value) }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Cursore, colore, dimensione e temi sono nella scheda Aspetto.",
            style = MaterialTheme.typography.bodyMedium,
            color = MxMuted
        )
    }
}

@Composable
private fun ToggleRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MxOnAccent,
                checkedTrackColor = Lime,
                uncheckedThumbColor = MxMuted,
                uncheckedTrackColor = MxSurfaceHigh,
                uncheckedBorderColor = MxOutline
            )
        )
    }
}

@Composable
private fun sliderColors() = SliderDefaults.colors(
    thumbColor = Lime,
    activeTrackColor = Lime,
    inactiveTrackColor = MxOutline,
    activeTickColor = MxOnAccent,
    inactiveTickColor = MxOutline
)

@Composable
private fun ShellCommandCard(
    config: MouseConfig,
    onUpdate: ((MouseConfig) -> MouseConfig) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    var command by remember(config.shellCommand) { mutableStateOf(config.shellCommand) }

    MxCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Outlined.Info, tint = Teal, background = MxSurfaceHigh)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Comando shell", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Eseguito con Shizuku quando premi il tasto mappato.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MxMuted
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = command,
            onValueChange = { command = it },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            textStyle = MaterialTheme.typography.bodyMedium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Lime,
                unfocusedBorderColor = MxOutline,
                focusedTextColor = MxText,
                unfocusedTextColor = MxText,
                cursorColor = Lime
            )
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { onOpenUrl("https://shizuku.rikka.app/guide/setup/") }) {
                Text("Guida Shizuku", color = Teal)
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = { onUpdate { it.copy(shellCommand = command) } },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = MxOnAccent)
            ) {
                Text("Salva")
            }
        }
    }
}

@Composable
private fun LaunchAppCard(config: MouseConfig, onPick: () -> Unit) {
    MxCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Outlined.Mouse, tint = Teal, background = MxSurfaceHigh)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("App da aprire", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (config.launchTargetLabel.isBlank()) {
                        "Nessuna app selezionata"
                    } else {
                        config.launchTargetLabel
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MxMuted
                )
            }
            TextButton(onClick = onPick) { Text("Scegli", color = Lime) }
        }
    }
}

@Composable
private fun BridgeNotice() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MxSurfaceHigh)
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            Icons.Outlined.Warning,
            contentDescription = null,
            tint = MxDanger,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            "Con il Bridge attivo il servizio intercetta il mouse a livello di sistema: i tap vengono reiniettati da MouseX. Se un'app gestisce il mouse in modo nativo, metti il Bridge in pausa.",
            style = MaterialTheme.typography.bodyMedium,
            color = MxMuted
        )
    }
}

@Composable
private fun ActionPickerContent(
    button: MouseButton,
    current: MouseAction,
    onSelect: (MouseAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Text("Azione per " + button.title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(4.dp))
        Text(
            "Viene eseguita alla pressione del tasto.",
            style = MaterialTheme.typography.bodyMedium,
            color = MxMuted
        )
        Spacer(Modifier.height(14.dp))
        LazyColumn(Modifier.heightIn(max = 460.dp)) {
            ActionGroup.entries.forEach { group ->
                val actions = MouseAction.entries.filter { it.group == group }
                if (actions.isEmpty()) return@forEach
                item {
                    Text(
                        group.title.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MxMuted,
                        modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                    )
                }
                items(actions) { action ->
                    val selected = action == current
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) LimeSoft else MxSurface)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .padding(end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconBadge(
                            icon = action.icon,
                            tint = if (selected) Lime else MxMuted,
                            background = if (selected) MxSurfaceHigh else MxSurfaceHigh
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(action.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                action.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MxMuted
                            )
                        }
                        if (selected) {
                            Icon(
                                Icons.Outlined.Check,
                                contentDescription = null,
                                tint = Lime,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                }
            }
        }
    }
}

@Composable
private fun AppPickerContent(onDismiss: () -> Unit, onPick: (String, String) -> Unit) {
    val context = LocalContext.current
    val apps = remember {
        val pm = context.packageManager
        pm.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
            0
        ).mapNotNull { info ->
            val application = info.activityInfo?.applicationInfo ?: return@mapNotNull null
            application.packageName to info.loadLabel(pm).toString()
        }.distinctBy { it.first }
            .sortedBy { it.second.lowercase() }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
    ) {
        Text("Scegli un'app", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(4.dp))
        Text(
            "L'app viene aperta dal tasto mappato.",
            style = MaterialTheme.typography.bodyMedium,
            color = MxMuted
        )
        Spacer(Modifier.height(12.dp))
        if (apps.isEmpty()) {
            EmptyHint("Nessuna app avviabile trovata.")
        } else {
            LazyColumn(Modifier.heightIn(max = 440.dp)) {
                items(apps) { (packageName, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MxSurface)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(label, style = MaterialTheme.typography.titleMedium)
                            Text(
                                packageName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MxMuted
                            )
                        }
                        TextButton(onClick = { onPick(packageName, label) }) {
                            Text("Usa", color = Lime)
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onDismiss) { Text("Chiudi", color = MxMuted) }
    }
}
