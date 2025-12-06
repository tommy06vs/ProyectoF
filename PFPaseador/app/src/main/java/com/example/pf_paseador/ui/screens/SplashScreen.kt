package com.example.pf_paseador.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.pf_paseador.R
import com.example.pf_paseador.remote.retrofit.RetrofitRepository
import com.example.pf_paseador.remote.retrofit.TokenDataStore
import com.example.pf_paseador.ui.viewmodels.WalkerViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    val context = LocalContext.current
    val vm: WalkerViewModel = viewModel()


    LaunchedEffect(true) {
        vm.cargarToken(context) {
            if (vm.token.value != null)
                navController.navigate(NavScreens.START.name) { popUpTo(0) }
            else
                navController.navigate(NavScreens.LOGIN.name) { popUpTo(0) }
        }
    }

    Image(
        painter = painterResource(id = R.drawable.logo),
        contentDescription = "Splash",
        modifier = Modifier.fillMaxSize()
    )
}