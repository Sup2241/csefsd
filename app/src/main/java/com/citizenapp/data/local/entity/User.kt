package com.citizenapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val userId: String,
    val name: String,
    val email: String,
    val phone: String,
    val aadhaarNumber: String,
    val profileImageUrl: String? = null,
    val address: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
