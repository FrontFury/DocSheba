package com.example.docsheba.data.repository

import com.example.docsheba.core.network.ApiService
import com.example.docsheba.data.model.PrescriptionDto

class PrescriptionRepository(private val api: ApiService) {
    suspend fun createPrescription(dto: PrescriptionDto): PrescriptionDto =
        api.createPrescription(dto)
    suspend fun patientPrescriptions(patientId: String): List<PrescriptionDto> =
        api.getPatientPrescriptions(patientId)
}