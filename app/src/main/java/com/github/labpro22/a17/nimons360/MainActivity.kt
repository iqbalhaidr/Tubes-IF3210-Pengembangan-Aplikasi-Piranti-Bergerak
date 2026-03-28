package com.github.labpro22.a17.nimons360

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.github.labpro22.a17.nimons360.data.auth.TokenManager
import com.github.labpro22.a17.nimons360.ui.login.LoginScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tokenManager = TokenManager(this)

        setContent {
            val tokenState by tokenManager.tokenFlow.collectAsState(initial = "LOADING")

            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    when (tokenState) {
                        "LOADING" -> {
                            SplashScreen()
                        }
                        else -> {
                            val token = tokenState
                            val isValid = tokenManager.isTokenValid(token)
                            AppNavigation(tokenManager, isValid)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun AppNavigation(tokenManager: TokenManager, isTokenValid: Boolean) {
    val navController = rememberNavController()
    val startDestination = if (isTokenValid) "home" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(navController, tokenManager)
        }
        composable("home") {
            // === HOME ===
        }
    }
}