package com.example.docsheba.ui.workspace

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.docsheba.core.network.RetrofitClient
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.data.repository.AppointmentRepository
import com.example.docsheba.data.repository.PrescriptionRepository
import com.example.docsheba.databinding.ActivityPatientDashboardBinding
import com.example.docsheba.ui.auth.SignInActivity
import com.example.docsheba.ui.prescription.PrescriptionDetailActivity
import com.google.gson.Gson
import kotlinx.coroutines.launch

class PatientDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPatientDashboardBinding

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

        val apptRepo = AppointmentRepository(RetrofitClient.getApi(this))
        val rxRepo = PrescriptionRepository(RetrofitClient.getApi(this))

        lifecycleScope.launch {
            try {
                val appts = apptRepo.patientAppointments(patientId)
                binding.lvAppointments.adapter = ArrayAdapter(
                    this@PatientDashboardActivity,
                    android.R.layout.simple_list_item_1,
                    appts.map { "${it.doctorName ?: it.doctorId} | ${it.date} | ${it.status}" }
                )

                val prescriptions = rxRepo.patientPrescriptions(patientId)
                binding.lvPrescriptions.adapter = ArrayAdapter(
                    this@PatientDashboardActivity,
                    android.R.layout.simple_list_item_1,
                    prescriptions.map { "Rx: ${it.doctorName} (${it.medicines.size} meds)" }
                )
                binding.lvPrescriptions.setOnItemClickListener { _, _, pos, _ ->
                    val json = Gson().toJson(prescriptions[pos])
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
}