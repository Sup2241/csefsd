package com.citizenapp.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.citizenapp.CitizenApplication
import com.citizenapp.data.local.entity.Issue
import com.citizenapp.data.repository.IssueRepository
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    
    private val issueRepository: IssueRepository = 
        (application as CitizenApplication).issueRepository
    
    val allIssues: LiveData<List<Issue>> = issueRepository.getAllIssues()
    
    fun refreshIssues() {
        viewModelScope.launch {
            issueRepository.syncIssues()
        }
    }
}
