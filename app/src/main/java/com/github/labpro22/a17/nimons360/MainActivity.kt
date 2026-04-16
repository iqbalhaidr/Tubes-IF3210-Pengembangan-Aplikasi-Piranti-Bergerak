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
import com.github.labpro22.a17.nimons360.data.network.NetworkMonitor
import com.github.labpro22.a17.nimons360.ui.common.NetworkDisconnectedDialog
import com.github.labpro22.a17.nimons360.ui.login.LoginScreen
import com.github.labpro22.a17.nimons360.ui.main.MainScreen
import com.github.labpro22.a17.nimons360.ui.profile.ProfileScreen

class MainActivity : ComponentActivity() {
    private val tokenManager by lazy { TokenManager(this) }
    private val networkMonitor by lazy { NetworkMonitor(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val tokenState = tokenManager.tokenFlow.collectAsState(initial = "LOADING")
            val currentState = tokenState.value
            val isConnected by networkMonitor.isConnected.collectAsState(initial = true)

            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    when (currentState) {
                        "LOADING" -> {
                            SplashScreen()
                        }
                        else -> {
                            val token = currentState
                            val isValid = tokenManager.isTokenValid(token)
                            AppNavigation(tokenManager, isValid)
                        }
                    }

                    if (!isConnected) {
                        NetworkDisconnectedDialog()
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
    val startDestination = if (isTokenValid) "main" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(navController, tokenManager)
        }
        composable("main") {
            MainScreen(tokenManager = tokenManager, navController = navController)
        }
        composable("profile") {
            val token = tokenManager.tokenFlow.collectAsState(initial = null).value ?: return@composable
            ProfileScreen(
                token = token,
                tokenManager = tokenManager,
                navController = navController
            )
        }
        // TODO: tambah routes lain (family_detail/{id}, create_family)
    }
}