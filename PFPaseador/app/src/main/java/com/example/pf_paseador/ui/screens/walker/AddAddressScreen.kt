package com.example.pf_paseador.ui.screens.walker

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.pf_paseador.R
import com.example.pf_paseador.ui.screens.NavScreens
import com.example.pf_paseador.ui.screens.navGraphViewModel
import com.example.pf_paseador.ui.viewmodels.WalkerViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.delay

@SuppressLint("UnrememberedMutableState")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAddressScreen(
    navController: NavController
) {
    val vm: WalkerViewModel = navController.navGraphViewModel("main_graph")
    val cliente by vm.walker.collectAsState()
    var expanded by remember { mutableStateOf(false) }
//    val vm: WalkerViewModel = viewModel()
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

    LaunchedEffect(true) {
        delay(1000)
        vm.cargarPerfil()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inicio") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    // Imagen de perfil arriba a la derecha
                    IconButton(
                        onClick = {
                            Toast.makeText(context, "Perfil ${cliente?.name}", Toast.LENGTH_SHORT).show()
                            navController.navigate(NavScreens.DETAIL_WALKER.name)
                        }
                    ) {
                        val fotoSegura = cliente?.photoUrl
                            ?.takeIf { it.isNotBlank() && it != "null" }
                            ?.let { "$it?ts=${System.currentTimeMillis()}" }

                        AsyncImage(
//                            model = cliente?.photoUrl ?: "",
                            model = fotoSegura,
                            contentDescription = "Foto del usuario",
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .border(2.dp, Color.Gray, CircleShape),
                            contentScale = ContentScale.Crop,
                            error = painterResource(R.drawable.ic_launcher_foreground)
                        )
                    }

                    VerticalDivider(modifier = Modifier.padding(vertical = 12.dp),thickness = 1.dp, color = Color.Gray)

                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Cerrar sesión") },
                            onClick = {
                                expanded = false
                                vm.logout(context) // Cerrar sesión
                                navController.navigate(NavScreens.LOGIN.name) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            )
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
                                    selectedLat!!,
                                    selectedLng!!,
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