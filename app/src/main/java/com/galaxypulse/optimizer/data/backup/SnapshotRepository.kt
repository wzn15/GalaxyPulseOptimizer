package com.galaxypulse.optimizer.data.backup

import android.content.Context
import com.galaxypulse.optimizer.data.model.AccessLevel
import com.galaxypulse.optimizer.data.model.SystemSnapshot
import com.galaxypulse.optimizer.data.privilege.PrivilegeManager
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class SnapshotRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("galaxypulse_snapshots", Context.MODE_PRIVATE)
    private val keySnapshots = "snapshots_json"

    // Tracked setting keys: namespace/key
    private val trackedSettings = listOf(
        "system:min_refresh_rate",
        "system:peak_refresh_rate",
        "secure:refresh_rate_mode",
        "global:window_animation_scale",
        "global:transition_animation_scale",
        "global:animator_duration_scale",
        "global:ram_expand_size",
        "global:cached_apps_freezer",
        "global:protect_battery",
        "global:sem_enhanced_cpu_responsiveness",
        "system:adaptive_fast_charging",
        "system:super_fast_charging",
        "global:disable_window_blurs",
        "system:aod_mode",
        "global:wifi_scan_always_enabled",
        "global:ble_scan_always_enabled",
        "system:nearby_scanning_enabled",
        "global:mobile_data_always_on",
        "global:low_power",
        "global:private_dns_mode",
        "global:private_dns_specifier",
        "global:adaptive_battery_management_enabled",
        "global:send_action_app_error",
        "prop:debug.hwui.renderer"
    )

    fun loadSnapshots(): List<SystemSnapshot> {
        val raw = prefs.getString(keySnapshots, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                val valsObj = obj.getJSONObject("values")
                val valuesMap = mutableMapOf<String, String>()
                valsObj.keys().forEach { k -> valuesMap[k] = valsObj.getString(k) }

                val disabledArr = obj.optJSONArray("disabledPackages") ?: JSONArray()
                val disabled = (0 until disabledArr.length()).map { disabledArr.getString(it) }

                SystemSnapshot(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    createdAtMs = obj.getLong("createdAtMs"),
                    values = valuesMap,
                    disabledPackages = disabled
                )
            }.sortedByDescending { it.createdAtMs }
        }.getOrDefault(emptyList())
    }

    private fun saveSnapshots(list: List<SystemSnapshot>) {
        val arr = JSONArray()
        list.forEach { snap ->
            val obj = JSONObject()
            obj.put("id", snap.id)
            obj.put("name", snap.name)
            obj.put("createdAtMs", snap.createdAtMs)
            val valsObj = JSONObject()
            snap.values.forEach { (k, v) -> valsObj.put(k, v) }
            obj.put("values", valsObj)
            val disArr = JSONArray()
            snap.disabledPackages.forEach { disArr.put(it) }
            obj.put("disabledPackages", disArr)
            arr.put(obj)
        }
        prefs.edit().putString(keySnapshots, arr.toString()).apply()
    }

    suspend fun captureSnapshot(name: String, pm: PrivilegeManager): SystemSnapshot {
        val script = buildString {
            trackedSettings.forEach { entry ->
                val (ns, key) = entry.split(":", limit = 2)
                if (ns == "prop") {
                    append("echo \"$entry=$(getprop $key)\"; ")
                } else {
                    append("echo \"$entry=$(settings get $ns $key)\"; ")
                }
            }
            append("echo \"__DISABLED__\"; ")
            append("pm list packages -d 2>/dev/null | sed 's/^package://'")
        }
        val res = pm.execute(script, AccessLevel.BOTH)
        val values = mutableMapOf<String, String>()
        val disabled = mutableListOf<String>()
        var inDisabled = false

        res.stdout.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line == "__DISABLED__") {
                inDisabled = true
            } else if (inDisabled) {
                if (line.isNotBlank()) disabled.add(line)
            } else if (line.contains("=")) {
                val idx = line.indexOf('=')
                val k = line.substring(0, idx)
                val v = line.substring(idx + 1)
                values[k] = v
            }
        }

        val snap = SystemSnapshot(
            id = UUID.randomUUID().toString(),
            name = name.ifBlank { "Snapshot" },
            createdAtMs = System.currentTimeMillis(),
            values = values,
            disabledPackages = disabled
        )
        saveSnapshots((listOf(snap) + loadSnapshots()).take(20))
        return snap
    }

    suspend fun restoreSnapshot(snapshot: SystemSnapshot, pm: PrivilegeManager): Pair<Boolean, String> {
        val cmd = buildString {
            snapshot.values.forEach { (entry, value) ->
                val parts = entry.split(":", limit = 2)
                if (parts.size != 2) return@forEach
                val (ns, key) = parts
                if (ns == "prop") {
                    val safe = if (value == "null") "" else value.replace("'", "")
                    append("setprop $key '$safe'; ")
                } else if (value == "null" || value.isBlank()) {
                    append("settings delete $ns $key; ")
                } else {
                    val safe = value.replace("'", "")
                    append("settings put $ns $key '$safe'; ")
                }
            }
            if (snapshot.disabledPackages.isNotEmpty()) {
                append("echo 'Tracked settings restored. Re-syncing disabled packages...'; ")
                snapshot.disabledPackages.forEach { pkg ->
                    append("pm disable-user --user 0 $pkg 2>/dev/null || true; ")
                }
            }
            append("echo 'Snapshot \"${snapshot.name.replace("'", "")}\" restored.'")
        }
        val res = pm.execute(cmd, AccessLevel.BOTH)
        return res.isSuccess to res.combinedOutput
    }

    fun deleteSnapshot(id: String) {
        saveSnapshots(loadSnapshots().filterNot { it.id == id })
    }

    fun exportJson(snapshot: SystemSnapshot): String {
        val obj = JSONObject()
        obj.put("app", "GalaxyPulseOptimizer")
        obj.put("id", snapshot.id)
        obj.put("name", snapshot.name)
        obj.put("createdAtMs", snapshot.createdAtMs)
        val valsObj = JSONObject()
        snapshot.values.forEach { (k, v) -> valsObj.put(k, v) }
        obj.put("values", valsObj)
        val disArr = JSONArray()
        snapshot.disabledPackages.forEach { disArr.put(it) }
        obj.put("disabledPackages", disArr)
        return obj.toString(2)
    }

    fun importJson(rawJson: String): SystemSnapshot? {
        return runCatching {
            val obj = JSONObject(rawJson.trim())
            val valsObj = obj.getJSONObject("values")
            val valuesMap = mutableMapOf<String, String>()
            valsObj.keys().forEach { k -> valuesMap[k] = valsObj.getString(k) }

            val disabledArr = obj.optJSONArray("disabledPackages") ?: JSONArray()
            val disabled = (0 until disabledArr.length()).map { disabledArr.getString(it) }

            val snap = SystemSnapshot(
                id = UUID.randomUUID().toString(),
                name = obj.optString("name", "Imported Snapshot"),
                createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis()),
                values = valuesMap,
                disabledPackages = disabled
            )
            saveSnapshots((listOf(snap) + loadSnapshots()).take(20))
            snap
        }.getOrNull()
    }
}
