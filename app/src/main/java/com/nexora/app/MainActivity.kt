package com.nexora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NexoraApp(
                        onLogin = { phone, password, onResult ->
                            loginOwner(phone, password, onResult)
                        },
                        onLoadDashboard = { token, onResult ->
                            loadDashboard(token, onResult)
                        }
                    )
                }
            }
        }
    }

    private fun loginOwner(
        phone: String,
        password: String,
        onResult: (OwnerLoginResult) -> Unit
    ) {
        Thread {
            val result = SupabaseAuth.login(phone, password)

            runOnUiThread {
                onResult(result)
            }
        }.start()
    }

    private fun loadDashboard(
        token: String,
        onResult: (OwnerDashboardState?, String) -> Unit
    ) {
        Thread {
            try {
                val state =
                    OwnerDashboardRepository.loadDashboard(token)

                runOnUiThread {
                    onResult(state, "")
                }
            } catch (e: Exception) {
                runOnUiThread {
                    onResult(
                        null,
                        e.message ?: "Could not load dashboard"
                    )
                }
            }
        }.start()
    }
}

@Composable
private fun NexoraApp(
    onLogin: (
        String,
        String,
        (OwnerLoginResult) -> Unit
    ) -> Unit,
    onLoadDashboard: (
        String,
        (OwnerDashboardState?, String) -> Unit
    ) -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var accessToken by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf("") }

    val token = accessToken

    if (token != null) {
        OwnerDashboardContent(
            accessToken = token,
            onLoadDashboard = onLoadDashboard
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

            Text(
                text = "OWNER CONSOLE",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Owner phone number") },
                placeholder = { Text("+27...") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation =
                    PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    loading = true
                    message = ""

                    onLogin(phone.trim(), password) { result ->
                        loading = false
                        message = result.message

                        if (result.success &&
                            !result.accessToken.isNullOrBlank()
                        ) {
                            accessToken = result.accessToken
                        }
                    }
                },
                enabled = !loading &&
                    phone.isNotBlank() &&
                    password.isNotBlank(),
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

@Composable
private fun OwnerDashboardContent(
    accessToken: String,
    onLoadDashboard: (
        String,
        (OwnerDashboardState?, String) -> Unit
    ) -> Unit
) {
    var state by remember {
        mutableStateOf(OwnerDashboardState())
    }

    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }

    fun refreshDashboard() {
        loading = true
        error = ""

        onLoadDashboard(accessToken) { newState, message ->
            loading = false

            if (newState != null) {
                state = newState
            }

            error = message
        }
    }

    LaunchedEffect(accessToken) {
        refreshDashboard()
    }

    OwnerDashboardScreen(
        state = state,
        loading = loading,
        error = error,
        onRefresh = { refreshDashboard() }
    )
}
