package com.example.docsheba.data.model

data class AppointmentDto(
    val _id: String? = null,
    val patientId: String = "",
    val doctorId: String = "",
    val patientName: String? = null,
    val doctorName: String? = null,
    val date: String = "",
    val timeSlot: String = "",
    val consultationType: String = "In-Person",
    val symptoms: String? = null,
    val status: String = "pending"
)