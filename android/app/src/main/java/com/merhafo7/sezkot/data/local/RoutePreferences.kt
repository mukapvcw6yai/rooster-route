package com.merhafo7.sezkot.data.local

import android.content.Context
import android.content.SharedPreferences

class RoutePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = prefs.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun readFlag(key: String, fallback: Boolean): Boolean = prefs.getBoolean(key, fallback)

    fun writeFlag(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    private companion object {
        const val STORE = "rooster_route_store"
    }
}
