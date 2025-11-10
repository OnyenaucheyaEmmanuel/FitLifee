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
class SignupViewModel @Inject constructor(
    private val users: UserRepository
) : ViewModel() {

    var error by mutableStateOf<String?>(null)
        private set

    fun signup(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = users.signup(email, password)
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
fun SignupScreen(
    nav: NavController,
    vm: SignupViewModel = hiltViewModel()
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    SignupScreenContent(
        email = email,
        password = password,
        onEmailChange = { email = it },
        onPasswordChange = { password = it },
        onSignupClick = {
            vm.signup(email, password) {
                nav.navigate(Destinations.RoutineList.route) {
                    popUpTo(Destinations.Signup.route) { inclusive = true }
                }
            }
        },
        onLoginClick = {
            nav.navigate(Destinations.Login.route)
        },
        error = vm.error
    )
}

// ---------------------- Pure UI Content (reusable + preview-safe) ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreenContent(
    email: String,
    password: String,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignupClick: () -> Unit,
    onLoginClick: () -> Unit,
    error: String?
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sign up", fontWeight = FontWeight.SemiBold) }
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
                onClick = onSignupClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create Account")
            }
            if (error != null) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            TextButton(onClick = onLoginClick) {
                Text("Already have an account? Login")
            }
        }
    }
}

// ---------------------- Preview with simple navigation graph ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignupScreenWithNavPreview() {
    FitLifeTheme {
        val navController = rememberNavController()

        NavHost(
            navController = navController,
            startDestination = "signupPreview"
        ) {
            // Signup preview destination using pure UI content
            composable("signupPreview") {
                var email by remember { mutableStateOf("emmanuel@fitlife.com") }
                var password by remember { mutableStateOf("password123") }
                var error by remember { mutableStateOf<String?>(null) }

                SignupScreenContent(
                    email = email,
                    password = password,
                    onEmailChange = { email = it },
                    onPasswordChange = { password = it },
                    onSignupClick = {
                        vm.signup(email, password) {
                            com.emmanuel.fitlife.util.SessionManager.currentUserEmail = email
                            nav.navigate(Destinations.RoutineList.route) {
                                popUpTo(Destinations.Signup.route) { inclusive = true }
                            }
                        }
                    },

                    onLoginClick = {
                        navController.navigate("loginPreview")
                    },
                    error = error
                )
            }

            // Fake routines destination for preview/demo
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
                            Text("Back to Signup")
                        }
                    }
                }
            }

            // Fake login destination for preview/demo
            composable("loginPreview") {
                Scaffold(
                    topBar = { TopAppBar(title = { Text("Login (Preview)") }) }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .padding(padding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("This is where the LoginScreen would appear.")
                        TextButton(onClick = { navController.popBackStack() }) {
                            Text("Back to Signup")
                        }
                    }
                }
            }
        }
    }
}
