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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.github.labpro22.a17.nimons360.data.auth.TokenManager
import com.github.labpro22.a17.nimons360.ui.login.LoginScreen
import com.github.labpro22.a17.nimons360.ui.main.MainScreen
import com.github.labpro22.a17.nimons360.ui.family.CreateFamilyScreen
import com.github.labpro22.a17.nimons360.ui.family.FamilyDetailScreen

class MainActivity : ComponentActivity() {
    private val tokenManager by lazy { TokenManager(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val tokenState = tokenManager.tokenFlow.collectAsState(initial = "LOADING")
            val currentState = tokenState.value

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

        composable("create_family") {
            CreateFamilyScreen(navController = navController, tokenManager = tokenManager)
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