package com.example.pf_paseador.ui.screens.walker

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.pf_paseador.ui.viewmodels.WalkerViewModel

@Composable
fun CreateWalkerScreen(
    navController: NavController
) {

    val vm: WalkerViewModel = viewModel()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var price_hour by remember { mutableStateOf("") }


    Column(Modifier.padding(16.dp)) {

        Text("Registro", fontSize = 24.sp)

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") })
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña") })
        OutlinedTextField(value = price_hour, onValueChange = { price_hour = it }, label = { Text("Precio por hora") }, modifier = Modifier.fillMaxWidth())

        Button(
            onClick = {
                vm.register(name, email, password, price_hour) {
                    navController.popBackStack()
                }
            },
            enabled = !loading
        ) {
            Text(if (loading) "Creando..." else "Crear cuenta")
        }

        if (error != null) {
            Text("Error: $error", color = Color.Red)
        }
    }
}