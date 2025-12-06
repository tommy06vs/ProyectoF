package com.example.pf_cliente.ui.screens.duenio

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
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
import coil3.compose.AsyncImage
import com.example.pf_cliente.R
import com.example.pf_cliente.ui.screens.NavScreens
import com.example.pf_cliente.ui.viewmodels.ClienteViewModel
import kotlinx.coroutines.delay


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartScreen(
    navController: NavController
) {

    val vm: ClienteViewModel = viewModel()
    val cliente by vm.clienteCreado.collectAsState()  // Cliente autenticado
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }


    // 🔥 Escuchar si EditarMascota marcó que hubo cambios
    val currentEntry = navController.currentBackStackEntry
    val petUpdatedFlag = currentEntry
        ?.savedStateHandle
        ?.getStateFlow("pet_updated", false)
        ?.collectAsState()

    LaunchedEffect(petUpdatedFlag?.value) {
        if (petUpdatedFlag?.value == true) {
            vm.cargarPerfil()  // refresca lista

            // 🔥 IMPORTANTE: resetear el flag para evitar loops
            currentEntry.savedStateHandle["pet_updated"] = false
        }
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
                            navController.navigate(NavScreens.DETAIL_CLIENTE.name)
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
                    navController.navigate(NavScreens.MIS_MASCOTAS.name)
                          },
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text("Mis mascotas")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    Toast.makeText(context, "lista de paseos", Toast.LENGTH_SHORT).show()
//                    navController.navigate(NavScreens.PASEOS.name)
                    navController.navigate(NavScreens.PASEO_ACTUAL.name)
                          },
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text("Paseos")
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