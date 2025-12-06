package com.example.pf_paseador.ui.screens

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@Composable
inline fun <reified VM : ViewModel> NavController.navGraphViewModel(route: String): VM {
    val navBackStackEntry = this.getBackStackEntry(route)
    return viewModel(navBackStackEntry)
}