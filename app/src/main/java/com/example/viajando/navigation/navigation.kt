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
import com.example.viajando.feature.cuentas.ui.EstadoMisNegocios
import com.example.viajando.feature.cuentas.ui.MisNegociosScreen
import com.example.viajando.feature.cuentas.ui.MisNegociosViewModel
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.navigationBarsPadding

private const val LOGIN_DESDE_VIAJE = "viaje/login"
private const val ADMIN_USUARIOS = "cuentas/usuarios"

private const val MIS_NEGOCIOS = "cuentas/mis-negocios"
private const val CUENTA_NEGOCIO = "negocio/cuenta"

private val pestanasViajero = listOf(
    "explorar" to "Explorar",
    "viaje" to "Viaje",
    "cuentas" to "Cuentas",
)

private val pestanasNegocio = listOf(
    MIS_NEGOCIOS to "Mis negocios",
    CUENTA_NEGOCIO to "Cuenta",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    val contexto = LocalContext.current.applicationContext

    val repositorioCuentas = remember(contexto) {
        val baseDeDatos = CuentasDatabase.obtener(contexto)

        UsuarioRepository(
            usuarioDao = baseDeDatos.usuarioDao(),
            sesionLocal = SesionLocal(contexto),
            negocioDao = baseDeDatos.negocioDao()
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

    fun abrirMisNegocios() {
        val sesion = login.estado.value as? EstadoLogin.Autenticado
        if (sesion?.usuario?.rol == Rol.RESPONSABLE_NEGOCIO &&
            navController.currentDestination?.route == "cuentas"
        ) {
            navController.navigate(MIS_NEGOCIOS) {
                launchSingleTop = true
            }
        }
    }

    fun abrirCuentaNegocio() {
        val sesion = login.estado.value as? EstadoLogin.Autenticado
        if (sesion?.usuario?.rol == Rol.RESPONSABLE_NEGOCIO &&
            navController.currentDestination?.route == MIS_NEGOCIOS
        ) {
            navController.navigate(CUENTA_NEGOCIO) {
                launchSingleTop = true
            }
        }
    }

    fun volverAlModoViajero() {
        if (!navController.popBackStack("cuentas", inclusive = false)) {
            navController.navigate("cuentas") {
                popUpTo("explorar") { inclusive = false }
                launchSingleTop = true
            }
        }
    }

    val destinoActual by navController.currentBackStackEntryAsState()
    val rutaActual = destinoActual?.destination?.route ?: "explorar"
    val enModoNegocio = rutaActual == MIS_NEGOCIOS || rutaActual == CUENTA_NEGOCIO
    val usuarioActual = (estadoLogin as? EstadoLogin.Autenticado)?.usuario
    val esResponsable = usuarioActual?.rol == Rol.RESPONSABLE_NEGOCIO
    val cambiandoSesion = estadoLogin == EstadoLogin.Restaurando ||
        estadoLogin == EstadoLogin.Cerrando

    LaunchedEffect(enModoNegocio, esResponsable, cambiandoSesion) {
        if (enModoNegocio && !esResponsable && !cambiandoSesion) {
            volverAlModoViajero()
        }
    }

    val pestanas = if (enModoNegocio) pestanasNegocio else pestanasViajero
    val pestanaActual = when (rutaActual) {
        LOGIN_DESDE_VIAJE, ADMIN_USUARIOS -> "cuentas"
        else -> rutaActual
    }
    val indiceActual = pestanas.indexOfFirst { it.first == pestanaActual }.coerceAtLeast(0)

    Scaffold(
        bottomBar = {
            if (!enModoNegocio || esResponsable) {
                PrimaryTabRow(
                    selectedTabIndex = indiceActual,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    pestanas.forEach { (ruta, titulo) ->
                        Tab(
                            selected = ruta == pestanaActual,
                            text = { Text(titulo) },
                            onClick = {
                                when {
                                    ruta == pestanaActual -> Unit
                                    enModoNegocio && ruta == CUENTA_NEGOCIO -> abrirCuentaNegocio()
                                    enModoNegocio -> {
                                        navController.popBackStack(MIS_NEGOCIOS, inclusive = false)
                                    }
                                    else -> {
                                        if (rutaActual != pestanaActual) {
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
                            }
                        )
                    }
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
                        onAdministrarUsuarios = { abrirAdministracion() },
                        onCambiarModoNegocio = { abrirMisNegocios() }
                    )
                }
            }

            composable("cuentas") {
                CuentasScreen(
                    login = login,
                    repositorio = repositorioCuentas,
                    onAdministrarUsuarios = { abrirAdministracion() },
                    onCambiarModoNegocio = { abrirMisNegocios() }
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

            composable(CUENTA_NEGOCIO) {
                if (esResponsable || cambiandoSesion) {
                    CuentasScreen(
                        login = login,
                        repositorio = repositorioCuentas,
                        onAdministrarUsuarios = { abrirAdministracion() },
                        onCambiarModoNegocio = { volverAlModoViajero() },
                        modoNegocio = true
                    )
                }
            }

            composable(MIS_NEGOCIOS) {
                val sesion = estadoLogin as? EstadoLogin.Autenticado

                when {
                    estadoLogin == EstadoLogin.Restaurando -> Text("Recuperando sesión…")

                    sesion == null || sesion.usuario.rol != Rol.RESPONSABLE_NEGOCIO -> {
                        Column {
                            Text("Tu cuenta no tiene permiso para gestionar negocios.")
                            TextButton(onClick = { navController.popBackStack() }) {
                                Text("Volver")
                            }
                        }
                    }

                    else -> {
                        val negociosViewModel = viewModel<MisNegociosViewModel>(
                            key = "mis-negocios-${sesion.usuario.id}"
                        ) {
                            MisNegociosViewModel(repositorioCuentas)
                        }

                        MisNegociosScreen(
                            viewModel = negociosViewModel,
                            onVolver = { abrirCuentaNegocio() }
                        )
                    }
                }
            }
        }
    }
}