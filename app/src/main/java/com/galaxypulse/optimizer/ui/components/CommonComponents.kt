package com.galaxypulse.optimizer.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxypulse.optimizer.data.model.AccessLevel
import com.galaxypulse.optimizer.data.model.CommandResult
import com.galaxypulse.optimizer.data.model.OptimizationTool
import com.galaxypulse.optimizer.data.model.RiskLevel
import com.galaxypulse.optimizer.data.model.ToolCategory
import com.galaxypulse.optimizer.ui.theme.PulseColors

fun categoryIcon(category: ToolCategory): ImageVector = when (category) {
    ToolCategory.RAM -> Icons.Rounded.Memory
    ToolCategory.STORAGE -> Icons.Rounded.CleaningServices
    ToolCategory.ONE_UI -> Icons.Rounded.PhoneAndroid
    ToolCategory.BATTERY -> Icons.Rounded.BatteryChargingFull
    ToolCategory.DEBLOAT -> Icons.Rounded.DeleteSweep
    ToolCategory.NETWORK -> Icons.Rounded.NetworkCheck
    ToolCategory.DISPLAY_AUDIO -> Icons.Rounded.DisplaySettings
    ToolCategory.KERNEL_SYSTEM -> Icons.Rounded.Terminal
}

fun categoryColor(category: ToolCategory): Color = when (category) {
    ToolCategory.RAM -> PulseColors.CyanGlow
    ToolCategory.STORAGE -> PulseColors.Sapphire
    ToolCategory.ONE_UI -> Color(0xFF60A5FA)
    ToolCategory.BATTERY -> PulseColors.Emerald
    ToolCategory.DEBLOAT -> PulseColors.Amber
    ToolCategory.NETWORK -> Color(0xFF38BDF8)
    ToolCategory.DISPLAY_AUDIO -> PulseColors.Violet
    ToolCategory.KERNEL_SYSTEM -> PulseColors.Coral
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(0.75.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun AccessBadge(level: AccessLevel) {
    val color = when (level) {
        AccessLevel.INFO -> PulseColors.Emerald
        AccessLevel.BOTH -> PulseColors.CyanGlow
        AccessLevel.ROOT_ONLY -> PulseColors.Coral
    }
    StatusPill(text = level.badge, color = color)
}

@Composable
fun RiskBadge(risk: RiskLevel) {
    val color = when (risk) {
        RiskLevel.SAFE -> PulseColors.Emerald
        RiskLevel.MODERATE -> PulseColors.Amber
        RiskLevel.ADVANCED -> PulseColors.Coral
    }
    StatusPill(text = risk.badge, color = color)
}

@Composable
fun ToolItemCard(
    tool: OptimizationTool,
    canExecute: Boolean,
    isRunning: Boolean,
    isApplied: Boolean,
    showCommand: Boolean,
    confirmAdvanced: Boolean,
    lastResult: CommandResult?,
    onRun: () -> Unit,
    onRevert: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember(tool.id) { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Run Advanced Action?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tool.title, fontWeight = FontWeight.SemiBold)
                    Text(tool.description, style = MaterialTheme.typography.bodySmall)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = tool.command,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        onRun()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PulseColors.Coral)
                ) {
                    Text("Execute")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(18.dp),
        colors = com.galaxypulse.optimizer.ui.theme.pulseCardColors(),
        border = com.galaxypulse.optimizer.ui.theme.pulseCardBorder(
            highlighted = isApplied,
            highlightColor = PulseColors.Sapphire
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(categoryColor(tool.category).copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIcon(tool.category),
                            contentDescription = null,
                            tint = categoryColor(tool.category),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tool.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AccessBadge(tool.accessLevel)
                            RiskBadge(tool.riskLevel)
                            if (isApplied) {
                                StatusPill("Applied", PulseColors.Sapphire)
                            }
                        }
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = tool.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(visible = expanded || lastResult != null) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    if (showCommand) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "$ ${tool.command}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    if (lastResult != null) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = if (lastResult.isSuccess) {
                                PulseColors.Emerald.copy(alpha = 0.1f)
                            } else {
                                PulseColors.Coral.copy(alpha = 0.12f)
                            },
                            border = BorderStroke(
                                0.75.dp,
                                if (lastResult.isSuccess) PulseColors.Emerald.copy(alpha = 0.4f)
                                else PulseColors.Coral.copy(alpha = 0.4f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (lastResult.isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = if (lastResult.isSuccess) PulseColors.Emerald else PulseColors.Coral,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "${lastResult.backend.label} • exit ${lastResult.exitCode} • ${lastResult.durationMs} ms",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (lastResult.isSuccess) PulseColors.Emerald else PulseColors.Coral
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = lastResult.combinedOutput.take(1600),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        if (confirmAdvanced && tool.riskLevel == RiskLevel.ADVANCED) {
                            showConfirmDialog = true
                        } else {
                            onRun()
                        }
                    },
                    enabled = !isRunning && canExecute,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = ButtonDefaults.ContentPadding
                ) {
                    if (isRunning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Running...")
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = when {
                                !canExecute && tool.accessLevel == AccessLevel.ROOT_ONLY -> "Requires Root"
                                !canExecute -> "Connect Backend"
                                else -> "Run"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (tool.revertCommand != null) {
                    OutlinedButton(
                        onClick = onRevert,
                        enabled = !isRunning && canExecute,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Restore,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(tool.revertLabel, fontSize = 12.5.sp)
                    }
                }
            }
        }
    }
}
