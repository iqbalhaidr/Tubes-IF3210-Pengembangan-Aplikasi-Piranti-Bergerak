package com.github.labpro22.a17.nimons360.ui.login

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidViewBinding
import androidx.navigation.NavController
import com.github.labpro22.a17.nimons360.data.auth.TokenManager
import com.github.labpro22.a17.nimons360.data.remote.RetrofitClient
import com.github.labpro22.a17.nimons360.data.remote.model.LoginRequest
import com.github.labpro22.a17.nimons360.databinding.FragmentLoginBinding
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(navController: NavController, tokenManager: TokenManager) {
    val scope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidViewBinding(FragmentLoginBinding::inflate) {
            loginButton.isEnabled = !isLoading

            loginButton.setOnClickListener {
                isLoading = true

                scope.launch {
                    try {
                        val request = LoginRequest(email = "13523063@std.stei.itb.ac.id", password = "13523063")
                        val response = RetrofitClient.instance.login(request)

                        tokenManager.saveToken(response.data.token)
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    } catch (_: Exception) {
                        isLoading = false
                        // TODO: Show error
                    }
                }
            }
        }

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}