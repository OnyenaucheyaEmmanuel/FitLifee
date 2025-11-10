package com.emmanuel.fitlife.ui.screens.Routines

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.emmanuel.fitlife.data.model.Routine
import com.emmanuel.fitlife.repo.RoutineRepository
import com.emmanuel.fitlife.ui.navigation.Destinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoutineListViewModel @Inject constructor(
    private val repo: RoutineRepository
) : ViewModel() {

    val routines: StateFlow<List<Routine>> =
        repo.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    fun createSample() {
        viewModelScope.launch {
            repo.upsert(Routine(title = "Full-Body Strength Training", notes = "Sample routine"))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineListScreen(
    nav: NavController,
    vm: RoutineListViewModel = hiltViewModel()
) {
    val items by vm.routines.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Routines") },
                actions = {
                    TextButton(onClick = { nav.navigate(Destinations.CreateRoutine.route) }) {
                        Text("New")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            Button(onClick = { vm.createSample() }) { Text("Add Sample Routine") }
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items) { r ->
                    ElevatedCard(onClick = { nav.navigate("routine/${r.id}") }) {
                        Column(Modifier.padding(16.dp)) {
                            Text(r.title, style = MaterialTheme.typography.titleMedium)
                            if (r.isCompleted) {
                                Text("Completed", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}
