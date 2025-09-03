package com.example.cookmaster.data

import android.content.Context

class AuthStore(ctx: Context) {
    private val sp = ctx.getSharedPreferences("auth", Context.MODE_PRIVATE)
    fun saveToken(t: String) = sp.edit().putString("token", t).apply()
    fun getToken(): String? = sp.getString("token", null)
    fun saveRole(r:String) = sp.edit().putString("role", r).apply()
    fun getRole(): String? = sp.getString("role", null)
    fun clear() = sp.edit().clear().apply()
}
