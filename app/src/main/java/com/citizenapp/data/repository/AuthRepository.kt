package com.citizenapp.data.repository

import com.citizenapp.data.local.dao.UserDao
import com.citizenapp.data.local.entity.User
import com.citizenapp.data.local.preferences.PreferencesManager
import com.citizenapp.data.remote.api.ApiService
import com.citizenapp.data.remote.model.LoginRequest
import com.citizenapp.data.remote.model.LoginResponse
import com.citizenapp.data.remote.model.SignupRequest
import com.citizenapp.data.remote.model.SignupResponse
import com.citizenapp.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(
    private val apiService: ApiService,
    private val userDao: UserDao,
    private val preferencesManager: PreferencesManager
) {
    
    suspend fun login(aadhaarNumber: String, faceData: String?): Resource<LoginResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.login(LoginRequest(aadhaarNumber, faceData))
                if (response.isSuccessful && response.body() != null) {
                    val loginResponse = response.body()!!
                    if (loginResponse.success && loginResponse.data != null) {
                        // Save user to local database
                        val userData = loginResponse.data
                        val user = User(
                            userId = userData.userId,
                            name = userData.name,
                            email = userData.email,
                            phone = userData.phone,
                            aadhaarNumber = userData.aadhaarNumber,
                            profileImageUrl = userData.profileImageUrl
                        )
                        userDao.insertUser(user)
                        
                        // Save session
                        preferencesManager.saveUserSession(
                            userData.userId,
                            userData.name,
                            userData.email,
                            userData.token
                        )
                        if (faceData != null) {
                            preferencesManager.faceData = faceData
                        }
                    }
                    Resource.Success(loginResponse)
                } else {
                    Resource.Error("Login failed: ${response.message()}")
                }
            } catch (e: Exception) {
                Resource.Error("Network error: ${e.localizedMessage}")
            }
        }
    }
    
    suspend fun signup(
        name: String,
        email: String,
        phone: String,
        aadhaarNumber: String,
        password: String,
        faceData: String?
    ): Resource<SignupResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val request = SignupRequest(name, email, phone, aadhaarNumber, password, faceData)
                val response = apiService.signup(request)
                if (response.isSuccessful && response.body() != null) {
                    val signupResponse = response.body()!!
                    if (signupResponse.success && signupResponse.data != null) {
                        // Save user to local database
                        val userData = signupResponse.data
                        val user = User(
                            userId = userData.userId,
                            name = userData.name,
                            email = userData.email,
                            phone = userData.phone,
                            aadhaarNumber = userData.aadhaarNumber,
                            profileImageUrl = userData.profileImageUrl
                        )
                        userDao.insertUser(user)
                        
                        // Save session
                        preferencesManager.saveUserSession(
                            userData.userId,
                            userData.name,
                            userData.email,
                            userData.token
                        )
                        if (faceData != null) {
                            preferencesManager.faceData = faceData
                        }
                    }
                    Resource.Success(signupResponse)
                } else {
                    Resource.Error("Signup failed: ${response.message()}")
                }
            } catch (e: Exception) {
                Resource.Error("Network error: ${e.localizedMessage}")
            }
        }
    }
    
    suspend fun logout(): Resource<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = preferencesManager.authToken
                if (token != null) {
                    apiService.logout("Bearer $token")
                }
                preferencesManager.clearSession()
                Resource.Success(Unit)
            } catch (e: Exception) {
                // Clear session even if API call fails
                preferencesManager.clearSession()
                Resource.Success(Unit)
            }
        }
    }
    
    fun isLoggedIn(): Boolean = preferencesManager.isLoggedIn
    
    fun getCurrentUserId(): String? = preferencesManager.userId
}
