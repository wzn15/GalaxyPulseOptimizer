package com.galaxypulse.optimizer.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxypulse.optimizer.data.model.ActiveBackend
import com.galaxypulse.optimizer.data.model.OptimizationTool
import com.galaxypulse.optimizer.data.model.ToolCategory
import com.galaxypulse.optimizer.ui.OptimizerUiState
import com.galaxypulse.optimizer.ui.components.AccessBadge
import com.galaxypulse.optimizer.ui.theme.PulseColors
import java.util.Locale

@Composable
fun CleanerScreen(
    state: OptimizerUiState,
    canRunTool: (OptimizationTool) -> Boolean,
    onRunTool: (OptimizationTool, Boolean) -> Unit,
    onRunBatch: (List<OptimizationTool>, String) -> Unit
) {
    val metrics = state.deviceMetrics
    val cleanerTools = remember(state.tools) {
        state.tools.filter {
            (it.category == ToolCategory.RAM || it.category == ToolCategory.STORAGE) &&
                it.actionType != com.galaxypulse.optimizer.data.model.ActionType.INSPECT
        }
    }
    val ramPlusTools = remember(state.tools) {
        state.tools.filter { it.id in listOf("ram_05", "ram_06", "ram_07", "ram_08") }
    }
    val batchCandidates = remember(cleanerTools) {
        cleanerTools.filter { it.id !in listOf("ram_05", "ram_06", "ram_07", "ram_08", "ram_10", "storage_07") }
    }

    val selectedIds = remember {
        mutableStateListOf(
            "ram_01",
            "ram_11",
            "storage_01",
            "storage_02",
            "storage_03",
            "storage_04",
            "storage_10"
        )
    }

    val selectedTools = batchCandidates.filter { it.id in selectedIds && canRunTool(it) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "RAM & Storage Cleaner",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Build a custom deep clean batch for your Galaxy device",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Live gauges
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = com.galaxypulse.optimizer.ui.theme.pulseCardColors()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Memory, contentDescription = null, tint = PulseColors.CyanGlow, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("RAM Used", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${metrics.usedRamMb} MB",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PulseColors.CyanGlow
                        )
                        Text(
                            text = "${metrics.availableRamMb} MB available",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { metrics.ramUsageFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = PulseColors.CyanGlow,
                            trackColor = PulseColors.CyanGlow.copy(alpha = 0.16f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = com.galaxypulse.optimizer.ui.theme.pulseCardColors()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Storage, contentDescription = null, tint = PulseColors.Sapphire, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Storage Used", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f GB", metrics.usedStorageGb),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PulseColors.Sapphire
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f GB free", metrics.freeStorageGb),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { metrics.storageUsageFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = PulseColors.Sapphire,
                            trackColor = PulseColors.Sapphire.copy(alpha = 0.16f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        // Samsung RAM Plus Quick Selector
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = com.galaxypulse.optimizer.ui.theme.pulseCardColors()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Samsung RAM Plus Quick Switch",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Adjust One UI virtual swap size (reboot required to take effect).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val labels = listOf("Off", "2 GB", "4 GB", "8 GB")
                        ramPlusTools.forEachIndexed { idx, tool ->
                            FilledTonalButton(
                                onClick = { onRunTool(tool, false) },
                                enabled = canRunTool(tool) && !state.runningToolIds.contains(tool.id),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(labels.getOrElse(idx) { tool.title }, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Clean button
        item {
            Button(
                onClick = { onRunBatch(selectedTools, "Deep Clean") },
                enabled = !state.boostSummary.running &&
                    selectedTools.isNotEmpty() &&
                    state.privilegeStatus.activeBackend != ActiveBackend.NONE,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Rounded.CleaningServices, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (state.boostSummary.running) {
                        "Cleaning: ${state.boostSummary.currentStep}"
                    } else {
                        "Clean Selected (${selectedTools.size} ready)"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (state.boostSummary.running) {
            item {
                LinearProgressIndicator(
                    progress = { state.boostSummary.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        item {
            Text(
                text = "Select Cleaning & Optimization Tasks",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(batchCandidates, key = { it.id }) { tool ->
            val checked = tool.id in selectedIds
            val compatible = canRunTool(tool)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = compatible) {
                        if (checked) selectedIds.remove(tool.id) else selectedIds.add(tool.id)
                    },
                shape = RoundedCornerShape(16.dp),
                colors = com.galaxypulse.optimizer.ui.theme.pulseCardColors(),
                border = BorderStroke(
                    1.dp,
                    if (checked && compatible) PulseColors.Sapphire.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked && compatible,
                        enabled = compatible,
                        onCheckedChange = { isChecked ->
                            if (isChecked) {
                                if (!selectedIds.contains(tool.id)) selectedIds.add(tool.id)
                            } else {
                                selectedIds.remove(tool.id)
                            }
                        }
                    )
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tool.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (compatible) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = tool.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.5.sp
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    AccessBadge(tool.accessLevel)
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
