package com.example.pf_cliente.ui.screens.paseo

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.example.pf_cliente.R
import com.example.pf_cliente.ui.screens.NavScreens
import com.example.pf_cliente.ui.viewmodels.ClienteViewModel
import com.example.pf_cliente.ui.viewmodels.PaseoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaseoActualScreen(
    navController: NavHostController
) {
    val vmClient: ClienteViewModel = viewModel()
    val cliente by vmClient.clienteCreado.collectAsState()
    val vm: PaseoViewModel = viewModel()
    val paseo by vm.walksActuales.collectAsState()
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vmClient.cargarPerfil()
        vm.cargarPaseos2()
    }

    Scaffold (
        topBar = {
            TopAppBar(
                title = { Text("Monitoreo") },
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
                        AsyncImage(
                            model = cliente?.photoUrl ?: "",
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
        ) {
            Row (
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ){
                Button(
                    onClick = {
                        navController.navigate(NavScreens.PASEOS.name)
                        Toast.makeText(context, "Paseos", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(Color.Blue)
                ) {
                    Text("Paseo Actuales",
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(5.dp))
                Button(
                    onClick = {
                        navController.navigate(NavScreens.HISTORIAL_PASEO.name)
                        Toast.makeText(context, "Paseos", Toast.LENGTH_SHORT).show()
                    }) {
                    Text("Historial de Paseo"
                    )
                }

            }
            Spacer(modifier = Modifier.width(5.dp))
            if (paseo.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay paseos actuales.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(paseo) { walk ->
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
                                model = walk.pet?.photoUrl ?: "",
                                contentDescription = walk.pet?.name ?: "",
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop,
                                error = painterResource(R.drawable.ic_launcher_foreground)
                            )

                            Spacer(Modifier.width(10.dp))

                            Column {
                                Text("Mascota: ${walk.pet?.name ?: "—"}")
                                Text("Fecha: ${walk.scheduled_at}")
                                Text("Paseador: ${walk.walker?.name ?: "—"}")
                                Text("Estado: ${walk.status}", color = Color.Blue)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    Toast.makeText(context, "Agregar Paseo (muestra lista de paseadores, falta completar)", Toast.LENGTH_SHORT).show()
                    navController.navigate(NavScreens.PASEADOR_CERCANO.name)
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Agregar Paseo")
            }
        }
    }
}