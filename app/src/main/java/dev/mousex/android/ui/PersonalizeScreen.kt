package dev.mousex.android.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Mouse
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.mousex.android.core.CursorStyle
import dev.mousex.android.core.CustomCursor
import dev.mousex.android.core.CustomCursors
import dev.mousex.android.core.MouseConfig
import dev.mousex.android.core.MxColors
import dev.mousex.android.core.MxTheme
import dev.mousex.android.core.MxThemes
import dev.mousex.android.core.ThemeState

@Composable
fun PersonalizeScreen(
    config: MouseConfig,
    themeState: ThemeState,
    customCursors: List<CustomCursor>,
    onUpdate: ((MouseConfig) -> MouseConfig) -> Unit,
    onSelectTheme: (String) -> Unit,
    onSaveTheme: (MxTheme) -> Unit,
    onDeleteTheme: (String) -> Unit,
    onSaveCursor: (CustomCursor) -> Unit,
    onDeleteCursor: (String) -> Unit
) {
    var showCreator by rememberSaveable { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<MxTheme?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenHeader(
                title = "Personalizzazione",
                subtitle = "Temi, cursore e dettagli. Tutto si applica subito."
            )
        }

        item { SectionTitle("Cursore") }
        item {
            CursorCard(
                config = config,
                customCursors = customCursors,
                onUpdate = onUpdate,
                onSaveCursor = onSaveCursor,
                onDeleteCursor = onDeleteCursor
            )
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Temi", Modifier.weight(1f))
                Text(
                    MxThemes.builtIns.size.toString() + " inclusi",
                    style = MaterialTheme.typography.labelMedium,
                    color = MxMuted
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MxThemes.builtIns.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { theme ->
                            ThemeCard(
                                theme = theme,
                                selected = theme.id == themeState.selectedId,
                                onSelect = { onSelectTheme(theme.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("I tuoi temi", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Crea una palette con i tuoi colori.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MxMuted
                    )
                }
                TextButton(onClick = { showCreator = true }) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Crea tema", color = Lime)
                }
            }
        }

        if (themeState.custom.isEmpty()) {
            item {
                EmptyHint("Non hai ancora temi personali. Tocca Crea tema e scegli sfondo, accento e dettagli.")
            }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    themeState.custom.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            row.forEach { theme ->
                                ThemeCard(
                                    theme = theme,
                                    selected = theme.id == themeState.selectedId,
                                    onSelect = { onSelectTheme(theme.id) },
                                    onDelete = { pendingDelete = theme },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = { showCreator = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = MxOnAccent)
            ) {
                Icon(Icons.Outlined.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Crea un tema", fontWeight = FontWeight.SemiBold)
            }
        }

        item {
            Text(
                "Tutti i cursori MouseX sono disegnati da zero. Puoi anche disegnarne uno tuo con il dito e usarlo al posto degli stili inclusi.",
                style = MaterialTheme.typography.labelMedium,
                color = MxMuted,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }

    if (showCreator) {
        ThemeCreatorSheet(
            onDismiss = { showCreator = false },
            onSave = { theme ->
                onSaveTheme(theme)
                showCreator = false
            }
        )
    }

    val deleting = pendingDelete
    if (deleting != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = MxSurface,
            title = { Text("Eliminare " + deleting.name + "?") },
            text = {
                Text(
                    "Il tema personale verrà rimosso. Se è quello attivo, MouseX torna a Ink.",
                    color = MxMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteTheme(deleting.id)
                    pendingDelete = null
                }) { Text("Elimina", color = MxDanger) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Annulla", color = MxMuted) }
            }
        )
    }
}

@Composable
private fun CursorCard(
    config: MouseConfig,
    customCursors: List<CustomCursor>,
    onUpdate: ((MouseConfig) -> MouseConfig) -> Unit,
    onSaveCursor: (CustomCursor) -> Unit,
    onDeleteCursor: (String) -> Unit
) {
    var size by remember(config.cursorSizeDp) { mutableFloatStateOf(config.cursorSizeDp.toFloat()) }
    var showStudio by rememberSaveable { mutableStateOf(false) }
    var pendingCursorDelete by remember { mutableStateOf<CustomCursor?>(null) }
    val cursorColor = Color(config.cursorColor)
    val previewSize = size.toInt().coerceAtLeast(56).coerceAtMost(78)
    val selectedCustom = customCursors.firstOrNull { it.id == config.customCursorId }
    val selectedStyle = if (selectedCustom == null) config.cursorStyle else null

    MxCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Outlined.Mouse, tint = Lime)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Mostra cursore MouseX", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Disegnato sopra le app quando il Bridge è attivo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MxMuted
                )
            }
            Switch(
                checked = config.showCursor,
                onCheckedChange = { value -> onUpdate { it.copy(showCursor = value) } },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MxOnAccent,
                    checkedTrackColor = Lime,
                    uncheckedThumbColor = MxMuted,
                    uncheckedTrackColor = MxSurfaceHigh,
                    uncheckedBorderColor = MxOutline
                )
            )
        }

        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MxSurfaceHigh),
            contentAlignment = Alignment.Center
        ) {
            CursorPreview(
                style = config.cursorStyle,
                color = cursorColor,
                sizeDp = previewSize,
                customCursor = selectedCustom
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Anteprima" + (if (previewSize > size.toInt()) " ingrandita" else " 1:1") +
                " · il puntatore reale è " + size.toInt() + " dp",
            style = MaterialTheme.typography.labelMedium,
            color = MxMuted
        )

        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dimensione", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.weight(1f))
            Badge(size.toInt().toString() + " dp")
        }
        Slider(
            value = size,
            onValueChange = { size = it },
            onValueChangeFinished = { onUpdate { it.copy(cursorSizeDp = size.toInt()) } },
            valueRange = 20f..96f,
            steps = 18,
            colors = SliderDefaults.colors(
                thumbColor = Lime,
                activeTrackColor = Lime,
                inactiveTrackColor = MxOutline,
                activeTickColor = MxOnAccent,
                inactiveTickColor = MxOutline
            )
        )

        Text("Stile", style = MaterialTheme.typography.titleMedium)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CursorStyle.entries.chunked(2).forEach { rowStyles ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowStyles.forEach { style ->
                        val isSelected = selectedStyle == style
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                onUpdate { it.copy(cursorStyle = style, customCursorId = "") }
                            },
                            modifier = Modifier.weight(1f),
                            label = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CursorPreview(
                                        style = style,
                                        color = cursorColor,
                                        sizeDp = 22
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        style.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MxSurfaceHigh,
                                labelColor = MxMuted,
                                selectedContainerColor = Lime,
                                selectedLabelColor = MxOnAccent
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = MxOutline,
                                selectedBorderColor = Lime
                            )
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            selectedCustom?.let { "Il tuo disegno: " + it.name } ?: selectedStyle?.subtitle.orEmpty(),
            style = MaterialTheme.typography.bodyMedium,
            color = if (selectedCustom != null) Lime else MxMuted
        )

        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Cursori disegnati", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Disegna una forma con il dito e usala come puntatore.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MxMuted
                )
            }
            TextButton(onClick = { showStudio = true }) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Crea", color = Lime)
            }
        }
        if (customCursors.isEmpty()) {
            Spacer(Modifier.height(4.dp))
            EmptyHint("Nessun cursore disegnato. Tocca Crea e traccia la tua forma: la punta in alto a sinistra sarà il punto di click.")
        } else {
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                customCursors.forEach { cursor ->
                    CustomCursorCard(
                        cursor = cursor,
                        selected = config.customCursorId == cursor.id,
                        color = cursorColor,
                        onSelect = { onUpdate { it.copy(customCursorId = cursor.id) } },
                        onDelete = { pendingCursorDelete = cursor },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text("Colore", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        SwatchRow(
            swatches = MxThemes.cursorColors,
            selected = config.cursorColor.toInt(),
            onSelect = { value -> onUpdate { it.copy(cursorColor = value.toLong() and 0xFFFFFFFFL) } }
        )

        if (!config.showCursor) {
            Spacer(Modifier.height(10.dp))
            Text(
                "Attiva l'interruttore per vedere il cursore sopra le app.",
                style = MaterialTheme.typography.bodyMedium,
                color = Teal
            )
        }
    }

    if (showStudio) {
        CursorStudioDialog(
            color = cursorColor,
            onDismiss = { showStudio = false },
            onSave = { name, strokes ->
                onSaveCursor(CustomCursors.newCursor(name, strokes))
                showStudio = false
            }
        )
    }

    val deletingCursor = pendingCursorDelete
    if (deletingCursor != null) {
        AlertDialog(
            onDismissRequest = { pendingCursorDelete = null },
            containerColor = MxSurface,
            title = { Text("Eliminare " + deletingCursor.name + "?") },
            text = {
                Text(
                    "Il disegno verrà rimosso. Se è quello attivo, MouseX torna allo stile Anello.",
                    color = MxMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteCursor(deletingCursor.id)
                    pendingCursorDelete = null
                }) { Text("Elimina", color = MxDanger) }
            },
            dismissButton = {
                TextButton(onClick = { pendingCursorDelete = null }) { Text("Annulla", color = MxMuted) }
            }
        )
    }
}

@Composable
private fun CustomCursorCard(
    cursor: CustomCursor,
    selected: Boolean,
    color: Color,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MxSurfaceHigh)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Lime else MxOutline,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onSelect)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(54.dp),
                contentAlignment = Alignment.Center
            ) {
                CursorPreview(
                    style = CursorStyle.RING,
                    color = color,
                    sizeDp = 50,
                    customCursor = cursor
                )
            }
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    cursor.name,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (selected) "In uso" else "Tocca per usare",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) Lime else MxMuted
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = "Elimina " + cursor.name,
                    tint = MxMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ThemeCard(
    theme: MxTheme,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    onDelete: (() -> Unit)? = null
) {
    val palette = theme.toPalette()
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MxSurface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Lime else MxOutline,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onSelect)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .background(palette.background)
        ) {
            Text(
                "Aa",
                color = palette.text,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 14.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .width(52.dp)
                    .height(24.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.outline, RoundedCornerShape(7.dp))
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 7.dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(palette.accent)
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    Modifier.size(8.dp).clip(CircleShape).background(palette.accent)
                )
                Box(
                    Modifier.size(8.dp).clip(CircleShape).background(palette.secondary)
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Lime),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Check,
                        contentDescription = null,
                        tint = MxOnAccent,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(theme.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(
                    if (theme.builtIn) "Incluso" else "Personale",
                    style = MaterialTheme.typography.labelMedium,
                    color = MxMuted
                )
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = "Elimina tema",
                        tint = MxMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeCreatorSheet(onDismiss: () -> Unit, onSave: (MxTheme) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var background by rememberSaveable { mutableStateOf(MxThemes.backgroundSwatches.first().second) }
    var accent by rememberSaveable { mutableStateOf(MxThemes.accentSwatches.first().second) }
    var secondary by rememberSaveable { mutableStateOf(MxThemes.secondarySwatches.first().second) }
    val draft = MxTheme(
        id = "preview",
        name = name.ifBlank { "Il mio tema" },
        description = "Anteprima",
        background = background,
        accent = accent,
        secondary = secondary
    )
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MxSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Crea un tema", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "Scegli i colori: superfici e contrasto vengono calcolati da MouseX.",
                style = MaterialTheme.typography.bodyMedium,
                color = MxMuted
            )
            Spacer(Modifier.height(14.dp))
            ThemeCard(theme = draft, selected = false, onSelect = {})
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 24) name = it },
                label = { Text("Nome del tema") },
                placeholder = { Text("Es. Tramonto") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Lime,
                    unfocusedBorderColor = MxOutline,
                    focusedTextColor = MxText,
                    unfocusedTextColor = MxText,
                    cursorColor = Lime
                )
            )
            Spacer(Modifier.height(18.dp))
            Text("Sfondo", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            SwatchRow(MxThemes.backgroundSwatches, background) { background = it }
            Spacer(Modifier.height(16.dp))
            Text("Accento", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            SwatchRow(MxThemes.accentSwatches, accent) { accent = it }
            Spacer(Modifier.height(16.dp))
            Text("Dettagli", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            SwatchRow(MxThemes.secondarySwatches, secondary) { secondary = it }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    onSave(MxThemes.newCustom(name, background, accent, secondary))
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Lime,
                    contentColor = MxOnAccent,
                    disabledContainerColor = MxOutline,
                    disabledContentColor = MxMuted
                )
            ) {
                Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Salva tema", fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(6.dp))
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Annulla", color = MxMuted)
            }
        }
    }
}

