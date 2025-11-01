package com.citizenapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "issues")
data class Issue(
    @PrimaryKey
    val issueId: String,
    val userId: String,
    val title: String,
    val description: String,
    val issueType: String, // Road, Water, Electricity, Garbage, etc.
    val status: IssueStatus = IssueStatus.PENDING,
    val photoUrl: String? = null,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val resolvedAt: Long? = null
)

enum class IssueStatus {
    PENDING,
    IN_PROGRESS,
    RESOLVED,
    REJECTED
}
