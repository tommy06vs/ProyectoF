package com.example.pf_paseador.ui.screens.walker

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.pf_paseador.R
import com.example.pf_paseador.ui.screens.NavScreens
import com.example.pf_paseador.ui.screens.navGraphViewModel
import com.example.pf_paseador.ui.viewmodels.WalkerViewModel
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailWalkerScreen(
    navController: NavController
) {

    val vm: WalkerViewModel = navController.navGraphViewModel("main_graph")
    val cliente by vm.walker.collectAsState()
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(true) {
//        delay(500)
        vm.cargarPerfil()
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val part = prepareImagePart(context, it)
            vm.uploadPhoto( part) {
                vm.cargarPerfil()
                // 🔥 NUEVO: Avisar que cambió
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set("pet_updated", true)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Opciones")
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Cerrar sesión") },
                            onClick = {
                                vm.logout(context)
                                navController.navigate(NavScreens.LOGIN.name) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val fotoSegura = cliente?.photoUrl
                ?.takeIf { it.isNotBlank() && it != "null" }
                ?.let { "$it?ts=${System.currentTimeMillis()}" }
//                ?.let { "https://apimascotas.jmacboy.com$it?ts=${System.currentTimeMillis()}" }

            val realPhotoUrl = cliente?.photoUrl?.let { "$it?ts=${System.currentTimeMillis()}" }
            // Imagen circular grande
            AsyncImage(
//                model = cliente?.photoUrl ?: "",
                model = fotoSegura,
                contentDescription = "Foto del cliente",
                modifier = Modifier
                    .size(180.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color.Gray, CircleShape)
                    .clickable { pickImageLauncher.launch("image/*") },
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.ic_launcher_foreground),
                error = painterResource(R.drawable.ic_launcher_foreground)
            )

            Spacer(modifier = Modifier.height(20.dp))

            cliente?.let {
                var name by remember { mutableStateOf(it.name) }
//                var email by remember { mutableStateOf(it.email) }
//                var role by remember { mutableStateOf(it.role) }
//                var id by remember { mutableStateOf(it.id) }

                Text(
                    "Nombre: ${it.name}",
                    fontSize = 24.sp
                )

                Spacer(Modifier.height(9.dp))

                Text(
                    "Email: ${it.email}",
                    fontSize = 24.sp
                )
                Spacer(Modifier.height(9.dp))

                Text("Rol: ${it.role}",
                    fontSize = 24.sp)
                Spacer(Modifier.height(9.dp))

                Text("ID: ${it.id}",
                    fontSize = 24.sp
                )
            }
        }
    }
}

fun prepareImagePart(context: Context, imageUri: Uri): MultipartBody.Part {
    val file = getFileFromUri(context, imageUri)
    val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
    return MultipartBody.Part.createFormData("photo", file.name, requestFile)
}

fun getFileFromUri(context: Context, uri: Uri): File {
    val input = context.contentResolver.openInputStream(uri)!!
    val tempFile = File.createTempFile("upload_", ".jpg", context.cacheDir)
    tempFile.outputStream().use { output ->
        input.copyTo(output)
    }
    return tempFile
}