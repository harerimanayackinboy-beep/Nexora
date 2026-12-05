
package com.nexora.app

import android.content.Context
import android.net.TrafficStats

object DataUsageTracker {

    private const val PREFS = "nexora_data_usage_tracker"
    private const val KEY_LAST_RX = "last_mobile_rx"
    private const val KEY_LAST_TX = "last_mobile_tx"

    /**
     * Saves the current mobile-data counter as a baseline.
     */
    @Synchronized
    fun takeBaseline(context: Context): Boolean {
        val rx = TrafficStats.getMobileRxBytes()
        val tx = TrafficStats.getMobileTxBytes()

        if (rx < 0L || tx < 0L) {
            return false
        }

        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).edit()
            .putLong(KEY_LAST_RX, rx)
            .putLong(KEY_LAST_TX, tx)
            .apply()

        return true
    }

    /**
     * Records the increase in mobile-data usage
     * since the previous check.
     *
     * Call this periodically while sharing is active.
     */
    @Synchronized
    fun recordSinceLastCheck(context: Context): Long? {
        val currentRx = TrafficStats.getMobileRxBytes()
        val currentTx = TrafficStats.getMobileTxBytes()

        if (currentRx < 0L || currentTx < 0L) {
            return null
        }

        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        if (!prefs.contains(KEY_LAST_RX) ||
            !prefs.contains(KEY_LAST_TX)
        ) {
            takeBaseline(context)
            return 0L
        }

        val previousRx = prefs.getLong(KEY_LAST_RX, currentRx)
        val previousTx = prefs.getLong(KEY_LAST_TX, currentTx)

        // Handle counter reset or device reboot.
        if (currentRx < previousRx || currentTx < previousTx) {
            takeBaseline(context)
            return 0L
        }

        val rxDelta = currentRx - previousRx
        val txDelta = currentTx - previousTx

        val delta = safeAdd(rxDelta, txDelta)

        prefs.edit()
            .putLong(KEY_LAST_RX, currentRx)
            .putLong(KEY_LAST_TX, currentTx)
            .apply()

        val currentPlan = OwnerDataPlanStore.load(context)

        val updatedUsage = safeAdd(
            currentPlan.sharedBytes,
            delta
        )

        OwnerDataPlanStore.updateSharedUsage(
            context,
            updatedUsage
        )

        return delta
    }

    /**
     * Clears the saved measurement baseline.
     */
    @Synchronized
    fun resetBaseline(context: Context) {
        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).edit()
            .remove(KEY_LAST_RX)
            .remove(KEY_LAST_TX)
            .apply()
    }

    private fun safeAdd(a: Long, b: Long): Long {
        return if (Long.MAX_VALUE - a < b) {
            Long.MAX_VALUE
        } else {
            a + b
        }
    }
}
