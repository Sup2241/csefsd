package com.citizenapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.citizenapp.CitizenApplication
import com.citizenapp.databinding.ActivityLoginBinding
import com.citizenapp.ui.main.MainActivity
import com.citizenapp.util.Resource
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLoginBinding
    private lateinit var authRepository: com.citizenapp.data.repository.AuthRepository
    private var faceData: String? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        authRepository = (application as CitizenApplication).authRepository
        
        // Check if already logged in
        if (authRepository.isLoggedIn()) {
            navigateToMain()
            return
        }
        
        setupListeners()
    }
    
    private fun setupListeners() {
        binding.btnScanFace.setOnClickListener {
            // Mock face recognition - in real app, implement face detection
            faceData = "MOCK_FACE_DATA_${System.currentTimeMillis()}"
            binding.tvFaceStatus.text = "Face scanned successfully ✓"
            Toast.makeText(this, "Face scanned (Mock)", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnLogin.setOnClickListener {
            val aadhaar = binding.etAadhaar.text.toString().trim()
            
            if (validateInput(aadhaar)) {
                performLogin(aadhaar, faceData)
            }
        }
        
        binding.tvSignup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }
    
    private fun validateInput(aadhaar: String): Boolean {
        if (aadhaar.isEmpty()) {
            binding.tilAadhaar.error = "Aadhaar number is required"
            return false
        }
        
        if (aadhaar.length != 12) {
            binding.tilAadhaar.error = "Aadhaar must be 12 digits"
            return false
        }
        
        binding.tilAadhaar.error = null
        return true
    }
    
    private fun performLogin(aadhaar: String, faceData: String?) {
        lifecycleScope.launch {
            showLoading(true)
            
            when (val result = authRepository.login(aadhaar, faceData)) {
                is Resource.Success -> {
                    showLoading(false)
                    if (result.data?.success == true) {
                        Toast.makeText(this@LoginActivity, "Login successful", Toast.LENGTH_SHORT).show()
                        navigateToMain()
                    } else {
                        Toast.makeText(this@LoginActivity, result.data?.message ?: "Login failed", Toast.LENGTH_SHORT).show()
                    }
                }
                is Resource.Error -> {
                    showLoading(false)
                    Toast.makeText(this@LoginActivity, result.message ?: "Login failed", Toast.LENGTH_SHORT).show()
                }
                is Resource.Loading -> {
                    showLoading(true)
                }
            }
        }
    }
    
    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !show
        binding.btnScanFace.isEnabled = !show
    }
    
    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
