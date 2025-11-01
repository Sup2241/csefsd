package com.citizenapp.ui.myreports

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.citizenapp.CitizenApplication
import com.citizenapp.data.local.entity.Issue
import com.citizenapp.data.repository.IssueRepository
import kotlinx.coroutines.launch

class MyReportsViewModel(application: Application) : AndroidViewModel(application) {
    
    private val issueRepository: IssueRepository = 
        (application as CitizenApplication).issueRepository
    
    private val preferencesManager = (application as CitizenApplication).preferencesManager
    
    private val userId = MutableLiveData<String>()
    
    val userIssues: LiveData<List<Issue>> = userId.switchMap { id ->
        issueRepository.getUserIssues(id)
    }
    
    init {
        userId.value = preferencesManager.userId ?: ""
    }
    
    fun refreshIssues() {
        viewModelScope.launch {
            issueRepository.syncIssues()
        }
    }
}
