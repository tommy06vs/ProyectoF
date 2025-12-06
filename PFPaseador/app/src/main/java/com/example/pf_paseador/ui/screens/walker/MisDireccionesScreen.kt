package com.example.pf_paseador.ui.screens.walker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import com.example.pf_paseador.ui.screens.navGraphViewModel
import com.example.pf_paseador.ui.viewmodels.WalkerViewModel

@Composable
fun MisDireccionesScreen(
    navController: NavHostController
) {
    val vm: WalkerViewModel = navController.navGraphViewModel("main_graph")
    val cliente by vm.walker.collectAsState()  // Cliente autenticado

}