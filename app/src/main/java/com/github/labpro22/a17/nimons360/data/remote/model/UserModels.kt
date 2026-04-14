package com.github.labpro22.a17.nimons360.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: Int,
    val nim: String,
    val email: String,
    val fullName: String
)

@Serializable
data class UserProfileResponse(
    val data: UserProfile
)

@Serializable
data class UpdateNameRequest(
    val fullName: String
)
