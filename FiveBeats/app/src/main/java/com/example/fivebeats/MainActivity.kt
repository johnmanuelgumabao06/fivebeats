package com.example.fivebeats

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.fivebeats.ui.LoginScreen
import com.example.fivebeats.ui.MainScreen
import com.example.fivebeats.ui.SignupScreen
import com.example.fivebeats.ui.theme.FiveBeatsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var currentScreen by remember { mutableStateOf("login") }

            FiveBeatsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            "login" -> LoginScreen(
                                onNavigateToSignup = { currentScreen = "signup" },
                                onLoginSuccess = { currentScreen = "main" }
                            )
                            "signup" -> SignupScreen(
                                onNavigateToLogin = { currentScreen = "login" }
                            )
                            "main" -> MainScreen()
                        }
                    }
                }
            }
        }
    }
}
