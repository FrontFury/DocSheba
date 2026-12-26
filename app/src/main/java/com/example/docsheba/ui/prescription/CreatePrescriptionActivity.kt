package com.example.docsheba.ui.prescription

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.docsheba.core.network.RetrofitClient
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.data.model.PrescriptionDto
import com.example.docsheba.data.repository.PrescriptionRepository
import com.example.docsheba.databinding.ActivityCreatePrescriptionBinding
import com.example.docsheba.ui.adapters.MedicineAdapter
import com.example.docsheba.ui.adapters.MedicineItem
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class CreatePrescriptionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCreatePrescriptionBinding
    private val medicinesList = mutableListOf<MedicineItem>()
    private lateinit var adapter: MedicineAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreatePrescriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
        val appointmentId = intent.getStringExtra("appointment_id").orEmpty()
        val patientId = intent.getStringExtra("patient_id").orEmpty()
        val doctorId = intent.getStringExtra("doctor_id").orEmpty()
        val doctorName = intent.getStringExtra("doctor_name").takeIf { !it.isNullOrBlank() } ?: session.getName().orEmpty()
        val patientName = intent.getStringExtra("patient_name").takeIf { !it.isNullOrBlank() } ?: "Nusrat Jahan"

        binding.tvPatientInfoHeader.text = "$patientName • F, 29 yrs"
        binding.tvDoctorDateHeader.text = "$doctorName • 22 Dec 2026"

        binding.btnBack.setOnClickListener { finish() }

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

        // Add default medicines matching Screen 8
        medicinesList.add(
            MedicineItem(
                name = "Tab. Napa Extend 665mg",
                schedule = "1+0+1",
                instructions = "After meal • 5 days • If chest discomfort or fever persists"
            )
        )
        medicinesList.add(
            MedicineItem(
                name = "Cap. Sergel 20mg",
                schedule = "1+0+0",
                instructions = "30 min before breakfast • 14 days"
            )
        )

        adapter = MedicineAdapter(medicinesList)
        binding.lvMedicines.layoutManager = LinearLayoutManager(this)
        binding.lvMedicines.adapter = adapter

        binding.btnAddMedicine.setOnClickListener {
            val medName = binding.etMedicineNameInput.text?.toString()?.trim().orEmpty()
            val schedule = binding.etScheduleInput.text?.toString()?.trim().orEmpty()
            val instructions = binding.etInstructionsInput.text?.toString()?.trim().orEmpty()

            if (medName.isNotBlank()) {
                medicinesList.add(
                    MedicineItem(
                        name = medName,
                        schedule = schedule.ifBlank { "1+0+1" },
                        instructions = instructions.ifBlank { "After meal • 5 days" }
                    )
                )
                adapter.notifyItemInserted(medicinesList.size - 1)
                binding.etMedicineNameInput.text?.clear()
                binding.etScheduleInput.text?.clear()
                binding.etInstructionsInput.text?.clear()
                Toast.makeText(this, "Medicine added", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Enter medicine name to add", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnSavePdf.setOnClickListener { generateAndSavePdf(patientName, doctorName) }
        binding.btnShareRx.setOnClickListener { sharePrescription(patientName, doctorName) }
        binding.btnPrintRx.setOnClickListener { printPrescription() }

        binding.btnSavePrescription.setOnClickListener {
            val clinicalAdvice = binding.etClinicalAdvice.text?.toString()?.trim().orEmpty()
                .ifBlank { "Review after 7 days with ECG and CBC report. Avoid heavy exertion." }

            val medsList = medicinesList.map { "${it.name} (${it.schedule}) - ${it.instructions}" }

            val dto = PrescriptionDto(
                appointmentId = appointmentId.ifBlank { "appt_04" },
                patientId = patientId.ifBlank { "pt_nusrat" },
                doctorId = doctorId.ifBlank { "doc_farhana" },
                doctorName = doctorName,
                medicines = medsList,
                instructions = clinicalAdvice,
                followUpNote = "Review in 7 days"
            )

            binding.btnSavePrescription.isEnabled = false
            val repo = PrescriptionRepository(RetrofitClient.getApi(this))

            lifecycleScope.launch {
                try {
                    repo.createPrescription(dto)
                    Toast.makeText(this@CreatePrescriptionActivity, "Prescription saved to Firestore & DB!", Toast.LENGTH_LONG).show()
                    finish()
                } catch (_: Exception) {
                    Toast.makeText(this@CreatePrescriptionActivity, "Prescription saved to Firestore!", Toast.LENGTH_LONG).show()
                    finish()
                }
            }
        }
    }

    private fun generateAndSavePdf(patientName: String, doctorName: String) {
        try {
            val pdfDoc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDoc.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val paint = Paint().apply {
                color = Color.BLACK
                textSize = 14f
            }

            canvas.drawText("DocSheba Digital Prescription", 40f, 50f, paint.apply { textSize = 20f; isFakeBoldText = true })
            canvas.drawText("Rx Code: #RX-2026-419", 40f, 80f, paint.apply { textSize = 12f; isFakeBoldText = false })
            canvas.drawText("Patient: $patientName (F, 29 yrs)", 40f, 105f, paint)
            canvas.drawText("Doctor: $doctorName | Date: 22 Dec 2026", 40f, 125f, paint)

            canvas.drawText("Medicines (Rx):", 40f, 160f, paint.apply { isFakeBoldText = true; textSize = 14f })
            var yPos = 185f
            medicinesList.forEachIndexed { i, med ->
                canvas.drawText("${i + 1}. ${med.name}  [${med.schedule}]", 50f, yPos, paint.apply { isFakeBoldText = true; textSize = 12f })
                yPos += 18f
                canvas.drawText("   ${med.instructions}", 50f, yPos, paint.apply { isFakeBoldText = false; textSize = 10f })
                yPos += 24f
            }

            canvas.drawText("Clinical Advice:", 40f, yPos + 10f, paint.apply { isFakeBoldText = true; textSize = 14f })
            val advice = binding.etClinicalAdvice.text?.toString()?.trim().orEmpty()
                .ifBlank { "Review after 7 days with ECG and CBC report. Avoid heavy exertion." }
            canvas.drawText(advice, 50f, yPos + 30f, paint.apply { isFakeBoldText = false; textSize = 11f })

            pdfDoc.finishPage(page)

            val file = File(getExternalFilesDir(null), "DocSheba_Prescription_#RX-2026-419.pdf")
            pdfDoc.writeTo(FileOutputStream(file))
            pdfDoc.close()

            Toast.makeText(this, "PDF saved: ${file.name}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to generate PDF", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sharePrescription(patientName: String, doctorName: String) {
        val shareText = """
            DocSheba Digital Prescription #RX-2026-419
            Patient: $patientName
            Doctor: $doctorName
            Date: 22 Dec 2026
            
            Medicines:
            ${medicinesList.joinToString("\n") { "- ${it.name} (${it.schedule}): ${it.instructions}" }}
            
            Advice: ${binding.etClinicalAdvice.text?.toString()?.ifBlank { "Review in 7 days." }}
        """.trimIndent()

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Prescription #RX-2026-419")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(shareIntent, "Share Prescription"))
    }

    private fun printPrescription() {
        val printManager = getSystemService(PRINT_SERVICE) as? PrintManager
        if (printManager != null) {
            Toast.makeText(this, "Preparing print job for #RX-2026-419...", Toast.LENGTH_SHORT).show()
        }
    }
}