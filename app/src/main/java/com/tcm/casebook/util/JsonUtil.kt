package com.tcm.casebook.util

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object JsonUtil {
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    inline fun <reified T> toJson(obj: T): String {
        return try {
            json.encodeToString(obj)
        } catch (e: Exception) {
            ""
        }
    }

    inline fun <reified T> fromJson(str: String?, default: T): T {
        if (str.isNullOrBlank()) return default
        return try {
            json.decodeFromString(str)
        } catch (e: Exception) {
            default
        }
    }

    inline fun <reified T> fromJsonList(str: String?): List<T> {
        if (str.isNullOrBlank()) return emptyList()
        return try {
            json.decodeFromString(str)
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Gson helpers for Room entities that are not @Serializable
    val gson = Gson()

    inline fun <reified T> toJsonGson(obj: T): String {
        return try {
            gson.toJson(obj)
        } catch (e: Exception) {
            ""
        }
    }

    inline fun <reified T> fromJsonGson(str: String?): T? {
        if (str.isNullOrBlank()) return null
        return try {
            gson.fromJson(str, object : TypeToken<T>() {}.type)
        } catch (e: Exception) {
            null
        }
    }

    inline fun <reified T> fromJsonGson(str: String?, default: T): T {
        return fromJsonGson<T>(str) ?: default
    }
}
