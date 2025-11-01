package com.citizenapp.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.citizenapp.data.local.entity.Issue
import com.citizenapp.data.local.entity.IssueStatus

@Dao
interface IssueDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIssue(issue: Issue)
    
    @Update
    suspend fun updateIssue(issue: Issue)
    
    @Delete
    suspend fun deleteIssue(issue: Issue)
    
    @Query("SELECT * FROM issues ORDER BY createdAt DESC")
    fun getAllIssues(): LiveData<List<Issue>>
    
    @Query("SELECT * FROM issues WHERE userId = :userId ORDER BY createdAt DESC")
    fun getIssuesByUser(userId: String): LiveData<List<Issue>>
    
    @Query("SELECT * FROM issues WHERE issueId = :issueId")
    suspend fun getIssueById(issueId: String): Issue?
    
    @Query("SELECT * FROM issues WHERE issueId = :issueId")
    fun getIssueByIdLiveData(issueId: String): LiveData<Issue?>
    
    @Query("SELECT * FROM issues WHERE status = :status ORDER BY createdAt DESC")
    fun getIssuesByStatus(status: IssueStatus): LiveData<List<Issue>>
    
    @Query("SELECT * FROM issues WHERE issueType = :type ORDER BY createdAt DESC")
    fun getIssuesByType(type: String): LiveData<List<Issue>>
    
    @Query("DELETE FROM issues")
    suspend fun deleteAllIssues()
    
    @Query("SELECT COUNT(*) FROM issues WHERE userId = :userId")
    suspend fun getIssueCountByUser(userId: String): Int
    
    @Query("SELECT COUNT(*) FROM issues WHERE userId = :userId AND status = :status")
    suspend fun getIssueCountByUserAndStatus(userId: String, status: IssueStatus): Int
}
