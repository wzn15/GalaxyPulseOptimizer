package com.galaxypulse.optimizer.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxypulse.optimizer.BuildConfig
import com.galaxypulse.optimizer.data.i18n.appStrings
import com.galaxypulse.optimizer.data.model.AccentPreset
import com.galaxypulse.optimizer.data.model.ActiveBackend
import com.galaxypulse.optimizer.data.model.AppLanguage
import com.galaxypulse.optimizer.data.model.GraphicsRenderer
import com.galaxypulse.optimizer.data.model.PrivilegeMode
import com.galaxypulse.optimizer.data.model.RefreshRatePreset
import com.galaxypulse.optimizer.data.model.SystemSnapshot
import com.galaxypulse.optimizer.data.model.ThemeMode
import com.galaxypulse.optimizer.data.model.ThemeStyle
import com.galaxypulse.optimizer.ui.OptimizerUiState
import com.galaxypulse.optimizer.ui.components.StatusPill
import com.galaxypulse.optimizer.ui.theme.PulseColors
import com.galaxypulse.optimizer.ui.theme.pulseCardBorder
import com.galaxypulse.optimizer.ui.theme.pulseCardColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    state: OptimizerUiState,
    onThemeModeChange: (ThemeMode) -> Unit,
    onThemeStyleChange: (ThemeStyle) -> Unit,
    onAccentChange: (AccentPreset) -> Unit,
    onGlassOpacityChange: (Float) -> Unit,
    onGlassWallpaperChange: (String?) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onApplyRefreshRate: (RefreshRatePreset) -> Unit,
    onInspectRefreshRate: () -> Unit,
    onApplyRenderer: (GraphicsRenderer) -> Unit,
    onInspectRenderer: () -> Unit,
    onToggleOverlay: (Context) -> Unit,
    onCreateSnapshot: (String) -> Unit,
    onRestoreSnapshot: (SystemSnapshot) -> Unit,
    onDeleteSnapshot: (String) -> Unit,
    onExportSnapshotJson: (SystemSnapshot) -> String,
    onImportSnapshotJson: (String) -> Unit,
    onSelectPrivilegeMode: (PrivilegeMode) -> Unit,
    onConfirmAdvancedChange: (Boolean) -> Unit,
    onShowCommandsChange: (Boolean) -> Unit,
    onRunCustomCommand: (String, Boolean) -> Unit,
    onClearLogs: () -> Unit
) {
    val s = appStrings()
    var subTab by remember { mutableIntStateOf(0) } // 0 = Settings, 1 = Console
    val context = LocalContext.current
    var commandText by remember { mutableStateOf("getprop debug.hwui.renderer; settings get system peak_refresh_rate; id") }
    var requireRoot by remember { mutableStateOf(false) }
    var showCreateSnapshotDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var snapshotNameInput by remember { mutableStateOf("Before Tweaks") }
    var importJsonInput by remember { mutableStateOf("") }
    val timeFmt = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }
    val dateFmt = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.US) }
    val hasPrivilege = state.privilegeStatus.activeBackend != ActiveBackend.NONE

    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            onGlassWallpaperChange(uri.toString())
        }
    }

    if (showCreateSnapshotDialog) {
        AlertDialog(
            onDismissRequest = { showCreateSnapshotDialog = false },
            title = { Text("Create Settings Snapshot") },
            text = {
                OutlinedTextField(
                    value = snapshotNameInput,
                    onValueChange = { snapshotNameInput = it },
                    label = { Text("Snapshot Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onCreateSnapshot(snapshotNameInput.trim().ifBlank { "Snapshot" })
                    showCreateSnapshotDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showCreateSnapshotDialog = false }) { Text("Cancel") } }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import Snapshot JSON") },
            text = {
                OutlinedTextField(
                    value = importJsonInput,
                    onValueChange = { importJsonInput = it },
                    label = { Text("Paste JSON") },
                    maxLines = 8,
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                )
            },
            confirmButton = {
                Button(onClick = {
                    onImportSnapshotJson(importJsonInput)
                    importJsonInput = ""
                    showImportDialog = false
                }) { Text("Import") }
            },
            dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text("Cancel") } }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(s.settingsTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Refresh Rate Lock, Renderer, Theme Studio, Backups & HUD", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    leadingIcon = { Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(s.settingsSubTab, fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    leadingIcon = { Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("${s.consoleTab} (${state.logs.size})", fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (subTab == 0) {
            // 1. LANGUAGE SWITCHER
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = pulseCardColors(), border = pulseCardBorder()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(s.languageTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = state.language == lang,
                                    onClick = { onLanguageChange(lang) },
                                    label = { Text(lang.label, fontSize = 12.sp) }
                                )
                            }
                        }
                    }
                }
            }

            // 2. DEDICATED REFRESH RATE LOCK CARD
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = pulseCardColors(), border = pulseCardBorder()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Speed, contentDescription = null, tint = PulseColors.CyanGlow)
                                Column {
                                    Text(s.refreshRateTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(state.detectedRefreshProp, fontSize = 10.5.sp, fontFamily = FontFamily.Monospace, color = PulseColors.CyanGlow)
                                }
                            }
                            IconButton(onClick = onInspectRefreshRate) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh rate status")
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(RefreshRatePreset.entries) { preset ->
                                FilterChip(
                                    selected = state.activeRefreshRate == preset,
                                    enabled = hasPrivilege && !state.refreshBusy,
                                    onClick = { onApplyRefreshRate(preset) },
                                    label = { Text("${preset.label} (${preset.badge})", fontSize = 11.5.sp) }
                                )
                            }
                        }
                        if (!hasPrivilege) {
                            Text("Connect Shizuku or Root on the Home tab to lock display Hz.", fontSize = 11.sp, color = PulseColors.Amber)
                        }
                    }
                }
            }

            // 3. FLOATING PERFORMANCE HUD OVERLAY
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = pulseCardColors(), border = pulseCardBorder()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Layers, contentDescription = null, tint = PulseColors.Violet)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(s.overlayTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    text = "Draggable live pill showing Hz, RAM %, Temp (°C) & mA over games.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = state.overlayRunning,
                            onCheckedChange = { onToggleOverlay(context) }
                        )
                    }
                }
            }

            // 4. THEME STUDIO
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = pulseCardColors(), border = pulseCardBorder()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(s.appearanceTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text("Color Mode", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(selected = state.themeMode == mode, onClick = { onThemeModeChange(mode) }, label = { Text(mode.label, fontSize = 12.sp) }, modifier = Modifier.weight(1f))
                            }
                        }

                        Text("Visual Style", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        ThemeStyle.entries.forEach { style ->
                            val selected = state.themeStyle == style
                            val note = if (style == ThemeStyle.MATERIAL_YOU && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) " (Android 12+ dynamic)" else ""
                            Surface(
                                modifier = Modifier.fillMaxWidth().clickable { onThemeStyleChange(style) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(if (selected) 1.5.dp else 0.75.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(style.label, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                                            if (style == ThemeStyle.FROSTED_GLASS) StatusPill("Animated Glass", PulseColors.CyanGlow)
                                            else if (style == ThemeStyle.MATERIAL_YOU) StatusPill("Dynamic", PulseColors.Emerald)
                                        }
                                        Text(style.subtitle + note, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        if (state.themeStyle == ThemeStyle.FROSTED_GLASS) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Frosted Glass Tint", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text("${(state.glassOpacity * 100).toInt()}%", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            }
                            Slider(value = state.glassOpacity, onValueChange = onGlassOpacityChange, valueRange = 0.22f..0.80f)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(onClick = { wallpaperPicker.launch("image/*") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Glass Wallpaper", fontSize = 12.sp)
                                }
                                if (state.glassWallpaperUri != null) {
                                    OutlinedButton(onClick = { onGlassWallpaperChange(null) }, shape = RoundedCornerShape(12.dp)) {
                                        Text("Clear", fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        if (state.themeStyle != ThemeStyle.MATERIAL_YOU) {
                            Text("Accent Color", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                AccentPreset.entries.forEach { preset ->
                                    val c = Color(preset.colorHex)
                                    val isSelected = state.accentPreset == preset
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(c)
                                            .border(if (isSelected) 3.dp else 1.dp, if (isSelected) Color.White else Color.Transparent, CircleShape)
                                            .clickable { onAccentChange(preset) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) Icon(Icons.Rounded.Check, contentDescription = preset.label, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. GPU / HWUI RENDERER SWITCHER
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = pulseCardColors(), border = pulseCardBorder()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PulseColors.CyanGlow)
                                Column {
                                    Text(s.rendererTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("Active prop: ${state.detectedRendererProp}", fontSize = 11.5.sp, color = PulseColors.CyanGlow, fontFamily = FontFamily.Monospace)
                                }
                            }
                            IconButton(onClick = onInspectRenderer) { Icon(Icons.Rounded.Refresh, contentDescription = "Inspect renderer") }
                        }
                        GraphicsRenderer.entries.forEach { renderer ->
                            val selected = state.activeRenderer == renderer
                            Surface(
                                modifier = Modifier.fillMaxWidth().clickable(enabled = hasPrivilege && !state.rendererBusy) { onApplyRenderer(renderer) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) PulseColors.CyanGlow.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(if (selected) 1.4.dp else 0.75.dp, if (selected) PulseColors.CyanGlow else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(renderer.label, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                                            if (renderer == GraphicsRenderer.SKIA_VK) StatusPill("Vulkan", PulseColors.Violet)
                                            else if (renderer == GraphicsRenderer.SKIA_GL) StatusPill("OpenGL", PulseColors.Emerald)
                                        }
                                        Text(renderer.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (selected) StatusPill("Active", PulseColors.CyanGlow)
                                }
                            }
                        }
                        OutlinedButton(onClick = { onApplyRenderer(GraphicsRenderer.DEFAULT) }, enabled = hasPrivilege && !state.rendererBusy, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reset Renderer to Default", fontSize = 12.sp)
                        }
                    }
                }
            }

            // 6. BACKUP & RESTORE SNAPSHOTS (JSON Export / Import)
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = pulseCardColors(), border = pulseCardBorder()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Backup, contentDescription = null, tint = PulseColors.Emerald)
                            Text(s.backupTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "Saves 24 key system/One UI settings, renderer prop, and disabled packages as JSON.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(onClick = { showCreateSnapshotDialog = true }, enabled = hasPrivilege && !state.snapshotBusy, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                Text("Save Snapshot", fontSize = 12.sp)
                            }
                            OutlinedButton(onClick = { showImportDialog = true }, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                Text("Import JSON", fontSize = 12.sp)
                            }
                        }
                        if (state.snapshots.isEmpty()) {
                            Text("No snapshots yet. Save one before applying major tweaks or One UI updates.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            state.snapshots.forEach { snap ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(snap.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                            Text(
                                                "${dateFmt.format(Date(snap.createdAtMs))} • ${snap.values.size} keys • ${snap.disabledPackages.size} disabled",
                                                fontSize = 10.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onRestoreSnapshot(snap) }, enabled = hasPrivilege && !state.snapshotBusy) {
                                            Icon(Icons.Rounded.Restore, contentDescription = "Restore", tint = PulseColors.Emerald)
                                        }
                                        IconButton(onClick = {
                                            val json = onExportSnapshotJson(snap)
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText(snap.name, json))
                                        }) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy JSON")
                                        }
                                        IconButton(onClick = { onDeleteSnapshot(snap.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = PulseColors.Coral)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 7. QUICK SETTINGS TILES GUIDE
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = pulseCardColors(), border = pulseCardBorder()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Layers, contentDescription = null, tint = PulseColors.Sapphire)
                            Text(s.tilesTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "Swipe down Samsung's Quick Panel → Edit (pencil) → drag these 4 tiles in:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill("Smart Boost", PulseColors.Sapphire)
                            StatusPill("120 Hz Lock", PulseColors.CyanGlow)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill("Deep Doze", PulseColors.Emerald)
                            StatusPill("AdGuard DNS", PulseColors.Violet)
                        }
                    }
                }
            }

            // 8. PRIVILEGE & SAFETY
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = pulseCardColors(), border = pulseCardBorder()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = PulseColors.Emerald)
                            Text("Privilege & Safety", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            PrivilegeMode.entries.forEach { mode ->
                                FilterChip(selected = state.privilegeStatus.selectedMode == mode, onClick = { onSelectPrivilegeMode(mode) }, label = { Text(mode.label, fontSize = 11.sp, maxLines = 1) }, modifier = Modifier.weight(1f))
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Confirm Advanced Actions", fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                Text("Prompt before running kernel, CPU, or root-risk tweaks.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = state.confirmAdvancedActions, onCheckedChange = onConfirmAdvancedChange)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Show Shell Commands", fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                Text("Display exact shell commands inside expanded tool cards.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = state.showShellCommands, onCheckedChange = onShowCommandsChange)
                        }
                    }
                }
            }

            // 9. ABOUT
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = pulseCardColors(), border = pulseCardBorder()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("GalaxyPulse Optimizer v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Text("${state.tools.size} tools • 5 Profiles • 26 Debloat Presets • 4 QS Tiles • Floating HUD • EN/DE", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            // CONSOLE & LOGS
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = pulseCardColors(), border = pulseCardBorder()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Custom Shell Runner", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            StatusPill("Backend: ${state.privilegeStatus.activeBackend.label}", if (hasPrivilege) PulseColors.CyanGlow else PulseColors.Amber)
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = commandText,
                            onValueChange = { commandText = it },
                            label = { Text("Shell command") },
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = requireRoot, onCheckedChange = { requireRoot = it })
                                Text("Require Root (su)", fontSize = 12.sp)
                            }
                            Button(onClick = { onRunCustomCommand(commandText, requireRoot) }, enabled = !state.customCommandRunning && commandText.isNotBlank(), shape = RoundedCornerShape(12.dp)) {
                                if (state.customCommandRunning) CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                else Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Run")
                            }
                        }
                        state.customCommandOutput?.let { out ->
                            Spacer(Modifier.height(8.dp))
                            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                Text("[${out.backend.label} • exit ${out.exitCode} • ${out.durationMs}ms]\n${out.combinedOutput}", fontFamily = FontFamily.Monospace, fontSize = 10.5.sp, modifier = Modifier.padding(10.dp))
                            }
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Execution Log (${state.logs.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row {
                        IconButton(enabled = state.logs.isNotEmpty(), onClick = {
                            val text = state.logs.joinToString("\n\n") { e ->
                                "[${timeFmt.format(Date(e.result.timestampMs))}] ${e.title} (${e.result.backend.label}, exit=${e.result.exitCode})\n$ ${e.result.command}\n${e.result.combinedOutput}"
                            }
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("GalaxyPulse Logs", text))
                        }) { Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy logs") }
                        IconButton(enabled = state.logs.isNotEmpty(), onClick = onClearLogs) { Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear logs") }
                    }
                }
            }

            items(state.logs, key = { it.id }) { entry ->
                val res = entry.result
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = pulseCardColors(),
                    border = BorderStroke(0.75.dp, if (res.isSuccess) PulseColors.Emerald.copy(alpha = 0.4f) else PulseColors.Coral.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(entry.title, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                            Text(timeFmt.format(Date(res.timestampMs)), fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(4.dp))
                        StatusPill("${res.backend.label} • exit ${res.exitCode} • ${res.durationMs}ms", if (res.isSuccess) PulseColors.Emerald else PulseColors.Coral)
                        Spacer(Modifier.height(6.dp))
                        Text(res.combinedOutput.take(800), fontFamily = FontFamily.Monospace, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
