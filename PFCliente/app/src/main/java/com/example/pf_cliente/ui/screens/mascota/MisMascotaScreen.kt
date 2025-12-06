package com.example.pf_cliente.ui.screens.mascota

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.pf_cliente.R
import com.example.pf_cliente.remote.modelo.pet.Pet
import com.example.pf_cliente.ui.screens.NavScreens
import com.example.pf_cliente.ui.viewmodels.ClienteViewModel
import com.example.pf_cliente.ui.viewmodels.MascotaViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisMascotaScreen(
    navController: NavController
) {
    val vmClient: ClienteViewModel = viewModel()
    val vm: MascotaViewModel = viewModel()
    val cliente by vmClient.clienteCreado.collectAsState()
    val mascota by vm.mascota.collectAsState()
    var expanded by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var mascotaAEliminar by remember { mutableStateOf<Pet?>(null) }
    val context = LocalContext.current

    // 🔥 Escuchar si EditarMascota marcó que hubo cambios
    val currentEntry = navController.currentBackStackEntry
    val petUpdatedFlag = currentEntry
        ?.savedStateHandle
        ?.getStateFlow("pet_updated", false)
        ?.collectAsState()

    LaunchedEffect(petUpdatedFlag?.value) {
        if (petUpdatedFlag?.value == true) {
            vm.fetchMascotas()  // refresca lista

            // 🔥 IMPORTANTE: resetear el flag para evitar loops
            currentEntry.savedStateHandle["pet_updated"] = false
        }
    }

    LaunchedEffect(mascota) {
        delay(1000)
        vmClient.cargarPerfil()
        vm.fetchMascotas()
        Toast.makeText(context, "Cargando lugares...", Toast.LENGTH_SHORT).show()
        delay(1000)
        if (mascota.isNotEmpty()) {
            Toast.makeText(context, "Mascotas cargadas: ${mascota.size}", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold (
        topBar = {
            TopAppBar(
                title = { Text("Mis Mascotas") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            Toast.makeText(context, "Perfil ${cliente?.name}", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        val fotoSegura = cliente?.photoUrl
                            ?.takeIf { it.isNotBlank() && it != "null" }
                            ?.let { "$it?ts=${System.currentTimeMillis()}" }

                        AsyncImage(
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
                        Icon(Icons.Default.MoreVert, contentDescription = "Opciones")
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Cerrar sesión") },
                            onClick = {
                                vmClient.logout(context)
                                navController.navigate(NavScreens.LOGIN.name) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            )
        }
    ){ padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        )
        {
            if (mascota.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No tienes lugares registrados.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(mascota) { pet ->
                        Row (
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .border(1.dp, Color.Gray)
                                .clip(RoundedCornerShape(8.dp))
                                .padding(8.dp)
                                .clickable {
                                    navController.navigate("${NavScreens.EDITAR_MASCOTA.name}/${pet.id}")
                                    Toast.makeText(context, "Seleccionando ${pet.name}", Toast.LENGTH_SHORT).show()
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ){
                            val fotoUrl = if (pet.photoUrl.isNullOrBlank() || pet.photoUrl == "null") {
                                null
                            } else {
                                pet.photoUrl
                            }
                            val foto = pet.photoUrl
                            val fotoSegura = pet.photoUrl
                                ?.takeIf { it.isNotBlank() && it != "null" }
                                ?.let { "$it?ts=${System.currentTimeMillis()}" }  // evita caché
                            AsyncImage(
                                //model = pet.photoUrl ?: "",
                                //model = fotoUrl,
                                //model = if (foto.isNullOrBlank() || foto == "null") "" else foto,
                                model = fotoSegura,
                                contentDescription = pet.name,
                                contentScale = ContentScale.Crop,
                                error = painterResource(R.drawable.ic_launcher_foreground),
//                                placeholder = painterResource(R.drawable.t), // opcional
                                modifier = Modifier
                                    .size(55.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, Color.Gray, CircleShape),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(pet.name,
                                    fontSize = 18.sp,fontWeight = FontWeight.Bold)
                                Text(pet.species,
                                    fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(pet.notes?: "",
                                    fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text("(notas) no se puede modificar verifica la api", fontSize = 7.sp)
                            }
                            Column (
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ){
                                IconButton(
                                    onClick = {
                                        Toast.makeText(context, "Editando ${pet.name}", Toast.LENGTH_SHORT).show()
                                        navController.navigate("${NavScreens.EDITAR_MASCOTA.name}/${pet.id}")
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Create,
                                        contentDescription = "Editar",
                                        tint = Color.Green,
                                        modifier = Modifier.size(24.dp).padding(end = 8.dp)

                                    )
                                }
                                IconButton(
                                    onClick = {
                                        Toast.makeText(context, "Eliminar", Toast.LENGTH_SHORT).show()
                                        mascotaAEliminar = pet
                                        showDeleteDialog = true
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Eliminar",
                                        tint = Color.Red,
                                        modifier = Modifier.size(24.dp).padding(end = 8.dp)
                                    )
                                }
                            }


                            if (showDeleteDialog && mascotaAEliminar != null) {
                                AlertDialog(
                                    onDismissRequest = {
                                        showDeleteDialog = false
                                        mascotaAEliminar = null
                                    },
                                    title = { Text("Confirmar eliminación") },
                                    text = {
                                        Text("¿Estás seguro de borrar el viaje \"${mascotaAEliminar?.name}\"?")
                                    },
                                    confirmButton = {
                                        Text(
                                            "Aceptar",
                                            modifier = Modifier
                                                .padding(8.dp)
                                                .clickable {
                                                    vm.deletePet(mascotaAEliminar!!.id!!)
                                                    showDeleteDialog = false
                                                    mascotaAEliminar = null
                                                    Toast.makeText(context, "Mascota eliminado", Toast.LENGTH_SHORT).show()
                                                }
                                        )
                                    },
                                    dismissButton = {
                                        Text(
                                            "Cancelar",
                                            modifier = Modifier
                                                .padding(8.dp)
                                                .clickable {
                                                    showDeleteDialog = false
                                                    mascotaAEliminar = null
                                                }
                                        )
                                    }
                                )
                            }

                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    Toast.makeText(context, "Agregar Mascota (por implementar)", Toast.LENGTH_SHORT).show()
                    navController.navigate(NavScreens.CREAR_MASCOTA.name)
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Agregar Mascota")
            }
        }
    }
}
