package com.galaxypulse.optimizer.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxypulse.optimizer.data.catalog.ProfilesAndPresets
import com.galaxypulse.optimizer.data.i18n.appStrings
import com.galaxypulse.optimizer.data.model.ActiveBackend
import com.galaxypulse.optimizer.data.model.AppFilter
import com.galaxypulse.optimizer.data.model.DebloatTier
import com.galaxypulse.optimizer.data.model.GameDriverMode
import com.galaxypulse.optimizer.data.model.InstalledAppInfo
import com.galaxypulse.optimizer.data.model.StandbyBucket
import com.galaxypulse.optimizer.ui.OptimizerUiState
import com.galaxypulse.optimizer.ui.components.StatusPill
import com.galaxypulse.optimizer.ui.theme.PulseColors
import com.galaxypulse.optimizer.ui.theme.pulseCardBorder
import com.galaxypulse.optimizer.ui.theme.pulseCardColors

@Composable
fun AppsScreen(
    state: OptimizerUiState,
    onFilterChange: (AppFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onForceStop: (InstalledAppInfo) -> Unit,
    onClearCache: (InstalledAppInfo) -> Unit,
    onSetEnabled: (InstalledAppInfo, Boolean) -> Unit,
    onSetStandbyBucket: (InstalledAppInfo, StandbyBucket) -> Unit,
    onCompileApp: (InstalledAppInfo, String) -> Unit,
    onSetBgRestricted: (InstalledAppInfo, Boolean) -> Unit,
    onSetGameDriver: (InstalledAppInfo, GameDriverMode) -> Unit,
    onBatchFreeze: (List<String>) -> Unit,
    onBatchRestore: (List<String>) -> Unit
) {
    val s = appStrings()
    val context = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) } // 0 = Apps, 1 = Debloat Presets
    var selectedApp by remember { mutableStateOf<InstalledAppInfo?>(null) }
    var selectedTier by remember { mutableStateOf<DebloatTier?>(DebloatTier.SAFE) }
    val selectedBloat = remember { mutableStateListOf<String>() }
    val hasPrivilege = state.privilegeStatus.activeBackend != ActiveBackend.NONE

    val installedByPkg = remember(state.installedApps) {
        state.installedApps.associateBy { it.packageName }
    }

    val filteredApps = remember(state.installedApps, state.appFilter, state.appSearchQuery) {
        val q = state.appSearchQuery.trim().lowercase()
        state.installedApps.filter { app ->
            val filterOk = when (state.appFilter) {
                AppFilter.ALL -> true
                AppFilter.USER -> !app.isSystem
                AppFilter.SAMSUNG -> app.isSamsung
                AppFilter.SYSTEM -> app.isSystem
                AppFilter.DISABLED -> !app.isEnabled
            }
            val queryOk = q.isEmpty() ||
                app.label.lowercase().contains(q) ||
                app.packageName.lowercase().contains(q)
            filterOk && queryOk
        }
    }

    // Per-App Speed & Game Booster Dialog
    selectedApp?.let { app ->
        AlertDialog(
            onDismissRequest = { selectedApp = null },
            title = {
                Column {
                    Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(app.packageName, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(if (app.isEnabled) "Enabled" else "Frozen", if (app.isEnabled) PulseColors.Emerald else PulseColors.Amber)
                        if (app.isSamsung) StatusPill("Samsung", PulseColors.Sapphire)
                        StatusPill("v${app.versionName}", MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = { onForceStop(app); selectedApp = null }, enabled = hasPrivilege, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                            Text("Force Stop", fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = { onClearCache(app); selectedApp = null }, enabled = hasPrivilege, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                            Text("Clear Cache", fontSize = 12.sp)
                        }
                    }

                    Button(
                        onClick = { onSetEnabled(app, !app.isEnabled); selectedApp = null },
                        enabled = hasPrivilege,
                        colors = ButtonDefaults.buttonColors(containerColor = if (app.isEnabled) PulseColors.Amber else PulseColors.Emerald),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text(if (app.isEnabled) "Freeze / Disable App" else "Re-enable App") }

                    // Per-App ART Compiler
                    Text("ART Speed Booster", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { onCompileApp(app, "speed"); selectedApp = null }, enabled = hasPrivilege, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                            Text("Compile Speed", fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = { onCompileApp(app, "speed-profile"); selectedApp = null }, enabled = hasPrivilege, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                            Text("Profile Opt", fontSize = 11.sp)
                        }
                    }

                    // Per-App Game Driver / ANGLE
                    Text("GPU / Game Driver Override", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GameDriverMode.entries) { mode ->
                            FilterChip(
                                selected = false,
                                enabled = hasPrivilege,
                                onClick = { onSetGameDriver(app, mode); selectedApp = null },
                                label = { Text(mode.label, fontSize = 11.sp) }
                            )
                        }
                    }

                    // AppOps background restriction
                    Text("Background Execution (AppOps)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { onSetBgRestricted(app, true); selectedApp = null }, enabled = hasPrivilege, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                            Text("Restrict BG", fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = { onSetBgRestricted(app, false); selectedApp = null }, enabled = hasPrivilege, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                            Text("Allow BG", fontSize = 11.sp)
                        }
                    }

                    Text("Standby Bucket", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(StandbyBucket.entries) { bucket ->
                            FilterChip(
                                selected = false,
                                enabled = hasPrivilege,
                                onClick = { onSetStandbyBucket(app, bucket); selectedApp = null },
                                label = { Text(bucket.label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.parse("package:${app.packageName}")
                    }
                    runCatching { context.startActivity(intent) }
                }) { Text("App Info") }
            },
            dismissButton = { TextButton(onClick = { selectedApp = null }) { Text("Close") } }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Apps & Debloater", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Per-app ART boost, Game Driver & Safe Samsung Debloat", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onRefresh) { Icon(Icons.Rounded.Refresh, contentDescription = "Reload apps") }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    label = { Text(s.installedAppsTab, fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    label = { Text(s.debloatPresetsTab, fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (subTab == 0) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = state.appSearchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search app name or package...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.appSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) { Icon(Icons.Rounded.Clear, contentDescription = "Clear") }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppFilter.entries) { filter ->
                        FilterChip(selected = state.appFilter == filter, onClick = { onFilterChange(filter) }, label = { Text(filter.label, fontSize = 12.sp) })
                    }
                }
            }

            if (state.appsLoading) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Scanning installed packages...")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { selectedApp = app },
                            shape = RoundedCornerShape(16.dp),
                            colors = pulseCardColors(),
                            border = pulseCardBorder()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(app.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(app.packageName, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                if (!app.isEnabled) {
                                    StatusPill("Frozen", PulseColors.Amber)
                                } else if (app.isSamsung) {
                                    StatusPill("Samsung", PulseColors.Sapphire)
                                } else if (app.isSystem) {
                                    StatusPill("System", MaterialTheme.colorScheme.onSurfaceVariant)
                                } else {
                                    StatusPill("User", PulseColors.Emerald)
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                }
            }
        } else {
            // DEBLOAT PRESETS SUB-TAB
            val visiblePresets = remember(state.installedApps, selectedTier) {
                ProfilesAndPresets.debloatPresets.filter { preset ->
                    (selectedTier == null || preset.tier == selectedTier)
                }
            }
            val disabledPresetPkgs = ProfilesAndPresets.debloatPresets
                .filter { installedByPkg[it.packageName]?.isEnabled == false }
                .map { it.packageName }

            Column(modifier = Modifier.fillMaxSize()) {
                LazyRow(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(selected = selectedTier == null, onClick = { selectedTier = null }, label = { Text("All (${ProfilesAndPresets.debloatPresets.size})", fontSize = 12.sp) })
                    }
                    items(DebloatTier.entries) { tier ->
                        FilterChip(selected = selectedTier == tier, onClick = { selectedTier = tier }, label = { Text(tier.label, fontSize = 12.sp) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onBatchFreeze(selectedBloat.toList())
                            selectedBloat.clear()
                        },
                        enabled = hasPrivilege && selectedBloat.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Freeze (${selectedBloat.size})", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { onBatchRestore(disabledPresetPkgs) },
                        enabled = hasPrivilege && disabledPresetPkgs.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Restore (${disabledPresetPkgs.size})", fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(visiblePresets, key = { it.packageName }) { item ->
                        val appInfo = installedByPkg[item.packageName]
                        val isInstalled = appInfo != null
                        val isDisabled = appInfo != null && !appInfo.isEnabled
                        val checked = item.packageName in selectedBloat
                        val tierColor = when (item.tier) {
                            DebloatTier.SAFE -> PulseColors.Emerald
                            DebloatTier.MODERATE -> PulseColors.Amber
                            DebloatTier.AGGRESSIVE -> PulseColors.Coral
                        }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = isInstalled && !isDisabled) {
                                    if (checked) selectedBloat.remove(item.packageName) else selectedBloat.add(item.packageName)
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = pulseCardColors(),
                            border = pulseCardBorder(highlighted = checked, highlightColor = tierColor)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = checked,
                                    enabled = isInstalled && !isDisabled,
                                    onCheckedChange = { c ->
                                        if (c) {
                                            if (!selectedBloat.contains(item.packageName)) selectedBloat.add(item.packageName)
                                        } else {
                                            selectedBloat.remove(item.packageName)
                                        }
                                    }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(item.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                                    Text(item.packageName, fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    StatusPill(item.tier.label, tierColor)
                                    if (isDisabled) StatusPill("Frozen", PulseColors.CyanGlow)
                                    else if (!isInstalled) StatusPill("Missing", MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                }
            }
        }
    }
}
