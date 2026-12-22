package com.example.docsheba.data.repository

import com.example.docsheba.core.network.ApiService
import com.example.docsheba.data.model.DoctorDto

class DoctorRepository(private val api: ApiService) {
    suspend fun fetchDoctors(): List<DoctorDto> = api.getDoctors()
}