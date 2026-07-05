package com.tcm.casebook.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tcm.casebook.data.supabase.SupabaseClientManager
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var isRegister by mutableStateOf(false)
    var isLoading by mutableStateOf(false)
    var errorMsg by mutableStateOf<String?>(null)
    var successMsg by mutableStateOf<String?>(null)

    val currentUser = SupabaseClientManager.currentUser

    fun onEmailChange(value: String) { email = value }
    fun onPasswordChange(value: String) { password = value }
    fun toggleMode() { isRegister = !isRegister; errorMsg = null; successMsg = null }

    fun submit() {
        if (email.isBlank() || password.isBlank()) {
            errorMsg = "请填写邮箱和密码"
            return
        }
        isLoading = true
        errorMsg = null
        successMsg = null
        viewModelScope.launch {
            val result = if (isRegister) {
                SupabaseClientManager.signUp(email.trim(), password)
            } else {
                SupabaseClientManager.signIn(email.trim(), password)
            }
            isLoading = false
            result.onSuccess {
                successMsg = if (isRegister) "注册成功，请查收验证邮件后登录" else "登录成功"
                if (!isRegister) {
                    // 登录成功，清空密码
                    password = ""
                }
            }.onFailure {
                errorMsg = it.message ?: "操作失败"
            }
        }
    }

    fun signOut(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            SupabaseClientManager.signOut()
            onDone()
        }
    }

    fun clearMessages() {
        errorMsg = null
        successMsg = null
    }
}
