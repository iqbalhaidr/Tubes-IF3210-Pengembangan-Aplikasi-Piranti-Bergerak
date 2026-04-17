package com.github.labpro22.a17.nimons360.data.remote.model

import kotlinx.serialization.Serializable

/**
 * Satu member dalam sebuah family.
 * Semua field nullable karena:
 * - GET /api/me/families → ada id & joinedAt
 * - GET /api/families/discover → tidak ada id & joinedAt (nama/email disensor)
 */
@Serializable
data class FamilyMember(
    val id: Int? = null,
    val fullName: String,
    val email: String,
    val joinedAt: String? = null
)

/**
 * Model Family yang digunakan untuk semua endpoint families.
 * Field optional (nullable) karena setiap endpoint mengembalikan data berbeda:
 * - GET /api/me/families → ada familyCode, members lengkap
 * - GET /api/families/discover → tidak ada familyCode, members disensor
 * - GET /api/families/:id → ada isMember
 */
@Serializable
data class Family(
    val id: Int,
    val name: String,
    val iconUrl: String,
    val familyCode: String? = null,
    val isMember: Boolean? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val members: List<FamilyMember> = emptyList()
)

/** Response wrapper untuk list of families */
@Serializable
data class FamilyListResponse(
    val data: List<Family>
)

/** Response wrapper untuk single family detail */
@Serializable
data class FamilyDetailResponse(
    val data: Family
)

/**
 *  Data model for endpoint join family and leave family
 *  - POST /api/family/join -> "joined": boolean
 *  - POST /api/family/leave -> "left": boolean
 */
@Serializable
data class ActionData(
    val joined: Boolean? = null,
    val left: Boolean? = null
)

/** Response wrapper for endpoint join family and leave family */
@Serializable
data class ActionResponse(
    val data: ActionData
)

@Serializable
data class CreateFamilyRequest(
    val name: String,
    val iconUrl: String
)

@Serializable
data class JoinFamilyRequest(
    val familyId: Int,
    val familyCode: String
)

@Serializable
data class LeaveFamilyRequest(
    val familyId: Int
)
