
package com.nexora.app

import android.util.Base64
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant

object OwnerManagedResidentRepository {

    fun addResident(
        accessToken: String,
        phoneNumber: String,
        displayName: String,
        dataLimitGb: Double,
        durationHours: Double
    ): String? {

        if (phoneNumber.isBlank()) {
            return "Enter the resident phone number."
        }

        if (dataLimitGb <= 0 || durationHours <= 0) {
            return "Data limit and time limit must be greater than zero."
        }

        return try {
            val userId = getUserIdFromToken(accessToken)
                ?: return "Could not verify Owner account."

            val now = Instant.now()
            val durationSeconds =
                (durationHours * 3600).toLong()

            val expiresAt = now.plusSeconds(durationSeconds)

            val dataLimitBytes =
                (dataLimitGb * 1024.0 * 1024.0 * 1024.0).toLong()

            val body = JSONObject().apply {
                put("phone_number", phoneNumber.trim())
                put(
                    "display_name",
                    displayName.trim().ifBlank { JSONObject.NULL }
                )
                put("data_limit_bytes", dataLimitBytes)
                put("used_bytes", 0)
                put("duration_seconds", durationSeconds)
                put("approved_at", now.toString())
                put("expires_at", expiresAt.toString())
                put("status", "active")
                put("created_by", userId)
            }

            val url = URL(
                "${SupabaseConfig.PROJECT_URL}" +
                "/rest/v1/owner_managed_residents"
            )

            val connection =
                url.openConnection() as HttpURLConnection

            try {
                connection.requestMethod = "POST"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.doOutput = true

                connection.setRequestProperty(
                    "apikey",
                    SupabaseConfig.PUBLISHABLE_KEY
                )

                connection.setRequestProperty(
                    "Authorization",
                    "Bearer $accessToken"
                )

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
                )

                connection.setRequestProperty(
                    "Accept",
                    "application/json"
                )

                connection.setRequestProperty(
                    "Prefer",
                    "return=minimal"
                )

                connection.outputStream.use {
                    it.write(body.toString().toByteArray(Charsets.UTF_8))
                }

                val status = connection.responseCode

                val stream = if (status in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = stream?.bufferedReader()?.use {
                    it.readText()
                } ?: ""

                if (status in 200..299) {
                    null
                } else {
                    try {
                        val error = JSONObject(response)
                        error.optString(
                            "message",
                            "Could not add resident. HTTP $status"
                        )
                    } catch (_: Exception) {
                        "Could not add resident. HTTP $status"
                    }
                }

            } finally {
                connection.disconnect()
            }

        } catch (e: Exception) {
            e.message ?: "Connection error. Please try again."
        }
    }

    private fun getUserIdFromToken(
        accessToken: String
    ): String? {
        return try {
            val parts = accessToken.split(".")
            if (parts.size != 3) return null

            val payload = Base64.decode(
                parts[1],
                Base64.URL_SAFE or
                    Base64.NO_WRAP or
                    Base64.NO_PADDING
            )

            JSONObject(String(payload, Charsets.UTF_8))
                .optString("sub")
                .takeIf { it.isNotBlank() }

        } catch (_: Exception) {
            null
        }
    }
}
