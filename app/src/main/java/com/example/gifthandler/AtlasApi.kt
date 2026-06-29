package com.example.gifthandler

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

object AtlasApi {

    private const val BASE_URL = "https://gifthandler-backend.onrender.com"

    private val client = OkHttpClient()

    suspend fun checkLogin(username: String, password: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val body = JSONObject().apply {
                    put("username", username)
                    put("password", password)
                }.toString().toRequestBody("application/json".toMediaType())

                val request = Request.Builder()
                    .url("$BASE_URL/login")
                    .post(body)
                    .build()

                val response = client.newCall(request).execute()
                val json     = JSONObject(response.body?.string() ?: return@withContext false)

                json.optBoolean("success", false)
            } catch (e: Exception) {
                false
            }
        }
    }
}