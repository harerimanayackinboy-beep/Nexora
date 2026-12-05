
package com.nexora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    private var ownerAccessToken: String? = null
    private var ownerUserId: String? = null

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

            if (result.success) {
                ownerAccessToken = result.accessToken
                ownerUserId = result.userId
            }

            runOnUiThread {
                onResult(result)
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
    ) -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var loggedIn by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    if (loggedIn) {
        OwnerDashboard()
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
                visualTransformation = PasswordVisualTransformation(),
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

                        if (result.success) {
                            loggedIn = true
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
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Authorized Owner only",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun OwnerDashboard() {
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

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "OWNER DASHBOARD",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Internet Sharing Control",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Manage resident requests, approve access, " +
                        "set data limits and monitor usage."
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Owner authentication successful.")

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Internet gateway is not connected yet.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
