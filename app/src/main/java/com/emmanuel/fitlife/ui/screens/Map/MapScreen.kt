package com.emmanuel.fitlife.ui.screens.Map

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
import com.emmanuel.fitlife.data.model.LocationTag
import com.emmanuel.fitlife.repo.LocationRepository
import com.emmanuel.fitlife.ui.theme.FitLifeTheme
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// ---------------------- ViewModel (runtime) ----------------------

@HiltViewModel
class MapViewModel @Inject constructor(
    private val repo: LocationRepository
) : ViewModel() {

    val tags: StateFlow<List<LocationTag>> =
        repo.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    fun addTag(name: String, lat: Double, lng: Double, note: String) {
        viewModelScope.launch {
            repo.upsert(
                LocationTag(
                    name = name,
                    latitude = lat,
                    longitude = lng,
                    note = note
                )
            )
        }
    }
}

// ---------------------- Runtime Screen ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    nav: NavController, // kept for consistency / potential future navigation
    vm: MapViewModel = hiltViewModel()
) {
    val tags by vm.tags.collectAsState()

    var name by remember { mutableStateOf("") }
    var lat by remember { mutableStateOf("") }
    var lng by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    fun handleSave() {
        val la = lat.toDoubleOrNull()
        val lo = lng.toDoubleOrNull()
        if (name.isNotBlank() && la != null && lo != null) {
            vm.addTag(name, la, lo, note)
            name = ""
            lat = ""
            lng = ""
            note = ""
        }
    }

    MapScreenContent(
        name = name,
        lat = lat,
        lng = lng,
        note = note,
        tags = tags,
        onNameChange = { name = it },
        onLatChange = { lat = it },
        onLngChange = { lng = it },
        onNoteChange = { note = it },
        onSaveClick = { handleSave() }
    )
}

// ---------------------- Pure UI Content (reusable + preview-safe) ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreenContent(
    name: String,
    lat: String,
    lng: String,
    note: String,
    tags: List<LocationTag>,
    onNameChange: (String) -> Unit,
    onLatChange: (String) -> Unit,
    onLngChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSaveClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Workout Spots Map") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Form area
            Column(
                modifier = Modifier
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Add geotagged gym / park / studio",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = lat,
                    onValueChange = onLatChange,
                    label = { Text("Latitude (e.g. 51.5074)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = lng,
                    onValueChange = onLngChange,
                    label = { Text("Longitude (e.g. -0.1278)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    label = { Text("Note (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = onSaveClick,
                    enabled = name.isNotBlank()
                            && lat.toDoubleOrNull() != null
                            && lng.toDoubleOrNull() != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Location")
                }
            }

            // Map area
            val defaultPosition = when {
                tags.isNotEmpty() -> {
                    LatLng(tags.first().latitude, tags.first().longitude)
                }
                else -> {
                    // Default: somewhere neutral (London)
                    LatLng(51.5074, -0.1278)
                }
            }

            val cameraPositionState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(defaultPosition, 10f)
            }

            GoogleMap(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                cameraPositionState = cameraPositionState
            ) {
                tags.forEach { t ->
                    Marker(
                        state = MarkerState(LatLng(t.latitude, t.longitude)),
                        title = t.name,
                        snippet = t.note
                    )
                }
            }
        }
    }
}

// ---------------------- Preview with sample tags ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MapScreenPreview() {
    FitLifeTheme {
        val sampleTags = listOf(
            LocationTag(
                id = 1,
                name = "Uni Gym",
                latitude = 51.5074,
                longitude = -0.1278,
                note = "Main strength area"
            ),
            LocationTag(
                id = 2,
                name = "City Park",
                latitude = 51.509,
                longitude = -0.13,
                note = "HIIT & running"
            ),
            LocationTag(
                id = 3,
                name = "Yoga Studio",
                latitude = 51.505,
                longitude = -0.12,
                note = "Morning classes"
            )
        )

        var name by remember { mutableStateOf("") }
        var lat by remember { mutableStateOf("") }
        var lng by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var tags by remember { mutableStateOf(sampleTags) }

        fun addPreviewTag() {
            val la = lat.toDoubleOrNull()
            val lo = lng.toDoubleOrNull()
            if (name.isNotBlank() && la != null && lo != null) {
                val nextId = (tags.maxOfOrNull { it.id } ?: 0L) + 1L
                tags = tags + LocationTag(
                    id = nextId,
                    name = name,
                    latitude = la,
                    longitude = lo,
                    note = note
                )
                name = ""
                lat = ""
                lng = ""
                note = ""
            }
        }

        MapScreenContent(
            name = name,
            lat = lat,
            lng = lng,
            note = note,
            tags = tags,
            onNameChange = { name = it },
            onLatChange = { lat = it },
            onLngChange = { lng = it },
            onNoteChange = { note = it },
            onSaveClick = { addPreviewTag() }
        )
    }
}
