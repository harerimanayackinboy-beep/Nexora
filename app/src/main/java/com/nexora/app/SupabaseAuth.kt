package com.nexora.app

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class OwnerLoginResult(
    val success: Boolean,
    val message: String,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val userId: String? = null
)

object SupabaseAuth {

    fun login(email: String, password: String): OwnerLoginResult {

        if (email.isBlank() || password.isBlank()) {
            return OwnerLoginResult(
                false,
                "Enter your password."
            )
        }

        return try {
            val authResponse = request(
                url = SupabaseConfig.AUTH_LOGIN_URL,
                method = "POST",
                body = JSONObject()
                    .put("email", email.trim())
                    .put("password", password)
                    .toString()
            )

            if (authResponse.first !in 200..299) {
                return OwnerLoginResult(
                    false,
                    errorMessage(
                        authResponse.second,
                        "Login failed. Check your password."
                    )
                )
            }

            val session = JSONObject(authResponse.second)

            val accessToken = session.optString("access_token")
            val refreshToken = session.optString("refresh_token")
            val userId = session
                .optJSONObject("user")
                ?.optString("id")

            if (accessToken.isBlank() || userId.isNullOrBlank()) {
                return OwnerLoginResult(
                    false,
                    "Supabase did not return a valid session."
                )
            }

            val profileUrl =
                "${SupabaseConfig.RESIDENTS_URL}" +
                "?user_id=eq.$userId&select=account_role,account_status"

            val profileResponse = request(
                url = profileUrl,
                method = "GET",
                accessToken = accessToken
            )

            if (profileResponse.first !in 200..299) {
                return OwnerLoginResult(
                    false,
                    "Could not verify your Owner account."
                )
            }

            val profiles = JSONArray(profileResponse.second)

            if (profiles.length() == 0) {
                return OwnerLoginResult(
                    false,
                    "Owner profile not found in Nexora database."
                )
            }

            val profile = profiles.getJSONObject(0)

            val role = profile.optString("account_role")
            val status = profile.optString("account_status")

            if (role != "owner") {
                return OwnerLoginResult(
                    false,
                    "Access denied. Owner account required."
                )
            }

            if (status != "active") {
                return OwnerLoginResult(
                    false,
                    "Your Owner account is not active."
                )
            }

            OwnerLoginResult(
                success = true,
                message = "Owner login successful.",
                accessToken = accessToken,
                refreshToken = refreshToken,
                userId = userId
            )

        } catch (e: Exception) {
            OwnerLoginResult(
                false,
                "Connection error. Check your internet and try again."
            )
        }
    }

    private fun request(
        url: String,
        method: String,
        body: String? = null,
        accessToken: String? = null
    ): Pair<Int, String> {

        val connection =
            URL(url).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = method
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            connection.setRequestProperty(
                "apikey",
                SupabaseConfig.PUBLISHABLE_KEY
            )

            connection.setRequestProperty(
                "Accept",
                "application/json"
            )

            if (accessToken != null) {
                connection.setRequestProperty(
                    "Authorization",
                    "Bearer $accessToken"
                )
            }

            if (body != null) {
                connection.doOutput = true

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
                )

                connection.outputStream.use { output ->
                    output.write(body.toByteArray(Charsets.UTF_8))
                }
            }

            val statusCode = connection.responseCode

            val stream = if (statusCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val responseText = stream?.bufferedReader()?.use {
                it.readText()
            } ?: ""

            return Pair(statusCode, responseText)

        } finally {
            connection.disconnect()
        }
    }

    private fun errorMessage(
        response: String,
        fallback: String
    ): String {
        return try {
            val json = JSONObject(response)

            json.optString(
                "msg",
                json.optString(
                    "message",
                    json.optString(
                        "error_description",
                        fallback
                    )
                )
            )
        } catch (_: Exception) {
            fallback
        }
    }
}
