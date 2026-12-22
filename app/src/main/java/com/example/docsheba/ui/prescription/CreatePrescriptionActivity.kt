package com.example.docsheba.ui.prescription

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.docsheba.core.network.RetrofitClient
import com.example.docsheba.data.model.PrescriptionDto
import com.example.docsheba.data.repository.PrescriptionRepository
import com.example.docsheba.databinding.ActivityCreatePrescriptionBinding
import kotlinx.coroutines.launch

class CreatePrescriptionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCreatePrescriptionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreatePrescriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val appointmentId = intent.getStringExtra("appointment_id").orEmpty()
        val patientId = intent.getStringExtra("patient_id").orEmpty()
        val doctorId = intent.getStringExtra("doctor_id").orEmpty()
        val doctorName = intent.getStringExtra("doctor_name").orEmpty()

        binding.btnSavePrescription.setOnClickListener {
            val meds = binding.etMedicines.text?.toString()
                ?.split("\n", ",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                .orEmpty()
            val instructions = binding.etInstructions.text?.toString()?.trim().orEmpty()
            val followUp = binding.etFollowUp.text?.toString()?.trim().orEmpty()

            if (meds.isEmpty() || instructions.isBlank()) {
                Toast.makeText(this, "Medicines and instructions required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val dto = PrescriptionDto(
                appointmentId = appointmentId,
                patientId = patientId,
                doctorId = doctorId,
                doctorName = doctorName,
                medicines = meds,
                instructions = instructions,
                followUpNote = followUp.ifBlank { null }
            )

            val repo = PrescriptionRepository(RetrofitClient.getApi(this))
            lifecycleScope.launch {
                try {
                    repo.createPrescription(dto)
                    Toast.makeText(this@CreatePrescriptionActivity, "Prescription saved!", Toast.LENGTH_LONG).show()
                    finish()
                } catch (_: Exception) {
                    Toast.makeText(this@CreatePrescriptionActivity, "Failed to save prescription", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}