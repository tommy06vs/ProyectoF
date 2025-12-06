package com.example.pf_cliente.ui.screens.mascota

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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.pf_cliente.remote.modelo.pet.PetRequest
import com.example.pf_cliente.ui.viewmodels.MascotaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearMascotaScreen(
    navController: NavController,
    vm: MascotaViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val isValid = name.isNotBlank() && type.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agregar Mascota") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Top
        ) {

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nombre") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = type,
                onValueChange = { type = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Tipo (Ej: Gato, Perro)") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Notas (opcional)") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // CANCELAR
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error)
                ) {
                    Text("Cancelar")
                }

                // GUARDAR
                Button(
                    onClick = {
                        if (isValid) {
                            Toast.makeText(navController.context, "Complete todos los campos...", Toast.LENGTH_SHORT).show()
                        }

                        vm.createPet(
                            PetRequest(
                                name = name,
                                type = type,
                                notes = notes
                            )
                        )
                        Toast.makeText(navController.context, "Mascota agregada", Toast.LENGTH_SHORT).show()
                        navController.popBackStack()
                    },
                    enabled = isValid
                ) {
                    Text("Guardar")
                }
            }
        }
    }
}
