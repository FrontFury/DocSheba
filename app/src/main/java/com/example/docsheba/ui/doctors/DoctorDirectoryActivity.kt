package com.example.docsheba.ui.doctors

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.docsheba.core.network.RetrofitClient
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.data.repository.DoctorRepository
import com.example.docsheba.databinding.ActivityDoctorDirectoryBinding
import com.example.docsheba.ui.auth.SignInActivity
import com.example.docsheba.ui.booking.BookAppointmentActivity
import kotlinx.coroutines.launch

class DoctorDirectoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDoctorDirectoryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDoctorDirectoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repo = DoctorRepository(RetrofitClient.getApi(this))
        val session = SessionManager(this)

        lifecycleScope.launch {
            try {
                val doctors = repo.fetchDoctors()
                val items = doctors.map { "${it.name} • ${it.resolvedDept} • ৳${it.chamberFee ?: "N/A"}" }
                binding.lvDirectory.adapter = ArrayAdapter(this@DoctorDirectoryActivity, android.R.layout.simple_list_item_1, items)
                binding.lvDirectory.setOnItemClickListener { _, _, pos, _ ->
                    val doc = doctors[pos]
                    val bookingIntent = Intent(this@DoctorDirectoryActivity, BookAppointmentActivity::class.java)
                        .putExtra("doctor_id", doc.resolvedId)
                        .putExtra("doctor_name", doc.name)
                        .putExtra("doctor_dept", doc.resolvedDept)
                        .putExtra("chamber_fee", doc.chamberFee ?: "0")

                    if (session.isLoggedIn()) {
                        startActivity(bookingIntent)
                    } else {
                        startActivity(
                            Intent(this@DoctorDirectoryActivity, SignInActivity::class.java)
                                .putExtra("callbackUrl", "/book-appointment?doctor=${doc.resolvedId}")
                        )
                    }
                }
            } catch (_: Exception) {
                Toast.makeText(this@DoctorDirectoryActivity, "Unable to fetch doctors", Toast.LENGTH_SHORT).show()
            }
        }
    }
}