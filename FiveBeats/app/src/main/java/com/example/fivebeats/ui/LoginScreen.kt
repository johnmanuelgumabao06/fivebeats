package com.example.fivebeats.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.ui.res.painterResource
import com.example.fivebeats.R
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import com.example.fivebeats.ui.theme.FiveBeatsTheme

@Composable
fun LoginScreen(onNavigateToSignup: () -> Unit, onLoginSuccess: () -> Unit) {
    var email           by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Error states
    var loginError      by remember { mutableStateOf<String?>(null) }
    var attemptedLogin  by remember { mutableStateOf(false) }

    val emailError    = attemptedLogin && email.isBlank()
    val passwordError = attemptedLogin && password.isBlank()

    val loginKeyboardOptions = KeyboardOptions(
        capitalization     = KeyboardCapitalization.None,
        autoCorrectEnabled = false,
        imeAction          = ImeAction.Next
    )

    Column(
        modifier            = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter            = painterResource(id = R.drawable.fivebeats_logo),
            contentDescription = "FiveBeats Logo",
            modifier           = Modifier.size(120.dp).padding(bottom = 32.dp)
        )

        Text(
            text       = "LOG IN",
            style      = MaterialTheme.typography.headlineMedium,
            color      = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value          = email,
            onValueChange  = { email = it; loginError = null },
            label          = { Text("Gmail") },
            modifier       = Modifier.fillMaxWidth(),
            isError        = emailError,
            supportingText = if (emailError) {
                { Text("Email is required", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            } else null,
            keyboardOptions = loginKeyboardOptions.copy(keyboardType = KeyboardType.Email),
            singleLine      = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value               = password,
            onValueChange       = { password = it; loginError = null },
            label               = { Text("Password") },
            modifier            = Modifier.fillMaxWidth(),
            isError             = passwordError,
            supportingText      = if (passwordError) {
                { Text("Password is required", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            } else null,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions     = loginKeyboardOptions.copy(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            trailingIcon        = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector        = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password"
                    )
                }
            },
            singleLine          = true
        )

        // Login-level error (wrong credentials / no account)
        if (loginError != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text  = loginError!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                attemptedLogin = true
                loginError     = null

                when {
                    email.isBlank() || password.isBlank() -> {
                        // field-level errors shown via isError above
                    }
                    !SignUpStore.hasAccount -> {
                        loginError = "No account found. Please sign up first."
                    }
                    email.trim().lowercase() != SignUpStore.gmail.trim().lowercase() -> {
                        loginError = "Incorrect email or password."
                    }
                    password != SignUpStore.password -> {
                        loginError = "Incorrect email or password."
                    }
                    else -> onLoginSuccess()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape    = MaterialTheme.shapes.medium
        ) {
            Text("LOG-IN")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f))
            Text(
                text     = "Don't have an account yet?",
                modifier = Modifier.padding(horizontal = 8.dp),
                style    = MaterialTheme.typography.bodySmall
            )
            HorizontalDivider(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick  = onNavigateToSignup,
            modifier = Modifier.fillMaxWidth(),
            shape    = MaterialTheme.shapes.medium
        ) {
            Text("SIGN-UP")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    FiveBeatsTheme {
        LoginScreen(onNavigateToSignup = {}, onLoginSuccess = {})
    }
}