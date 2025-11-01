package com.citizenapp.ui.myreports

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class MyReportsViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MyReportsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MyReportsViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
