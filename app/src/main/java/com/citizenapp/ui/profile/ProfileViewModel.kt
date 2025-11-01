package com.citizenapp.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.citizenapp.CitizenApplication
import com.citizenapp.data.local.entity.IssueStatus
import com.citizenapp.data.local.entity.User
import com.citizenapp.data.repository.AuthRepository
import kotlinx.coroutines.launch

data class UserStats(
    val total: Int = 0,
    val pending: Int = 0,
    val resolved: Int = 0
)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    
    private val authRepository: AuthRepository = 
        (application as CitizenApplication).authRepository
    
    private val database = (application as CitizenApplication).database
    private val preferencesManager = (application as CitizenApplication).preferencesManager
    
    private val userId = MutableLiveData<String>()
    
    val user: LiveData<User?> = userId.switchMap { id ->
        database.userDao().getUserByIdLiveData(id)
    }
    
    private val _stats = MutableLiveData<UserStats>()
    val stats: LiveData<UserStats> = _stats
    
    init {
        val currentUserId = preferencesManager.userId ?: ""
        userId.value = currentUserId
        loadStats(currentUserId)
    }
    
    private fun loadStats(userId: String) {
        viewModelScope.launch {
            val total = database.issueDao().getIssueCountByUser(userId)
            val pending = database.issueDao().getIssueCountByUserAndStatus(userId, IssueStatus.PENDING)
            val resolved = database.issueDao().getIssueCountByUserAndStatus(userId, IssueStatus.RESOLVED)
            
            _stats.value = UserStats(total, pending, resolved)
        }
    }
    
    suspend fun logout() {
        authRepository.logout()
    }
}
