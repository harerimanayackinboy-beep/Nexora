
package com.nexora.app

import android.content.Context

data class OwnerDataPlan(
    val bundleBytes: Long = 0L,
    val reservedBytes: Long = 0L,
    val sharedBytes: Long = 0L
) {
    val remainingBytes: Long
        get() = (bundleBytes - sharedBytes).coerceAtLeast(0L)

    val availableForSharingBytes: Long
        get() = (remainingBytes - reservedBytes).coerceAtLeast(0L)

    val reserveReached: Boolean
        get() = remainingBytes <= reservedBytes
}

object OwnerDataPlanStore {

    private const val PREFS = "nexora_owner_data_plan"
    private const val KEY_BUNDLE = "bundle_bytes"
    private const val KEY_RESERVE = "reserved_bytes"
    private const val KEY_SHARED = "shared_bytes"

    fun load(context: Context): OwnerDataPlan {
        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        return OwnerDataPlan(
            bundleBytes = prefs.getLong(KEY_BUNDLE, 0L),
            reservedBytes = prefs.getLong(KEY_RESERVE, 0L),
            sharedBytes = prefs.getLong(KEY_SHARED, 0L)
        )
    }

    fun saveBundle(
        context: Context,
        bundleBytes: Long,
        reservedBytes: Long
    ) {
        require(bundleBytes >= 0L)
        require(reservedBytes >= 0L)
        require(reservedBytes <= bundleBytes)

        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).edit()
            .putLong(KEY_BUNDLE, bundleBytes)
            .putLong(KEY_RESERVE, reservedBytes)
            .apply()
    }

    fun updateSharedUsage(
        context: Context,
        sharedBytes: Long
    ) {
        require(sharedBytes >= 0L)

        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).edit()
            .putLong(KEY_SHARED, sharedBytes)
            .apply()
    }

    fun resetSharedUsage(context: Context) {
        updateSharedUsage(context, 0L)
    }
}
