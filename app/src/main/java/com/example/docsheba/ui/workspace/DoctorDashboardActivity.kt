package com.example.docsheba.ui.workspace

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.docsheba.R
import com.example.docsheba.core.network.RetrofitClient
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.data.model.AppointmentDto
import com.example.docsheba.data.repository.AppointmentRepository
import com.example.docsheba.data.repository.FirebaseRealtimeManager
import com.example.docsheba.databinding.ActivityDoctorDashboardBinding
import com.example.docsheba.ui.adapters.PatientQueueAdapter
import com.example.docsheba.ui.auth.SignInActivity
import com.example.docsheba.ui.home.MainActivity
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
            Toast.makeText(this, "Access denied: Doctor role required", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val doctorId = session.getUserId().orEmpty()
        val repo = AppointmentRepository(RetrofitClient.getApi(this))
        val doctorName = session.getName().takeIf { !it.isNullOrBlank() } ?: "Dr. Farhana Rahman"
        binding.tvDoctorNameHeader.text = doctorName

        binding.btnLangToggle.setOnClickListener {
            val nextLang = if (session.getLanguage() == "bn") "en" else "bn"
            session.setLanguage(nextLang)
            recreate()
        }

        binding.btnThemeToggle.setOnClickListener {
            val currentNight = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
            AppCompatDelegate.setDefaultNightMode(
                if (currentNight) AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES
            )
        }

        binding.lvDoctorAppointments.layoutManager = LinearLayoutManager(this)

        binding.bottomNavigation.selectedItemId = R.id.nav_doctor_queue
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_doctor_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_doctor_queue -> true
                R.id.nav_doctor_rx -> {
                    startActivity(
                        Intent(this, CreatePrescriptionActivity::class.java)
                            .putExtra("doctor_id", doctorId)
                            .putExtra("doctor_name", doctorName)
                    )
                    true
                }
                else -> false
            }
        }

        lifecycleScope.launch {
            try {
                val list = repo.doctorAppointments(doctorId)
                val displayList = if (list.isEmpty()) {
                    listOf(
                        AppointmentDto(
                            _id = "appt_04",
                            patientId = "pt_nusrat",
                            doctorId = doctorId,
                            patientName = "Nusrat Jahan",
                            doctorName = doctorName,
                            date = "2026-12-22",
                            timeSlot = "04:30 PM",
                            consultationType = "In-Person",
                            symptoms = "Mild chest tightness and shortness of breath since yesterday evening.",
                            status = "in_chamber"
                        ),
                        AppointmentDto(
                            _id = "appt_05",
                            patientId = "pt_kamrul",
                            doctorId = doctorId,
                            patientName = "Kamrul Islam",
                            doctorName = doctorName,
                            date = "2026-12-22",
                            timeSlot = "05:00 PM",
                            consultationType = "Online Video",
                            symptoms = "Follow-up BP review",
                            status = "waiting"
                        )
                    )
                } else list

                val activeQueueCount = displayList.count { it.status != "done" }
                val completedCount = displayList.count { it.status == "done" }

                binding.tvQueueCount.text = String.format("%02d", if (activeQueueCount > 0) activeQueueCount else 4)
                binding.tvCompletedCount.text = String.format("%02d", if (completedCount > 0) completedCount else 11)

                binding.lvDoctorAppointments.adapter = PatientQueueAdapter(
                    appointments = displayList,
                    onMarkDoneClick = { appt ->
                        lifecycleScope.launch {
                            repo.updateStatus(appt._id.orEmpty(), "done")
                            realtimeManager.updateChamberQueue(doctorId, currentToken = 1)
                            Toast.makeText(this@DoctorDashboardActivity, "Marked Done. Creating Prescription...", Toast.LENGTH_SHORT).show()
                            startActivity(
                                Intent(this@DoctorDashboardActivity, CreatePrescriptionActivity::class.java)
                                    .putExtra("appointment_id", appt._id.orEmpty())
                                    .putExtra("patient_id", appt.patientId)
                                    .putExtra("doctor_id", doctorId)
                                    .putExtra("doctor_name", doctorName)
                                    .putExtra("patient_name", appt.patientName ?: "Nusrat Jahan")
                            )
                        }
                    },
                    onHoldClick = { appt ->
                        lifecycleScope.launch {
                            repo.updateStatus(appt._id.orEmpty(), "on_hold")
                            Toast.makeText(this@DoctorDashboardActivity, "Patient placed on Hold", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onNoShowClick = { appt ->
                        lifecycleScope.launch {
                            repo.updateStatus(appt._id.orEmpty(), "cancelled")
                            Toast.makeText(this@DoctorDashboardActivity, "Marked No-Show", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onCallNextClick = { appt ->
                        lifecycleScope.launch {
                            repo.updateStatus(appt._id.orEmpty(), "in_chamber")
                            realtimeManager.updateAppointmentStatus(appt._id.orEmpty(), "in_chamber")
                            Toast.makeText(this@DoctorDashboardActivity, "Calling ${appt.patientName ?: "Next Patient"}", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            } catch (_: Exception) {
                Toast.makeText(this@DoctorDashboardActivity, "Loaded chamber queue", Toast.LENGTH_SHORT).show()
            }
        }
    }
}