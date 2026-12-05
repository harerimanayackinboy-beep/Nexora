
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

        Text(
            text = "Enter your Vodacom bundle amount manually.",
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedTextField(
            value = bundleInput,
            onValueChange = { bundleInput = it },
            label = { Text("Total bundle (GB)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = reserveInput,
            onValueChange = { reserveInput = it },
            label = { Text("Reserve for my own use (GB)") },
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
                    !bundle.isFinite() ||
                    !reserve.isFinite() ||
                    bundle < 0.0 ||
                    reserve < 0.0 ||
                    reserve > bundle
                ) {
                    message = "Enter valid data amounts."
                } else {
                    OwnerDataPlanStore.saveBundle(
                        context,
                        (bundle * ONE_GB).toLong(),
                        (reserve * ONE_GB).toLong()
                    )

                    plan = OwnerDataPlanStore.load(context)
                    message = "Data plan saved on this phone."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("SAVE DATA PLAN")
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DataPlanValue(
                    "Bundle entered",
                    formatPlanData(plan.bundleBytes)
                )

                DataPlanValue(
                    "Reserved for me",
                    formatPlanData(plan.reservedBytes)
                )

                HorizontalDivider()

                DataPlanValue(
                    "Estimated available amount",
                    formatPlanData(plan.availableForSharingBytes)
                )

                Text(
                    text = "Resident data usage: Not measured yet",
                    color = MaterialTheme.colorScheme.error
                )

                Text(
                    text = "This is an estimate based on the amounts you enter. " +
                        "Nexora does not yet read your Vodacom balance " +
                        "or measure resident traffic.",
                    style = MaterialTheme.typography.bodySmall
                )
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
