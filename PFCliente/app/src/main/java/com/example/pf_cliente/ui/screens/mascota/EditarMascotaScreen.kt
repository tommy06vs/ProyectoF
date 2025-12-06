package com.example.pf_cliente.ui.screens.mascota

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.pf_cliente.R
import com.example.pf_cliente.ui.viewmodels.ClienteViewModel
import com.example.pf_cliente.ui.viewmodels.MascotaViewModel
import kotlinx.coroutines.delay
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import kotlin.let

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarMascotaScreen(
    navController: NavController,
    petId: Int,
    vm: MascotaViewModel = viewModel(),
) {
    val vmClient: ClienteViewModel = viewModel()
    val context = LocalContext.current
    val cliente by vmClient.clienteCreado.collectAsState()
    val petState by vm.selectMascota.collectAsState()
    val loading = vm.loading
    val msg = vm.message
    var isEditMode by remember { mutableStateOf(false) }
    var deleteSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(petId) {
        vm.loadPet(petId)
        vmClient.cargarPerfil()
    }

    if (deleteSuccess) {
        LaunchedEffect(Unit) {
            delay(500)
            navController.previousBackStackEntry
                ?.savedStateHandle
                ?.set("delete_success", true)
            navController.popBackStack()
        }
    }
    val pickImageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val part = prepareImagePart(context, it)
            vm.uploadPhoto(petId, part) {
                vm.loadPet(petId)
                // 🔥 NUEVO: Avisar que cambió
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set("pet_updated", true)
            }
        }
    }

    val mascota = petState
    if (mascota == null) {
        Text("Cargando mascota...")
        return
    }
    petState?.let { mascota  ->
        var name by remember { mutableStateOf(mascota.name) }
        var type by remember { mutableStateOf(mascota.species) }
        var notes by remember(mascota) { mutableStateOf(mascota.notes) }
        var photoUrl by remember(mascota) { mutableStateOf(mascota.photoUrl) }

        // 🔥 Cuando cambia la foto en el ViewModel, recargamos el estado local
        LaunchedEffect(petState?.photoUrl) {
            photoUrl = petState?.photoUrl
        }
        Scaffold (
            topBar = {
                TopAppBar(
                    title = { Text(if (isEditMode) "Editar Mascota" else mascota.name) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    },
                    actions = {
                        Row (
                            verticalAlignment = Alignment.CenterVertically
                        ){
                            Text(cliente?.name ?: "", fontSize = 16.sp, color = Color.White)

                            Spacer(modifier = Modifier.width(1.dp))

                            IconButton(
                                onClick = {
                                    Toast.makeText(context, "Perfil ${cliente?.name}", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                AsyncImage(
                                    model = cliente?.photoUrl ?: "",
                                    contentDescription = "Foto del usuario",
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, Color.Gray, CircleShape),
                                    contentScale = ContentScale.Crop,
                                    error = painterResource(R.drawable.ic_launcher_foreground)
                                )
                            }
                        }
                    }
                )
            }
        ){ padding ->
            Column(
                Modifier.padding(padding)
                    .padding(10.dp)
            ) {

                Text("Editar Mascota", fontSize = 28.sp)

                Spacer(Modifier.height(20.dp))

                val realPhotoUrl = mascota.photoUrl?.let { "$it?ts=${System.currentTimeMillis()}" }
                // FOTO
                if (photoUrl != null) {
                    AsyncImage(
                        model = realPhotoUrl,
                        contentDescription = null,
                        error = painterResource(R.drawable.ic_launcher_foreground),
                        modifier = Modifier
                            .size(180.dp)
                            .clip(CircleShape)
                            .clickable { pickImageLauncher.launch("image/*") }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .clip(CircleShape)
                            .clickable { pickImageLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = mascota.photoUrl,
                            contentDescription = "Foto de mascota",
                            modifier = Modifier.matchParentSize(),
                            contentScale = ContentScale.Crop,
                            error = painterResource(R.drawable.ic_launcher_foreground),
                            placeholder = painterResource(R.drawable.ic_launcher_foreground)
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") })
                OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Tipo") })
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notas") })
                Text("(notas) no se puede modificar verifica la api", fontSize = 7.sp)

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = {
                        vm.updatePet(petId, name, type, notes)

                        // 🔥 NUEVO
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("pet_updated", true)

                        Toast.makeText(context, "Actualizando mascota...", Toast.LENGTH_SHORT).show()
                        isEditMode = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Guardar Cambios")
                }

                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = {
                        vm.deletePet(petId)
                        Toast.makeText(context, "Eliminando mascota...", Toast.LENGTH_SHORT).show()
                        deleteSuccess = true

                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(Color.Red)
                ) {
                    Text("Eliminar Mascota", color = Color.White)
                }

                Spacer(Modifier.height(3.dp))

                if (loading) CircularProgressIndicator()

                if (msg.isNotEmpty()) {
                    Text(msg, color = Color.Green)
                }
            }
        }
    } ?: Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator() // Muestra un indicador de carga si la mascota es nula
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
