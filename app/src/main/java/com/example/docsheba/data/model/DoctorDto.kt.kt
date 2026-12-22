package com.example.docsheba.data.model

data class DoctorDto(
    val _id: String? = null,
    val doctorID: String? = null,
    val name: String = "",
    val department: String? = null,
    val specialty: String? = null,
    val degrees: String? = null,
    val rating: Double? = null,
    val bmdcReg: String? = null,
    val experience: String? = null,
    val hospital: String? = null,
    val location: String? = null,
    val chamberFee: String? = null,
    val image: String? = null
) {
    val resolvedId: String get() = doctorID ?: _id.orEmpty()
    val resolvedDept: String get() = department ?: specialty.orEmpty()
}