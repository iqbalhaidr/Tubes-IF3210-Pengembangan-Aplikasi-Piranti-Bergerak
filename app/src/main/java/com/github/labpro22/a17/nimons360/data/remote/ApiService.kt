package com.github.labpro22.a17.nimons360.data.remote

import com.github.labpro22.a17.nimons360.data.remote.model.FamilyDetailResponse
import com.github.labpro22.a17.nimons360.data.remote.model.FamilyListResponse
import com.github.labpro22.a17.nimons360.data.remote.model.LoginRequest
import com.github.labpro22.a17.nimons360.data.remote.model.LoginResponse
import com.github.labpro22.a17.nimons360.data.remote.model.UpdateNameRequest
import com.github.labpro22.a17.nimons360.data.remote.model.UserProfileResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("api/me")
    suspend fun getMe(
        @Header("Authorization") token: String
    ): UserProfileResponse

    @PATCH("api/me")
    suspend fun updateName(
        @Header("Authorization") token: String,
        @Body request: UpdateNameRequest
    ): UserProfileResponse

    /**
     * Returns all families the currently logged-in user belongs to.
     * Response includes full details: familyCode and complete member list.
     * @param token format: "Bearer <jwt>"
     */
    @GET("api/me/families")
    suspend fun getMyFamilies(
        @Header("Authorization") token: String
    ): FamilyListResponse

    /**
     * Returns 5 random families the user has not yet joined (for the Discover section).
     * Member names/emails are redacted by the server.
     */
    @GET("api/families/discover")
    suspend fun discoverFamilies(
        @Header("Authorization") token: String
    ): FamilyListResponse

    /**
     * Returns all existing families (for the Families tab and Pinned list).
     */
    @GET("api/families")
    suspend fun getAllFamilies(
        @Header("Authorization") token: String
    ): FamilyListResponse

    /**
     * Returns details for a single family.
     * If isMember=true, response includes familyCode and full member list.
     * If isMember=false, member names/emails are redacted.
     */
    @GET("api/families/{familyId}")
    suspend fun getFamilyDetail(
        @Header("Authorization") token: String,
        @Path("familyId") familyId: Int
    ): FamilyDetailResponse
}
