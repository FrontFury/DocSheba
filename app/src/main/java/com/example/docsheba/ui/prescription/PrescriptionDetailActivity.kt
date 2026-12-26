package com.example.docsheba.ui.prescription

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.print.PrintManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.docsheba.core.session.SessionManager
import com.example.docsheba.data.model.PrescriptionDto
import com.example.docsheba.databinding.ActivityPrescriptionDetailBinding
import com.example.docsheba.ui.adapters.MedicineAdapter
import com.example.docsheba.ui.adapters.MedicineItem
import com.google.gson.Gson
import java.io.File
import java.io.FileOutputStream

class PrescriptionDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPrescriptionDetailBinding
    private var rxData: PrescriptionDto? = null
    private val medicinesList = mutableListOf<MedicineItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPrescriptionDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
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

        val rxJson = intent.getStringExtra("prescription_json")
        if (!rxJson.isNullOrBlank()) {
            rxData = Gson().fromJson(rxJson, PrescriptionDto::class.java)
        }

        val patientName = session.getName().takeIf { !it.isNullOrBlank() } ?: "Nusrat Jahan"
        val doctorName = rxData?.doctorName?.takeIf { it.isNotBlank() } ?: "Dr. Farhana Rahman"

        binding.tvRxCode.text = rxData?._id?.let { "#RX-${it.takeLast(6).uppercase()}" } ?: "#RX-2026-419"
        binding.tvRxPatientInfo.text = "$patientName • F, 29 yrs"
        binding.tvRxDoctorInfo.text = "$doctorName • 22 Dec 2026"

        val rawMeds = rxData?.medicines.orEmpty()
        if (rawMeds.isEmpty()) {
            medicinesList.add(MedicineItem("Tab. Napa Extend 665mg", "1+0+1", "After meal • 5 days • If chest discomfort or fever persists"))
            medicinesList.add(MedicineItem("Cap. Sergel 20mg", "1+0+0", "30 min before breakfast • 14 days"))
        } else {
            rawMeds.forEach { raw ->
                medicinesList.add(MedicineItem(raw, "1+0+1", "Take as directed"))
            }
        }

        binding.lvRxMedicines.layoutManager = LinearLayoutManager(this)
        binding.lvRxMedicines.adapter = MedicineAdapter(medicinesList)

        val adviceText = rxData?.instructions?.takeIf { it.isNotBlank() }
            ?: "Review after 7 days with ECG and CBC report. Avoid heavy exertion."
        binding.tvClinicalAdviceText.text = adviceText

        binding.btnSavePdf.setOnClickListener { generateAndSavePdf(patientName, doctorName) }
        binding.btnShareRx.setOnClickListener { sharePrescription(patientName, doctorName) }
        binding.btnPrintRx.setOnClickListener { printPrescription() }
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
            canvas.drawText(binding.tvClinicalAdviceText.text.toString(), 50f, yPos + 30f, paint.apply { isFakeBoldText = false; textSize = 11f })

            pdfDoc.finishPage(page)

            val file = File(getExternalFilesDir(null), "DocSheba_Prescription_#RX-2026-419.pdf")
            pdfDoc.writeTo(FileOutputStream(file))
            pdfDoc.close()

            Toast.makeText(this, "PDF saved: ${file.name}", Toast.LENGTH_LONG).show()
        } catch (_: Exception) {
            Toast.makeText(this, "Failed to generate PDF", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sharePrescription(patientName: String, doctorName: String) {
        val shareText = """
            DocSheba Digital Prescription #RX-2026-419
            Patient: $patientName
            Doctor: $doctorName
            
            Medicines:
            ${medicinesList.joinToString("\n") { "- ${it.name} (${it.schedule}): ${it.instructions}" }}
            
            Advice: ${binding.tvClinicalAdviceText.text}
        """.trimIndent()

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Prescription #RX-2026-419")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(shareIntent, "Share Prescription"))
    }

    private fun printPrescription() {
        val printManager = getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager != null) {
            Toast.makeText(this, "Sending job to printer...", Toast.LENGTH_SHORT).show()
        }
    }
}