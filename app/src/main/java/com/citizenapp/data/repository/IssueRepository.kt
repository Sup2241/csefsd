package com.citizenapp.data.repository

import androidx.lifecycle.LiveData
import com.citizenapp.data.local.dao.IssueDao
import com.citizenapp.data.local.entity.Issue
import com.citizenapp.data.local.entity.IssueStatus
import com.citizenapp.data.local.preferences.PreferencesManager
import com.citizenapp.data.remote.api.ApiService
import com.citizenapp.data.remote.model.CreateIssueRequest
import com.citizenapp.data.remote.model.CreateIssueResponse
import com.citizenapp.data.remote.model.IssuesResponse
import com.citizenapp.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class IssueRepository(
    private val apiService: ApiService,
    private val issueDao: IssueDao,
    private val preferencesManager: PreferencesManager
) {
    
    fun getAllIssues(): LiveData<List<Issue>> = issueDao.getAllIssues()
    
    fun getUserIssues(userId: String): LiveData<List<Issue>> = issueDao.getIssuesByUser(userId)
    
    fun getIssueById(issueId: String): LiveData<Issue?> = issueDao.getIssueByIdLiveData(issueId)
    
    suspend fun createIssue(
        title: String,
        description: String,
        issueType: String,
        latitude: Double,
        longitude: Double,
        address: String,
        photoBase64: String?
    ): Resource<CreateIssueResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val userId = preferencesManager.userId ?: return@withContext Resource.Error("User not logged in")
                val token = preferencesManager.authToken ?: return@withContext Resource.Error("No auth token")
                
                val request = CreateIssueRequest(
                    userId = userId,
                    title = title,
                    description = description,
                    issueType = issueType,
                    latitude = latitude,
                    longitude = longitude,
                    address = address,
                    photoBase64 = photoBase64
                )
                
                val response = apiService.createIssue("Bearer $token", request)
                if (response.isSuccessful && response.body() != null) {
                    val createResponse = response.body()!!
                    if (createResponse.success && createResponse.data != null) {
                        // Save to local database
                        val issueData = createResponse.data
                        val issue = Issue(
                            issueId = issueData.issueId,
                            userId = issueData.userId,
                            title = issueData.title,
                            description = issueData.description,
                            issueType = issueData.issueType,
                            status = IssueStatus.valueOf(issueData.status),
                            photoUrl = issueData.photoUrl,
                            latitude = issueData.latitude,
                            longitude = issueData.longitude,
                            address = issueData.address,
                            createdAt = issueData.createdAt,
                            updatedAt = issueData.updatedAt
                        )
                        issueDao.insertIssue(issue)
                    }
                    Resource.Success(createResponse)
                } else {
                    Resource.Error("Failed to create issue: ${response.message()}")
                }
            } catch (e: Exception) {
                Resource.Error("Network error: ${e.localizedMessage}")
            }
        }
    }
    
    suspend fun syncIssues(): Resource<IssuesResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val token = preferencesManager.authToken ?: return@withContext Resource.Error("No auth token")
                
                val response = apiService.getAllIssues("Bearer $token")
                if (response.isSuccessful && response.body() != null) {
                    val issuesResponse = response.body()!!
                    if (issuesResponse.success && issuesResponse.data != null) {
                        // Update local database
                        issuesResponse.data.forEach { issueData ->
                            val issue = Issue(
                                issueId = issueData.issueId,
                                userId = issueData.userId,
                                title = issueData.title,
                                description = issueData.description,
                                issueType = issueData.issueType,
                                status = IssueStatus.valueOf(issueData.status),
                                photoUrl = issueData.photoUrl,
                                latitude = issueData.latitude,
                                longitude = issueData.longitude,
                                address = issueData.address,
                                createdAt = issueData.createdAt,
                                updatedAt = issueData.updatedAt
                            )
                            issueDao.insertIssue(issue)
                        }
                    }
                    Resource.Success(issuesResponse)
                } else {
                    Resource.Error("Failed to sync issues: ${response.message()}")
                }
            } catch (e: Exception) {
                Resource.Error("Network error: ${e.localizedMessage}")
            }
        }
    }
    
    suspend fun deleteIssue(issueId: String): Resource<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val token = preferencesManager.authToken ?: return@withContext Resource.Error("No auth token")
                val issue = issueDao.getIssueById(issueId) ?: return@withContext Resource.Error("Issue not found")
                
                val response = apiService.deleteIssue("Bearer $token", issueId)
                if (response.isSuccessful) {
                    issueDao.deleteIssue(issue)
                    Resource.Success(Unit)
                } else {
                    Resource.Error("Failed to delete issue: ${response.message()}")
                }
            } catch (e: Exception) {
                Resource.Error("Network error: ${e.localizedMessage}")
            }
        }
    }
}
