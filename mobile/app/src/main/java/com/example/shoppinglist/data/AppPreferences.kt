package com.example.shoppinglist.data

import android.content.Context

class AppPreferences(context: Context) {

    private val prefs = context.getSharedPreferences("shopping_prefs", Context.MODE_PRIVATE)

    var token: String?
        get() = prefs.getString("token", null)
        set(value) {
            prefs.edit().putString("token", value).apply()
        }

    var serverUrl: String
        get() = prefs.getString("server_url", DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL
        set(value) {
            prefs.edit().putString("server_url", value).apply()
        }

    fun clearToken() {
        prefs.edit().remove("token").apply()
    }

    companion object {
        // Адрес компьютера с Docker для Android-эмулятора
        const val DEFAULT_SERVER_URL = "http://10.0.2.2:8000/"
    }
}

fun normalizeServerUrl(input: String): String {
    var url = input.trim()
    if (url.isEmpty()) {
        return AppPreferences.DEFAULT_SERVER_URL
    }
    if (!url.startsWith("http://") && !url.startsWith("https://")) {
        url = "http://$url"
    }
    if (!url.endsWith("/")) {
        url += "/"
    }
    return url
}