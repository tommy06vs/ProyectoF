package com.example.pf_paseador.ui.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pf_paseador.ui.screens.walker.AddAddressScreen
import com.example.pf_paseador.ui.screens.walker.CreateWalkerScreen
import com.example.pf_paseador.ui.screens.walker.DetailWalkerScreen
import com.example.pf_paseador.ui.screens.LoginScreen
import com.example.pf_paseador.ui.screens.walker.MisDireccionesScreen
import com.example.pf_paseador.ui.screens.walks.MisPaseosScreen
import com.example.pf_paseador.ui.screens.MisReviewScreen
import com.example.pf_paseador.ui.screens.NavScreens
import com.example.pf_paseador.ui.screens.SplashScreen
import com.example.pf_paseador.ui.screens.StartScreen
import com.example.pf_paseador.ui.screens.walks.DetailPetScreen
import com.example.pf_paseador.ui.screens.walks.PaseoAceptadoScreen
import com.example.pf_paseador.ui.screens.walks.PaseoFinalizadoScreen
import com.example.pf_paseador.ui.screens.walks.PaseoPendienteScreen
import com.example.pf_paseador.ui.screens.walks.PaseoRechazadoScreen
import com.example.pf_paseador.ui.theme.PFPaseadorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PFPaseadorTheme {
                NavigacionApp()
            }
        }
    }
}

@Composable
fun NavigacionApp() {
    val navController = rememberNavController()

    NavHost (
        navController = navController,
        startDestination = NavScreens.SPLASH.name,
        route = "main_graph"
    ) {
        composable(NavScreens.SPLASH.name) {
            SplashScreen(navController)
        }
        composable(NavScreens.LOGIN.name) {
            LoginScreen(navController)
        }
        composable(NavScreens.CREATE_WALKER.name) {
            CreateWalkerScreen(navController)
        }
        composable(NavScreens.START.name) {
            StartScreen(navController)
        }
        composable(NavScreens.MIS_PENDIENTES.name) {
            PaseoPendienteScreen(navController)
        }
        composable(NavScreens.MIS_RECHAZADOS.name) {
            PaseoRechazadoScreen(navController)
        }
        composable(NavScreens.MIS_ACEPTADOS.name) {
            PaseoAceptadoScreen(navController)
        }
        composable(NavScreens.MIS_FINALIZADOS.name) {
            PaseoFinalizadoScreen(navController)
        }
        composable("${NavScreens.DETAIL_PET.name}/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id")!!
            DetailPetScreen(navController, id)
        }
        composable(NavScreens.MIS_PASEOS.name) {
            MisPaseosScreen(navController)
        }
        composable(NavScreens.MIS_REVIEW.name) {
            MisReviewScreen(navController)
        }
        composable(NavScreens.DETAIL_WALKER.name) {
            DetailWalkerScreen(navController)
        }
        composable(NavScreens.ADD_ADDRESS.name) {
            AddAddressScreen(navController)
        }
        composable(NavScreens.MIS_DIRECCIONES.name) {
            MisDireccionesScreen(navController)
        }
    }
}











