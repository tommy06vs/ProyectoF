package com.example.pf_paseador.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.example.pf_paseador.ui.viewmodels.WalkerViewModel

@Composable
fun LoginScreen(navController: NavController) {

    val vm: WalkerViewModel = navController.navGraphViewModel("main_graph")
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()

    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp)) {

        Text("Iniciar Sesión", fontSize = 24.sp)

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                vm.login(email, password, context) {
                    navController.navigate(NavScreens.START.name) {
                        popUpTo(NavScreens.LOGIN.name) { inclusive = true }
                    }
                }
            },
            enabled = !loading
        ) {
            Text(if (loading) "Cargando..." else "Ingresar")
        }

        if (error != null) {
            Toast.makeText(context, "Error al iniciar sesión", Toast.LENGTH_LONG).show()
            Text("Error: $error", color = Color.Red)
        }

        TextButton(onClick = {
            navController.navigate(NavScreens.CREATE_WALKER.name)
        }) {
            Text("Registrarse")
        }
    }
}