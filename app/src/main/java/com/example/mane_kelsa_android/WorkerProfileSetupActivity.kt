package com.example.mane_kelsa_android

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mane_kelsa_android.databinding.ActivityWorkerProfileSetupBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class WorkerProfileSetupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWorkerProfileSetupBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWorkerProfileSetupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupCategorySpinner()

        binding.btnBack.setOnClickListener {
            onBackPressed()
        }

        binding.btnSaveProfile.setOnClickListener {
            saveProfile()
        }
    }

    private fun setupCategorySpinner() {
        val categories = arrayOf("Cleaner", "Plumber", "Electrician", "Gardener", "Maid", "Carpenter")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
    }

    private fun saveProfile() {
        val name = binding.etName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()
        val location = binding.etLocation.text.toString().trim()
        val experience = binding.etExperience.text.toString().trim()

        if (name.isEmpty() || phone.isEmpty() || location.isEmpty() || experience.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val uid = auth.currentUser?.uid ?: "user123"
        val workerData = hashMapOf(
            "id" to uid,
            "name" to name,
            "phone" to phone,
            "skill" to category,
            "locality" to location,
            "experience" to experience,
            "rate" to 0, // Default or add field if needed
            "isAvailable" to true,
            "rating" to 5.0
        )

        binding.progressBar.visibility = View.VISIBLE
        binding.btnSaveProfile.isEnabled = false

        db.collection("workers").document(uid).set(workerData)
            .addOnSuccessListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Profile Saved Successfully", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, WorkerProfileActivity::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                binding.btnSaveProfile.isEnabled = true
                Toast.makeText(this, "Error saving profile: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}