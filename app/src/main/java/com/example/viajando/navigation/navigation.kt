package com.example.viajando.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.viajando.feature.cuentas.ui.CuentasScreen
import com.example.viajando.feature.explorar.ui.ExplorarScreen
import com.example.viajando.feature.viaje.ui.ViajeScreen

private val pestanas = listOf(
    "explorar" to "Explorar",
    "viaje" to "Viaje",
    "cuentas" to "Cuentas",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val destinoActual by navController.currentBackStackEntryAsState()
    val rutaActual = destinoActual?.destination?.route ?: "explorar"
    val indiceActual = pestanas.indexOfFirst { it.first == rutaActual }.coerceAtLeast(0)

    Scaffold(
        topBar = {
            PrimaryTabRow(selectedTabIndex = indiceActual) {
                pestanas.forEach { (ruta, titulo) ->
                    Tab(
                        selected = ruta == rutaActual,
                        text = { Text(titulo) },
                        onClick = {
                            if (ruta != rutaActual) {
                                navController.navigate(ruta) {
                                    popUpTo("explorar") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                    )
                }
            }
        },
    ) { espacioInterior ->
        NavHost(
            navController = navController,
            startDestination = "explorar",
            modifier = Modifier.padding(espacioInterior),
        ) {
            composable("explorar") { ExplorarScreen() }
            composable("viaje") { ViajeScreen() }
            composable("cuentas") { CuentasScreen() }
        }
    }
}