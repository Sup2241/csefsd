package com.citizenapp.data.remote.api

import com.citizenapp.data.remote.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    
    // Authentication endpoints
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    
    @POST("api/auth/signup")
    suspend fun signup(@Body request: SignupRequest): Response<SignupResponse>
    
    @POST("api/auth/logout")
    suspend fun logout(@Header("Authorization") token: String): Response<Unit>
    
    // Issue endpoints
    @POST("api/issues")
    suspend fun createIssue(
        @Header("Authorization") token: String,
        @Body request: CreateIssueRequest
    ): Response<CreateIssueResponse>
    
    @GET("api/issues")
    suspend fun getAllIssues(
        @Header("Authorization") token: String
    ): Response<IssuesResponse>
    
    @GET("api/issues/user/{userId}")
    suspend fun getUserIssues(
        @Header("Authorization") token: String,
        @Path("userId") userId: String
    ): Response<IssuesResponse>
    
    @GET("api/issues/{issueId}")
    suspend fun getIssueById(
        @Header("Authorization") token: String,
        @Path("issueId") issueId: String
    ): Response<CreateIssueResponse>
    
    @PUT("api/issues/{issueId}/status")
    suspend fun updateIssueStatus(
        @Header("Authorization") token: String,
        @Path("issueId") issueId: String,
        @Body request: UpdateIssueStatusRequest
    ): Response<UpdateIssueStatusResponse>
    
    @DELETE("api/issues/{issueId}")
    suspend fun deleteIssue(
        @Header("Authorization") token: String,
        @Path("issueId") issueId: String
    ): Response<Unit>
}
