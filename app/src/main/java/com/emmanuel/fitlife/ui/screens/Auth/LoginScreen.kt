package com.emmanuel.fitlife.ui.screens.Auth

import com.emmanuel.fitlife.util.SessionManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.emmanuel.fitlife.repo.UserRepository
import com.emmanuel.fitlife.ui.navigation.Destinations
import com.emmanuel.fitlife.ui.theme.FitLifeTheme
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

// ---------------------- ViewModel (runtime) ----------------------

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val users: UserRepository
) : ViewModel() {

    var error by mutableStateOf<String?>(null)
        private set

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = users.login(email, password)
            error = result.exceptionOrNull()?.message
            if (result.isSuccess) {
                onSuccess()
            }
        }
    }
}

// ---------------------- Runtime Screen ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    nav: NavController,
    vm: LoginViewModel = hiltViewModel()
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LoginScreenContent(
        email = email,
        password = password,
        onEmailChange = { email = it },
        onPasswordChange = { password = it },
        onLoginClick = {
            vm.login(email, password) {
                com.emmanuel.fitlife.util.SessionManager.currentUserEmail = email
                nav.navigate(Destinations.RoutineList.route) {
                    popUpTo(Destinations.Login.route) { inclusive = true }
                }
            }
        },

        onSignupClick = {
            nav.navigate(Destinations.Signup.route)
        },
        error = vm.error
    )
}

// ---------------------- Pure UI Content (reusable + preview-safe) ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreenContent(
    email: String,
    password: String,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onSignupClick: () -> Unit,
    error: String?
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Login", fontWeight = FontWeight.SemiBold) }
            )
        }
    ) { padding: PaddingValues ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = onLoginClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Login")
            }
            if (error != null) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            TextButton(onClick = onSignupClick) {
                Text("No account? Sign up")
            }
        }
    }
}

// ---------------------- Preview with simple navigation graph ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenWithNavPreview() {
    FitLifeTheme {
        val navController = rememberNavController()

        NavHost(
            navController = navController,
            startDestination = "loginPreview"
        ) {
            composable("loginPreview") {
                var email by remember { mutableStateOf("emmanuel@fitlife.com") }
                var password by remember { mutableStateOf("password") }
                var error by remember { mutableStateOf<String?>(null) }

                LoginScreenContent(
                    email = email,
                    password = password,
                    onEmailChange = { email = it },
                    onPasswordChange = { password = it },
                    onLoginClick = {
                        if (email.isBlank() || password.isBlank()) {
                            error = "Enter credentials to continue"
                        } else {
                            error = null
                            navController.navigate("routinesPreview")
                        }
                    },
                    onSignupClick = {
                        navController.navigate("signupPreview")
                    },
                    error = error
                )
            }

            composable("routinesPreview") {
                Scaffold(
                    topBar = { TopAppBar(title = { Text("Routines (Preview)") }) }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .padding(padding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("This is where the RoutineListScreen would appear.")
                        TextButton(onClick = { navController.popBackStack() }) {
                            Text("Back to Login")
                        }
                    }
                }
            }

            composable("signupPreview") {
                Scaffold(
                    topBar = { TopAppBar(title = { Text("Signup (Preview)") }) }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .padding(padding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("This is where the SignupScreen would appear.")
                        TextButton(onClick = { navController.popBackStack() }) {
                            Text("Back to Login")
                        }
                    }
                }
            }
        }
    }
}
