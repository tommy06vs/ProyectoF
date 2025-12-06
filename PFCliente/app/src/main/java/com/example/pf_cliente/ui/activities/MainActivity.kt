package com.example.pf_cliente.ui.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pf_cliente.remote.retrofit.ClienteRepository
import com.example.pf_cliente.remote.retrofit.MascotaRepository
import com.example.pf_cliente.remote.retrofit.WalkerRepository
import com.example.pf_cliente.ui.screens.duenio.AddAddressScreen
import com.example.pf_cliente.ui.screens.mascota.CrearMascotaScreen
import com.example.pf_cliente.ui.screens.duenio.CreateClienteScreen
import com.example.pf_cliente.ui.screens.duenio.DetailClienteScreen
import com.example.pf_cliente.ui.screens.mascota.EditarMascotaScreen
import com.example.pf_cliente.ui.screens.paseo.HistorialPaseosScreen
import com.example.pf_cliente.ui.screens.duenio.LoginScreen
import com.example.pf_cliente.ui.screens.mascota.MisMascotaScreen
import com.example.pf_cliente.ui.screens.NavScreens
import com.example.pf_cliente.ui.screens.paseo.PaseoActualScreen
import com.example.pf_cliente.ui.screens.paseo.PaseosScreen
import com.example.pf_cliente.ui.screens.SplashScreen
import com.example.pf_cliente.ui.screens.duenio.DetalleDireccionScreen
import com.example.pf_cliente.ui.screens.duenio.StartScreen
import com.example.pf_cliente.ui.screens.duenio.MisDireccionesScreen
import com.example.pf_cliente.ui.screens.paseo.DetallePaseadorScreen
import com.example.pf_cliente.ui.screens.paseo.PaseadorCercanoScreen
import com.example.pf_cliente.ui.screens.paseo.RecorridoPaseoScreen
import com.example.pf_cliente.ui.screens.paseo.WalkPhotosScreen
import com.example.pf_cliente.ui.theme.PFClienteTheme
import com.example.pf_cliente.ui.viewmodels.WalkViewModel
import com.example.pf_cliente.ui.viewmodels.WalkViewModelFactory
import com.example.pf_cliente.ui.viewmodels.WalkerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PFClienteTheme {
                NavigacionApp()
            }
        }
    }
}

@Composable
fun NavigacionApp(){
    val navController = rememberNavController()
    val walkerVM: WalkerViewModel = viewModel()
    val vmWalk: WalkViewModel = viewModel(
        factory = WalkViewModelFactory(
            petRepo = MascotaRepository,
            clientRepo = ClienteRepository,
            walkerRepo = WalkerRepository
        )
    )
    NavHost(
        navController = navController,
        startDestination = NavScreens.SPLASH.name
    ) {
        composable(NavScreens.LOGIN.name) {
            LoginScreen(navController = navController)
        }
        composable(NavScreens.SPLASH.name) {
            SplashScreen(navController = navController)
        }
        composable(NavScreens.CREATE_CLIENTE.name) {
            CreateClienteScreen(navController = navController)
        }
        composable(NavScreens.START.name) {
            StartScreen(navController = navController)
        }
        composable(NavScreens.ADD_ADDRESS.name) {
            AddAddressScreen(navController = navController)
        }
        composable(NavScreens.MIS_DIRECCIONES.name) {
            MisDireccionesScreen(navController = navController)
        }
        composable ("${NavScreens.DETALLE_DIRECCION.name}/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            DetalleDireccionScreen(id = id, navController = navController)
        }
        composable(NavScreens.DETAIL_CLIENTE.name) {
            DetailClienteScreen(navController = navController)
        }


        //******************************************************************************************************************************
        //******************************************************************************************************************************
        composable(NavScreens.MIS_MASCOTAS.name) {
            MisMascotaScreen(navController = navController)
        }
        composable("${NavScreens.EDITAR_MASCOTA.name}/{petId}",
            arguments = listOf(navArgument("petId") { type = NavType.IntType })
        ){ backStackEntry ->
            val petId = backStackEntry.arguments?.getInt("petId")?: 0
            EditarMascotaScreen(navController, petId)
        }
        composable(NavScreens.CREAR_MASCOTA.name) {
            CrearMascotaScreen(navController = navController)
        }



        //******************************************************************************************************************************
        //******************************************************************************************************************************
        composable(NavScreens.PASEOS.name) {
            PaseosScreen(navController = navController)
        }
        composable(NavScreens.HISTORIAL_PASEO.name) {
            HistorialPaseosScreen(navController = navController)
        }
        composable(
            route = "${NavScreens.RECORRIDO_PASEO.name}/{walkId}",
            arguments = listOf(navArgument("walkId") { type = NavType.IntType })
        ) {
            val walkId = it.arguments!!.getInt("walkId")
            RecorridoPaseoScreen(navController, walkId)
        }
        composable(
            route = "${NavScreens.RECORRIDO_FOTO.name}/{walkId}",
            arguments = listOf(navArgument("walkId") { type = NavType.IntType })
        ) {
            val walkId = it.arguments!!.getInt("walkId")
            WalkPhotosScreen(navController, walkId)
        }

        composable(NavScreens.PASEO_ACTUAL.name) {
            PaseoActualScreen(navController = navController)
        }
        composable(NavScreens.PASEADOR_CERCANO.name) {
            PaseadorCercanoScreen(navController = navController, walkerVM)
        }
        composable(
            "${NavScreens.DETALLE_PASEADOR.name}/{walkerId}",
            arguments = listOf(navArgument("walkerId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkerId = backStackEntry.arguments?.getInt("walkerId") ?: 0
            DetallePaseadorScreen(
                navController = navController,
                walkerId = walkerId,
                walkerVM = walkerVM,
                walkVM = vmWalk  // <-- aquí pasas el ViewModel
            )
        }
    }
}





