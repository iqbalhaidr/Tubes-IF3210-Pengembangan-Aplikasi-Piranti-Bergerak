package com.github.labpro22.a17.nimons360.ui.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidViewBinding
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.sp
import android.graphics.drawable.GradientDrawable
import android.view.View
import com.github.labpro22.a17.nimons360.data.auth.TokenManager
import com.github.labpro22.a17.nimons360.databinding.FragmentProfileBinding
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSheet by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ProfileEvent.NameUpdated -> {
                    TokenManager.saveUserInfo(uiState.fullName, uiState.email)
                    Toast.makeText(context, "Nama berhasil diperbarui", Toast.LENGTH_SHORT).show()
                    sheetState.hide()
                    showSheet = false
                }
                is ProfileEvent.Error -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                else -> Unit
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        AndroidViewBinding(FragmentProfileBinding::inflate) {
            // Loading state
            progressBar.visibility = if (uiState.isLoading) View.VISIBLE else View.GONE

            // Error state
            tvError.visibility = if (uiState.error != null) View.VISIBLE else View.GONE
            tvError.text = uiState.error ?: ""

            // Content visibility
            val contentVisibility = if (!uiState.isLoading && uiState.error == null) View.VISIBLE else View.GONE
            groupContent.visibility = contentVisibility

            // Bind data
            val initial = uiState.fullName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
            tvAvatarInitial.text = initial

            // Dynamic avatar color based on name
            val avatarColors = listOf(
                0xFF1565C0.toInt(), // biru
                0xFF2E7D32.toInt(), // hijau
                0xFF6A1B9A.toInt(), // ungu
                0xFFE65100.toInt(), // oranye
                0xFFC62828.toInt(), // merah
                0xFF00838F.toInt(), // teal
                0xFF4527A0.toInt(), // indigo
                0xFF558B2F.toInt(), // hijau tua
                0xFF00695C.toInt(), // hijau teal gelap
                0xFF283593.toInt(), // biru gelap
                0xFF6D4C41.toInt(), // coklat
                0xFF37474F.toInt(), // abu-abu biru
                0xFFAD1457.toInt(), // pink gelap
                0xFF0277BD.toInt(), // biru muda
                0xFF4E342E.toInt(), // coklat tua
                0xFF00600F.toInt(), // hijau gelap
            )
            val colorIndex = Math.abs(uiState.email.hashCode()) % avatarColors.size
            tvAvatarInitial.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(avatarColors[colorIndex])
            }
            tvName.text = uiState.fullName
            tvEmail.text = uiState.email
            tvEmailInfo.text = uiState.email
            tvNim.text = uiState.nim
            tvFullName.text = uiState.fullName

            // Edit icon click
            btnEditAvatar.setOnClickListener {
                editName = uiState.fullName
                showSheet = true
            }

            // Sign out
            btnSignOut.setOnClickListener {
                scope.launch {
                    TokenManager.clearToken()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }
    }
    }

    // Bottom sheet for edit name (tetap Compose karena tidak ada XML equivalent yang simpel)
    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFF9E9E9E))
                    )
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Edit Name",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = { viewModel.updateName(editName) },
                    enabled = editName.isNotBlank() && !uiState.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .then(Modifier.padding(0.dp))
                                .fillMaxWidth(0.05f),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text("Save")
                    }
                }

                TextButton(
                    onClick = {
                        scope.launch {
                            sheetState.hide()
                            showSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel", color = Color(0xFF5C5C5C))
                }
            }
        }
    }
}
