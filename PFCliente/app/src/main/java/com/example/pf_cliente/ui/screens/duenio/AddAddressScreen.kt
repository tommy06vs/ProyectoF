package com.example.pf_cliente.ui.screens.duenio

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.pf_cliente.ui.viewmodels.ClienteViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState


@SuppressLint("UnrememberedMutableState")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAddressScreen(
    navController: NavController
) {
    val vm: ClienteViewModel = viewModel()
    val context = LocalContext.current

    var label by remember { mutableStateOf("") }
    var addressText by remember { mutableStateOf("") }

    var selectedLat by remember { mutableStateOf<Double?>(null) }
    var selectedLng by remember { mutableStateOf<Double?>(null) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(-17.783288, -63.182128), // Santa Cruz centro
            14f
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Agregar Dirección") })
        },
        bottomBar = {
            Column(Modifier.padding(16.dp)) {

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Nombre del lugar") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = addressText,
                    onValueChange = { addressText = it },
                    label = { Text("Dirección escrita") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                Text("Lat: ${selectedLat ?: "---"}")
                Text("Lng: ${selectedLng ?: "---"}")

                Spacer(Modifier.height(10.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(onClick = { navController.popBackStack() }) {
                        Text("Cancelar")
                    }

                    Button(
                        onClick = {
                            if (label.isNotBlank() && addressText.isNotBlank()
                                && selectedLat != null && selectedLng != null
                            ) {
                                vm.createAddress(
                                    label,
                                    addressText,
                                    selectedLat.toString(),
                                    selectedLng.toString()
                                ) {
                                    navController.popBackStack()
                                }
                            } else {
                                Toast.makeText(context, "Completa los datos", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) { Text("Guardar") }
                }
            }
        }
    ) { padding ->

        GoogleMap(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            cameraPositionState = cameraPositionState,
            onMapClick = { latLng ->
                selectedLat = latLng.latitude
                selectedLng = latLng.longitude
            }
        ) {
            if (selectedLat != null && selectedLng != null) {
                Marker(
                    state = MarkerState(
                        position = LatLng(selectedLat!!, selectedLng!!)
                    ),
                    title = label.ifBlank { "Ubicación seleccionada" }
                )
            }
        }
    }
}