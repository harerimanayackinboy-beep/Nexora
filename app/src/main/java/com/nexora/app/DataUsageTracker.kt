
package com.nexora.app

import android.content.Context

/**
 * Resident traffic is not measured yet.
 *
 * Do not count all phone mobile-data usage as
 * Nexora shared data. That would produce false totals.
 */
object DataUsageTracker {

    @Synchronized
    fun takeBaseline(context: Context): Boolean {
        // No resident traffic measurement is active yet.
        return false
    }

    @Synchronized
    fun recordSinceLastCheck(context: Context): Long? {
        // Return null until a real gateway can measure
        // traffic used by connected residents only.
        return null
    }

    @Synchronized
    fun resetBaseline(context: Context) {
        // Nothing to reset yet.
    }
}
