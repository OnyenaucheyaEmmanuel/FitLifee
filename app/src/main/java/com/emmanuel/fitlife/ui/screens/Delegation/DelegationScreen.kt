package com.emmanuel.fitlife.ui.screens.Delegation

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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.emmanuel.fitlife.repo.ChecklistRepository
import com.emmanuel.fitlife.ui.theme.FitLifeTheme
import com.emmanuel.fitlife.util.rememberSmsLauncher
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

// ---------------------- ViewModel (runtime) ----------------------

@HiltViewModel
class DelegationViewModel @Inject constructor(
    private val checklist: ChecklistRepository
) : ViewModel() {

    suspend fun buildMessage(): String {
        val items = checklist.observeAll().first()
        return buildString {
            append("Workout checklist:\n")
            items.forEach {
                append("• ").append(it.label)
                if (it.isDone) append(" (done)")
                append('\n')
            }
            append("\nSent from FitLife")
        }
    }
}

// ---------------------- Runtime Screen ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DelegationScreen(
    nav: NavController, // kept for consistency / potential navigation use
    vm: DelegationViewModel = hiltViewModel()
) {
    var phone by remember { mutableStateOf("") }
    var preview by remember { mutableStateOf("") }
    val smsLauncher = rememberSmsLauncher()
    val scope = rememberCoroutineScope()

    DelegationScreenContent(
        phone = phone,
        preview = preview,
        onPhoneChange = { phone = it },
        onComposeClick = {
            scope.launch {
                val msg = vm.buildMessage()
                preview = msg
                smsLauncher(msg, phone.ifBlank { null })
            }
        }
    )
}

// ---------------------- Pure UI Content (reusable + preview-safe) ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DelegationScreenContent(
    phone: String,
    preview: String,
    onPhoneChange: (String) -> Unit,
    onComposeClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Delegate via SMS") }
            )
        }
    ) { padding: PaddingValues ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Send your workout/equipment checklist to a friend via SMS.",
                style = MaterialTheme.typography.bodyMedium
            )
            OutlinedTextField(
                value = phone,
                onValueChange = onPhoneChange,
                label = { Text("Recipient phone (optional)") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = onComposeClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Compose SMS")
            }
            if (preview.isNotBlank()) {
                Text(
                    "Preview:",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    preview,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// ---------------------- Preview with simple navigation graph ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DelegationScreenPreview() {
    FitLifeTheme {
        val navController = rememberNavController()

        NavHost(
            navController = navController,
            startDestination = "delegationPreview"
        ) {
            composable("delegationPreview") {
                var phone by remember { mutableStateOf("07123456789") }
                var preview by remember { mutableStateOf("") }

                DelegationScreenContent(
                    phone = phone,
                    preview = preview,
                    onPhoneChange = { phone = it },
                    onComposeClick = {
                        // In preview: fake message; no real SMS or repo.
                        preview = buildString {
                            append("Workout checklist:\n")
                            append("• Dumbbells\n")
                            append("• Yoga Mat\n")
                            append("• Resistance Bands (done)\n")
                            append("\nSent from FitLife")
                        }
                    }
                )
            }

            // Optional: simple target screen to demonstrate "flow" in preview
            composable("homePreview") {
                Scaffold(
                    topBar = { TopAppBar(title = { Text("Home (Preview)") }) }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .padding(padding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("This is a placeholder for the Home screen.")
                        TextButton(onClick = { navController.popBackStack() }) {
                            Text("Back to Delegation")
                        }
                    }
                }
            }
        }
    }
}
