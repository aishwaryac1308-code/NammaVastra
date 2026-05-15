package com.example.nammavastra

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

object BrevoEmailSender {

    private const val API_KEY = "YOUR_BREVO_API_KEY"
    object BrevoEmailSender {
    }
    fun sendResetEmail(
        userEmail: String,
        resetLink: String
    ) {

        val client = OkHttpClient()

        val json = JSONObject()

        json.put(
            "sender",
            JSONObject()
                .put("name", "Namma Vastra")
                .put("email", "aishwaryac2403@gmail.com")
        )

        json.put(
            "to",
            listOf(
                JSONObject()
                    .put("email", userEmail)
            )
        )

        json.put(
            "subject",
            "Reset your Namma Vastra password"
        )

        json.put(
            "htmlContent",
            """
            <h2>Namma Vastra Password Reset</h2>
            <p>Click below button to reset your password:</p>

            <a href="$resetLink"
            style="
            background:#990000;
            color:white;
            padding:12px 22px;
            text-decoration:none;
            border-radius:8px;">
            Reset Password
            </a>
            """.trimIndent()
        )

        val body = json.toString()
            .toRequestBody(
                "application/json".toMediaTypeOrNull()
            )

        val request = Request.Builder()
            .url("https://api.brevo.com/v3/smtp/email")
            .addHeader("accept", "application/json")
            .addHeader("api-key", API_KEY)
            .addHeader("content-type", "application/json")
            .post(body)
            .build()

        Thread {
            try {
                client.newCall(request).execute()
            } catch (_: Exception) {
            }
        }.start()
    }
}