package com.example.mane_kelsa_android

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mane_kelsa_android.databinding.ActivityRoleSelectionBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RoleSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRoleSelectionBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoleSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLookingForHelp.setOnClickListener {
            startActivity(Intent(this, UserDashboardActivity::class.java))
        }

        binding.btnAmAWorker.setOnClickListener {
            checkWorkerProfile()
        }
    }

    private fun checkWorkerProfile() {
        val uid = auth.currentUser?.uid ?: "user123" // Fallback for testing
        
        db.collection("workers").document(uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // Profile exists, go to Profile Activity
                    startActivity(Intent(this, WorkerProfileActivity::class.java))
                } else {
                    // Profile does not exist, go to Setup Activity
                    startActivity(Intent(this, WorkerProfileSetupActivity::class.java))
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error checking profile: ${e.message}", Toast.LENGTH_SHORT).show()
                // If check fails, allow setup anyway or stay here
                startActivity(Intent(this, WorkerProfileSetupActivity::class.java))
            }
    }
}