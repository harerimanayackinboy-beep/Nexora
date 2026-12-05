package com.nexora.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class OwnerDashboardViewModel {

    var dashboardState by mutableStateOf(
        OwnerDashboardState()
    )
        private set

    var loading by mutableStateOf(false)
        private set

    var error by mutableStateOf("")
        private set

    fun refresh(accessToken: String) {
        if (loading) return

        loading = true
        error = ""

        OwnerDashboardLoader.load(accessToken) { result, message ->

            android.os.Handler(
                android.os.Looper.getMainLooper()
            ).post {

                if (result != null) {
                    dashboardState = result
                } else {
                    error = message ?: "Dashboard loading failed"
                }

                loading = false
            }
        }
    }
}
