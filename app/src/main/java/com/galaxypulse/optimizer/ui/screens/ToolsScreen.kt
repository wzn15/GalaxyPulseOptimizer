package com.galaxypulse.optimizer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxypulse.optimizer.data.model.OptimizationTool
import com.galaxypulse.optimizer.data.model.RiskLevel
import com.galaxypulse.optimizer.data.model.ToolCategory
import com.galaxypulse.optimizer.ui.OptimizerUiState
import com.galaxypulse.optimizer.ui.components.ToolItemCard

@Composable
fun ToolsScreen(
    state: OptimizerUiState,
    canRunTool: (OptimizationTool) -> Boolean,
    onSelectCategory: (ToolCategory?) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleCompatible: () -> Unit,
    onToggleSafe: () -> Unit,
    onRunTool: (OptimizationTool, Boolean) -> Unit
) {
    val filteredTools = remember(
        state.tools,
        state.selectedCategory,
        state.toolSearchQuery,
        state.onlyCompatibleTools,
        state.onlySafeTools,
        state.privilegeStatus
    ) {
        val q = state.toolSearchQuery.trim().lowercase()
        state.tools.filter { tool ->
            val catOk = state.selectedCategory == null || tool.category == state.selectedCategory
            val compatOk = !state.onlyCompatibleTools || canRunTool(tool)
            val safeOk = !state.onlySafeTools || tool.riskLevel == RiskLevel.SAFE
            val queryOk = q.isEmpty() ||
                tool.title.lowercase().contains(q) ||
                tool.description.lowercase().contains(q) ||
                tool.command.lowercase().contains(q) ||
                tool.tags.any { it.lowercase().contains(q) }
            catOk && compatOk && safeOk && queryOk
        }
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
                Text(
                    text = "Optimization Catalog",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${filteredTools.size} / ${state.tools.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = state.toolSearchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search RAM, DNS, 120Hz, Bixby, command...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.toolSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("All (${state.tools.size})", fontSize = 12.sp) }
                    )
                }
                items(ToolCategory.entries) { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.shortTitle, fontSize = 12.sp) }
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.onlyCompatibleTools,
                    onClick = onToggleCompatible,
                    label = { Text("Ready in Current Mode", fontSize = 11.5.sp) }
                )
                FilterChip(
                    selected = state.onlySafeTools,
                    onClick = onToggleSafe,
                    label = { Text("Safe Only", fontSize = 11.5.sp) }
                )
            }
        }

        if (filteredTools.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No tools match your filters",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Clear search or disable 'Ready in Current Mode' to inspect all ${state.tools.size} tweaks.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredTools, key = { it.id }) { tool ->
                    ToolItemCard(
                        tool = tool,
                        canExecute = canRunTool(tool),
                        isRunning = state.runningToolIds.contains(tool.id),
                        isApplied = state.appliedToggleIds.contains(tool.id),
                        showCommand = state.showShellCommands,
                        confirmAdvanced = state.confirmAdvancedActions,
                        lastResult = state.toolOutputs[tool.id],
                        onRun = { onRunTool(tool, false) },
                        onRevert = { onRunTool(tool, true) }
                    )
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}
