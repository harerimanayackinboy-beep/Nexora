package com.nexora.app

import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

object SupabaseRest {

    fun getArray(
        table: String,
        accessToken: String,
        query: String = "select=*"
    ): JSONArray {

        require(table.matches(Regex("[a-z_]+"))) {
            "Invalid table name"
        }

        val url = URL(
            "${SupabaseConfig.PROJECT_URL}/rest/v1/$table?$query"
        )

        val connection =
            url.openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            connection.setRequestProperty(
                "apikey",
                SupabaseConfig.PUBLISHABLE_KEY
            )

            connection.setRequestProperty(
                "Authorization",
                "Bearer $accessToken"
            )

            connection.setRequestProperty(
                "Accept",
                "application/json"
            )

            val status = connection.responseCode

            val stream = if (status in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = stream?.bufferedReader()?.use {
                it.readText()
            } ?: ""

            if (status !in 200..299) {
                throw Exception(
                    "Supabase request failed: HTTP $status"
                )
            }

            return JSONArray(response)

        } finally {
            connection.disconnect()
        }
    }
}
