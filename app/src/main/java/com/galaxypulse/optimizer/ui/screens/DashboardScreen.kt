package com.galaxypulse.optimizer.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxypulse.optimizer.data.catalog.OptimizationCatalog
import com.galaxypulse.optimizer.data.i18n.appStrings
import com.galaxypulse.optimizer.data.model.ActiveBackend
import com.galaxypulse.optimizer.data.model.OptimizationProfile
import com.galaxypulse.optimizer.data.model.PrivilegeMode
import com.galaxypulse.optimizer.data.model.RefreshRatePreset
import com.galaxypulse.optimizer.data.model.ToolCategory
import com.galaxypulse.optimizer.ui.OptimizerUiState
import com.galaxypulse.optimizer.ui.components.SparklineMetricCard
import com.galaxypulse.optimizer.ui.components.StatusPill
import com.galaxypulse.optimizer.ui.components.categoryColor
import com.galaxypulse.optimizer.ui.components.categoryIcon
import com.galaxypulse.optimizer.ui.theme.PulseColors
import com.galaxypulse.optimizer.ui.theme.pulseCardBorder
import com.galaxypulse.optimizer.ui.theme.pulseCardColors
import java.util.Locale

@Composable
fun DashboardScreen(
    state: OptimizerUiState,
    onSelectMode: (PrivilegeMode) -> Unit,
    onRequestShizuku: () -> Unit,
    onRequestRoot: () -> Unit,
    onRefresh: () -> Unit,
    onSmartBoost: () -> Unit,
    onApplyProfile: (OptimizationProfile) -> Unit,
    onApplyRefreshRate: (RefreshRatePreset) -> Unit,
    onOpenCategory: (ToolCategory) -> Unit,
    onOpenAllTools: () -> Unit
) {
    val s = appStrings()
    val metrics = state.deviceMetrics
    val privilege = state.privilegeStatus
    val hasPrivilege = privilege.activeBackend != ActiveBackend.NONE
    val ramProgress by animateFloatAsState(metrics.ramUsageFraction, label = "ram")
    val storageProgress by animateFloatAsState(metrics.storageUsageFraction, label = "storage")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "GalaxyPulse Optimizer",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${state.tools.size} ${s.homeSubtitle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh status")
                }
            }
        }

        // Privilege Switcher Hero Card
        item {
            val activeColor = when (privilege.activeBackend) {
                ActiveBackend.ROOT -> PulseColors.Violet
                ActiveBackend.SHIZUKU -> PulseColors.CyanGlow
                ActiveBackend.NONE -> PulseColors.Amber
            }
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = pulseCardColors(),
                border = BorderStroke(1.dp, activeColor.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(activeColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (privilege.activeBackend) {
                                        ActiveBackend.ROOT -> Icons.Rounded.Security
                                        ActiveBackend.SHIZUKU -> Icons.Rounded.VerifiedUser
                                        ActiveBackend.NONE -> Icons.Rounded.Shield
                                    },
                                    contentDescription = null,
                                    tint = activeColor
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(s.privilegeEngine, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Active: ${privilege.activeBackend.label}" +
                                        if (privilege.activeBackend == ActiveBackend.SHIZUKU && privilege.shizukuUid >= 0) {
                                            " (UID ${privilege.shizukuUid})"
                                        } else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = activeColor
                                )
                            }
                        }
                        StatusPill(
                            text = if (hasPrivilege) "Connected" else "Standby",
                            color = if (hasPrivilege) PulseColors.Emerald else PulseColors.Amber
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = privilege.statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PrivilegeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = privilege.selectedMode == mode,
                                onClick = { onSelectMode(mode) },
                                label = { Text(mode.label, fontSize = 11.sp, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = onRequestShizuku,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (privilege.shizukuPermissionGranted) "Shizuku Ready" else "Authorize Shizuku",
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = onRequestRoot,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (privilege.rootGranted) "Root Ready" else "Grant Root",
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Smart Boost Hero
        item {
            val boost = state.boostSummary
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(colors = listOf(Color(0xFF1E3A8A), Color(0xFF0E7490))))
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.smartBoostTitle, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Runs ${OptimizationCatalog.quickBoostTools.size} safe actions: RAM trim, app cache, thumbnails, scan drain & logcat.",
                                color = Color.White.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(
                            onClick = onSmartBoost,
                            enabled = !boost.running && hasPrivilege,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF0F295C),
                                disabledContainerColor = Color.White.copy(alpha = 0.45f)
                            )
                        ) {
                            if (boost.running) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF0F295C))
                            } else {
                                Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(4.dp))
                            Text(s.smartBoostBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (boost.running) {
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { boost.progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.25f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(boost.currentStep, color = Color.White.copy(alpha = 0.9f), fontSize = 11.5.sp)
                    } else if (boost.lastRunSummary != null) {
                        Spacer(Modifier.height(10.dp))
                        Surface(shape = RoundedCornerShape(10.dp), color = Color.Black.copy(alpha = 0.22f)) {
                            Text(boost.lastRunSummary, color = Color.White, fontSize = 11.5.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                }
            }
        }

        // Quick Lock Refresh Rate Bar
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Speed, contentDescription = null, tint = PulseColors.CyanGlow, modifier = Modifier.size(18.dp))
                            Text(s.refreshRateTitle, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        }
                        StatusPill(state.activeRefreshRate.label, PulseColors.CyanGlow)
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(RefreshRatePreset.entries) { preset ->
                            FilterChip(
                                selected = state.activeRefreshRate == preset,
                                enabled = hasPrivilege && !state.refreshBusy,
                                onClick = { onApplyRefreshRate(preset) },
                                label = { Text(preset.label, fontSize = 11.5.sp) }
                            )
                        }
                    }
                }
            }
        }

        // One-Tap Optimization Profiles
        item {
            Text(s.profilesTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.profiles, key = { it.id }) { profile ->
                    val accent = Color(profile.accentHex)
                    val isActive = state.activeProfileId == profile.id
                    Card(
                        modifier = Modifier
                            .width(210.dp)
                            .clickable(enabled = hasPrivilege && !state.profileBusy) { onApplyProfile(profile) },
                        shape = RoundedCornerShape(18.dp),
                        colors = pulseCardColors(),
                        border = pulseCardBorder(highlighted = isActive, highlightColor = accent)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(profile.title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = accent)
                                if (isActive) StatusPill("Active", accent)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = profile.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                                maxLines = 2
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${profile.steps.size} steps • Tap to apply",
                                fontSize = 10.5.sp,
                                color = if (hasPrivilege) accent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Live Telemetry Sparklines
        item {
            Text(s.liveTelemetryTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        item {
            val ramSeries = state.telemetryHistory.map { it.ramPercent }
            val tempSeries = state.telemetryHistory.map { it.batteryTempC }
            val maSeries = state.telemetryHistory.map { it.batteryCurrentMa }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    SparklineMetricCard(
                        title = "RAM %",
                        valueText = "${(metrics.ramUsageFraction * 100).toInt()}%",
                        samples = ramSeries,
                        color = PulseColors.CyanGlow,
                        minValue = 0f,
                        maxValue = 100f,
                        modifier = Modifier.weight(1f)
                    )
                    SparklineMetricCard(
                        title = "Temp",
                        valueText = String.format(Locale.US, "%.1f°C", metrics.batteryTempC),
                        samples = tempSeries,
                        color = PulseColors.Amber,
                        minValue = 20f,
                        maxValue = 50f,
                        modifier = Modifier.weight(1f)
                    )
                }
                SparklineMetricCard(
                    title = "Battery Current (mA)",
                    valueText = String.format(Locale.US, "%.0f mA", maSeries.lastOrNull() ?: 0f),
                    samples = maSeries,
                    color = PulseColors.Emerald,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Device Identity Card
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = pulseCardColors(), border = pulseCardBorder()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(PulseColors.Sapphire.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = PulseColors.Sapphire)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${metrics.manufacturer} ${metrics.model}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Android ${metrics.androidVersion} (API ${metrics.sdkInt}) • ${metrics.oneUiVersion}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "SoC: ${metrics.socHardware} • Patch: ${metrics.securityPatch}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusPill(
                        text = if (metrics.isSamsung) "Galaxy" else "Android",
                        color = if (metrics.isSamsung) PulseColors.Sapphire else PulseColors.Emerald
                    )
                }
            }
        }

        // Live Gauges
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricGaugeCard(
                    title = "RAM",
                    valueText = "${metrics.usedRamMb} / ${metrics.totalRamMb} MB",
                    subText = "${metrics.availableRamMb} MB free",
                    progress = ramProgress,
                    icon = Icons.Rounded.Memory,
                    color = PulseColors.CyanGlow,
                    modifier = Modifier.weight(1f)
                )
                MetricGaugeCard(
                    title = "Storage",
                    valueText = String.format(Locale.US, "%.1f / %.0f GB", metrics.usedStorageGb, metrics.totalStorageGb),
                    subText = String.format(Locale.US, "%.1f GB free", metrics.freeStorageGb),
                    progress = storageProgress,
                    icon = Icons.Rounded.Storage,
                    color = PulseColors.Sapphire,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp), colors = pulseCardColors(), border = pulseCardBorder()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = PulseColors.Emerald)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Battery ${metrics.batteryPercent}% • ${metrics.batteryStatus}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${metrics.batteryTempC}°C • ${metrics.batteryVoltageMv} mV • Health: ${metrics.batteryHealth}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text("${metrics.uptimeMinutes / 60}h ${metrics.uptimeMinutes % 60}m up", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Category Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            ) {
                Text(s.categoriesTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "View all ${state.tools.size} →",
                    color = PulseColors.CyanGlow,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onOpenAllTools() }
                )
            }
        }

        val pairs = ToolCategory.entries.chunked(2)
        items(pairs.size) { rowIndex ->
            val row = pairs[rowIndex]
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { cat ->
                    val count = OptimizationCatalog.countByCategory(cat)
                    val color = categoryColor(cat)
                    Card(
                        modifier = Modifier.weight(1f).clickable { onOpenCategory(cat) },
                        shape = RoundedCornerShape(18.dp),
                        colors = pulseCardColors(),
                        border = pulseCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(color.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(categoryIcon(cat), contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                                }
                                StatusPill("$count tools", color)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(cat.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text(cat.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, fontSize = 11.sp)
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun MetricGaugeCard(
    title: String,
    valueText: String,
    subText: String,
    progress: Float,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp), colors = pulseCardColors(), border = pulseCardBorder()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Text("${(progress * 100).toInt()}%", color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                color = color,
                trackColor = color.copy(alpha = 0.16f),
                strokeCap = StrokeCap.Round
            )
            Spacer(Modifier.height(8.dp))
            Text(valueText, fontWeight = FontWeight.Medium, fontSize = 12.sp)
            Text(subText, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        }
    }
}
