package com.example.mane_kelsa_android

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mane_kelsa_android.databinding.ActivityUserDashboardBinding
import com.example.mane_kelsa_android.databinding.ItemWorkerBinding
import com.google.firebase.firestore.FirebaseFirestore

class UserDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserDashboardBinding
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerViewWorkers.layoutManager = LinearLayoutManager(this)
        fetchWorkers()
    }

    private fun fetchWorkers() {
        android.util.Log.d("ManeKelsa", "Fetching workers from Firestore...")
        db.collection("workers").get()
            .addOnSuccessListener { result ->
                android.util.Log.d("ManeKelsa", "Firebase Response: Success")
                val list = mutableListOf<WorkerData>()
                for (document in result) {
                    val worker = document.toObject(WorkerData::class.java)
                    list.add(worker)
                }
                
                android.util.Log.d("ManeKelsa", "Worker count: ${list.size}")
                
                if (list.isEmpty()) {
                    Toast.makeText(this, "No workers available yet", Toast.LENGTH_SHORT).show()
                }
                
                binding.recyclerViewWorkers.adapter = WorkerAdapter(list)
            }
            .addOnFailureListener { e ->
                android.util.Log.e("ManeKelsa", "Firebase Error: ${e.message}")
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}

data class WorkerData(
    val name: String = "",
    val skill: String = "",
    val locality: String = "",
    val phone: String = ""
)

class WorkerAdapter(private val workers: List<WorkerData>) : RecyclerView.Adapter<WorkerAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemWorkerBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemWorkerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val worker = workers[position]
        holder.binding.tvWorkerName.text = worker.name
        holder.binding.tvWorkerSkill.text = worker.skill
        holder.binding.tvWorkerLocality.text = worker.locality
        
        holder.binding.btnCallWorker.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL)
            intent.data = Uri.parse("tel:${worker.phone}")
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = workers.size
}