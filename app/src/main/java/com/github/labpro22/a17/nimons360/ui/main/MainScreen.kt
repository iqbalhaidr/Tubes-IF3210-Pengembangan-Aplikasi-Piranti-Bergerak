package com.github.labpro22.a17.nimons360.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.github.labpro22.a17.nimons360.data.auth.TokenManager
import com.github.labpro22.a17.nimons360.data.local.DatabaseModule
import com.github.labpro22.a17.nimons360.data.remote.RetrofitClient
import com.github.labpro22.a17.nimons360.data.repository.LiveTrackingRepository
import com.github.labpro22.a17.nimons360.data.state.DeviceStateManager
import com.github.labpro22.a17.nimons360.data.websocket.WebSocketClient
import com.github.labpro22.a17.nimons360.ui.families.FamiliesScreen
import com.github.labpro22.a17.nimons360.ui.families.FamiliesViewModel
import com.github.labpro22.a17.nimons360.ui.families.FamiliesViewModelFactory
import com.github.labpro22.a17.nimons360.ui.home.HomeScreen
import com.github.labpro22.a17.nimons360.ui.home.HomeViewModel
import com.github.labpro22.a17.nimons360.ui.map.MapScreen
import com.github.labpro22.a17.nimons360.ui.map.MapViewModel

private data class NavItem(val label: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController
) {
    val token by TokenManager.tokenFlow.collectAsState(initial = null)
    val userName by TokenManager.userNameFlow.collectAsState(initial = "")
    val context = LocalContext.current

    val apiService = RetrofitClient.getInstance()
    val familyDao = remember { DatabaseModule.getDatabase(context).familyDao() }
    val deviceStateManager = DeviceStateManager(context)
    val repository = LiveTrackingRepository(deviceStateManager, WebSocketClient)

    val homeViewModel: HomeViewModel = viewModel()
    val mapViewModel: MapViewModel = viewModel(
        factory = MapViewModel.Factory(repository, WebSocketClient, deviceStateManager, apiService)
    )
    val familiesViewModel: FamiliesViewModel = viewModel(
        factory = FamiliesViewModelFactory(familyDao, apiService)
    )

    LaunchedEffect(Unit) {
        mapViewModel.startTracking()
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val navItems = listOf(
        NavItem("Home", Icons.Filled.Home),
        NavItem("Map", Icons.Filled.LocationOn),
        NavItem("Families", Icons.Filled.Group)
    )

    val tabTitles = listOf("Nimons360", "Map", "Families")

    Scaffold(
        topBar = {
            if (selectedTab == 1) return@Scaffold
            TopAppBar(
                title = {
                    Text(
                        text = tabTitles[selectedTab],
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                },
                actions = {
                    UserAvatar(
                        initial = userName.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clickable { navController.navigate("profile") }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF1565C0),
                            selectedTextColor = Color(0xFF1565C0),
                            indicatorColor = Color(0xFFE3F2FD), // biru muda untuk pill aktif
                            unselectedIconColor = Color(0xFF757575),
                            unselectedTextColor = Color(0xFF757575)
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 1) return@Scaffold    // Map
            FloatingActionButton(
                onClick = { navController.navigate("create_family") },
                containerColor = Color(0xFF1565C0)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Buat Family", tint = Color.White)
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            val currentToken = token ?: return@Box

            when (selectedTab) {
                0 -> HomeScreen(
                    modifier = Modifier.padding(paddingValues),
                    token = currentToken,
                    apiService = apiService,
                    viewModel = homeViewModel,
                    onNavigateToFamilyDetail = { familyId ->
                        navController.navigate("family_detail/$familyId")
                    },
                    onSessionExpired = {
                        // Hapus semua back stack lalu ke login
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )

                1 -> MapScreen(
                    modifier = Modifier.padding(bottom = paddingValues.calculateBottomPadding()),
                    viewModel = mapViewModel
                )

                2 -> FamiliesScreen(
                    Modifier.padding(paddingValues),
                    navController = navController,
                    viewModel = familiesViewModel
                )
            }
        }
    }
}

@Composable
private fun UserAvatar(initial: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(Color(0xFF1565C0)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}