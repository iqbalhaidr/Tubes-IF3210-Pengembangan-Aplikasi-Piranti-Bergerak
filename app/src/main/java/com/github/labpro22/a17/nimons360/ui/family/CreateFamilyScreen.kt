package com.github.labpro22.a17.nimons360.ui.family

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidViewBinding
import androidx.navigation.NavController
import com.github.labpro22.a17.nimons360.data.auth.TokenManager
import com.github.labpro22.a17.nimons360.data.remote.RetrofitClient
import com.github.labpro22.a17.nimons360.data.remote.model.CreateFamilyRequest
import com.github.labpro22.a17.nimons360.data.remote.model.ErrorResponse
import com.github.labpro22.a17.nimons360.databinding.FragmentCreateFamilyBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import coil.load

@Composable
fun CreateFamilyScreen(navController: NavController, tokenManager: TokenManager) {
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var selectedIconUrl by remember { mutableStateOf<String?>(null) }

    // Daftar 8 URL Icon mutlak sesuai spesifikasi
    val iconUrls = listOf(
        "https://mad.labpro.hmif.dev/assets/family_icon_1.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_2.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_3.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_4.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_5.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_6.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_7.png",
        "https://mad.labpro.hmif.dev/assets/family_icon_8.png"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Membungkus file fragment_create_family.xml
        AndroidViewBinding(FragmentCreateFamilyBinding::inflate) {

            // 1. Pasang Adapter ke Grid RecyclerView
            val adapter = FamilyIconAdapter(iconUrls) { clickedUrl ->
                selectedIconUrl = clickedUrl // Simpan URL ikon yang dipilih pengguna

                // Perintahkan imageView preview untuk memuat gambar yang baru diklik
                ivSelectedIconPreview.load(clickedUrl) {
                    crossfade(true)
                }
            }
            rvIcons.adapter = adapter

            // Matikan input jika sedang loading
            etFamilyName.isEnabled = !isLoading
            btnCreate.isEnabled = !isLoading

            // 2. Logika Tombol Cancel
            btnCancel.setOnClickListener {
                navController.popBackStack() // Kembali ke layar sebelumnya
            }

            // 3. Logika Tombol Create
            btnCreate.setOnClickListener { view ->
                val context = view.context
                val familyName = etFamilyName.text.toString().trim()

                // Validasi Lokal
                if (familyName.isEmpty()) {
                    tilFamilyName.error = "Family name cannot be empty"
                    return@setOnClickListener
                } else {
                    tilFamilyName.error = null
                }

                if (selectedIconUrl == null) {
                    Toast.makeText(context, "Please choose an icon", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Mulai proses pengiriman ke server
                isLoading = true

                scope.launch {
                    try {
                        // Ambil token JWT dari memori lokal dengan aman
                        val token = tokenManager.tokenFlow.first()
                        val bearerToken = "Bearer $token"

                        // Siapkan payload request
                        val request = CreateFamilyRequest(familyName, selectedIconUrl!!)

                        // Tembak API
                        val response = RetrofitClient.instance.createFamily(bearerToken, request)

                        Toast.makeText(context, "Family Created!", Toast.LENGTH_SHORT).show()

                        // Navigasi ke halaman Family Detail sambil membawa ID Family yang baru dibuat
                        val newFamilyId = response.data.id
                        navController.navigate("family_detail/$newFamilyId") {
                            // Hapus halaman Create dari tumpukan memori agar tombol Back HP tidak mengarah ke sini lagi
                            popUpTo("create_family") { inclusive = true }
                        }
                    } catch (e: retrofit2.HttpException) {
                        isLoading = false
                        val errorJson = e.response()?.errorBody()?.string()
                        val errorMessage = try {
                            val errorBody = RetrofitClient.json.decodeFromString<ErrorResponse>(errorJson!!)
                            errorBody.error.message
                        } catch (ex: Exception) {
                            "Failed to create family"
                        }
                        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                    } catch (e: Exception) {
                        isLoading = false
                        Toast.makeText(context, "Network error. Check connection.", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        // Tampilkan indikator berputar di tengah layar saat loading
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}