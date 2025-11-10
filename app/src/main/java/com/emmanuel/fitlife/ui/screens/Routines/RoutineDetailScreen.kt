package com.emmanuel.fitlife.ui.screens.Routines

import androidx.compose.foundation.layout.*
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
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoutineDetailViewModel @Inject constructor(
    private val repo: RoutineRepository
) : ViewModel() {

    var routine by mutableStateOf<Routine?>(null)
        private set

    fun load(id: Long) {
        viewModelScope.launch {
            routine = repo.getById(id)
        }
    }

    fun update(title: String, notes: String, isCompleted: Boolean) {
        viewModelScope.launch {
            routine?.let {
                repo.update(it.copy(title = title, notes = notes, isCompleted = isCompleted))
            }
        }
    }

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            routine?.let { repo.delete(it) }
            onDone()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineDetailScreen(
    nav: NavController,
    id: Long,
    vm: RoutineDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(id) { vm.load(id) }

    val r = vm.routine
    if (r == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    var title by remember { mutableStateOf(r.title) }
    var notes by remember { mutableStateOf(r.notes) }
    var done by remember { mutableStateOf(r.isCompleted) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Routine Detail") }) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes / Instructions") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Checkbox(checked = done, onCheckedChange = { done = it })
                Spacer(Modifier.width(8.dp))
                Text("Completed")
            }
            Button(onClick = { vm.update(title, notes, done) }) { Text("Save Changes") }
            OutlinedButton(onClick = { vm.delete { nav.popBackStack() } }) {
                Text("Delete Routine")
            }
        }
    }
}
