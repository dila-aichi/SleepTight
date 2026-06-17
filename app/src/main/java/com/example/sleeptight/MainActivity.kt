package com.example.sleeptight

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sleeptight.service.SleepDetectionService
import com.example.sleeptight.ui.screens.*
import com.example.sleeptight.ui.theme.SleepTightTheme
import com.example.sleeptight.ui.viewmodel.AuthViewModel
import com.example.sleeptight.ui.viewmodel.ProfileViewModel
import com.example.sleeptight.ui.viewmodel.SleepViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {

    // Simple ViewModel factory for manual injection
    class Factory(private val app: SleepTightApp) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return when {
                modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(app.repository) as T
                modelClass.isAssignableFrom(SleepViewModel::class.java) -> SleepViewModel(app.repository) as T
                modelClass.isAssignableFrom(ProfileViewModel::class.java) -> ProfileViewModel(app.repository) as T
                else -> throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val app = application as SleepTightApp
        val repository = app.repository
        val factory = Factory(app)

        val authViewModel: AuthViewModel by viewModels { factory }
        val sleepViewModel: SleepViewModel by viewModels { factory }
        val profileViewModel: ProfileViewModel by viewModels { factory }

        // Start service if already logged in
        val isLoggedInInitial = runBlocking { repository.isLoggedIn.first() }
        if (isLoggedInInitial) {
            startSleepService()
        }

        setContent {
            SleepTightTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val isLoggedIn by repository.isLoggedIn.collectAsState(initial = isLoggedInInitial)

                    NavHost(
                        navController = navController,
                        startDestination = "splash"
                    ) {
                        composable("splash") {
                            SplashScreen(onFinished = {
                                val destination = if (isLoggedIn) "home" else "login"
                                navController.navigate(destination) {
                                    popUpTo("splash") { inclusive = true }
                                }
                            })
                        }
                        composable("login") {
                            LoginScreen(
                                viewModel = authViewModel,
                                onLoginSuccess = {
                                    startSleepService()
                                    navController.navigate("home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                    authViewModel.resetFields() // Clear after success too
                                },
                                onSignupClick = {
                                    authViewModel.resetFields()
                                    navController.navigate("signup")
                                }
                            )
                        }
                        composable("signup") {
                            SignupScreen(
                                viewModel = authViewModel,
                                onSignupSuccess = {
                                    startSleepService()
                                    navController.navigate("home") {
                                        popUpTo("signup") { inclusive = true }
                                    }
                                    authViewModel.resetFields() // Clear after success
                                },
                                onSignInClick = {
                                    authViewModel.resetFields()
                                    navController.navigate("login")
                                }
                            )
                        }
                        composable("home") {
                            HomeScreen(
                                viewModel = sleepViewModel,
                                onProfileClick = {
                                    navController.navigate("profile")
                                }
                            )
                        }
                        composable("profile") {
                            ProfileScreen(
                                viewModel = profileViewModel,
                                onLogout = {
                                    stopSleepService()
                                    authViewModel.resetFields()
                                    navController.navigate("login") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                },
                                onHomeClick = {
                                    navController.navigate("home") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun startSleepService() {
        val intent = Intent(this, SleepDetectionService::class.java)
        startForegroundService(intent)
    }

    private fun stopSleepService() {
        val intent = Intent(this, SleepDetectionService::class.java)
        stopService(intent)
    }
}
