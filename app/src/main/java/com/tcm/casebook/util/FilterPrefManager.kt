package com.tcm.casebook.util

import android.content.Context
import android.content.SharedPreferences

object FilterPrefManager {
    private const val PREFS_NAME = "filter_prefs"

    fun getDynasties(context: Context, defaults: List<String>): List<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getStringSet("dynasties", null)
        return saved?.toList()?.sorted() ?: defaults
    }

    fun saveDynasties(context: Context, items: List<String>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putStringSet("dynasties", items.toSet()).apply()
    }

    fun getDoctors(context: Context, defaults: List<String>): List<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getStringSet("doctors", null)
        return saved?.toList()?.sorted() ?: defaults
    }

    fun saveDoctors(context: Context, items: List<String>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putStringSet("doctors", items.toSet()).apply()
    }

    fun getDiseases(context: Context, defaults: List<String>): List<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getStringSet("diseases", null)
        return saved?.toList()?.sorted() ?: defaults
    }

    fun saveDiseases(context: Context, items: List<String>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putStringSet("diseases", items.toSet()).apply()
    }
}
