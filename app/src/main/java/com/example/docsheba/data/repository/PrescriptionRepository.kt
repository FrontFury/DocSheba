package com.example.docsheba.data.repository

import com.example.docsheba.core.network.ApiService
import com.example.docsheba.data.model.PrescriptionDto

class PrescriptionRepository(private val api: ApiService) {
    private val firestoreRepo = FirestoreRepository()
    private val realtimeManager = FirebaseRealtimeManager()

    suspend fun createPrescription(dto: PrescriptionDto): PrescriptionDto {
        val rxId = try {
            val id = firestoreRepo.savePrescription(dto)
            realtimeManager.sendInAppNotification(
                userId = dto.patientId,
                title = "New Prescription Issued",
                message = "Dr. ${dto.doctorName} issued a new digital prescription for you."
            )
            id
        } catch (_: Exception) {
            ""
        }

        return try {
            api.createPrescription(dto)
        } catch (_: Exception) {
            dto.copy(_id = rxId.ifBlank { dto._id })
        }
    }

    suspend fun patientPrescriptions(patientId: String): List<PrescriptionDto> {
        val firestoreList = try {
            firestoreRepo.getPatientPrescriptions(patientId)
        } catch (_: Exception) {
            emptyList()
        }

        if (firestoreList.isNotEmpty()) return firestoreList

        return try {
            api.getPatientPrescriptions(patientId)
        } catch (_: Exception) {
            emptyList()
        }
    }
}