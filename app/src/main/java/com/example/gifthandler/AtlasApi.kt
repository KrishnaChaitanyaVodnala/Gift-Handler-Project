package com.example.gifthandler

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

// Simple data holders for event data
data class EventItem(val id: String, val name: String)
data class EventDetail(val name: String, val note: String)

object AtlasApi {

    private const val BASE_URL = "https://gifthandler-backend.onrender.com"
    private val client = OkHttpClient()

    // UPDATED: returns the username string on success, null on failure
    suspend fun login(username: String, password: String): String? {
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
                val json = JSONObject(response.body?.string() ?: return@withContext null)

                if (json.optBoolean("success", false)) json.getString("username") else null
            } catch (e: Exception) { null }
        }
    }

    // NEW: Register — returns (success, message)
    suspend fun register(username: String, password: String, name: String, phone: String): Pair<Boolean, String> {
        return withContext(Dispatchers.IO) {
            try {
                val body = JSONObject().apply {
                    put("username", username)
                    put("password", password)
                    put("name", name)
                    put("phone", phone)
                }.toString().toRequestBody("application/json".toMediaType())

                val request = Request.Builder()
                    .url("$BASE_URL/register")
                    .post(body)
                    .build()

                val response = client.newCall(request).execute()
                val json = JSONObject(response.body?.string() ?: return@withContext Pair(false, "No response"))

                val success = json.optBoolean("success", false)
                val message = json.optString("message", if (success) "Registered!" else "Registration failed")
                Pair(success, message)
            } catch (e: Exception) { Pair(false, "Error: ${e.message}") }
        }
    }

    // NEW: Create an event for this user
    suspend fun createEvent(username: String, name: String, note: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val body = JSONObject().apply {
                    put("username", username)
                    put("name", name)
                    put("note", note)
                }.toString().toRequestBody("application/json".toMediaType())

                val request = Request.Builder()
                    .url("$BASE_URL/create-event")
                    .post(body)
                    .build()

                val response = client.newCall(request).execute()
                val json = JSONObject(response.body?.string() ?: return@withContext false)
                json.optBoolean("success", false)
            } catch (e: Exception) { false }
        }
    }

    // NEW: Get list of events (id + name) for the events screen
    suspend fun getEvents(username: String): List<EventItem> {
        return withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url("$BASE_URL/events?username=$username")
                    .get()
                    .build()

                val response = client.newCall(request).execute()
                val json = JSONObject(response.body?.string() ?: return@withContext emptyList())

                if (!json.optBoolean("success", false)) return@withContext emptyList()

                val arr = json.getJSONArray("events")
                val list = mutableListOf<EventItem>()
                for (i in 0 until arr.length()) {
                    val ev = arr.getJSONObject(i)
                    list.add(EventItem(ev.getString("id"), ev.getString("name")))
                }
                list
            } catch (e: Exception) { emptyList() }
        }
    }

    // NEW: Get one event's full detail (for the Explore screen)
    suspend fun getEvent(id: String): EventDetail? {
        return withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url("$BASE_URL/event/$id")
                    .get()
                    .build()

                val response = client.newCall(request).execute()
                val json = JSONObject(response.body?.string() ?: return@withContext null)

                if (!json.optBoolean("success", false)) return@withContext null
                EventDetail(json.getString("name"), json.getString("note"))
            } catch (e: Exception) { null }
        }
    }
}
