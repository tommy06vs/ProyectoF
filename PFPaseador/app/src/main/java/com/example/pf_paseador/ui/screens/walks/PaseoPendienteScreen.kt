package com.example.pf_paseador.ui.screens.walks

import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.pf_paseador.remote.modelo.walk.WalkResponse
import com.example.pf_paseador.R
import com.example.pf_paseador.ui.screens.NavScreens
import com.example.pf_paseador.ui.screens.navGraphViewModel
import com.example.pf_paseador.ui.viewmodels.PaseoViewModel
import com.example.pf_paseador.ui.viewmodels.WalkerViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaseoPendienteScreen(
    navController: NavController
) {
    val vmPaseador: WalkerViewModel = navController.navGraphViewModel("main_graph")
    val cliente by vmPaseador.walker.collectAsState()
    val vm: PaseoViewModel = viewModel()
    val paseo by vm.walksPendiente.collectAsState()
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(true) {
        delay(1000)
        vmPaseador.cargarPerfil()
        vm.cargarPendientes()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paseos Pendientes") },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.navigate(NavScreens.START.name)
                        }
                    ) {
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
                            text = { Text("Paseos Pendientes") },
                            onClick = {
                                expanded = false
                                Toast.makeText(context, "Paseos Pendiente", Toast.LENGTH_SHORT).show()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Paseos Aceptados") },
                            onClick = {
                                expanded = false
                                navController.navigate(NavScreens.MIS_ACEPTADOS.name)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Paseos en Curso") },
                            onClick = {
                                expanded = false
                                Toast.makeText(context, "Paseos en curso", Toast.LENGTH_SHORT).show()
                                navController.navigate(NavScreens.MIS_PENDIENTES.name)

                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Paseos Finalizado") },
                            onClick = {
                                expanded = false
                                navController.navigate(NavScreens.MIS_FINALIZADOS.name)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Cerrar sesión") },
                            onClick = {
                                expanded = false
                                vmPaseador.logout(context) // Cerrar sesión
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
        )
        {
            /*Row (
                modifier = Modifier.padding(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ){
                Button(
                    onClick = {
//                        navController.navigate(NavScreens.MIS_PENDIENTE.name)
                        Toast.makeText(context, "Paseos", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(Color.Blue)
                ) {
                    Text("Pendiente",
                        color = Color.White
                    )
                }
//                Spacer(modifier = Modifier.width(5.dp))
                Button(
                    onClick = {
                        navController.navigate(NavScreens.MIS_RECHAZADOS.name)
                        Toast.makeText(context, "Paseos", Toast.LENGTH_SHORT).show()
                    }) {
                    Text("Rechazado"
                    )
                }
//                Spacer(modifier = Modifier.width(5.dp))
                Button(
                    onClick = {
                        navController.navigate(NavScreens.MIS_ACEPTADOS.name)
                        Toast.makeText(context, "Paseos", Toast.LENGTH_SHORT).show()
                    }) {
                    Text("Aceptados"
                    )
                }
//                Spacer(modifier = Modifier.width(5.dp))
                Button(
                    onClick = {
                        navController.navigate(NavScreens.MIS_FINALIZADOS.name)
                        Toast.makeText(context, "Paseos", Toast.LENGTH_SHORT).show()
                    }) {
                    Text("Finalizados"
                    )
                }

            }*/
            Spacer(modifier = Modifier.width(5.dp))
            if (paseo.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay paseos pendientes")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(paseo) { item ->
                        Row (
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .border(1.dp, Color.Gray)
                                .clip(RoundedCornerShape(8.dp))
                                .padding(8.dp)
                                .clickable {
                                    Toast.makeText(context, "abre otra ventana", Toast.LENGTH_SHORT).show()
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ){
                            AsyncImage(
                                model = item.pet?.photoUrl ?: "",
                                contentDescription = item.pet?.name ?: "",
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop,
                                error = painterResource(R.drawable.ic_launcher_foreground)
                            )

                            Spacer(Modifier.width(10.dp))

                            WalkItem(item = item,
                                onAccept = {
                                    vm.updateStatus(it, "accept")
                                },
                                onReject = {
                                    vm.updateStatus(it, "reject")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WalkItem(
    item: WalkResponse,
    onAccept: (Int) -> Unit,
    onReject: (Int) -> Unit
) {
    var showAcceptDialog by remember { mutableStateOf(false) }
    var showRejectDialog by remember { mutableStateOf(false) }

    Row(
        Modifier
            .fillMaxWidth()
            .padding(10.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text("Mascota: ${item.pet?.name ?: "—"}")
            Text("Fecha: ${item.scheduled_at}")
            Text("Duración: ${item.duration_minutes} minutos")
            Text("Estado: ${item.status}", color = Color.Blue)
        }

        Spacer(Modifier.width(10.dp))

        // ✔ y ✖
        Column {
            // Checkbox aceptar
            Checkbox(
                checked = false,
                onCheckedChange = {
                    showAcceptDialog = true
                }
            )

            // Checkbox rechazar
            Checkbox(
                checked = false,
                onCheckedChange = {
                    showRejectDialog = true
                }
            )
        }
    }

    // ==============================
    // DIALOGO ACEPTAR
    // ==============================
    if (showAcceptDialog) {
        AlertDialog(
            onDismissRequest = { showAcceptDialog = false },
            title = { Text("Confirmar aceptación") },
            text = { Text("¿Está seguro que desea aceptar este paseo?") },
            confirmButton = {
                TextButton(onClick = {
                    showAcceptDialog = false
                    onAccept(item.id)
                }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAcceptDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // ==============================
    // DIALOGO RECHAZAR
    // ==============================
    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("Confirmar rechazo") },
            text = { Text("¿Está seguro que desea rechazar este paseo?") },
            confirmButton = {
                TextButton(onClick = {
                    showRejectDialog = false
                    onReject(item.id)
                }) {
                    Text("Rechazar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
