package com.nexora.app

data class OwnerDashboardState(
    val gatewayStatus: String = "Offline",
    val residentCount: Int = 0,
    val pendingRequests: Int = 0,
    val activeSessions: Int = 0,
    val totalUsageBytes: Long = 0L
)
