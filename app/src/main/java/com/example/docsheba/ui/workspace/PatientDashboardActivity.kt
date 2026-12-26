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
import com.example.docsheba.data.repository.PrescriptionRepository
import com.example.docsheba.databinding.ActivityPatientDashboardBinding
import com.example.docsheba.ui.adapters.AppointmentAdapter
import com.example.docsheba.ui.adapters.PrescriptionAdapter
import com.example.docsheba.ui.auth.SignInActivity
import com.example.docsheba.ui.prescription.PrescriptionDetailActivity
import com.google.firebase.database.ValueEventListener
import com.google.gson.Gson
import kotlinx.coroutines.launch

class PatientDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPatientDashboardBinding
    private val realtimeManager = FirebaseRealtimeManager()
    private val activeStatusListeners = mutableMapOf<String, ValueEventListener>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPatientDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
        if (session.getRole() != "patient") {
            finish()
            return
        }

        val patientId = session.getUserId().orEmpty()
        binding.tvPatientHeader.text = "Patient: ${session.getName().orEmpty()}"

        binding.lvAppointments.layoutManager = LinearLayoutManager(this)
        binding.lvPrescriptions.layoutManager = LinearLayoutManager(this)

        val apptRepo = AppointmentRepository(RetrofitClient.getApi(this))
        val rxRepo = PrescriptionRepository(RetrofitClient.getApi(this))

        lifecycleScope.launch {
            try {
                val appts = apptRepo.patientAppointments(patientId)
                binding.lvAppointments.adapter = AppointmentAdapter(appts, isDoctorView = false)

                // Attach Realtime DB listeners for active appointment status badges
                appts.forEach { appt ->
                    val id = appt._id.orEmpty()
                    if (id.isNotBlank() && !activeStatusListeners.containsKey(id)) {
                        val listener = realtimeManager.listenToAppointmentStatus(id) { _ ->
                            // Live status sync callback
                        }
                        activeStatusListeners[id] = listener
                    }
                }

                val prescriptions = rxRepo.patientPrescriptions(patientId)
                binding.lvPrescriptions.adapter = PrescriptionAdapter(prescriptions) { rx ->
                    val json = Gson().toJson(rx)
                    startActivity(
                        Intent(this@PatientDashboardActivity, PrescriptionDetailActivity::class.java)
                            .putExtra("prescription_json", json)
                    )
                }
            } catch (_: Exception) {
                Toast.makeText(this@PatientDashboardActivity, "Failed to load patient records", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnLogout.setOnClickListener {
            session.clearSession()
            startActivity(Intent(this, SignInActivity::class.java))
            finishAffinity()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Clean up Realtime DB listeners to prevent memory leaks
        activeStatusListeners.forEach { (id, listener) ->
            realtimeManager.removeStatusListener(id, listener)
        }
        activeStatusListeners.clear()
    }
}