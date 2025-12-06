package com.example.pf_cliente.ui.screens.paseo

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.example.pf_cliente.R
import com.example.pf_cliente.ui.screens.NavScreens
import com.example.pf_cliente.ui.viewmodels.WalkViewModel
import com.example.pf_cliente.ui.viewmodels.WalkerViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallePaseadorScreen(
    navController: NavHostController,
    walkerId: Int,
    walkerVM: WalkerViewModel,
    walkVM: WalkViewModel
) {
//    val vmWalk: WalkViewModel = viewModel()
    val walkers by walkerVM.walkers.collectAsState()
    val walker = walkers.find { it.id == walkerId }
    val context = LocalContext.current

    LaunchedEffect(walkerId) {
        walkerVM.loadWalkerDetail(walkerId)
    }

    if (walker == null) {
        Text("Cargando…")
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle Paseador") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            AsyncImage(
                model = walker.photoUrl ?: "",
                error = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(130.dp).clip(CircleShape)
            )

            Spacer(Modifier.height(20.dp))

            Text("Nombre: ${walker.name ?: "Sin nombre"}")
            Text("Email: ${walker.email ?: "No disponible"}")
            Text("Precio/Hora: ${walker.extras.price_hour ?: "0"}")
            Text("Rating: ★ ${walker.extras.rating_summary ?: 0}")

            Spacer(Modifier.height(30.dp))

            Button(
                onClick = {
                    walkVM.abrirDialog()
                }
            ) {
                Text("Solicitar Paseo")
            }

            SolicitarPaseoDialog(
                vm = walkVM,
                walkerId = walker.id,
                onSuccess = { navController.navigate(NavScreens.PASEO_ACTUAL.name) }
            )
        }
    }
}


@Composable
fun SolicitarPaseoDialog(
    vm: WalkViewModel,
    walkerId: Int,
    onSuccess: () -> Unit
) {
    var petId by remember { mutableStateOf<Int?>(null) }
    var direccionId by remember { mutableStateOf<Int?>(null) }
    var duracion by remember { mutableStateOf("30") }
    val contexto = LocalContext.current

    if (vm.isDialogOpen) {

        AlertDialog(
            onDismissRequest = { vm.cerrarDialog() },
            confirmButton = {
                Button(
                    onClick = {
                        if (petId == null || direccionId == null) {
                            Toast.makeText(contexto, "Elige mascota y dirección", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val fecha = "2025-12-03 10:59" // puedes generar la fecha actual aquí

                        CoroutineScope(Dispatchers.Main).launch {
                            val res = vm.crearPaseo(
                                walkerId,
                                petId!!,
                                direccionId!!,
                                fecha,
                                duracion.toInt(),
                                "Notas del paseo"
                            )

                            if (res != null) {
                                Toast.makeText(contexto, "Paseo creado!", Toast.LENGTH_SHORT).show()
                                vm.cerrarDialog()
                                onSuccess()
                            } else {
                                Toast.makeText(contexto, "Error al crear paseo", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) {
                    Text("Confirmar Paseo")
                }
            },
            dismissButton = {
                Button(onClick = { vm.cerrarDialog() }) {
                    Text("Cancelar")
                }
            },
            title = { Text("Solicitar Paseo") },
            text = {

                Column {

                    // Mascotas
                    Text("Mascota")
                    DropdownMenuSelector(
                        items = vm.pets,
                        selectedLabel = vm.pets.find { it.id == petId }?.name ?: "Elige mascota",
                        onSelect = { petId = it.id }
                    )

                    Spacer(Modifier.height(16.dp))

                    // Direcciones
                    Text("Dirección")
                    DropdownMenuSelector(
                        items = vm.direcciones,
                        selectedLabel = vm.direcciones.find { it.id == direccionId }?.label ?: "Elige dirección",
                        onSelect = { direccionId = it.id }
                    )

                    Spacer(Modifier.height(16.dp))

                    Text("Duración (min)")
                    TextField(value = duracion, onValueChange = { duracion = it })
                }
            }
        )
    }
}


@Composable
fun <T> DropdownMenuSelector(
    items: List<T>,
    selectedLabel: String,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Text(
            text = selectedLabel,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
                .border(1.dp, Color.Gray)
                .padding(12.dp)
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Text(item.toString())
                    },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    }
                )
            }
        }
    }
}