@Composable
private fun SwatchRow(
    swatches: List<Pair<String, Int>>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        swatches.chunked(4).forEach { rowSwatches ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                rowSwatches.forEach { (label, value) ->
                    val isSelected = value == selected
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(value))
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) Lime else MxOutline,
                                    shape = CircleShape
                                )
                                .clickable { onSelect(value) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = Color(MxColors.onColor(value)),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(label, style = MaterialTheme.typography.labelSmall, color = MxMuted)
                    }
                }
                repeat(4 - rowSwatches.size) { Spacer(Modifier.width(44.dp)) }
            }
        }
    }
}

@Composable
fun CursorPreview(
    style: CursorStyle,
    color: Color,
    sizeDp: Int,
    customCursor: CustomCursor? = null
) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width
        val h = size.height
        if (customCursor != null) {
            drawDrawnStrokes(customCursor.strokes, color, w, h, (w * 0.075f).coerceAtLeast(2f))
            return@Canvas
        }
        when (style) {
            CursorStyle.RING -> {
                drawCircle(color.copy(alpha = 0.18f), radius = w * 0.48f)
                drawCircle(
                    color = color,
                    radius = w * 0.44f,
                    style = Stroke(width = 2.6.dp.toPx())
                )
                drawCircle(color, radius = 2.4.dp.toPx())
            }
            CursorStyle.CROSSHAIR -> {
                val cx = w / 2f
                val cy = h / 2f
                val gap = w * 0.18f
                val outer = w * 0.44f
                val lineWidth = 2.2.dp.toPx()
                drawLine(color, Offset(cx - outer, cy), Offset(cx - gap, cy), lineWidth, StrokeCap.Round)
                drawLine(color, Offset(cx + gap, cy), Offset(cx + outer, cy), lineWidth, StrokeCap.Round)
                drawLine(color, Offset(cx, cy - outer), Offset(cx, cy - gap), lineWidth, StrokeCap.Round)
                drawLine(color, Offset(cx, cy + gap), Offset(cx, cy + outer), lineWidth, StrokeCap.Round)
                drawCircle(color, radius = w * 0.28f, style = Stroke(width = 1.3.dp.toPx()))
                drawCircle(color, radius = 2.4.dp.toPx())
            }
            CursorStyle.DOT -> {
                drawCircle(color.copy(alpha = 0.24f), radius = w * 0.40f)
                drawCircle(color, radius = w * 0.24f)
                drawCircle(Color.White.copy(alpha = 0.72f), radius = w * 0.07f, center = Offset(w * 0.42f, h * 0.40f))
            }
            CursorStyle.SPARK -> {
                val points = floatArrayOf(
                    0.50f, 0.02f, 0.61f, 0.38f, 0.98f, 0.50f, 0.61f, 0.62f,
                    0.50f, 0.98f, 0.39f, 0.62f, 0.02f, 0.50f, 0.39f, 0.38f
                )
                val glowPoints = points.copyOf()
                for (i in glowPoints.indices) {
                    glowPoints[i] = 0.5f + (glowPoints[i] - 0.5f) * 1.18f
                }
                drawPath(polygonPath(glowPoints, w, h), color.copy(alpha = 0.22f))
                val path = polygonPath(points, w, h)
                drawPath(path, color)
                drawPath(
                    path,
                    Color(MxColors.onColor(color.toArgb())),
                    style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round)
                )
            }
            CursorStyle.ARROW, CursorStyle.DIAMOND -> {
                val points = style.polygon ?: FloatArray(0)
                val path = polygonPath(points, w, h)
                val shadowPath = Path().apply {
                    addPath(path, Offset(1.2.dp.toPx(), 1.8.dp.toPx()))
                }
                drawPath(shadowPath, Color.Black.copy(alpha = 0.28f))
                drawPath(path, color)
                drawPath(
                    path,
                    Color(MxColors.onColor(color.toArgb())),
                    style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round)
                )
            }
        }
    }
}

