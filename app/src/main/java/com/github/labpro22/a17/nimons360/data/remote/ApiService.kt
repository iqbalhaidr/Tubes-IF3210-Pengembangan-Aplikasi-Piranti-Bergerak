package com.github.labpro22.a17.nimons360.data.remote

import com.github.labpro22.a17.nimons360.data.remote.model.FamilyDetailResponse
import com.github.labpro22.a17.nimons360.data.remote.model.FamilyListResponse
import com.github.labpro22.a17.nimons360.data.remote.model.LoginRequest
import com.github.labpro22.a17.nimons360.data.remote.model.LoginResponse
import com.github.labpro22.a17.nimons360.data.remote.model.CreateFamilyRequest
import com.github.labpro22.a17.nimons360.data.remote.model.JoinFamilyRequest
import com.github.labpro22.a17.nimons360.data.remote.model.LeaveFamilyRequest
import com.github.labpro22.a17.nimons360.data.remote.model.ActionResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    // ── Auth ─────────────────────────────────────────────────────────────────

    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    // ── Families ──────────────────────────────────────────────────────────────

    /**
     * Daftar family milik user yang sedang login.
     * Mengembalikan detail lengkap termasuk familyCode dan member list.
     * @param token format: "Bearer <jwt>"
     */
    @GET("api/me/families")
    suspend fun getMyFamilies(
        @Header("Authorization") token: String
    ): FamilyListResponse

    /**
     * 5 family acak yang belum diikuti user (untuk bagian Discover).
     * Member name/email disensor oleh server.
     */
    @GET("api/families/discover")
    suspend fun discoverFamilies(
        @Header("Authorization") token: String
    ): FamilyListResponse

    /**
     * Semua family yang ada (untuk halaman Families + Pinned).
     */
    @GET("api/families")
    suspend fun getAllFamilies(
        @Header("Authorization") token: String
    ): FamilyListResponse

    /**
     * Detail satu family. Jika isMember=true, response menyertakan familyCode dan member lengkap.
     * Jika isMember=false, member name/email disensor.
     */
    @GET("api/families/{familyId}")
    suspend fun getFamilyDetail(
        @Header("Authorization") token: String,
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
