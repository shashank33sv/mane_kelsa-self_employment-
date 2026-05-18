package com.example.mane_kelsa_android

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mane_kelsa_android.databinding.ActivityWorkerProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class WorkerProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWorkerProfileBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWorkerProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadProfile()

        binding.btnBack.setOnClickListener {
            onBackPressed()
        }

        binding.btnEditProfile.setOnClickListener {
            startActivity(Intent(this, WorkerProfileSetupActivity::class.java))
        }
    }

    private fun loadProfile() {
        val uid = auth.currentUser?.uid ?: "user123"
        db.collection("workers").document(uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val name = document.getString("name")
                    val skill = document.getString("skill")
                    val phone = document.getString("phone")
                    val locality = document.getString("locality")
                    val experience = document.getString("experience")

                    binding.tvName.text = name
                    binding.tvCategory.text = skill
                    binding.tvPhone.text = "Phone: $phone"
                    binding.tvLocation.text = "Location: $locality"
                    binding.tvExperience.text = "Experience: $experience Years"
                } else {
                    Toast.makeText(this, "Profile not found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error loading profile: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}