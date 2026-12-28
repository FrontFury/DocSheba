package com.example.docsheba.core.network

import com.example.docsheba.data.model.AppointmentDto
import com.example.docsheba.data.model.DoctorDto
import com.example.docsheba.data.model.PrescriptionDto
import com.example.docsheba.data.model.UserRoleDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("api/auth/sign-in/email")
    suspend fun signInEmail(@Body body: SignInEmailRequest): AuthSessionResponse

    @GET("api/auth/get-session")
    suspend fun getSession(@Header("Authorization") bearerToken: String? = null): AuthSessionResponse?

    @GET("api/doctors")
    suspend fun getDoctors(): List<DoctorDto>

    @POST("appointments")
    suspend fun createAppointment(@Body body: Map<String, @JvmSuppressWildcards Any>): Map<String, Any>

    @GET("api/patient/my-appointments")
    suspend fun getPatientAppointments(@Query("patientID") patientId: String): List<AppointmentDto>

    @GET("api/doctor/all-appointments")
    suspend fun getDoctorAppointments(@Query("doctorID") doctorId: String): List<AppointmentDto>

    @PATCH("appointments/{id}/status")
    suspend fun updateAppointmentStatus(
        @Path("id") id: String,
        @Body body: Map<String, String>
    ): Map<String, Any>

    @GET("user")
    suspend fun getUsers(): List<UserRoleDto>

    @POST("user")
    suspend fun createUser(@Body body: Map<String, String>): Map<String, Any>

    @PATCH("user/{id}/role")
    suspend fun updateUserRole(
        @Path("id") id: String,
        @Body body: Map<String, String>
    ): Map<String, Any>

    // Server-এ যুক্ত করতে হবে:
    @POST("api/prescriptions")
    suspend fun createPrescription(@Body body: PrescriptionDto): PrescriptionDto

    @GET("api/patient/my-prescriptions")
    suspend fun getPatientPrescriptions(@Query("patientID") patientId: String): List<PrescriptionDto>
}