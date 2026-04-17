package com.github.labpro22.a17.nimons360.data.remote

import com.github.labpro22.a17.nimons360.data.remote.model.FamilyDetailResponse
import com.github.labpro22.a17.nimons360.data.remote.model.FamilyListResponse
import com.github.labpro22.a17.nimons360.data.remote.model.LoginRequest
import com.github.labpro22.a17.nimons360.data.remote.model.LoginResponse
import com.github.labpro22.a17.nimons360.data.remote.model.UpdateNameRequest
import com.github.labpro22.a17.nimons360.data.remote.model.UserProfileResponse
import com.github.labpro22.a17.nimons360.data.remote.model.CreateFamilyRequest
import com.github.labpro22.a17.nimons360.data.remote.model.JoinFamilyRequest
import com.github.labpro22.a17.nimons360.data.remote.model.LeaveFamilyRequest
import com.github.labpro22.a17.nimons360.data.remote.model.ActionResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("api/me")
    suspend fun getMe(): UserProfileResponse

    @PATCH("api/me")
    suspend fun updateName(
        @Body request: UpdateNameRequest
    ): UserProfileResponse

    /**
     * Daftar family milik user yang sedang login.
     * Mengembalikan detail lengkap termasuk familyCode dan member list.
     */
    @GET("api/me/families")
    suspend fun getMyFamilies(): FamilyListResponse

    /**
     * Returns 5 random families the user has not yet joined (for the Discover section).
     * Member names/emails are redacted by the server.
     */
    @GET("api/families/discover")
    suspend fun discoverFamilies(): FamilyListResponse

    /**
     * Returns all existing families (for the Families tab and Pinned list).
     */
    @GET("api/families")
    suspend fun getAllFamilies(): FamilyListResponse

    /**
     * Returns details for a single family.
     * If isMember=true, response includes familyCode and full member list.
     * If isMember=false, member names/emails are redacted.
     */
    @GET("api/families/{familyId}")
    suspend fun getFamilyDetail(
        @Path("familyId") familyId: Int
    ): FamilyDetailResponse

    @POST("api/families")
    suspend fun createFamily(
        @Header("Authorization") token: String,
        @Body request: CreateFamilyRequest
    ): FamilyDetailResponse

    @POST("api/families/join")
    suspend fun joinFamily(
        @Header("Authorization") token: String,
        @Body request: JoinFamilyRequest
    ): ActionResponse

    @POST("api/families/leave")
    suspend fun leaveFamily(
        @Header("Authorization") token: String,
        @Body request: LeaveFamilyRequest
    ): ActionResponse
}
