package com.citizenapp.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.citizenapp.R
import com.citizenapp.databinding.ActivityMainBinding
import com.citizenapp.ui.report.NewReportActivity

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupNavigation()
        setupFab()
    }
    
    private fun setupNavigation() {
        val navController = findNavController(R.id.navHostFragment)
        binding.bottomNavigation.setupWithNavController(navController)
    }
    
    private fun setupFab() {
        binding.fabNewReport.setOnClickListener {
            startActivity(Intent(this, NewReportActivity::class.java))
        }
    }
}
