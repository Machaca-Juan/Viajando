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
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.cuentas.data.local.CuentasDatabase
import com.example.viajando.feature.cuentas.data.local.SesionLocal
import com.example.viajando.feature.cuentas.ui.EstadoLogin
import com.example.viajando.feature.cuentas.ui.LoginViewModel
import androidx.compose.runtime.LaunchedEffect
import com.example.viajando.feature.cuentas.model.Rol
import com.example.viajando.feature.cuentas.ui.AdministracionUsuariosScreen
import com.example.viajando.feature.cuentas.ui.AdministracionUsuariosViewModel
import com.example.viajando.feature.cuentas.ui.EstadoAdministracionUsuarios

private const val LOGIN_DESDE_VIAJE = "viaje/login"
private const val ADMIN_USUARIOS = "cuentas/usuarios"
private val pestanas = listOf(
    "explorar" to "Explorar",
    "viaje" to "Viaje",
    "cuentas" to "Cuentas",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    val contexto = LocalContext.current.applicationContext

    val repositorioCuentas = remember(contexto) {
        UsuarioRepository(
            usuarioDao = CuentasDatabase.obtener(contexto).usuarioDao(),
            sesionLocal = SesionLocal(contexto)
        )
    }

    val login = viewModel<LoginViewModel> {
        LoginViewModel(repositorioCuentas)
    }

    val estadoLogin by login.estado.collectAsStateWithLifecycle()

    fun abrirAdministracion() {
        val sesion = login.estado.value as? EstadoLogin.Autenticado
        if (sesion?.usuario?.rol == Rol.ADMINISTRADOR &&
            navController.currentDestination?.route == "cuentas"
        ) {
            navController.navigate(ADMIN_USUARIOS) {
                launchSingleTop = true
            }
        }
    }

    val destinoActual by navController.currentBackStackEntryAsState()
    val rutaActual = destinoActual?.destination?.route ?: "explorar"
    val pestanaActual = when (rutaActual) {
        LOGIN_DESDE_VIAJE, ADMIN_USUARIOS -> "cuentas"
        else -> rutaActual
    }
    val indiceActual = pestanas.indexOfFirst { it.first == pestanaActual }.coerceAtLeast(0)

    Scaffold(
        topBar = {
            PrimaryTabRow(selectedTabIndex = indiceActual) {
                pestanas.forEach { (ruta, titulo) ->
                    Tab(
                        selected = ruta == pestanaActual,
                        text = { Text(titulo) },
                        onClick = {
                            if (ruta != pestanaActual) {
                                if (rutaActual == LOGIN_DESDE_VIAJE || rutaActual == ADMIN_USUARIOS) {
                                    navController.popBackStack()
                                }

                                if (navController.currentDestination?.route != ruta) {
                                    navController.navigate(ruta) {
                                        popUpTo("explorar") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        }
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
            composable("explorar") {
                ExplorarScreen()
            }

            composable("viaje") {
                when (val estado = estadoLogin) {
                    EstadoLogin.Restaurando -> Text("Recuperando sesión…")
                    EstadoLogin.Cerrando -> Text("Cerrando sesión…")

                    else -> {
                        val usuario = (estado as? EstadoLogin.Autenticado)?.usuario

                        ViajeScreen(
                            usuario = usuario,
                            onIniciarSesion = {
                                if (navController.currentDestination?.route == "viaje") {
                                    navController.navigate(LOGIN_DESDE_VIAJE) {
                                        launchSingleTop = true
                                    }
                                }
                            }
                        )
                    }
                }
            }

            composable(LOGIN_DESDE_VIAJE) {
                val autenticado = estadoLogin is EstadoLogin.Autenticado

                LaunchedEffect(autenticado) {
                    if (autenticado &&
                        navController.currentDestination?.route == LOGIN_DESDE_VIAJE
                    ) {
                        navController.popBackStack()
                    }
                }

                if (!autenticado) {
                    CuentasScreen(
                        login = login,
                        repositorio = repositorioCuentas,
                        onAdministrarUsuarios = { abrirAdministracion() }
                    )
                }
            }

            composable("cuentas") {
                CuentasScreen(
                    login = login,
                    repositorio = repositorioCuentas,
                    onAdministrarUsuarios = { abrirAdministracion() }
                )
            }

            composable(ADMIN_USUARIOS) {
                val sesion = estadoLogin as? EstadoLogin.Autenticado

                val estadoPantalla = when {
                    estadoLogin == EstadoLogin.Restaurando -> {
                        EstadoAdministracionUsuarios.Cargando
                    }

                    sesion == null || sesion.usuario.rol != Rol.ADMINISTRADOR -> {
                        EstadoAdministracionUsuarios.SinPermiso
                    }

                    else -> {
                        val adminViewModel = viewModel<AdministracionUsuariosViewModel>(
                            key = "admin-usuarios-${sesion.usuario.id}"
                        ) {
                            AdministracionUsuariosViewModel(repositorioCuentas)
                        }

                        val estado by adminViewModel.estado.collectAsStateWithLifecycle()
                        estado
                    }
                }

                AdministracionUsuariosScreen(
                    estado = estadoPantalla,
                    onVolver = { navController.popBackStack() }
                )
            }
        }
    }
}