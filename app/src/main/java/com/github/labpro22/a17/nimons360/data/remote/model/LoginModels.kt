package com.github.labpro22.a17.nimons360.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val data: AuthData
)

@Serializable
data class AuthData(
    val token: String,
    val expiresAt: String,
    val user: UserData
)

@Serializable
data class UserData(
    val id: Int,
    val nim: String,
    val email: String,
    val fullName: String
)