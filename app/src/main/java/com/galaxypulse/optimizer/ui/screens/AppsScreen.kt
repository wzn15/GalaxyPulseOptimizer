package com.galaxypulse.optimizer.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.galaxypulse.optimizer.data.model.ActiveBackend
import com.galaxypulse.optimizer.data.model.AppFilter
import com.galaxypulse.optimizer.data.model.InstalledAppInfo
import com.galaxypulse.optimizer.data.model.StandbyBucket
import com.galaxypulse.optimizer.ui.OptimizerUiState
import com.galaxypulse.optimizer.ui.components.StatusPill
import com.galaxypulse.optimizer.ui.theme.PulseColors

@Composable
fun AppsScreen(
    state: OptimizerUiState,
    onFilterChange: (AppFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onForceStop: (InstalledAppInfo) -> Unit,
    onClearCache: (InstalledAppInfo) -> Unit,
    onSetEnabled: (InstalledAppInfo, Boolean) -> Unit,
    onSetStandbyBucket: (InstalledAppInfo, StandbyBucket) -> Unit
) {
    val context = LocalContext.current
    var selectedApp by remember { mutableStateOf<InstalledAppInfo?>(null) }
    val hasPrivilege = state.privilegeStatus.activeBackend != ActiveBackend.NONE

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

    selectedApp?.let { app ->
        AlertDialog(
            onDismissRequest = { selectedApp = null },
            title = {
                Column {
                    Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = app.packageName,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(
                            text = if (app.isEnabled) "Enabled" else "Frozen",
                            color = if (app.isEnabled) PulseColors.Emerald else PulseColors.Amber
                        )
                        if (app.isSamsung) StatusPill("Samsung", PulseColors.Sapphire)
                        if (app.isSystem) StatusPill("System", PulseColors.CyanGlow)
                        StatusPill("v${app.versionName}", MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                onForceStop(app)
                                selectedApp = null
                            },
                            enabled = hasPrivilege,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) { Text("Force Stop", fontSize = 12.sp) }

                        OutlinedButton(
                            onClick = {
                                onClearCache(app)
                                selectedApp = null
                            },
                            enabled = hasPrivilege,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) { Text("Clear Cache", fontSize = 12.sp) }
                    }

                    Button(
                        onClick = {
                            onSetEnabled(app, !app.isEnabled)
                            selectedApp = null
                        },
                        enabled = hasPrivilege,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (app.isEnabled) PulseColors.Amber else PulseColors.Emerald
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (app.isEnabled) "Freeze / Disable App" else "Re-enable App")
                    }

                    Text(
                        text = "Standby Bucket (Background Power Limit)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(StandbyBucket.entries) { bucket ->
                            FilterChip(
                                selected = false,
                                enabled = hasPrivilege,
                                onClick = {
                                    onSetStandbyBucket(app, bucket)
                                    selectedApp = null
                                },
                                label = { Text(bucket.label, fontSize = 11.sp) }
                            )
                        }
                    }

                    if (!hasPrivilege) {
                        Text(
                            text = "Connect Shizuku or Root to run app management actions.",
                            fontSize = 11.sp,
                            color = PulseColors.Amber
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.parse("package:${app.packageName}")
                    }
                    runCatching { context.startActivity(intent) }
                }) {
                    Text("App Info")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedApp = null }) {
                    Text("Close")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "App Manager & Debloater",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${filteredApps.size} packages shown • Tap any app to manage",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reload apps")
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.appSearchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search app name or package...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.appSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AppFilter.entries) { filter ->
                    FilterChip(
                        selected = state.appFilter == filter,
                        onClick = { onFilterChange(filter) },
                        label = { Text(filter.label, fontSize = 12.sp) }
                    )
                }
            }
        }

        if (state.appsLoading) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedApp = app },
                        shape = RoundedCornerShape(16.dp),
                        colors = com.galaxypulse.optimizer.ui.theme.pulseCardColors(),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.packageName,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}
