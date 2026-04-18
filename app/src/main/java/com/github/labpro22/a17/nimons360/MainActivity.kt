package com.github.labpro22.a17.nimons360

import android.Manifest
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.github.labpro22.a17.nimons360.data.auth.TokenManager
import com.github.labpro22.a17.nimons360.data.network.NetworkMonitor
import com.github.labpro22.a17.nimons360.ui.common.NetworkDisconnectedDialog
import com.github.labpro22.a17.nimons360.data.websocket.WebSocketClient
import com.github.labpro22.a17.nimons360.ui.login.LoginScreen
import com.github.labpro22.a17.nimons360.ui.main.MainScreen
import com.github.labpro22.a17.nimons360.ui.profile.ProfileScreen
import com.github.labpro22.a17.nimons360.ui.family.CreateFamilyScreen
import com.github.labpro22.a17.nimons360.ui.family.FamilyDetailScreen

class MainActivity : ComponentActivity() {

    private val networkMonitor by lazy { NetworkMonitor(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        TokenManager.init(this)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        super.onCreate(savedInstanceState)

        checkAndRequestPermissions()

        setContent {
            val tokenState = TokenManager.tokenFlow.collectAsState(initial = "LOADING")
            val currentState = tokenState.value
            val isConnected by networkMonitor.isConnected.collectAsState(initial = true)

            MaterialTheme {
                Surface(color = androidx.compose.ui.graphics.Color(246, 245, 248)) {
                    when (currentState) {
                        "LOADING" -> {
                            SplashScreen()
                        }
                        else -> {
                            val token = currentState
                            val isValid = TokenManager.isTokenValid(token)
                            AppNavigation(TokenManager, isValid)
                        }
                    }

                    if (!isConnected) {
                        NetworkDisconnectedDialog()
                    }
                }
            }
        }
    }


    // === GPS PERMISSION
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
    }

    private fun checkAndRequestPermissions() {
        requestPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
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
            LoginScreen(navController)
        }
        composable("main") {
            MainScreen(navController)
        }
        composable("profile") {
            ProfileScreen(navController = navController)
        }

        composable("create_family") {
            CreateFamilyScreen(navController = navController)
        }

        composable(
            route = "family_detail/{familyId}",
            arguments = listOf(navArgument("familyId") { type = NavType.IntType })
        ) { backStackEntry ->
            val familyId = backStackEntry.arguments?.getInt("familyId") ?: return@composable

            FamilyDetailScreen(
                navController = navController,
                tokenManager = tokenManager,
                familyId = familyId
            )
        }

        // TODO: tambah routes lain (family_detail/{id}, create_family, profile)
    }
}