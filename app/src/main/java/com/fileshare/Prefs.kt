package com.fileshare

import android.content.Context

object Prefs {
    private const val PREF_NAME = "fileshare"

    fun getServer(ctx: Context) = prefs(ctx).getString("server", "") ?: ""
    fun getShare(ctx: Context) = prefs(ctx).getString("share", "") ?: ""
    fun getPath(ctx: Context) = prefs(ctx).getString("path", "") ?: ""
    fun getUsername(ctx: Context) = prefs(ctx).getString("username", "") ?: ""
    fun getPassword(ctx: Context) = prefs(ctx).getString("password", "") ?: ""

    fun saveServer(ctx: Context, v: String) = prefs(ctx).edit().putString("server", v).apply()
    fun saveShare(ctx: Context, v: String) = prefs(ctx).edit().putString("share", v).apply()
    fun savePath(ctx: Context, v: String) = prefs(ctx).edit().putString("path", v).apply()
    fun saveUsername(ctx: Context, v: String) = prefs(ctx).edit().putString("username", v).apply()
    fun savePassword(ctx: Context, v: String) = prefs(ctx).edit().putString("password", v).apply()

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
}
