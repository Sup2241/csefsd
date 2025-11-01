package com.citizenapp

import android.app.Application
import com.citizenapp.data.local.database.CitizenDatabase
import com.citizenapp.data.local.preferences.PreferencesManager
import com.citizenapp.data.remote.api.RetrofitClient
import com.citizenapp.data.repository.AuthRepository
import com.citizenapp.data.repository.IssueRepository

class CitizenApplication : Application() {
    
    lateinit var database: CitizenDatabase
        private set
    
    lateinit var preferencesManager: PreferencesManager
        private set
    
    lateinit var authRepository: AuthRepository
        private set
    
    lateinit var issueRepository: IssueRepository
        private set
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize database
        database = CitizenDatabase.getDatabase(this)
        
        // Initialize preferences
        preferencesManager = PreferencesManager(this)
        
        // Initialize repositories
        authRepository = AuthRepository(
            RetrofitClient.apiService,
            database.userDao(),
            preferencesManager
        )
        
        issueRepository = IssueRepository(
            RetrofitClient.apiService,
            database.issueDao(),
            preferencesManager
        )
    }
}