private fun polygonPath(points: FloatArray, w: Float, h: Float): Path {
    val path = Path()
    if (points.size < 4) return path
    path.moveTo(points[0] * w, points[1] * h)
    var index = 2
    while (index + 1 < points.size) {
        path.lineTo(points[index] * w, points[index + 1] * h)
        index += 2
    }
    path.close()
    return path
}

private fun DrawScope.drawDrawnStrokes(
    strokes: List<List<Float>>,
    color: Color,
    w: Float,
    h: Float,
    lineWidth: Float
) {
    strokes.forEach { points ->
        if (points.size < 4) return@forEach
        val path = Path()
        path.moveTo(points[0] * w, points[1] * h)
        var index = 2
        while (index + 1 < points.size) {
            path.lineTo(points[index] * w, points[index + 1] * h)
            index += 2
        }
        drawPath(
            path,
            color.copy(alpha = 0.30f),
            style = Stroke(width = lineWidth * 2.3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path,
            color,
            style = Stroke(width = lineWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun CursorStudioDialog(
    color: Color,
    onDismiss: () -> Unit,
    onSave: (String, List<List<Float>>) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var strokes by remember { mutableStateOf<List<List<Float>>>(emptyList()) }
    var active by remember { mutableStateOf<List<Float>>(emptyList()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MxSurface)
                .imePadding()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Disegna il tuo cursore", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "La punta in alto a sinistra è il punto di click.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MxMuted
                    )
                }
                TextButton(onClick = onDismiss) { Text("Chiudi", color = MxMuted) }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MxSurfaceHigh)
                    .pointerInput(Unit) {
                        fun nx(x: Float): Float =
                            (x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        fun ny(y: Float): Float =
                            (y / size.height.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        detectDragGestures(
                            onDragStart = { offset ->
                                if (strokes.size < 60) {
                                    active = listOf(nx(offset.x), ny(offset.y))
                                }
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                if (active.size < 1600) {
                                    active = active + nx(change.position.x) + ny(change.position.y)
                                }
                            },
                            onDragEnd = {
                                if (active.size >= 4) strokes = strokes + listOf(active)
                                active = emptyList()
                            },
                            onDragCancel = { active = emptyList() }
                        )
                    }
            ) {
                val gridColor = MxOutline.copy(alpha = 0.50f)
                val hotspotColor = Lime
                Canvas(Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    for (i in 1..3) {
                        drawLine(gridColor, Offset(w * i / 4f, 0f), Offset(w * i / 4f, h), 1f)
                        drawLine(gridColor, Offset(0f, h * i / 4f), Offset(w, h * i / 4f), 1f)
                    }
                    val previewStrokes = if (active.size >= 4) {
                        CustomCursors.normalize(strokes + listOf(active))
                    } else {
                        CustomCursors.normalize(strokes)
                    }
                    drawDrawnStrokes(previewStrokes, color, w, h, 4.dp.toPx())
                    val hotspot = Offset(9.dp.toPx(), 9.dp.toPx())
                    drawCircle(hotspotColor, 3.dp.toPx(), center = hotspot)
                    drawCircle(
                        hotspotColor.copy(alpha = 0.40f),
                        8.dp.toPx(),
                        center = hotspot,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
                if (strokes.isEmpty() && active.isEmpty()) {
                    Text(
                        "Disegna qui con il dito",
                        style = MaterialTheme.typography.titleMedium,
                        color = MxMuted.copy(alpha = 0.75f),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(32) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Nome (opzionale)") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Lime,
                    unfocusedBorderColor = MxOutline,
                    focusedLabelColor = Lime,
                    unfocusedLabelColor = MxMuted,
                    cursorColor = Lime,
                    focusedTextColor = MxText,
                    unfocusedTextColor = MxText
                )
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = {
                        strokes = emptyList()
                        active = emptyList()
                    },
                    enabled = strokes.isNotEmpty() || active.isNotEmpty()
                ) { Text("Pulisci", color = if (strokes.isNotEmpty()) MxDanger else MxMuted) }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text("Annulla", color = MxMuted) }
                Button(
                    onClick = {
                        if (strokes.isNotEmpty()) onSave(name, strokes)
                    },
                    enabled = strokes.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Lime,
                        contentColor = MxOnAccent,
                        disabledContainerColor = MxSurfaceHigh,
                        disabledContentColor = MxMuted
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Salva cursore") }
            }
        }
    }
}

