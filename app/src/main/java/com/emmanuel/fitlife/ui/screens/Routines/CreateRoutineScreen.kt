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
class CreateRoutineViewModel @Inject constructor(
    private val repo: RoutineRepository
) : ViewModel() {

    fun create(title: String, notes: String, onDone: (Long) -> Unit) {
        viewModelScope.launch {
            val id = repo.upsert(Routine(title = title, notes = notes))
            onDone(id)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRoutineScreen(
    nav: NavController,
    vm: CreateRoutineViewModel = hiltViewModel(),
    prefillNotes: String = ""
) {
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf(prefillNotes) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Create Routine") }) }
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
                label = { Text("Notes / Instructions (imported text allowed)") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { vm.create(title, notes) { id -> nav.navigate("routine/$id") } },
                enabled = title.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save") }
        }
    }
}
