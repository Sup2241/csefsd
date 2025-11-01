package com.citizenapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.citizenapp.CitizenApplication
import com.citizenapp.databinding.ActivitySignupBinding
import com.citizenapp.ui.main.MainActivity
import com.citizenapp.util.Resource
import kotlinx.coroutines.launch

class SignupActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySignupBinding
    private lateinit var authRepository: com.citizenapp.data.repository.AuthRepository
    private var faceData: String? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        authRepository = (application as CitizenApplication).authRepository
        
        setupListeners()
    }
    
    private fun setupListeners() {
        binding.btnScanFace.setOnClickListener {
            // Mock face recognition - in real app, implement face detection
            faceData = "MOCK_FACE_DATA_${System.currentTimeMillis()}"
            binding.tvFaceStatus.text = "Face scanned successfully ✓"
            Toast.makeText(this, "Face scanned (Mock)", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnSignup.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val aadhaar = binding.etAadhaar.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            
            if (validateInput(name, email, phone, aadhaar, password)) {
                performSignup(name, email, phone, aadhaar, password, faceData)
            }
        }
        
        binding.tvLogin.setOnClickListener {
            finish()
        }
    }
    
    private fun validateInput(name: String, email: String, phone: String, aadhaar: String, password: String): Boolean {
        var isValid = true
        
        if (name.isEmpty()) {
            binding.tilName.error = "Name is required"
            isValid = false
        } else {
            binding.tilName.error = null
        }
        
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Valid email is required"
            isValid = false
        } else {
            binding.tilEmail.error = null
        }
        
        if (phone.isEmpty() || phone.length != 10) {
            binding.tilPhone.error = "Valid 10-digit phone number is required"
            isValid = false
        } else {
            binding.tilPhone.error = null
        }
        
        if (aadhaar.isEmpty() || aadhaar.length != 12) {
            binding.tilAadhaar.error = "Valid 12-digit Aadhaar is required"
            isValid = false
        } else {
            binding.tilAadhaar.error = null
        }
        
        if (password.isEmpty() || password.length < 6) {
            binding.tilPassword.error = "Password must be at least 6 characters"
            isValid = false
        } else {
            binding.tilPassword.error = null
        }
        
        return isValid
    }
    
    private fun performSignup(name: String, email: String, phone: String, aadhaar: String, password: String, faceData: String?) {
        lifecycleScope.launch {
            showLoading(true)
            
            when (val result = authRepository.signup(name, email, phone, aadhaar, password, faceData)) {
                is Resource.Success -> {
                    showLoading(false)
                    if (result.data?.success == true) {
                        Toast.makeText(this@SignupActivity, "Signup successful", Toast.LENGTH_SHORT).show()
                        navigateToMain()
                    } else {
                        Toast.makeText(this@SignupActivity, result.data?.message ?: "Signup failed", Toast.LENGTH_SHORT).show()
                    }
                }
                is Resource.Error -> {
                    showLoading(false)
                    Toast.makeText(this@SignupActivity, result.message ?: "Signup failed", Toast.LENGTH_SHORT).show()
                }
                is Resource.Loading -> {
                    showLoading(true)
                }
            }
        }
    }
    
    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnSignup.isEnabled = !show
        binding.btnScanFace.isEnabled = !show
    }
    
    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
