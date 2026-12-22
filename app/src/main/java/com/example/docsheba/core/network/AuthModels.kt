package com.example.docsheba.core.network

import com.google.gson.annotations.SerializedName

data class SignInEmailRequest(
    val email: String,
    val password: String
)

data class AuthUserDto(
    @SerializedName(value = "id", alternate = ["_id"])
    val id: String,
    val email: String,
    val name: String,
    val role: String? = "patient"
)

data class AuthSessionResponse(
    @SerializedName(value = "token", alternate = ["sessionToken", "accessToken"])
    val token: String? = null,
    val user: AuthUserDto? = null
)
