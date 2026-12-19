package com.example.viajando.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.viajando.feature.cuentas.ui.CuentasScreen
import com.example.viajando.feature.explorar.ui.DetalleLugarScreen
import com.example.viajando.feature.explorar.ui.ExplorarScreen
import com.example.viajando.feature.explorar.ui.ExplorarGruposScreen
import com.example.viajando.feature.viaje.ui.ViajeScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.viajando.feature.cuentas.ui.EstadoLogin
import com.example.viajando.feature.cuentas.ui.LoginViewModel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.viajando.feature.cuentas.model.Rol
import com.example.viajando.feature.cuentas.ui.AdministracionUsuariosScreen
import com.example.viajando.feature.cuentas.ui.AdministracionUsuariosViewModel
import com.example.viajando.feature.cuentas.ui.EstadoAdministracionUsuarios
import com.example.viajando.feature.cuentas.ui.EstadoMisNegocios
import com.example.viajando.feature.cuentas.ui.MisNegociosScreen
import com.example.viajando.feature.cuentas.ui.MisNegociosViewModel
import com.example.viajando.feature.cuentas.ui.PropuestasLugarScreen
import com.example.viajando.feature.cuentas.ui.PropuestasLugarViewModel
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.theme.ViajandoEspacios
import androidx.compose.foundation.layout.Column

private const val LOGIN_DESDE_VIAJE = "viaje/login"
private const val ADMIN_USUARIOS = "cuentas/usuarios"

private const val MIS_NEGOCIOS = "cuentas/mis-negocios"
private const val CUENTA_NEGOCIO = "negocio/cuenta"
private const val PROPUESTAS_CUENTA = "cuentas/propuestas?nueva={nueva}"
private const val PROPUESTAS_NEGOCIO = "negocio/propuestas?nueva={nueva}"

private const val DETALLE_LUGAR = "explorar/lugar/{lugarId}"
private const val EXPLORAR_GRUPOS = "explorar/grupos"

private val pestanasViajero = listOf(
    "explorar" to "Explorar",
    "viaje" to "Viaje",
    "cuentas" to "Cuentas",
)

private val pestanasNegocio = listOf(
    MIS_NEGOCIOS to "Mis negocios",
    CUENTA_NEGOCIO to "Cuenta",
)

