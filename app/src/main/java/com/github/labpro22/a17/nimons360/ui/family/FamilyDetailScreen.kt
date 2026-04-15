package com.github.labpro22.a17.nimons360.ui.family

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidViewBinding
import androidx.navigation.NavController
import coil.load
import com.github.labpro22.a17.nimons360.data.auth.TokenManager
import com.github.labpro22.a17.nimons360.data.remote.RetrofitClient
import com.github.labpro22.a17.nimons360.data.remote.model.Family
import com.github.labpro22.a17.nimons360.data.remote.model.JoinFamilyRequest
import com.github.labpro22.a17.nimons360.data.remote.model.LeaveFamilyRequest
import com.github.labpro22.a17.nimons360.databinding.FragmentFamilyDetailBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group

fun formatCreatedDate(rawDate: String?): String {
    if (rawDate == null) return "Unknown"
    return try {
        // Asumsi format dari server: 2024-03-15T...
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMM yyyy", Locale.getDefault())
        val date = inputFormat.parse(rawDate.substringBefore("T"))
        outputFormat.format(date!!)
    } catch (e: Exception) {
        rawDate.substringBefore("T") // Fallback jika gagal parse
    }
}

@Composable
fun FamilyDetailScreen(navController: NavController, tokenManager: TokenManager, familyId: Int) {
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(true) }
    var familyData by remember { mutableStateOf<Family?>(null) }
    var currentUserEmail by remember { mutableStateOf("") }
    // Status untuk menampilkan/menyembunyikan pop-up
    var showLeaveDialog by remember { mutableStateOf(false) }
    var showJoinDialog by remember { mutableStateOf(false) }

    // Status untuk form input Join Family
    var familyCodeInput by remember { mutableStateOf("") }
    var joinErrorMsg by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    // Fungsi untuk menarik data dari server
    fun fetchFamilyDetail() {
        scope.launch {
            isLoading = true
            try {
                val rawToken = tokenManager.tokenFlow.first() // Ambil token asli
                currentUserEmail = tokenManager.getEmailFromToken(rawToken) ?: "" // Ekstrak emailnya

                val bearer = "Bearer $rawToken"
                val response = RetrofitClient.instance.getFamilyDetail(bearer, familyId)
                familyData = response.data
            } catch (e: Exception) {
                // Biarkan kosong untuk sementara, idealnya tampilkan Toast error
            } finally {
                isLoading = false
            }
        }
    }

    // Jalankan fetch saat halaman pertama kali dibuka
    LaunchedEffect(familyId) {
        fetchFamilyDetail()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidViewBinding(FragmentFamilyDetailBinding::inflate) {
            // Tombol Back di pojok kiri atas
            toolbar.setNavigationOnClickListener {
                navController.popBackStack()
            }

            // Jika data sudah berhasil diunduh, pasang ke UI
            familyData?.let { family ->
                // 1. Data Umum
                toolbar.title = family.name
                tvFamilyName.text = family.name
                ivFamilyIcon.load(family.iconUrl) { crossfade(true) }

                val memberCount = family.members?.size ?: 0
                val formattedDate = formatCreatedDate(family.createdAt) ?: "Unknown Date"
                tvFamilySubtitle.text = "$memberCount member(s) • Created $formattedDate"

                // 2. Wujud Ganda Berdasarkan Status Keanggotaan
                val isMember = family.isMember == true

                if (isMember) {
                    // --- TAMPILAN JIKA SUDAH GABUNG ---
                    tvNotMemberBadge.visibility = View.GONE
                    cvJoinWarning.visibility = View.GONE
                    llNonMemberPlaceholder.visibility = View.GONE
                    btnJoinFamily.visibility = View.GONE
                    tvJoinHint.visibility = View.GONE

                    cvFamilyCode.visibility = View.VISIBLE
                    rvMembers.visibility = View.VISIBLE
                    btnLeaveFamily.visibility = View.VISIBLE

                    // Set Kode Family
                    tvCodeValue.text = family.familyCode ?: "------"

                    // Set Daftar Anggota
                    rvMembers.layoutManager = LinearLayoutManager(toolbar.context)
                    rvMembers.adapter = FamilyMemberAdapter(
                        members = family.members ?: emptyList(),
                        currentUserEmail = currentUserEmail
                    )

                    // Logika Copy Code
                    btnCopyCode.setOnClickListener { view ->
                        val clipboard = view.context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Family Code", family.familyCode)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(view.context, "Family code copied!", Toast.LENGTH_SHORT).show()
                    }

                    // Logika Tombol Leave (Hanya memunculkan pop-up)
                    btnLeaveFamily.setOnClickListener {
                        showLeaveDialog = true
                    }

                } else {
                    // --- TAMPILAN JIKA BELUM GABUNG ---
                    cvFamilyCode.visibility = View.GONE
                    rvMembers.visibility = View.GONE
                    btnLeaveFamily.visibility = View.GONE

                    tvNotMemberBadge.visibility = View.VISIBLE
                    cvJoinWarning.visibility = View.VISIBLE
                    llNonMemberPlaceholder.visibility = View.VISIBLE
                    btnJoinFamily.visibility = View.VISIBLE
                    tvJoinHint.visibility = View.VISIBLE

                    // --- LOGIKA DYNAMICAL SKELETON ---
                    val context = toolbar.context
                    val memberCount = family.members?.size ?: 0

                    // Bersihkan isi placeholder sebelum mengisi ulang (agar tidak duplikat saat refresh)
                    llNonMemberPlaceholder.removeAllViews()

                    // Tambahkan skeleton sebanyak jumlah member asli
                    repeat(memberCount) {
                        val skeletonView = android.view.LayoutInflater.from(context)
                            .inflate(com.github.labpro22.a17.nimons360.R.layout.item_family_member_skeleton, llNonMemberPlaceholder, false)
                        llNonMemberPlaceholder.addView(skeletonView)
                    }

                    // Logika Tombol Join (Hanya memunculkan pop-up)
                    btnJoinFamily.setOnClickListener {
                        familyCodeInput = "" // Kosongkan input
                        joinErrorMsg = null // Hapus error sebelumnya
                        showJoinDialog = true
                    }
                }
            }
        }

        // Tampilkan loading spinner di tengah layar
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }

        // -------------------------------------------------------------
        // POP-UP LEAVE FAMILY
        // -------------------------------------------------------------
        if (showLeaveDialog) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showLeaveDialog = false },
                containerColor = androidx.compose.ui.graphics.Color.White,
                icon = {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Group,
                        contentDescription = "Leave Icon",
                        tint = androidx.compose.ui.graphics.Color(0xFFD32F2F)
                    )
                },
                title = { androidx.compose.material3.Text("Leave Family") },
                text = {
                    androidx.compose.material3.Text("Are you sure you want to leave ${familyData?.name}?")
                },
                confirmButton = {
                    androidx.compose.material3.Button(
                        onClick = {
                            showLeaveDialog = false
                            isLoading = true
                            scope.launch {
                                try {
                                    val token = "Bearer ${tokenManager.tokenFlow.first()}"
                                    RetrofitClient.instance.leaveFamily(token, LeaveFamilyRequest(familyId))
                                    Toast.makeText(context, "Left family", Toast.LENGTH_SHORT).show()
                                    fetchFamilyDetail()
                                } catch (e: Exception) {
                                    isLoading = false
                                }
                            }
                        },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = androidx.compose.ui.graphics.Color(0xFFD32F2F)
                        )
                    ) {
                        androidx.compose.material3.Text("Leave")
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { showLeaveDialog = false }) {
                        androidx.compose.material3.Text("Cancel", color = androidx.compose.ui.graphics.Color.Gray)
                    }
                }
            )
        }

        // -------------------------------------------------------------
        // POP-UP JOIN FAMILY
        // -------------------------------------------------------------
        if (showJoinDialog) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showJoinDialog = false },
                containerColor = androidx.compose.ui.graphics.Color.White,
                icon = {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Group,
                        contentDescription = "Join Icon",
                        tint = androidx.compose.ui.graphics.Color(0xFF1976D2)
                    )
                },
                title = { androidx.compose.material3.Text("Join Family") },
                text = {
                    androidx.compose.foundation.layout.Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        androidx.compose.material3.Text(
                            text = "Enter the family code shared by a member of the family to join.",
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        androidx.compose.material3.OutlinedTextField(
                            value = familyCodeInput,
                            onValueChange = {
                                familyCodeInput = it.uppercase() // Paksa huruf kapital
                                joinErrorMsg = null // Hapus error saat user mengetik ulang
                            },
                            label = { androidx.compose.material3.Text("Family Code") },
                            isError = joinErrorMsg != null,
                            supportingText = {
                                if (joinErrorMsg != null) {
                                    androidx.compose.material3.Text(joinErrorMsg!!)
                                }
                            },
                            singleLine = true
                        )

                        androidx.compose.material3.Text(
                            text = "Ask a member of the family for the code",
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            fontSize = 12.sp,
                            color = androidx.compose.ui.graphics.Color.Gray,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                },
                confirmButton = {
                    androidx.compose.material3.Button(
                        onClick = {
                            if (familyCodeInput.isBlank()) {
                                joinErrorMsg = "Code cannot be empty"
                                return@Button
                            }

                            isLoading = true
                            scope.launch {
                                try {
                                    val token = "Bearer ${tokenManager.tokenFlow.first()}"
                                    RetrofitClient.instance.joinFamily(token, JoinFamilyRequest(familyId, familyCodeInput))
                                    showJoinDialog = false
                                    Toast.makeText(context, "Joined family!", Toast.LENGTH_SHORT).show()
                                    fetchFamilyDetail()
                                } catch (e: retrofit2.HttpException) {
                                    isLoading = false
                                    joinErrorMsg = "Wrong Family Code!" // Tangkap error jika kode salah
                                } catch (e: Exception) {
                                    isLoading = false
                                    joinErrorMsg = "Connection error"
                                }
                            }
                        },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = androidx.compose.ui.graphics.Color(0xFF1976D2)
                        )
                    ) {
                        androidx.compose.material3.Text("Join")
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { showJoinDialog = false }) {
                        androidx.compose.material3.Text("Cancel", color = androidx.compose.ui.graphics.Color.Gray)
                    }
                }
            )
        }
    }
}