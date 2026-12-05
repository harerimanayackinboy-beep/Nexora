
package com.nexora.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun OwnerDashboardScreen(
    state: OwnerDashboardState,
    loading: Boolean,
    error: String,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current

    var gatewayRunning by remember {
        mutableStateOf(GatewayService.isRunning)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "NEXORA",
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = "OWNER DASHBOARD",
            style = MaterialTheme.typography.titleMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Gateway Control",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    if (gatewayRunning) {
                        "Service status: Running"
                    } else {
                        "Service status: Stopped"
                    }
                )

                Button(
                    onClick = {
                        GatewayService.start(context)
                        gatewayRunning = true
                    },
                    enabled = !gatewayRunning,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("START GATEWAY")
                }

                OutlinedButton(
                    onClick = {
                        GatewayService.stop(context)
                        gatewayRunning = false
                    },
                    enabled = gatewayRunning,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("STOP GATEWAY")
                }

                Text(
                    text = "Gateway service test only. " +
                        "Resident internet sharing is not active yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Gateway status")

                Text(
                    text = state.gatewayStatus,
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }

        DashboardItem(
            "Residents",
            state.residentCount.toString()
        )

        DashboardItem(
            "Pending requests",
            state.pendingRequests.toString()
        )

        DashboardItem(
            "Active sessions",
            state.activeSessions.toString()
        )

        DashboardItem(
            "Total data usage",
            formatDataUsage(state.totalUsageBytes)
        )

        HorizontalDivider()

        OwnerDataPlanScreen()

        HorizontalDivider()

        if (error.isNotBlank()) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = onRefresh,
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (loading) "Loading..."
                else "Refresh dashboard"
            )
        }
    }
}

@Composable
private fun DashboardItem(
    title: String,
    value: String
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                value,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

private fun formatDataUsage(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"

    val kb = bytes / 1024.0
    if (kb < 1024) return "%.2f KB".format(kb)

    val mb = kb / 1024.0
    if (mb < 1024) return "%.2f MB".format(mb)

    val gb = mb / 1024.0
    return "%.2f GB".format(gb)
}