private fun pestanaDeRuta(ruta: String): String = when (ruta) {
    LOGIN_DESDE_VIAJE -> "viaje"
    ADMIN_USUARIOS, PROPUESTAS_CUENTA -> "cuentas"
    PROPUESTAS_NEGOCIO -> CUENTA_NEGOCIO
    DETALLE_LUGAR, EXPLORAR_GRUPOS -> "explorar"
    else -> ruta
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val foco = LocalFocusManager.current
    val teclado = LocalSoftwareKeyboardController.current

    fun cerrarEdicion() {
        foco.clearFocus(force = true)
        teclado?.hide()
    }

    val login = hiltViewModel<LoginViewModel>()

    val estadoLogin by login.estado.collectAsStateWithLifecycle()
    var sesionEstabaActiva by remember {
        mutableStateOf(estadoLogin is EstadoLogin.Autenticado)
    }

    LaunchedEffect(estadoLogin) {
        val sesionActiva = estadoLogin is EstadoLogin.Autenticado
        if (!sesionEstabaActiva && sesionActiva &&
            navController.currentDestination?.route == "cuentas"
        ) {
            navController.navigate("explorar") {
                popUpTo("explorar") { inclusive = false }
                launchSingleTop = true
            }
        }
        sesionEstabaActiva = sesionActiva
    }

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

    fun abrirPropuestas(nueva: Boolean) {
        if (login.estado.value !is EstadoLogin.Autenticado) return
        val ruta = when (navController.currentDestination?.route) {
            "cuentas" -> PROPUESTAS_CUENTA
            CUENTA_NEGOCIO -> PROPUESTAS_NEGOCIO
            else -> return
        }
        navController.navigate(ruta.replace("{nueva}", nueva.toString())) {
            launchSingleTop = true
        }
    }

    fun volverAlModoViajero() {
        cerrarEdicion()
        if (!navController.popBackStack("cuentas", inclusive = false)) {
            navController.navigate("cuentas") {
                popUpTo("explorar") { inclusive = false }
                launchSingleTop = true
            }
        }
    }

    val destinoActual by navController.currentBackStackEntryAsState()
    val rutaActual = destinoActual?.destination?.route ?: "explorar"
    val enModoNegocio = rutaActual == MIS_NEGOCIOS || pestanaDeRuta(rutaActual) == CUENTA_NEGOCIO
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
    val pestanaActual = pestanaDeRuta(rutaActual)

    fun irAPestana(ruta: String) {
        val origen = navController.currentDestination?.route ?: return
        val pestanaOrigen = pestanaDeRuta(origen)
        when {
            ruta == pestanaOrigen && origen != ruta -> {
                cerrarEdicion()
                navController.popBackStack(ruta, inclusive = false)
            }
            ruta == pestanaOrigen -> Unit
            origen == MIS_NEGOCIOS && ruta == CUENTA_NEGOCIO -> {
                cerrarEdicion()
                abrirCuentaNegocio()
            }
            pestanaOrigen == CUENTA_NEGOCIO && ruta == MIS_NEGOCIOS -> {
                cerrarEdicion()
                navController.popBackStack(MIS_NEGOCIOS, inclusive = false)
            }
            else -> {
                cerrarEdicion()
                if (origen != pestanaOrigen) {
                    navController.popBackStack(pestanaOrigen, inclusive = false)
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

    fun abrirDetalleLugar(lugarId: Long) {
        if (navController.currentDestination?.route == "explorar") {
            navController.navigate("explorar/lugar/$lugarId") {
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (!enModoNegocio || esResponsable) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        pestanas.forEach { (ruta, titulo) ->
                            val usaTurquesa = ruta == "explorar" || ruta == "viaje"
                            val esquema = MaterialTheme.colorScheme
                            val icono = when (ruta) {
                                "explorar" -> Icons.Outlined.Explore
                                "viaje" -> Icons.Outlined.Map
                                "cuentas" -> Icons.Outlined.Person
                                MIS_NEGOCIOS -> Icons.Outlined.Storefront
                                else -> Icons.Outlined.AccountCircle
                            }
                            NavigationBarItem(
                                selected = ruta == pestanaActual,
                                icon = { Icon(icono, contentDescription = null) },
                                label = { Text(titulo) },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = if (usaTurquesa) esquema.tertiaryContainer else esquema.secondaryContainer,
                                    selectedIconColor = if (usaTurquesa) esquema.onTertiaryContainer else esquema.onSecondaryContainer,
                                    selectedTextColor = esquema.onSurface,
                                    unselectedIconColor = esquema.onSurfaceVariant,
                                    unselectedTextColor = esquema.onSurfaceVariant,
                                ),
                                onClick = { irAPestana(ruta) }
                            )
                        }
                    }
                }
            }
        },
    ) { espacioInterior ->
        NavHost(
            navController = navController,
            startDestination = "explorar",
            modifier = Modifier.padding(espacioInterior).consumeWindowInsets(espacioInterior),
        ) {
            composable("explorar") {
                ExplorarScreen(
                    onPlanificarViaje = { irAPestana("viaje") },
                    onAbrirLugar = { lugarId -> abrirDetalleLugar(lugarId) },
                    onAbrirGrupos = {
                        if (navController.currentDestination?.route == "explorar") {
                            navController.navigate(EXPLORAR_GRUPOS) { launchSingleTop = true }
                        }
                    },
                )
            }

            composable(EXPLORAR_GRUPOS) {
                ExplorarGruposScreen(onVolver = { navController.popBackStack() })
            }

            composable(
                route = DETALLE_LUGAR,
                arguments = listOf(navArgument("lugarId") { type = NavType.LongType }),
            ) {
                DetalleLugarScreen(onVolver = { navController.popBackStack() })
            }

            composable("viaje") {
                when (val estado = estadoLogin) {
                    EstadoLogin.Restaurando, EstadoLogin.Cerrando -> Column {
                        ViajandoPageTitle("Mis viajes")
                        Text(
                            if (estado == EstadoLogin.Restaurando) "Recuperando sesión…" else "Cerrando sesión…",
                            modifier = Modifier.padding(ViajandoEspacios.pantalla),
                        )
                    }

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
                        onAdministrarUsuarios = { abrirAdministracion() },
                        onCambiarModoNegocio = { abrirMisNegocios() },
                        onAbrirPropuestas = { abrirPropuestas(it) },
                    )
                }
            }

            composable("cuentas") {
                CuentasScreen(
                    login = login,
                    onAdministrarUsuarios = { abrirAdministracion() },
                    onCambiarModoNegocio = { abrirMisNegocios() },
                    onAbrirPropuestas = { abrirPropuestas(it) },
                )
            }

            listOf(PROPUESTAS_CUENTA, PROPUESTAS_NEGOCIO).forEach { ruta ->
                composable(
                    route = ruta,
                    arguments = listOf(navArgument("nueva") {
                        type = NavType.BoolType
                        defaultValue = false
                    }),
                ) {
                    val usuario = (estadoLogin as? EstadoLogin.Autenticado)?.usuario
                    if (usuario != null) {
                        val viewModel = hiltViewModel<PropuestasLugarViewModel>(key = "propuestas-${usuario.id}")
                        PropuestasLugarScreen(viewModel, onVolver = { navController.popBackStack() })
                    } else if (cambiandoSesion) {
                        Column {
                            ViajandoPageTitle("Mis propuestas")
                            Text("Recuperando sesión…", modifier = Modifier.padding(ViajandoEspacios.pantalla))
                        }
                    } else {
                        LaunchedEffect(Unit) {
                            if (navController.currentDestination?.route == ruta) navController.popBackStack()
                        }
                    }
                }
            }

            composable(ADMIN_USUARIOS) {
                val sesion = estadoLogin as? EstadoLogin.Autenticado

                val adminViewModel = if (sesion?.usuario?.rol == Rol.ADMINISTRADOR) {
                    hiltViewModel<AdministracionUsuariosViewModel>(key = "admin-usuarios-${sesion.usuario.id}")
                } else null

                val estadoPantalla = when {
                    estadoLogin == EstadoLogin.Restaurando -> {
                        EstadoAdministracionUsuarios.Cargando
                    }

                    sesion == null || sesion.usuario.rol != Rol.ADMINISTRADOR -> {
                        EstadoAdministracionUsuarios.SinPermiso
                    }

                    else -> {
                        val estado by adminViewModel!!.estado.collectAsStateWithLifecycle()
                        estado
                    }
                }

                AdministracionUsuariosScreen(
                    estado = estadoPantalla,
                    onCambiarRol = { usuario -> adminViewModel?.cambiarRol(usuario) },
                    onResolverSolicitud = { id, aprobada -> adminViewModel?.resolverSolicitud(id, aprobada) },
                    onResolverFicha = { id, publicar, motivo -> adminViewModel?.resolverFicha(id, publicar, motivo) },
                    onReintentar = { adminViewModel?.cargar() },
                    onVolver = { navController.popBackStack() }
                )
            }

            composable(CUENTA_NEGOCIO) {
                if (esResponsable || cambiandoSesion) {
                    CuentasScreen(
                        login = login,
                        onAdministrarUsuarios = { abrirAdministracion() },
                        onCambiarModoNegocio = { volverAlModoViajero() },
                        onAbrirPropuestas = { abrirPropuestas(it) },
                        modoNegocio = true,
                    )
                }
            }

            composable(MIS_NEGOCIOS) {
                val sesion = estadoLogin as? EstadoLogin.Autenticado

                when {
                    estadoLogin == EstadoLogin.Restaurando -> Column {
                        ViajandoPageTitle("Mis negocios")
                        Text("Recuperando sesión…", modifier = Modifier.padding(ViajandoEspacios.pantalla))
                    }

                    sesion == null || sesion.usuario.rol != Rol.RESPONSABLE_NEGOCIO -> {
                        Column {
                            ViajandoPageTitle("Mis negocios")
                            Column(modifier = Modifier.padding(ViajandoEspacios.pantalla)) {
                                Text("Tu cuenta no tiene permiso para gestionar negocios.")
                                ViajandoBackButton(
                                    texto = "Volver",
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier.padding(top = ViajandoEspacios.pequeno),
                                )
                            }
                        }
                    }

                    else -> {
                        val negociosViewModel = hiltViewModel<MisNegociosViewModel>(key = "mis-negocios-${sesion.usuario.id}")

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
