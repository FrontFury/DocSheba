package com.example.docsheba.ui.workspace

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.docsheba.core.network.RetrofitClient
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.data.repository.AppointmentRepository
import com.example.docsheba.data.repository.FirebaseRealtimeManager
import com.example.docsheba.databinding.ActivityDoctorDashboardBinding
import com.example.docsheba.ui.adapters.AppointmentAdapter
import com.example.docsheba.ui.auth.SignInActivity
import com.example.docsheba.ui.prescription.CreatePrescriptionActivity
import kotlinx.coroutines.launch

class DoctorDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDoctorDashboardBinding
    private val realtimeManager = FirebaseRealtimeManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDoctorDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
        if (session.getRole() != "doctor") {
            finish()
            return
        }

        val doctorId = session.getUserId().orEmpty()
        val repo = AppointmentRepository(RetrofitClient.getApi(this))
        binding.tvDoctorHeader.text = "Doctor: ${session.getName().orEmpty()}"

        binding.lvDoctorAppointments.layoutManager = LinearLayoutManager(this)

        lifecycleScope.launch {
            try {
                val list = repo.doctorAppointments(doctorId)
                binding.lvDoctorAppointments.adapter = AppointmentAdapter(list, isDoctorView = true) { appt ->
                    lifecycleScope.launch {
                        repo.updateStatus(appt._id.orEmpty(), "done")
                        realtimeManager.updateChamberQueue(doctorId, currentToken = 1)
                        Toast.makeText(this@DoctorDashboardActivity, "Marked Done. Create Prescription", Toast.LENGTH_SHORT).show()
                        startActivity(
                            Intent(this@DoctorDashboardActivity, CreatePrescriptionActivity::class.java)
                                .putExtra("appointment_id", appt._id.orEmpty())
                                .putExtra("patient_id", appt.patientId)
                                .putExtra("doctor_id", doctorId)
                                .putExtra("doctor_name", session.getName().orEmpty())
                        )
                    }
                }
            } catch (_: Exception) {
                Toast.makeText(this@DoctorDashboardActivity, "Failed to load appointments", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnLogout.setOnClickListener {
            session.clearSession()
            startActivity(Intent(this, SignInActivity::class.java))
            finishAffinity()
        }
    }
}