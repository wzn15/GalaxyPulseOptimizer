package com.galaxypulse.optimizer.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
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
import com.galaxypulse.optimizer.data.model.AccentPreset
import com.galaxypulse.optimizer.data.model.ActiveBackend
import com.galaxypulse.optimizer.data.model.GraphicsRenderer
import com.galaxypulse.optimizer.data.model.PrivilegeMode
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
    onApplyRenderer: (GraphicsRenderer) -> Unit,
    onInspectRenderer: () -> Unit,
    onSelectPrivilegeMode: (PrivilegeMode) -> Unit,
    onConfirmAdvancedChange: (Boolean) -> Unit,
    onShowCommandsChange: (Boolean) -> Unit,
    onRunCustomCommand: (String, Boolean) -> Unit,
    onClearLogs: () -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = Settings, 1 = Console & Logs
    val context = LocalContext.current
    var commandText by remember { mutableStateOf("getprop debug.hwui.renderer; getprop ro.build.version.oneui; id") }
    var requireRoot by remember { mutableStateOf(false) }
    val timeFmt = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }
    val hasPrivilege = state.privilegeStatus.activeBackend != ActiveBackend.NONE

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Settings & Studio",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Themes (Material 3 / You / Frosted Glass), GPU Renderer & Console",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Segmented toggle between Settings and Console & Logs
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    leadingIcon = { Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Settings", fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    leadingIcon = { Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Console (${state.logs.size})", fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (subTab == 0) {
            // 1. APPEARANCE / THEME STUDIO
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = pulseCardColors(),
                    border = pulseCardBorder()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Appearance & Theme Engine", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        // Light / Dark / System
                        Text("Color Mode", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.themeMode == mode,
                                    onClick = { onThemeModeChange(mode) },
                                    label = { Text(mode.label, fontSize = 12.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Theme Style cards
                        Text("Visual Style", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        ThemeStyle.entries.forEach { style ->
                            val selected = state.themeStyle == style
                            val unavailableNote =
                                if (style == ThemeStyle.MATERIAL_YOU && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                                    " (requires Android 12+, fallback active)"
                                } else ""
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onThemeStyleChange(style) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                border = BorderStroke(
                                    if (selected) 1.5.dp else 0.75.dp,
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(style.label, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                                            if (style == ThemeStyle.FROSTED_GLASS) {
                                                StatusPill("Glassmorphism", PulseColors.CyanGlow)
                                            } else if (style == ThemeStyle.MATERIAL_YOU) {
                                                StatusPill("Dynamic", PulseColors.Emerald)
                                            }
                                        }
                                        Text(
                                            text = style.subtitle + unavailableNote,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Frosted Glass Opacity slider
                        if (state.themeStyle == ThemeStyle.FROSTED_GLASS) {
                            Spacer(Modifier.height(2.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Frosted Glass Tint", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    "${(state.glassOpacity * 100).toInt()}%",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Slider(
                                value = state.glassOpacity,
                                onValueChange = onGlassOpacityChange,
                                valueRange = 0.22f..0.80f
                            )
                        }

                        // Accent Color Picker
                        if (state.themeStyle != ThemeStyle.MATERIAL_YOU) {
                            Text("Accent Color", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                AccentPreset.entries.forEach { preset ->
                                    val c = Color(preset.colorHex)
                                    val isSelected = state.accentPreset == preset
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(c)
                                            .border(
                                                width = if (isSelected) 3.dp else 1.dp,
                                                color = if (isSelected) Color.White else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .clickable { onAccentChange(preset) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                Icons.Rounded.Check,
                                                contentDescription = preset.label,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. GPU / HWUI RENDERER SWITCHER
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = pulseCardColors(),
                    border = pulseCardBorder()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PulseColors.CyanGlow)
                                Column {
                                    Text("GPU / HWUI Renderer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "Active prop: ${state.detectedRendererProp}",
                                        fontSize = 11.5.sp,
                                        color = PulseColors.CyanGlow,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                            IconButton(onClick = onInspectRenderer) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Inspect renderer")
                            }
                        }

                        Text(
                            text = "Switches Android's debug.hwui.renderer via Shizuku or Root. SkiaVK (Vulkan) often boosts One UI smoothness on Galaxy S22–S25; SkiaGL offers maximum app compatibility.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        GraphicsRenderer.entries.forEach { renderer ->
                            val selected = state.activeRenderer == renderer
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = hasPrivilege && !state.rendererBusy) {
                                        onApplyRenderer(renderer)
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) {
                                    PulseColors.CyanGlow.copy(alpha = 0.14f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                border = BorderStroke(
                                    if (selected) 1.4.dp else 0.75.dp,
                                    if (selected) PulseColors.CyanGlow
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(renderer.label, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                                            if (renderer == GraphicsRenderer.SKIA_VK) {
                                                StatusPill("Vulkan", PulseColors.Violet)
                                            } else if (renderer == GraphicsRenderer.SKIA_GL) {
                                                StatusPill("OpenGL", PulseColors.Emerald)
                                            }
                                        }
                                        Text(
                                            text = renderer.description,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (selected) {
                                        StatusPill("Active", PulseColors.CyanGlow)
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { onApplyRenderer(GraphicsRenderer.DEFAULT) },
                                enabled = hasPrivilege && !state.rendererBusy,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reset Default", fontSize = 12.sp)
                            }
                            if (state.rendererBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            }
                        }

                        if (!hasPrivilege) {
                            Text(
                                text = "Connect Shizuku or Root on the Home tab to switch the system renderer.",
                                fontSize = 11.sp,
                                color = PulseColors.Amber
                            )
                        }
                    }
                }
            }

            // 3. PRIVILEGE & SAFETY
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = pulseCardColors(),
                    border = pulseCardBorder()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = PulseColors.Emerald)
                            Text("Privilege & Safety", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text("Preferred Backend", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            PrivilegeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.privilegeStatus.selectedMode == mode,
                                    onClick = { onSelectPrivilegeMode(mode) },
                                    label = { Text(mode.label, fontSize = 11.sp, maxLines = 1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Confirm Advanced Actions", fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    "Prompt before running kernel, CPU, or root-risk tweaks.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = state.confirmAdvancedActions, onCheckedChange = onConfirmAdvancedChange)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Show Shell Commands", fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    "Display the exact shell command preview inside expanded tool cards.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = state.showShellCommands, onCheckedChange = onShowCommandsChange)
                        }
                    }
                }
            }

            // 4. ABOUT
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = pulseCardColors(),
                    border = pulseCardBorder()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("About GalaxyPulse Optimizer", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "Version ${BuildConfig.VERSION_NAME} • ${state.tools.size} real optimization & renderer tools",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Built with Kotlin, Jetpack Compose, Material 3 / Material You, Shizuku UserService (AIDL), and libsu 6.0.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            // CONSOLE & LOGS SUB-TAB
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = pulseCardColors(),
                    border = pulseCardBorder()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Custom Shell Runner", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            StatusPill(
                                text = "Backend: ${state.privilegeStatus.activeBackend.label}",
                                color = if (hasPrivilege) PulseColors.CyanGlow else PulseColors.Amber
                            )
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = requireRoot, onCheckedChange = { requireRoot = it })
                                Text("Require Root (su)", fontSize = 12.sp)
                            }
                            Button(
                                onClick = { onRunCustomCommand(commandText, requireRoot) },
                                enabled = !state.customCommandRunning && commandText.isNotBlank(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (state.customCommandRunning) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(15.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                                }
                                Spacer(Modifier.width(4.dp))
                                Text("Run")
                            }
                        }

                        state.customCommandOutput?.let { out ->
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "[${out.backend.label} • exit ${out.exitCode} • ${out.durationMs}ms]\n${out.combinedOutput}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.5.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Execution Log (${state.logs.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row {
                        IconButton(
                            enabled = state.logs.isNotEmpty(),
                            onClick = {
                                val text = state.logs.joinToString("\n\n") { entry ->
                                    "[${timeFmt.format(Date(entry.result.timestampMs))}] ${entry.title} " +
                                        "(${entry.result.backend.label}, exit=${entry.result.exitCode})\n" +
                                        "$ ${entry.result.command}\n${entry.result.combinedOutput}"
                                }
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("GalaxyPulse Logs", text))
                            }
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy logs")
                        }
                        IconButton(enabled = state.logs.isNotEmpty(), onClick = onClearLogs) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear logs")
                        }
                    }
                }
            }

            if (state.logs.isEmpty()) {
                item {
                    Card(shape = RoundedCornerShape(16.dp), colors = pulseCardColors(), border = pulseCardBorder()) {
                        Text(
                            text = "No commands executed yet. Run any optimization tool, renderer switch, or Smart Boost to see its live audit output here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(state.logs, key = { it.id }) { entry ->
                    val res = entry.result
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = pulseCardColors(),
                        border = BorderStroke(
                            0.75.dp,
                            if (res.isSuccess) PulseColors.Emerald.copy(alpha = 0.4f)
                            else PulseColors.Coral.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(entry.title, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                                Text(
                                    text = timeFmt.format(Date(res.timestampMs)),
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            StatusPill(
                                text = "${res.backend.label} • exit ${res.exitCode} • ${res.durationMs}ms",
                                color = if (res.isSuccess) PulseColors.Emerald else PulseColors.Coral
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = res.combinedOutput.take(800),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
