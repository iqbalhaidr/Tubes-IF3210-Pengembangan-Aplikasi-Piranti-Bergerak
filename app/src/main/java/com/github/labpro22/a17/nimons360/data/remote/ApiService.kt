package com.github.labpro22.a17.nimons360.data.remote

import com.github.labpro22.a17.nimons360.data.remote.model.FamilyDetailResponse
import com.github.labpro22.a17.nimons360.data.remote.model.FamilyListResponse
import com.github.labpro22.a17.nimons360.data.remote.model.LoginRequest
import com.github.labpro22.a17.nimons360.data.remote.model.LoginResponse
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
     */
    @GET("api/me/families")
    suspend fun getMyFamilies(): FamilyListResponse

    /**
     * 5 family acak yang belum diikuti user (untuk bagian Discover).
     * Member name/email disensor oleh server.
     */
    @GET("api/families/discover")
    suspend fun discoverFamilies(): FamilyListResponse

    /**
     * Semua family yang ada (untuk halaman Families + Pinned).
     */
    @GET("api/families")
    suspend fun getAllFamilies(): FamilyListResponse

    /**
     * Detail satu family. Jika isMember=true, response menyertakan familyCode dan member lengkap.
     * Jika isMember=false, member name/email disensor.
     */
    @GET("api/families/{familyId}")
    suspend fun getFamilyDetail(
        @Path("familyId") familyId: Int
    ): FamilyDetailResponse
}
