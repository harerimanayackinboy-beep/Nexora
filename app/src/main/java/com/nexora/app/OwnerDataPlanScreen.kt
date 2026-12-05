
package com.nexora.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private const val ONE_GB = 1024L * 1024L * 1024L

@Composable
fun OwnerDataPlanScreen() {
    val context = LocalContext.current

    var plan by remember {
        mutableStateOf(OwnerDataPlanStore.load(context))
    }

    var bundleInput by remember {
        mutableStateOf(
            if (plan.bundleBytes == 0L) ""
            else "%.2f".format(plan.bundleBytes.toDouble() / ONE_GB)
        )
    }

    var reserveInput by remember {
        mutableStateOf(
            "%.2f".format(plan.reservedBytes.toDouble() / ONE_GB)
        )
    }

    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "MY MOBILE DATA",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = bundleInput,
            onValueChange = { bundleInput = it },
            label = { Text("Total Vodacom bundle (GB)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = reserveInput,
            onValueChange = { reserveInput = it },
            label = { Text("Data to keep for myself (GB)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val bundle = bundleInput.toDoubleOrNull()
                val reserve = reserveInput.toDoubleOrNull()

                if (
                    bundle == null ||
                    reserve == null ||
                    bundle < 0.0 ||
                    reserve < 0.0 ||
                    reserve > bundle
                ) {
                    message = "Enter valid data amounts."
                } else {
                    val bundleBytes = (bundle * ONE_GB).toLong()
                    val reserveBytes = (reserve * ONE_GB).toLong()

                    OwnerDataPlanStore.saveBundle(
                        context,
                        bundleBytes,
                        reserveBytes
                    )

                    plan = OwnerDataPlanStore.load(context)
                    message = "Data plan saved on this phone."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("SAVE DATA PLAN")
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DataPlanValue(
                    "My total bundle",
                    formatPlanData(plan.bundleBytes)
                )

                DataPlanValue(
                    "Shared by Nexora",
                    formatPlanData(plan.sharedBytes)
                )

                DataPlanValue(
                    "My remaining data",
                    formatPlanData(plan.remainingBytes)
                )

                DataPlanValue(
                    "Reserved for me",
                    formatPlanData(plan.reservedBytes)
                )

                HorizontalDivider()

                DataPlanValue(
                    "Available for sharing",
                    formatPlanData(plan.availableForSharingBytes)
                )

                if (plan.reserveReached) {
                    Text(
                        text = "Reserve limit reached. Sharing must stop.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        if (message.isNotBlank()) {
            Text(message)
        }
    }
}

@Composable
private fun DataPlanValue(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

private fun formatPlanData(bytes: Long): String {
    val gb = bytes.toDouble() / ONE_GB
    return "%.2f GB".format(gb)
}
