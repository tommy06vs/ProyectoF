package com.example.pf_cliente.ui.screens.paseo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.pf_cliente.ui.viewmodels.PaseoViewModel
import com.example.pf_cliente.ui.viewmodels.WalkViewModel

@Composable
fun WalkPhotosScreen(
    navController: NavHostController,
    walkId: Int,

) {
    val vm: PaseoViewModel = viewModel()
    val photos by vm.photos.collectAsState()

    LaunchedEffect(walkId) {
        vm.loadPhotos(walkId)   // 🔥 Consulta real a backend
    }
}