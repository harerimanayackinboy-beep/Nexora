
package com.nexora.app

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    NexoraApp()
                }
            }
        }
    }
}

@Composable
private fun NexoraApp() {
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var accessToken by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf("") }

    val mainHandler = remember {
        Handler(Looper.getMainLooper())
    }

    val dashboardViewModel = remember {
        OwnerDashboardViewModel()
    }

    val token = accessToken

    if (token != null) {
        OwnerDashboardContainer(
            accessToken = token,
            viewModel = dashboardViewModel
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "NEXORA",
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text("OWNER CONSOLE")

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Owner password") },
                visualTransformation = if (showPassword) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    TextButton(
                        onClick = {
                            showPassword = !showPassword
                        },
                        enabled = !loading
                    ) {
                        Text(if (showPassword) "HIDE" else "SHOW")
                    }
                },
                singleLine = true,
                enabled = !loading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    loading = true
                    message = ""

                    val ownerPassword = password

                    Thread {
                        val result = SupabaseAuth.login(
                            SupabaseConfig.OWNER_EMAIL,
                            ownerPassword
                        )

                        mainHandler.post {
                            loading = false
                            message = result.message

                            if (
                                result.success &&
                                !result.accessToken.isNullOrBlank()
                            ) {
                                accessToken = result.accessToken
                            }
                        }
                    }.start()
                },
                enabled = !loading && password.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (loading) "Signing in..."
                    else "OWNER SIGN IN"
                )
            }

            if (message.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Authorized Owner only")
        }
    }
}
