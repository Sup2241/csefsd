package com.citizenapp.data.remote.model

data class LoginRequest(
    val aadhaarNumber: String,
    val faceData: String? = null
)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val data: UserData?
)

data class SignupRequest(
    val name: String,
    val email: String,
    val phone: String,
    val aadhaarNumber: String,
    val password: String,
    val faceData: String? = null
)

data class SignupResponse(
    val success: Boolean,
    val message: String,
    val data: UserData?
)

data class UserData(
    val userId: String,
    val name: String,
    val email: String,
    val phone: String,
    val aadhaarNumber: String,
    val token: String,
    val profileImageUrl: String? = null
)
