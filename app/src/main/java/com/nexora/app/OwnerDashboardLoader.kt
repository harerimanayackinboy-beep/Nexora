package com.nexora.app

object OwnerDashboardLoader {

    fun load(
        accessToken: String,
        onResult: (OwnerDashboardState?, String?) -> Unit
    ) {
        Thread {
            try {
                val dashboard =
                    OwnerDashboardRepository.loadDashboard(accessToken)

                onResult(dashboard, null)

            } catch (e: Exception) {
                onResult(
                    null,
                    e.message ?: "Unable to load dashboard"
                )
            }
        }.start()
    }
}
