package com.galaxypulse.optimizer.data.privilege

import android.content.Context

/**
 * Shared process-level accessor so Quick Settings Tiles and the ViewModel
 * reuse a single PrivilegeManager and Shizuku UserService connection.
 */
object PrivilegeBridge {
    @Volatile
    private var instance: PrivilegeManager? = null

    fun get(context: Context): PrivilegeManager {
        return instance ?: synchronized(this) {
            instance ?: PrivilegeManager(context.applicationContext).also { instance = it }
        }
    }
}
