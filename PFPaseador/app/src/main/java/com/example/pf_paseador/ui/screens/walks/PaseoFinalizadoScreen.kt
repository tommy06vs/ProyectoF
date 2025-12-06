package com.example.pf_paseador.ui.screens.walks

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.pf_paseador.ui.screens.navGraphViewModel
import com.example.pf_paseador.ui.viewmodels.WalkerViewModel

@Composable
fun PaseoFinalizadoScreen(
    navController: NavController
) {
    val vm: WalkerViewModel = navController.navGraphViewModel("main_graph")

}