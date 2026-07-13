package com.evchargenext.app.ui.viewmodel

import android.app.Activity
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evchargenext.app.data.model.AppUser
import com.evchargenext.app.data.remote.ApiClient
import com.evchargenext.app.data.remote.AuthRequest
import com.evchargenext.app.data.remote.SocketManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object CodeSent : AuthState()
    object Success : AuthState()
    data class Error(val msg: String) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val api = ApiClient.apiService

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state

    private val _currentUser = MutableStateFlow<AppUser?>(null)
    val currentUser: StateFlow<AppUser?> = _currentUser

    init {
        if (ApiClient.getToken() != null) loadProfile()
    }

    fun isLoggedIn() = ApiClient.getToken() != null

    fun signInWithEmail(email: String, password: String) {
        _state.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val response = api.login(AuthRequest(email = email, password = password))
                if (response.isSuccessful) {
                    val body = response.body()
                    body?.let {
                        ApiClient.saveToken(it.token)
                        ApiClient.saveUserId(it.user.uid)
                        _currentUser.value = it.user
                        SocketManager.connect(it.user.uid)
                        _state.value = AuthState.Success
                    }
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Login failed"
                    _state.value = AuthState.Error(parseErrorMessage(errorBody))
                }
            } catch (e: Exception) {
                _state.value = AuthState.Error(e.message ?: "Network error")
            }
        }
    }

    fun createAccount(name: String, email: String, phone: String, password: String) {
        if (name.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank()) {
            _state.value = AuthState.Error("Please fill all required fields"); return
        }
        if (password.length < 6) {
            _state.value = AuthState.Error("Password must be at least 6 characters"); return
        }
        _state.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val response = api.register(AuthRequest(name = name, email = email, phone = phone, password = password))
                if (response.isSuccessful) {
                    val body = response.body()
                    body?.let {
                        ApiClient.saveToken(it.token)
                        ApiClient.saveUserId(it.user.uid)
                        _currentUser.value = it.user
                        SocketManager.connect(it.user.uid)
                        _state.value = AuthState.Success
                    }
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Registration failed"
                    _state.value = AuthState.Error(parseErrorMessage(errorBody))
                }
            } catch (e: Exception) {
                _state.value = AuthState.Error(e.message ?: "Network error")
            }
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            try {
                val response = api.getProfile()
                if (response.isSuccessful) {
                    val user = response.body()?.user
                    _currentUser.value = user
                    user?.let { SocketManager.connect(it.uid) }
                } else {
                    ApiClient.clearToken()
                }
            } catch (_: Exception) {
                ApiClient.clearToken()
            }
        }
    }

    fun updateCar(carModel: String, carBrand: String) {
        viewModelScope.launch {
            try {
                api.updateProfile(mapOf("carModel" to carModel, "carBrand" to carBrand))
                _currentUser.value = _currentUser.value?.copy(carModel = carModel, carBrand = carBrand)
            } catch (_: Exception) {}
        }
    }

    fun updateProfile(name: String, email: String, phone: String) {
        viewModelScope.launch {
            try {
                api.updateProfile(mapOf("name" to name, "email" to email, "phone" to phone))
                _currentUser.value = _currentUser.value?.copy(name = name, email = email, phone = phone)
            } catch (_: Exception) {}
        }
    }

    fun changePassword(currentPassword: String, newPassword: String) {
        _state.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val response = api.changePassword(AuthRequest(password = currentPassword, newPassword = newPassword))
                if (response.isSuccessful) {
                    _state.value = AuthState.Success
                } else {
                    _state.value = AuthState.Error("Failed to change password")
                }
            } catch (e: Exception) {
                _state.value = AuthState.Error(e.message ?: "Network error")
            }
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            try {
                api.deleteAccount()
                signOut()
            } catch (_: Exception) {}
        }
    }

    fun signOut() {
        SocketManager.disconnect()
        ApiClient.clearToken()
        _currentUser.value = null
        _state.value = AuthState.Idle
    }

    fun sendOtp(phoneNumber: String, activity: android.app.Activity) {
        _state.value = AuthState.Error("Phone OTP is not available in this version. Use email login instead.")
    }

    fun verifyOtp(code: String) {
        _state.value = AuthState.Error("Phone OTP is not available in this version.")
    }

    fun uploadVerificationDoc(uri: android.net.Uri, docType: String, onDone: (Boolean, String) -> Unit) {
        onDone(false, "Document upload is not available in this version.")
    }

    fun resetState() { _state.value = AuthState.Idle }

    private fun parseErrorMessage(body: String): String {
        return try {
            val json = com.google.gson.JsonParser.parseString(body).asJsonObject
            json.get("error")?.asString ?: "Unknown error"
        } catch (_: Exception) { "Unknown error" }
    }
}
