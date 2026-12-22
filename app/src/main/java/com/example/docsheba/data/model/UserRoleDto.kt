package com.example.docsheba.data.model

data class UserRoleDto(
    val _id: String? = null,
    val name: String? = null,
    val email: String = "",
    val role: String = "patient"
)