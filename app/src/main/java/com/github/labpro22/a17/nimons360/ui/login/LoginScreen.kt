package com.github.labpro22.a17.nimons360.ui.login

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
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
import com.github.labpro22.a17.nimons360.data.remote.HttpProvider
import com.github.labpro22.a17.nimons360.data.remote.RetrofitClient
import com.github.labpro22.a17.nimons360.data.remote.model.ErrorResponse
import com.github.labpro22.a17.nimons360.data.remote.model.LoginRequest
import com.github.labpro22.a17.nimons360.databinding.FragmentLoginBinding
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(navController: NavController) {
    val scope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(false) }

    Box(modifier = Modifier
        .fillMaxSize()
        .safeDrawingPadding()) {
        AndroidViewBinding(FragmentLoginBinding::inflate) {
            loginButton.isEnabled = !isLoading

            loginButton.setOnClickListener { view ->
                val context = view.context

                val email = emailEdit.text.toString().trim()
                val password = passwordEdit.text.toString()

                if (email == "" || password == "") {
                    Toast.makeText(context, "Email and Password cannot be empty", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                isLoading = true
                scope.launch {
                    try {
                        val request = LoginRequest(email, password)
                        val response = RetrofitClient.getInstance().login(request)

                        TokenManager.saveUserSession(
                            id = response.data.user.id,
                            name = response.data.user.fullName,
                            email = response.data.user.email,
                            rawToken = response.data.token
                        )
                        navController.navigate("main") {
                            popUpTo("login") { inclusive = true }
                        }
                        
                        Toast.makeText(context, "Welcome back ${response.data.user.fullName}", Toast.LENGTH_SHORT).show()
                    } catch (e: retrofit2.HttpException) {
                        val errorJson = e.response()?.errorBody()?.string()
                        val errorMessage = try {
                            val errorBody = HttpProvider.json.decodeFromString<ErrorResponse>(errorJson!!)
                            errorBody.error.message.substringBefore(",").substringBefore(":").trim()
                        } catch (_: Exception) {
                            "An unexpected error occurred"
                        }

                        Log.e("LOGIN_ERROR", "Server response $errorMessage")
                        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                    } catch (_: Exception) {
                        Log.e("LOGIN_ERROR", "Check your connection")
                        Toast.makeText(context, "Unknown error. Check your connection", Toast.LENGTH_LONG).show()
                    } finally {
                        isLoading = false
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