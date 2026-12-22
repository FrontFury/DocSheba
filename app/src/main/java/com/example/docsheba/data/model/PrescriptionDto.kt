package com.example.docsheba.data.model

data class PrescriptionDto(
    val _id: String? = null,
    val appointmentId: String,
    val patientId: String,
    val doctorId: String,
    val doctorName: String,
    val medicines: List<String>,
    val instructions: String,
    val followUpNote: String? = null,
    val createdAt: String? = null
)