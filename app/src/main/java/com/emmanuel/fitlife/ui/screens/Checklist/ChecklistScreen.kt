package com.emmanuel.fitlife.ui.screens.Checklist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.emmanuel.fitlife.data.model.ChecklistItem
import com.emmanuel.fitlife.repo.ChecklistRepository
import com.emmanuel.fitlife.ui.gestures.SwipeableChecklistItem
import com.emmanuel.fitlife.ui.gestures.rememberShakeToReset
import com.emmanuel.fitlife.ui.theme.FitLifeTheme
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// ---------------------- ViewModel (runtime) ----------------------

@HiltViewModel
class ChecklistViewModel @Inject constructor(
    private val repo: ChecklistRepository
) : ViewModel() {

    val items: StateFlow<List<ChecklistItem>> =
        repo.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    fun toggle(item: ChecklistItem) = viewModelScope.launch {
        repo.upsert(item.copy(isDone = !item.isDone))
    }

    fun add(label: String) = viewModelScope.launch {
        repo.upsert(ChecklistItem(label = label))
    }

    fun delete(item: ChecklistItem) = viewModelScope.launch {
        repo.delete(item)
    }

    fun resetAll() = viewModelScope.launch {
        items.value.forEach { repo.upsert(it.copy(isDone = false)) }
    }
}

// ---------------------- Runtime Screen ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistScreen(
    nav: NavController, // kept for consistency / future navigation usage
    vm: ChecklistViewModel = hiltViewModel()
) {
    val list by vm.items.collectAsState()
    var input by remember { mutableStateOf("") }

    // Shake gesture: only in real runtime screen, not in pure UI content
    rememberShakeToReset {
        vm.resetAll()
    }

    ChecklistScreenContent(
        input = input,
        items = list,
        onInputChange = { input = it },
        onAddClick = {
            val trimmed = input.trim()
            if (trimmed.isNotEmpty()) {
                vm.add(trimmed)
                input = ""
            }
        },
        onToggleItem = { vm.toggle(it) },
        onDeleteItem = { vm.delete(it) },
        // Expose reset action also via UI (e.g. could be hooked to a button if needed)
        onResetAll = { vm.resetAll() }
    )
}

// ---------------------- Pure UI Content (reusable + preview-safe) ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistScreenContent(
    input: String,
    items: List<ChecklistItem>,
    onInputChange: (String) -> Unit,
    onAddClick: () -> Unit,
    onToggleItem: (ChecklistItem) -> Unit,
    onDeleteItem: (ChecklistItem) -> Unit,
    onResetAll: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Equipment & Exercise Checklist") }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                label = { Text("Add item") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = onAddClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add")
            }
            Text(
                text = "Gestures: tap = toggle complete, long press = delete, shake device = reset all.",
                style = MaterialTheme.typography.bodySmall
            )
            Divider()
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(
                    items = items,
                    key = { it.id }
                ) { item ->
                    SwipeableChecklistItem(
                        item = item,
                        onDelete = { onDeleteItem(item) },
                        onToggleDone = { onToggleItem(item) }
                    )
                }
            }
        }
    }
}

// ---------------------- Preview (local state, no Hilt/Nav/sensors) ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChecklistScreenPreview() {
    FitLifeTheme {
        var input by remember { mutableStateOf("") }
        var items by remember {
            mutableStateOf(
                listOf(
                    ChecklistItem(id = 1, label = "Dumbbells (10kg)", isDone = false),
                    ChecklistItem(id = 2, label = "Yoga Mat", isDone = true),
                    ChecklistItem(id = 3, label = "Resistance Bands", isDone = false)
                )
            )
        }

        fun addItem() {
            val trimmed = input.trim()
            if (trimmed.isNotEmpty()) {
                val nextId = (items.maxOfOrNull { it.id } ?: 0L) + 1L
                items = items + ChecklistItem(id = nextId, label = trimmed, isDone = false)
                input = ""
            }
        }

        fun toggleItem(item: ChecklistItem) {
            items = items.map {
                if (it.id == item.id) it.copy(isDone = !it.isDone) else it
            }
        }

        fun deleteItem(item: ChecklistItem) {
            items = items.filterNot { it.id == item.id }
        }

        fun resetAll() {
            items = items.map { it.copy(isDone = false) }
        }

        ChecklistScreenContent(
            input = input,
            items = items,
            onInputChange = { input = it },
            onAddClick = { addItem() },
            onToggleItem = { toggleItem(it) },
            onDeleteItem = { deleteItem(it) },
            onResetAll = { resetAll() }
        )
    }
}
