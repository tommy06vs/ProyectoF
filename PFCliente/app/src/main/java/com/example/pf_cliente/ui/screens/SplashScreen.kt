package com.example.pf_cliente.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import com.example.pf_cliente.R
import com.example.pf_cliente.remote.retrofit.RetrofitRepository
import com.example.pf_cliente.remote.retrofit.TokenDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        delay(1500)
        val token = TokenDataStore.readToken(context)

        if (token != null) {
            RetrofitRepository.token = token
            navController.navigate(NavScreens.START.name) {
                popUpTo(NavScreens.SPLASH.name) { inclusive = true }
            }
        } else {
            navController.navigate(NavScreens.LOGIN.name) {
                popUpTo(NavScreens.SPLASH.name) { inclusive = true }
            }
        }
    }

    Image(
        painter = painterResource(id = R.drawable.logo),
        contentDescription = "Splash",
        modifier = Modifier.fillMaxSize()
    )
}