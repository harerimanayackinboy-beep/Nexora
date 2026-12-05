package com.nexora.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
fun OwnerDashboardContainer(
    accessToken: String,
    viewModel: OwnerDashboardViewModel
) {
    LaunchedEffect(accessToken) {
        viewModel.refresh(accessToken)
    }

    OwnerDashboardScreen(
        state = viewModel.dashboardState,
        loading = viewModel.loading,
        error = viewModel.error,
        onRefresh = {
            viewModel.refresh(accessToken)
        }
    )
}
