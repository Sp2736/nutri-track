package com.nutritrack.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nutritrack.app.ui.components.neumorphicRaised
import com.nutritrack.app.ui.screens.*
import com.nutritrack.app.ui.theme.LocalNeumorphicColors
import com.nutritrack.app.ui.theme.NutriTrackTheme
import com.nutritrack.app.ui.viewmodel.NutriTrackViewModel
import com.nutritrack.app.work.NotificationHelper
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val openWaterOnStart = intent?.getStringExtra(NotificationHelper.EXTRA_TARGET_TAB) == "progress_water"

        setContent {
            val vm: NutriTrackViewModel = hiltViewModel()
            val prefs by vm.preferences.collectAsState()
            val loaded by vm.isProfileLoaded.collectAsState()
            val profile by vm.profile.collectAsState()
            val statusMsg by vm.statusMessage.collectAsState()

            val snackbarHostState = remember { SnackbarHostState() }
            LaunchedEffect(statusMsg) {
                statusMsg?.let {
                    snackbarHostState.showSnackbar(it)
                    vm.clearStatusMessage()
                }
            }

            val notifLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { }

            val hcLauncher = rememberLauncherForActivityResult(
                PermissionController.createRequestPermissionResultContract()
            ) {
                vm.syncHealthConnect()
            }

            NutriTrackTheme(themeMode = prefs.themeMode) {
                val neu = LocalNeumorphicColors.current
                Box(Modifier.fillMaxSize().background(neu.background)) {
                    when {
                        !loaded -> SplashScreen()
                        profile?.onboarded != true -> OnboardingFlow(vm)
                        else -> {
                            val navController = rememberNavController()
                            val backStack by navController.currentBackStackEntryAsState()
                            val currentRoute = backStack?.destination?.route ?: "home"
                            var initialProgressTab by remember { mutableIntStateOf(if (openWaterOnStart) 2 else 0) }

                            LaunchedEffect(openWaterOnStart) {
                                if (openWaterOnStart) {
                                    initialProgressTab = 2
                                    navController.navigate("progress") { launchSingleTop = true }
                                }
                            }

                            val navItems = listOf(
                                Triple("home", "Home", Icons.Filled.Home),
                                Triple("nutrition", "Nutrition", Icons.Filled.Restaurant),
                                Triple("activity", "Activity", Icons.AutoMirrored.Filled.DirectionsWalk),
                                Triple("progress", "Progress", Icons.Filled.Insights),
                                Triple("settings", "Profile", Icons.Filled.Person)
                            )

                            Scaffold(
                                containerColor = neu.background,
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                bottomBar = {
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                            .neumorphicRaised(
                                                cornerRadius = 22.dp,
                                                elevation = 7.dp,
                                                lightShadow = neu.lightShadow,
                                                darkShadow = neu.darkShadow,
                                                surfaceColor = neu.surfaceElevated,
                                                borderColor = neu.borderHighlight
                                            )
                                    ) {
                                        NavigationBar(
                                            containerColor = androidx.compose.ui.graphics.Color.Transparent,
                                            tonalElevation = 0.dp
                                        ) {
                                            navItems.forEach { (route, label, icon) ->
                                                val selected = currentRoute == route
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = {
                                                        navController.navigate(route) {
                                                            popUpTo("home") { saveState = true }
                                                            launchSingleTop = true
                                                            restoreState = true
                                                        }
                                                    },
                                                    icon = { Icon(icon, contentDescription = label) },
                                                    label = { Text(label) },
                                                    colors = NavigationBarItemDefaults.colors(
                                                        selectedIconColor = neu.accent,
                                                        selectedTextColor = neu.accent,
                                                        indicatorColor = neu.accent.copy(alpha = 0.16f),
                                                        unselectedIconColor = neu.secondaryText,
                                                        unselectedTextColor = neu.secondaryText
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            ) { padding ->
                                Box(Modifier.padding(padding)) {
                                    NavHost(navController = navController, startDestination = "home") {
                                        composable("home") {
                                            DashboardScreen(
                                                vm = vm,
                                                onOpenWater = {
                                                    initialProgressTab = 2
                                                    navController.navigate("progress")
                                                },
                                                onOpenLogMeal = { navController.navigate("nutrition") },
                                                onOpenActivity = { navController.navigate("activity") },
                                                onOpenWeight = {
                                                    initialProgressTab = 0
                                                    navController.navigate("progress")
                                                },
                                                onOpenNotifications = { navController.navigate("settings") }
                                            )
                                        }
                                        composable("nutrition") { NutritionHubScreen(vm) }
                                        composable("activity") {
                                            ActivityHubScreen(
                                                vm = vm,
                                                onRequestHealthPermissions = {
                                                    hcLauncher.launch(vm.healthConnect.requiredPermissions)
                                                }
                                            )
                                        }
                                        composable("progress") {
                                            ProgressHubScreen(vm, initialTab = initialProgressTab)
                                        }
                                        composable("settings") {
                                            SettingsHubScreen(
                                                vm = vm,
                                                onRequestNotificationPermission = {
                                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                    }
                                                },
                                                onOpenHealthConnect = { navController.navigate("activity") }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
