package com.example.pf_cliente.ui.screens.paseo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.example.pf_cliente.R
import com.example.pf_cliente.ui.screens.NavScreens
import com.example.pf_cliente.ui.viewmodels.WalkerViewModel

@Composable
fun PaseadorCercanoScreen(
    navController: NavHostController,
    vm: WalkerViewModel
) {
    val context = LocalContext.current
    val walkers by vm.walkers.collectAsState()
    val loading by vm.loading.collectAsState()

    LaunchedEffect(Unit) {
        vm.loadWalkersNearby(
            lat = "-17.7683908",
            lng = "-63.1855858"
        )
    }

    Scaffold { padding ->

        Column(
            modifier = Modifier.padding(padding)
        ) {

            Text(
                "Paseadores cercanos",
                fontSize = 22.sp,
                modifier = Modifier.padding(16.dp)
            )

            if (loading) {
                CircularProgressIndicator(modifier = Modifier.padding(20.dp))
            }

            LazyColumn {
                items(walkers) { walker ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                navController.navigate("${NavScreens.DETALLE_PASEADOR.name}/${walker.id}")
                            }
                            .padding(12.dp)
                    ) {

                        AsyncImage(
                            model = walker.photoUrl ?: "",
                            contentDescription = null,
                            error = painterResource(R.drawable.ic_launcher_foreground),
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                        )

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(walker.name, fontSize = 18.sp)
                            Text("★ ${walker.extras.rating_summary ?: 0}")
                        }
                    }
                }
            }
        }
    }
}
