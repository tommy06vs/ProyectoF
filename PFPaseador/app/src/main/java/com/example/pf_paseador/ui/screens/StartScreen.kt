package com.example.pf_paseador.ui.screens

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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.example.pf_paseador.R
import com.example.pf_paseador.ui.viewmodels.PaseoViewModel
import com.example.pf_paseador.ui.viewmodels.WalkerViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartScreen(
    navController: NavController
) {

    val vmCliente: WalkerViewModel = navController.navGraphViewModel("main_graph")
    val cliente by vmCliente.walker.collectAsState()  // Cliente autenticado
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    val isAvailable by vmCliente.isAvailable.collectAsState()
    val loading by vmCliente.loading.collectAsState()
    val error by vmCliente.error.collectAsState()


    // 🔥 Escuchar si EditarMascota marcó que hubo cambios
    val currentEntry = navController.currentBackStackEntry
    val petUpdatedFlag = currentEntry
        ?.savedStateHandle
        ?.getStateFlow("pet_updated", false)
        ?.collectAsState()

    LaunchedEffect(petUpdatedFlag?.value) {
        if (petUpdatedFlag?.value == true) {
            vmCliente.cargarPerfil()  // refresca lista

            // 🔥 IMPORTANTE: resetear el flag para evitar loops
            currentEntry.savedStateHandle["pet_updated"] = false
        }
    }

    LaunchedEffect(true) {
        delay(1000)
        vmCliente.cargarPerfil()
        vmCliente.loadAvailability()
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
                                vmCliente.logout(context) // Cerrar sesión
                                navController.navigate(NavScreens.LOGIN.name) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Button(
                onClick = {
                    Toast.makeText(context, "Bienvenido", Toast.LENGTH_SHORT).show()
                    navController.navigate(NavScreens.MIS_PENDIENTES.name)
                },
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text("Mis paseos")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    Toast.makeText(context, "lista de paseos", Toast.LENGTH_SHORT).show()
//                    navController.navigate(NavScreens.PASEOS.name)
                    navController.navigate(NavScreens.MIS_REVIEW.name)
                },
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text("Mis reviews")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = when(isAvailable) {
                    true -> "Estado: En servicio"
                    false -> "Estado: Fuera de servicio"
                    null -> "Estado: Desconocido"
                },
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (error != null) {
                Text("Error: $error", color = Color.Red)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        vmCliente.setAvailability(true)
                        Toast.makeText(context, "Activando...", Toast.LENGTH_SHORT).show()
                    },
                    enabled = !loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAvailable == true) Color.Green else Color.LightGray
                    )
                ) {
                    Text("Activar")
                }

                Button(
                    onClick = {
                        vmCliente.setAvailability(false)
                        Toast.makeText(context, "Desactivando...", Toast.LENGTH_SHORT).show()
                    },
                    enabled = !loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAvailable == false) Color.Red else Color.LightGray
                    )
                ) {
                    Text("Desactivar")
                }
            }

            if (loading) {
                Spacer(Modifier.height(12.dp))
                CircularProgressIndicator()
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { navController.navigate(NavScreens.ADD_ADDRESS.name) },
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text("Agregar dirección")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { navController.navigate(NavScreens.MIS_DIRECCIONES.name) },
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text("ver list Direcciones")
            }
        }
    }
}