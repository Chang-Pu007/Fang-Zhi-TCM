package com.tcm.casebook.data.supabase

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.gotrue.user.UserInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object SupabaseClientManager {
    private const val SUPABASE_URL = "https://zopvupjyaceelmaddywt.supabase.co"
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InpvcHZ1cGp5YWNlZWxtYWRkeXd0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODI2MDkwMjAsImV4cCI6MjA5ODE4NTAyMH0._3iq0u-D9oSr88aheAYgRtdTdHXUEnAcU059Bd5q6rw"

    private val _currentUser = MutableStateFlow<UserInfo?>(null)
    val currentUser: StateFlow<UserInfo?> = _currentUser

    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_ANON_KEY
        ) {
            install(Postgrest) { defaultSchema = "public" }
            install(Auth) { }
        }
    }

    val postgrest get() = client.postgrest

    fun refreshCurrentUser() {
        _currentUser.value = try { client.auth.currentUserOrNull() } catch (_: Exception) { null }
    }

    suspend fun signUp(email: String, password: String): Result<Unit> = try {
        client.auth.signUpWith(Email) { this.email = email; this.password = password }
        refreshCurrentUser(); Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun signIn(email: String, password: String): Result<Unit> = try {
        client.auth.signInWith(Email) { this.email = email; this.password = password }
        refreshCurrentUser(); Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun signOut(): Result<Unit> = try {
        client.auth.signOut(); _currentUser.value = null; Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    fun currentUserId(): String? = client.auth.currentUserOrNull()?.id
}
