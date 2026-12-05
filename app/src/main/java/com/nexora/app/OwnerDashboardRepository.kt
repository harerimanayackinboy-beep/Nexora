package com.nexora.app

object OwnerDashboardRepository {

    fun loadDashboard(
        accessToken: String
    ): OwnerDashboardState {

        val residents = SupabaseRest.getArray(
            table = "residents",
            accessToken = accessToken,
            query = "select=user_id"
        )

        val requests = SupabaseRest.getArray(
            table = "access_requests",
            accessToken = accessToken,
            query = "select=id&status=eq.pending"
        )

        val sessions = SupabaseRest.getArray(
            table = "connection_sessions",
            accessToken = accessToken,
            query = "select=id&status=eq.active"
        )

        val gateways = SupabaseRest.getArray(
            table = "gateways",
            accessToken = accessToken,
            query = "select=status"
        )

        val usage = SupabaseRest.getArray(
            table = "usage_records",
            accessToken = accessToken,
            query = "select=bytes_uploaded,bytes_downloaded"
        )

        var totalUsage = 0L

        for (i in 0 until usage.length()) {
            val record = usage.getJSONObject(i)

            totalUsage += record.optLong("bytes_uploaded", 0L)
            totalUsage += record.optLong("bytes_downloaded", 0L)
        }

        val gatewayOnline = (0 until gateways.length()).any {
            gateways.getJSONObject(it).optString("status") == "online"
        }

        val gatewayStatus = when {
            gateways.length() == 0 -> "Not configured"
            gatewayOnline -> "Online"
            else -> "Offline"
        }

        return OwnerDashboardState(
            gatewayStatus = gatewayStatus,
            residentCount = residents.length(),
            pendingRequests = requests.length(),
            activeSessions = sessions.length(),
            totalUsageBytes = totalUsage
        )
    }
}
