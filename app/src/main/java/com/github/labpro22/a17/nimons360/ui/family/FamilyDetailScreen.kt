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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.Group
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars

fun formatCreatedDate(rawDate: String?): String {
    if (rawDate == null) return "Unknown Date"
    return try {
        // Server format: 2024-03-15T...
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMM yyyy", Locale.getDefault())
        val date = inputFormat.parse(rawDate.substringBefore("T"))
        outputFormat.format(date!!)
    } catch (_: Exception) {
        rawDate.substringBefore("T")
    }
}

@Composable
fun FamilyDetailScreen(navController: NavController, tokenManager: TokenManager, familyId: Int) {
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(true) }
    var familyData by remember { mutableStateOf<Family?>(null) }
    var currentUserEmail by remember { mutableStateOf("") }

    // Pop-up
    var showLeaveDialog by remember { mutableStateOf(false) }
    var showJoinDialog by remember { mutableStateOf(false) }

    // Pop-up form Join Family
    var familyCodeInput by remember { mutableStateOf("") }
    var joinErrorMsg by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val statusBarHeightPx = with(LocalDensity.current) { statusBarHeight.roundToPx() }

    fun fetchFamilyDetail() {
        scope.launch {
            isLoading = true
            try {
                val rawToken = tokenManager.tokenFlow.first()
                currentUserEmail = tokenManager.getEmailFromToken(rawToken) ?: ""

                val response = RetrofitClient.getInstance().getFamilyDetail(familyId)
                familyData = response.data
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    "Failed to load family details",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(familyId) {
        fetchFamilyDetail()
    }

    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        AndroidViewBinding(FragmentFamilyDetailBinding::inflate) {
            val params = toolbar.layoutParams as android.view.ViewGroup.MarginLayoutParams
            params.topMargin = statusBarHeightPx
            toolbar.layoutParams = params

            toolbar.setNavigationOnClickListener {
                navController.popBackStack()
            }

            // Back button
            toolbar.setNavigationOnClickListener {
                navController.popBackStack()
            }

            familyData?.let { family ->
                toolbar.title = family.name
                tvFamilyName.text = family.name
                ivFamilyIcon.load(family.iconUrl) { crossfade(true) }

                val memberCount = family.members.size
                val formattedDate = formatCreatedDate(family.createdAt)
                tvFamilySubtitle.text = tvFamilySubtitle.context.getString(
                    com.github.labpro22.a17.nimons360.R.string.family_detail_subtitle,
                    memberCount,
                    formattedDate
                )


                val isMember = family.isMember == true
                if (isMember) {
                    tvNotMemberBadge.visibility = View.GONE
                    cvJoinWarning.visibility = View.GONE
                    llNonMemberPlaceholder.visibility = View.GONE
                    btnJoinFamily.visibility = View.GONE
                    tvJoinHint.visibility = View.GONE

                    cvFamilyCode.visibility = View.VISIBLE
                    rvMembers.visibility = View.VISIBLE
                    btnLeaveFamily.visibility = View.VISIBLE

                    tvCodeValue.text = family.familyCode ?: "------"

                    // Member list
                    rvMembers.layoutManager = LinearLayoutManager(toolbar.context)
                    rvMembers.adapter = FamilyMemberAdapter(
                        members = family.members,
                        currentUserEmail = currentUserEmail
                    )

                    // Copy family code to clipboard
                    btnCopyCode.setOnClickListener { view ->
                        val clipboard = view.context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Family Code", family.familyCode)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(view.context, "Family code copied!", Toast.LENGTH_SHORT).show()
                    }

                    btnLeaveFamily.setOnClickListener {
                        showLeaveDialog = true
                    }

                } else {
                    cvFamilyCode.visibility = View.GONE
                    rvMembers.visibility = View.GONE
                    btnLeaveFamily.visibility = View.GONE

                    tvNotMemberBadge.visibility = View.VISIBLE
                    cvJoinWarning.visibility = View.VISIBLE
                    llNonMemberPlaceholder.visibility = View.VISIBLE
                    btnJoinFamily.visibility = View.VISIBLE
                    tvJoinHint.visibility = View.VISIBLE

                    val context = toolbar.context
                    val memberCount = family.members.size

                    // Clear LinearLayout to prevent duplicates when refresh
                    llNonMemberPlaceholder.removeAllViews()

                    // Add skeleton as many as memberCount
                    repeat(memberCount) {
                        val skeletonView = android.view.LayoutInflater.from(context)
                            .inflate(com.github.labpro22.a17.nimons360.R.layout.item_family_member_skeleton, llNonMemberPlaceholder, false)
                        llNonMemberPlaceholder.addView(skeletonView)
                    }

                    btnJoinFamily.setOnClickListener {
                        familyCodeInput = ""
                        joinErrorMsg = null
                        showJoinDialog = true
                    }
                }
            }
        }

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }

        // Pop-up leave family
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
                title = { androidx.compose.material3.Text(
                    text = buildAnnotatedString {
                        withStyle(style = androidx.compose.ui.text.SpanStyle(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                            append("Leave Family")
                        }
                    }
                ) },

                text = {
                    androidx.compose.material3.Text(
                        text = buildAnnotatedString {
                            append("Are you sure you want to leave ")
                            withStyle(style = androidx.compose.ui.text.SpanStyle(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                                append("${familyData?.name}")
                            }
                            append("?")
                        }
                    )
                },
                confirmButton = {
                    androidx.compose.material3.Button(
                        onClick = {
                            showLeaveDialog = false
                            isLoading = true
                            scope.launch {
                                try {
                                    RetrofitClient.getInstance().leaveFamily(LeaveFamilyRequest(familyId))
                                    Toast.makeText(context, "Left family", Toast.LENGTH_SHORT).show()
                                    fetchFamilyDetail()
                                } catch (_: Exception) {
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

        // Pop-up leave family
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
                title = { androidx.compose.material3.Text(
                    text = buildAnnotatedString {
                        withStyle(style = androidx.compose.ui.text.SpanStyle(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) {
                            append("Join Family")
                        }
                    }
                ) },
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
                                familyCodeInput = it.uppercase()
                                joinErrorMsg = null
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
                                    RetrofitClient.getInstance().joinFamily(JoinFamilyRequest(familyId, familyCodeInput))
                                    showJoinDialog = false
                                    Toast.makeText(context, "Joined family!", Toast.LENGTH_SHORT).show()
                                    fetchFamilyDetail()
                                } catch (_: retrofit2.HttpException) {
                                    isLoading = false
                                    joinErrorMsg = "Wrong Family Code!"
                                } catch (_: Exception) {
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