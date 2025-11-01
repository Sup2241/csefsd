package com.citizenapp.ui.report

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.citizenapp.CitizenApplication
import com.citizenapp.R
import com.citizenapp.databinding.ActivityNewReportBinding
import com.citizenapp.util.Resource
import kotlinx.coroutines.launch

class NewReportActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityNewReportBinding
    private lateinit var issueRepository: com.citizenapp.data.repository.IssueRepository
    
    private var selectedLatitude: Double = 0.0
    private var selectedLongitude: Double = 0.0
    private var selectedAddress: String = ""
    private var photoBase64: String? = null
    
    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openCamera()
        } else {
            Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }
    
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openLocationPicker()
        } else {
            Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewReportBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        issueRepository = (application as CitizenApplication).issueRepository
        
        setupToolbar()
        setupIssueTypeDropdown()
        setupListeners()
    }
    
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
    
    private fun setupIssueTypeDropdown() {
        val issueTypes = arrayOf(
            "Road Issue",
            "Water Supply",
            "Electricity",
            "Garbage Collection",
            "Drainage",
            "Street Light",
            "Other"
        )
        
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, issueTypes)
        binding.actvIssueType.setAdapter(adapter)
    }
    
    private fun setupListeners() {
        binding.btnTakePhoto.setOnClickListener {
            checkCameraPermission()
        }
        
        binding.btnChoosePhoto.setOnClickListener {
            // Mock photo selection
            photoBase64 = "MOCK_PHOTO_BASE64_${System.currentTimeMillis()}"
            binding.ivPhoto.setImageResource(android.R.drawable.ic_menu_gallery)
            Toast.makeText(this, "Photo selected (Mock)", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnSelectLocation.setOnClickListener {
            checkLocationPermission()
        }
        
        binding.btnSubmit.setOnClickListener {
            submitReport()
        }
    }
    
    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }
    
    private fun openCamera() {
        // Mock camera capture
        photoBase64 = "MOCK_PHOTO_BASE64_${System.currentTimeMillis()}"
        binding.ivPhoto.setImageResource(android.R.drawable.ic_menu_camera)
        Toast.makeText(this, "Photo captured (Mock)", Toast.LENGTH_SHORT).show()
    }
    
    private fun checkLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                openLocationPicker()
            }
            else -> {
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }
    
    private fun openLocationPicker() {
        // Mock location selection - in real app, use Google Maps
        selectedLatitude = 28.6139 + (Math.random() * 0.1)
        selectedLongitude = 77.2090 + (Math.random() * 0.1)
        selectedAddress = "Mock Address, City, State - ${System.currentTimeMillis() % 1000}"
        binding.tvSelectedLocation.text = selectedAddress
        Toast.makeText(this, "Location selected (Mock)", Toast.LENGTH_SHORT).show()
    }
    
    private fun submitReport() {
        val title = binding.etTitle.text.toString().trim()
        val issueType = binding.actvIssueType.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        
        if (!validateInput(title, issueType, description)) {
            return
        }
        
        lifecycleScope.launch {
            showLoading(true)
            
            when (val result = issueRepository.createIssue(
                title = title,
                description = description,
                issueType = issueType,
                latitude = selectedLatitude,
                longitude = selectedLongitude,
                address = selectedAddress,
                photoBase64 = photoBase64
            )) {
                is Resource.Success -> {
                    showLoading(false)
                    Toast.makeText(this@NewReportActivity, "Report submitted successfully", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is Resource.Error -> {
                    showLoading(false)
                    Toast.makeText(this@NewReportActivity, result.message ?: "Failed to submit report", Toast.LENGTH_SHORT).show()
                }
                is Resource.Loading -> {
                    showLoading(true)
                }
            }
        }
    }
    
    private fun validateInput(title: String, issueType: String, description: String): Boolean {
        var isValid = true
        
        if (title.isEmpty()) {
            binding.tilTitle.error = "Title is required"
            isValid = false
        } else {
            binding.tilTitle.error = null
        }
        
        if (issueType.isEmpty()) {
            binding.tilIssueType.error = "Issue type is required"
            isValid = false
        } else {
            binding.tilIssueType.error = null
        }
        
        if (description.isEmpty()) {
            binding.tilDescription.error = "Description is required"
            isValid = false
        } else {
            binding.tilDescription.error = null
        }
        
        if (selectedAddress.isEmpty()) {
            Toast.makeText(this, "Please select a location", Toast.LENGTH_SHORT).show()
            isValid = false
        }
        
        return isValid
    }
    
    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnSubmit.isEnabled = !show
    }
}
