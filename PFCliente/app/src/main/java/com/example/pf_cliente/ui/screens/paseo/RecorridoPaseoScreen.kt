package com.example.pf_cliente.ui.screens.paseo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.pf_cliente.ui.viewmodels.PaseoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecorridoPaseoScreen(
    navController: NavHostController,
    walkId: Int,

) {
    val vm: PaseoViewModel = viewModel()
    val walk by vm.walksActuales.collectAsState()

    LaunchedEffect(walkId) {
        vm.loadWalk(walkId)   // 🔥 llamada REAL a la API
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recorrido del Paseo") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->
        if (walk == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            // ---- Mapa y UI aquí usando walk!! ----
        }
    }
}

