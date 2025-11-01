package com.citizenapp.data.remote.model

data class CreateIssueRequest(
    val userId: String,
    val title: String,
    val description: String,
    val issueType: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val photoBase64: String? = null
)

data class CreateIssueResponse(
    val success: Boolean,
    val message: String,
    val data: IssueData?
)

data class IssueData(
    val issueId: String,
    val userId: String,
    val title: String,
    val description: String,
    val issueType: String,
    val status: String,
    val photoUrl: String?,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val createdAt: Long,
    val updatedAt: Long
)

data class IssuesResponse(
    val success: Boolean,
    val message: String,
    val data: List<IssueData>?
)

data class UpdateIssueStatusRequest(
    val issueId: String,
    val status: String
)

data class UpdateIssueStatusResponse(
    val success: Boolean,
    val message: String,
    val data: IssueData?
)
