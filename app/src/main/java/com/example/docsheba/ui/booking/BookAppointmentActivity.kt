package com.example.docsheba.ui.booking

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.docsheba.core.network.RetrofitClient
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.data.repository.AppointmentRepository
import com.example.docsheba.databinding.ActivityBookAppointmentBinding
import kotlinx.coroutines.launch

class BookAppointmentActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBookAppointmentBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookAppointmentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
        val doctorId = intent.getStringExtra("doctor_id").orEmpty()
        val doctorName = intent.getStringExtra("doctor_name").orEmpty()
        val dept = intent.getStringExtra("doctor_dept").orEmpty()
        val fee = intent.getStringExtra("chamber_fee").orEmpty()

        binding.tvDoctorInfo.text = "$doctorName ($dept) - ৳$fee"
        binding.tvPatientReadOnly.text = "${session.getName().orEmpty()} | ${session.getEmail().orEmpty()}"

        binding.btnConfirmBooking.setOnClickListener {
            val date = binding.etDate.text?.toString()?.trim().orEmpty()
            val slot = binding.etSlot.text?.toString()?.trim().orEmpty()
            val type = if (binding.rbOnline.isChecked) "Online" else "In-Person"
            val symptoms = binding.etSymptoms.text?.toString()?.trim().orEmpty()

            if (date.isBlank() || slot.isBlank()) {
                Toast.makeText(this, "Date and time slot required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val payload = mapOf(
                "patientId" to session.getUserId().orEmpty(),
                "patientName" to session.getName().orEmpty(),
                "doctorId" to doctorId,
                "doctorName" to doctorName,
                "date" to date,
                "timeSlot" to slot,
                "consultationType" to type,
                "symptoms" to symptoms
            )

            val repo = AppointmentRepository(RetrofitClient.getApi(this))
            lifecycleScope.launch {
                try {
                    repo.bookAppointment(payload)
                    Toast.makeText(this@BookAppointmentActivity, "Appointment booked!", Toast.LENGTH_LONG).show()
                    finish()
                } catch (_: Exception) {
                    Toast.makeText(this@BookAppointmentActivity, "Booking failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}