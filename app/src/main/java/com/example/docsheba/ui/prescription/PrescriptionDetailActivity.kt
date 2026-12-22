package com.example.docsheba.ui.prescription

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.docsheba.data.model.PrescriptionDto
import com.example.docsheba.databinding.ActivityPrescriptionDetailBinding
import com.google.gson.Gson

class PrescriptionDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPrescriptionDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPrescriptionDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val json = intent.getStringExtra("prescription_json")
        val rx = Gson().fromJson(json, PrescriptionDto::class.java)

        val summary = buildString {
            appendLine("Doctor: ${rx?.doctorName.orEmpty()}")
            appendLine("Medicines:")
            rx?.medicines?.forEach { appendLine("• $it") }
            appendLine()
            appendLine("Instructions: ${rx?.instructions.orEmpty()}")
            if (!rx?.followUpNote.isNullOrBlank()) {
                appendLine("Follow-up: ${rx?.followUpNote}")
            }
        }

        binding.tvPrescriptionBody.text = summary
        binding.btnShare.setOnClickListener {
            startActivity(
                Intent.createChooser(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, summary)
                    },
                    "Share Prescription"
                )
            )
        }
    }
}