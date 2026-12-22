package com.example.viajando.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import com.example.viajando.feature.explorar.ui.MapaScreen
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.ManageAccounts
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
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.viajando.feature.cuentas.model.Rol
import com.example.viajando.feature.cuentas.model.Usuario
import com.example.viajando.feature.cuentas.ui.FavoritosScreen
import com.example.viajando.feature.cuentas.ui.FavoritosViewModel
import com.example.viajando.feature.cuentas.ui.ItinerariosGuardadosScreen
import com.example.viajando.feature.cuentas.ui.ItinerariosGuardadosViewModel
import com.example.viajando.feature.cuentas.ui.AdministracionUsuariosScreen
import com.example.viajando.feature.cuentas.ui.AdministracionUsuariosViewModel
import com.example.viajando.feature.cuentas.ui.EstadoAdministracionUsuarios
import com.example.viajando.feature.cuentas.ui.EstadoMisNegocios
import com.example.viajando.feature.cuentas.ui.MisNegociosScreen
import com.example.viajando.feature.cuentas.ui.MisNegociosViewModel
import com.example.viajando.feature.cuentas.ui.PropuestasLugarScreen
import com.example.viajando.feature.cuentas.ui.PropuestasLugarViewModel
import com.example.viajando.feature.cuentas.ui.EstadoSolicitudResponsable
import com.example.viajando.feature.cuentas.ui.SolicitudNegocioScreen
import com.example.viajando.feature.cuentas.ui.SolicitudResponsableViewModel
import com.example.viajando.feature.ubicacion.UbigeosViewModel
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.theme.ViajandoEspacios
import androidx.compose.foundation.layout.Column
import com.example.viajando.feature.explorar.ui.ListaGrupo

private const val LOGIN_DESDE_VIAJE = "viaje/login"
private const val ADMIN_USUARIOS = "cuentas/usuarios"
private const val CUENTA_ADMIN = "administracion/cuenta"

private const val MIS_NEGOCIOS = "cuentas/mis-negocios"
private const val CUENTA_NEGOCIO = "negocio/cuenta"
private const val PROPUESTAS_CUENTA = "cuentas/propuestas?nueva={nueva}"
private const val PROPUESTAS_NEGOCIO = "negocio/propuestas?nueva={nueva}"
private const val PROPUESTAS_ADMIN = "administracion/propuestas?nueva={nueva}"
private const val SOLICITUD_NEGOCIO = "cuentas/solicitud-negocio"

private const val DETALLE_LUGAR = "explorar/lugar/{lugarId}"
private const val EXPLORAR_GRUPOS = "explorar/grupos"
private const val EXPLORAR_MAPA = "explorar/mapa"

private val pestanasViajero = listOf(
    "explorar" to "Explorar",
    "viaje" to "Viaje",
    "cuentas" to "Cuentas",
)

private val pestanasNegocio = listOf(
    MIS_NEGOCIOS to "Mis negocios",
    CUENTA_NEGOCIO to "Cuenta",
)

private val pestanasAdministracion = listOf(
    ADMIN_USUARIOS to "Administración",
    CUENTA_ADMIN to "Cuenta",
)

private fun pestanaDeRuta(ruta: String): String = when (ruta) {
    LOGIN_DESDE_VIAJE -> "viaje"
    PROPUESTAS_CUENTA, SOLICITUD_NEGOCIO -> "cuentas"
    PROPUESTAS_NEGOCIO -> CUENTA_NEGOCIO
    DETALLE_LUGAR, EXPLORAR_GRUPOS, EXPLORAR_MAPA -> "explorar"
    else -> when {
        ruta.startsWith("cuentas/favoritos") || ruta.startsWith("cuentas/itinerarios") -> "cuentas"
        ruta.startsWith("negocio/favoritos") || ruta.startsWith("negocio/itinerarios") -> CUENTA_NEGOCIO
        ruta.startsWith("administracion/") -> CUENTA_ADMIN
        else -> ruta
    }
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
    fun usuarioConRol(rol: Rol?): Usuario? {
        val usuario = (estadoLogin as? EstadoLogin.Autenticado)?.usuario
        return usuario?.takeIf { rol == null || it.rol == rol }
    }

    var sesionEstabaActiva by remember {
        mutableStateOf(estadoLogin is EstadoLogin.Autenticado)
    }
    var correoSolicitudTrasRegistro by rememberSaveable { mutableStateOf<String?>(null) }

    fun abrirSolicitudNegocio() {
        if (usuarioConRol(Rol.USUARIO) != null && navController.currentDestination?.route == "cuentas") {
            cerrarEdicion()
            navController.navigate(SOLICITUD_NEGOCIO) {
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(estadoLogin, correoSolicitudTrasRegistro) {
        val usuario = usuarioConRol(null)
        if (usuario != null) {
            val ruta = navController.currentDestination?.route
            val vieneDeRegistroNegocio = usuario.rol == Rol.USUARIO &&
                usuario.correo.equals(correoSolicitudTrasRegistro, ignoreCase = true)
            when {
                vieneDeRegistroNegocio && (ruta == "cuentas" || ruta == LOGIN_DESDE_VIAJE) -> {
                    correoSolicitudTrasRegistro = null
                    if (ruta == LOGIN_DESDE_VIAJE) {
                        navController.navigate("cuentas") {
                            popUpTo("explorar")
                            launchSingleTop = true
                        }
                    }
                    abrirSolicitudNegocio()
                }
                ruta == LOGIN_DESDE_VIAJE -> {
                    correoSolicitudTrasRegistro = null
                    navController.popBackStack()
                }
                !sesionEstabaActiva && ruta == "cuentas" -> {
                    correoSolicitudTrasRegistro = null
                    navController.navigate("explorar") {
                        popUpTo("explorar")
                        launchSingleTop = true
                    }
                }
            }
        }
        sesionEstabaActiva = usuario != null
    }

    fun abrirAdministracion() {
        val sesion = login.estado.value as? EstadoLogin.Autenticado
        if (sesion?.usuario?.rol == Rol.ADMINISTRADOR &&
            navController.currentDestination?.route == "cuentas"
        ) {
            cerrarEdicion()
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

    fun abrirCuentaDelModo() {
        val sesion = login.estado.value as? EstadoLogin.Autenticado
        val cuenta = when (navController.currentDestination?.route) {
            MIS_NEGOCIOS -> CUENTA_NEGOCIO.takeIf { sesion?.usuario?.rol == Rol.RESPONSABLE_NEGOCIO }
            ADMIN_USUARIOS -> CUENTA_ADMIN.takeIf { sesion?.usuario?.rol == Rol.ADMINISTRADOR }
            else -> null
        } ?: return
        cerrarEdicion()
        navController.navigate(cuenta) {
            launchSingleTop = true
        }
    }

    fun abrirPropuestas(nueva: Boolean) {
        if (login.estado.value !is EstadoLogin.Autenticado) return
        val ruta = when (navController.currentDestination?.route) {
            "cuentas" -> PROPUESTAS_CUENTA
            CUENTA_NEGOCIO -> PROPUESTAS_NEGOCIO
            CUENTA_ADMIN -> PROPUESTAS_ADMIN
            else -> return
        }
        navController.navigate(ruta.replace("{nueva}", nueva.toString())) {
            launchSingleTop = true
        }
    }

    fun abrirGuardados(seccion: String) {
        if (login.estado.value !is EstadoLogin.Autenticado) return
        val prefijo = when (navController.currentDestination?.route) {
            "cuentas" -> "cuentas"
            CUENTA_NEGOCIO -> "negocio"
            CUENTA_ADMIN -> "administracion"
            else -> return
        }
        cerrarEdicion()
        navController.navigate("$prefijo/$seccion") { launchSingleTop = true }
    }

    fun volverAlModoViajero() {
        if (navController.currentDestination?.route == "cuentas") return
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
    val pestanaActual = pestanaDeRuta(rutaActual)
    val enModoNegocio = pestanaActual == MIS_NEGOCIOS || pestanaActual == CUENTA_NEGOCIO
    val enModoAdministracion = pestanaActual == ADMIN_USUARIOS || pestanaActual == CUENTA_ADMIN
    val usuarioActual = (estadoLogin as? EstadoLogin.Autenticado)?.usuario
    val esResponsable = usuarioActual?.rol == Rol.RESPONSABLE_NEGOCIO
    val esAdministrador = usuarioActual?.rol == Rol.ADMINISTRADOR
    val tieneAccesoAlModo = (!enModoNegocio || esResponsable) && (!enModoAdministracion || esAdministrador)
    val cambiandoSesion = estadoLogin == EstadoLogin.Restaurando ||
            estadoLogin == EstadoLogin.Cerrando

    LaunchedEffect(tieneAccesoAlModo, cambiandoSesion) {
        if (!tieneAccesoAlModo && !cambiandoSesion) {
            volverAlModoViajero()
        }
    }

    val pestanas = when {
        enModoNegocio -> pestanasNegocio
        enModoAdministracion -> pestanasAdministracion
        else -> pestanasViajero
    }

    fun irAPestana(ruta: String) {
        val origen = navController.currentDestination?.route ?: return
        val pestanaOrigen = pestanaDeRuta(origen)
        when {
            ruta == pestanaOrigen && origen != ruta -> {
                cerrarEdicion()
                navController.popBackStack(ruta, inclusive = false)
            }
            ruta == pestanaOrigen -> Unit
            (origen == MIS_NEGOCIOS && ruta == CUENTA_NEGOCIO) ||
                (origen == ADMIN_USUARIOS && ruta == CUENTA_ADMIN) -> abrirCuentaDelModo()
            (pestanaOrigen == CUENTA_NEGOCIO && ruta == MIS_NEGOCIOS) ||
                (pestanaOrigen == CUENTA_ADMIN && ruta == ADMIN_USUARIOS) -> {
                cerrarEdicion()
                navController.popBackStack(ruta, inclusive = false)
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
        val ruta = navController.currentDestination?.route
        if (ruta == "explorar" || ruta == EXPLORAR_GRUPOS || ruta == EXPLORAR_MAPA) {
            navController.navigate("explorar/lugar/$lugarId") {
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (tieneAccesoAlModo) {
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
                                ADMIN_USUARIOS -> Icons.Outlined.ManageAccounts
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
                    onAbrirMapa = { navController.navigate(EXPLORAR_MAPA) { launchSingleTop = true } },
                    onAbrirGrupos = {
                        if (navController.currentDestination?.route == "explorar") {
                            navController.navigate(EXPLORAR_GRUPOS) { launchSingleTop = true }
                        }
                    },
                )
            }
            composable(EXPLORAR_MAPA) {
                MapaScreen(
                    onVolver = { navController.popBackStack() },
                    onAbrirLugar = { abrirDetalleLugar(it) },
                )
            }

            composable(EXPLORAR_GRUPOS) {
                ExplorarGruposScreen(onVolver = { navController.popBackStack() }) { grupo ->
                    ListaGrupo(grupo, onAbrirLugar = { abrirDetalleLugar(it) })
                }
            }

            composable(
                route = DETALLE_LUGAR,
                arguments = listOf(navArgument("lugarId") { type = NavType.LongType }),
            ) {
                DetalleLugarScreen(
                    onVolver = { navController.popBackStack() },
                    usuarioId = usuarioActual?.id,
                    onSesionVencida = {
                        usuarioActual?.id?.let(login::sesionVencida)
                        if (navController.currentDestination?.route == DETALLE_LUGAR) irAPestana("cuentas")
                    },
                )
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
                if (estadoLogin !is EstadoLogin.Autenticado) {
                    CuentasScreen(
                        login = login,
                        onCambiarModoAdministracion = { abrirAdministracion() },
                        onCambiarModoNegocio = { abrirMisNegocios() },
                        onAbrirSolicitudNegocio = { abrirSolicitudNegocio() },
                        onPrepararSolicitudTrasRegistro = { correoSolicitudTrasRegistro = it },
                        onAbrirPropuestas = { abrirPropuestas(it) },
                        onFavoritos = { abrirGuardados("favoritos") },
                        onItinerarios = { abrirGuardados("itinerarios") },
                    )
                }
            }

            composable("cuentas") {
                CuentasScreen(
                    login = login,
                    onCambiarModoAdministracion = { abrirAdministracion() },
                    onCambiarModoNegocio = { abrirMisNegocios() },
                    onAbrirSolicitudNegocio = { abrirSolicitudNegocio() },
                    onPrepararSolicitudTrasRegistro = { correoSolicitudTrasRegistro = it },
                    onAbrirPropuestas = { abrirPropuestas(it) },
                    onFavoritos = { abrirGuardados("favoritos") },
                    onItinerarios = { abrirGuardados("itinerarios") },
                )
            }

            composable(SOLICITUD_NEGOCIO) {
                val usuario = usuarioConRol(Rol.USUARIO)
                if (usuario != null) {
                    val solicitud = hiltViewModel<SolicitudResponsableViewModel>(key = "solicitud-negocio-${usuario.id}")
                    val estado by solicitud.estado.collectAsStateWithLifecycle()
                    val ubicaciones = hiltViewModel<UbigeosViewModel>()
                    val ubigeos by ubicaciones.estado.collectAsStateWithLifecycle()
                    LaunchedEffect(usuario.id) { solicitud.cargar() }
                    LaunchedEffect(estado) {
                        if (estado == EstadoSolicitudResponsable.SesionVencida) login.sesionVencida(usuario.id)
                    }
                    SolicitudNegocioScreen(
                        estado = estado,
                        onEnviar = solicitud::solicitar,
                        onActualizar = solicitud::cargar,
                        onVolver = { navController.popBackStack() },
                        ubigeos = ubigeos,
                        onRecargarUbigeos = ubicaciones::cargar,
                    )
                } else if ((estadoLogin == EstadoLogin.Restaurando) || (estadoLogin == EstadoLogin.Cerrando)) {
                    Text("Recuperando sesión…", modifier = Modifier.padding(ViajandoEspacios.pantalla))
                } else {
                    LaunchedEffect(Unit) {
                        if (navController.currentDestination?.route == SOLICITUD_NEGOCIO) navController.popBackStack()
                    }
                }
            }

            listOf(PROPUESTAS_CUENTA, PROPUESTAS_NEGOCIO, PROPUESTAS_ADMIN).forEach { ruta ->
                composable(
                    route = ruta,
                    arguments = listOf(navArgument("nueva") {
                        type = NavType.BoolType
                        defaultValue = false
                    }),
                ) {
                    val rol = when (ruta) {
                        PROPUESTAS_ADMIN -> Rol.ADMINISTRADOR
                        PROPUESTAS_NEGOCIO -> Rol.RESPONSABLE_NEGOCIO
                        else -> null
                    }
                    val usuario = usuarioConRol(rol)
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

            listOf(
                "cuentas" to "cuentas",
                "negocio" to CUENTA_NEGOCIO,
                "administracion" to CUENTA_ADMIN,
            ).forEach { (prefijo, perfil) ->
                val favoritos = "$prefijo/favoritos"
                val detalleFavorito = "$favoritos/lugar/{lugarId}"
                val itinerarios = "$prefijo/itinerarios"
                val detalleItinerario = "$itinerarios/{itinerarioId}"
                val rol = when (perfil) {
                    CUENTA_ADMIN -> Rol.ADMINISTRADOR
                    CUENTA_NEGOCIO -> Rol.RESPONSABLE_NEGOCIO
                    else -> null
                }
                fun salirSiSigueEn(ruta: String) {
                    if (navController.currentDestination?.route != ruta) return
                    if (perfil != "cuentas") volverAlModoViajero()
                    else if (!navController.popBackStack(perfil, inclusive = false)) irAPestana("cuentas")
                }

                composable(favoritos) {
                    GuardadosConSesion(usuarioConRol(rol), cambiandoSesion, onSalir = { salirSiSigueEn(favoritos) }) { usuario ->
                        FavoritosScreen(
                            viewModel = hiltViewModel<FavoritosViewModel>(key = "favoritos-${usuario.id}"),
                            onAbrirLugar = { id ->
                                if (navController.currentDestination?.route == favoritos) {
                                    navController.navigate("$favoritos/lugar/$id") { launchSingleTop = true }
                                }
                            },
                            onVolver = { navController.popBackStack() },
                            onSesionVencida = { login.sesionVencida(usuario.id) },
                        )
                    }
                }
                composable(detalleFavorito, arguments = listOf(navArgument("lugarId") { type = NavType.LongType })) {
                    GuardadosConSesion(usuarioConRol(rol), cambiandoSesion, onSalir = { salirSiSigueEn(detalleFavorito) }) { usuario ->
                        DetalleLugarScreen(
                            onVolver = { navController.popBackStack() },
                            usuarioId = usuario.id,
                            textoVolver = "Volver a mis favoritos",
                            onSesionVencida = { login.sesionVencida(usuario.id) },
                        )
                    }
                }
                listOf(itinerarios, detalleItinerario).forEach { ruta ->
                    val esDetalle = ruta == detalleItinerario
                    val argumentos = if (esDetalle) listOf(navArgument("itinerarioId") { type = NavType.LongType })
                        else emptyList()
                    composable(ruta, arguments = argumentos) {
                        GuardadosConSesion(usuarioConRol(rol), cambiandoSesion, onSalir = { salirSiSigueEn(ruta) }) { usuario ->
                            ItinerariosGuardadosScreen(
                                viewModel = hiltViewModel<ItinerariosGuardadosViewModel>(key = "itinerarios-${usuario.id}"),
                                esDetalle = esDetalle,
                                onAbrir = { id ->
                                    if (navController.currentDestination?.route == itinerarios) {
                                        navController.navigate("$itinerarios/$id") { launchSingleTop = true }
                                    }
                                },
                                onVolver = { navController.popBackStack() },
                                onSesionVencida = { login.sesionVencida(usuario.id) },
                            )
                        }
                    }
                }
            }

            composable(ADMIN_USUARIOS) {
                val usuario = usuarioConRol(Rol.ADMINISTRADOR)
                val adminViewModel = usuario?.let {
                    hiltViewModel<AdministracionUsuariosViewModel>(key = "admin-usuarios-${it.id}")
                }
                val estadoPantalla = when {
                    cambiandoSesion -> EstadoAdministracionUsuarios.Cargando
                    adminViewModel == null -> EstadoAdministracionUsuarios.SinPermiso
                    else -> {
                        val estado by adminViewModel.estado.collectAsStateWithLifecycle()
                        estado
                    }
                }

                LaunchedEffect(estadoPantalla, usuario?.id) {
                    if (estadoPantalla == EstadoAdministracionUsuarios.SesionVencida) {
                        usuario?.id?.let(login::sesionVencida)
                    }
                }

                AdministracionUsuariosScreen(
                    estado = estadoPantalla,
                    onCambiarRol = { usuario -> adminViewModel?.cambiarRol(usuario) },
                    onResolverSolicitud = { id, aprobada -> adminViewModel?.resolverSolicitud(id, aprobada) },
                    onResolverFicha = { id, publicar, motivo -> adminViewModel?.resolverFicha(id, publicar, motivo) },
                    onReintentar = { adminViewModel?.cargar() },
                    onVolver = { volverAlModoViajero() }
                )
            }

            listOf(CUENTA_NEGOCIO, CUENTA_ADMIN).forEach { ruta ->
                composable(ruta) {
                    val esCuentaAdmin = ruta == CUENTA_ADMIN
                    val rol = if (esCuentaAdmin) Rol.ADMINISTRADOR else Rol.RESPONSABLE_NEGOCIO
                    if (usuarioConRol(rol) != null || cambiandoSesion) {
                        CuentasScreen(
                            login = login,
                            onCambiarModoAdministracion = { volverAlModoViajero() },
                            onCambiarModoNegocio = { volverAlModoViajero() },
                            onAbrirSolicitudNegocio = { abrirSolicitudNegocio() },
                            onPrepararSolicitudTrasRegistro = { correoSolicitudTrasRegistro = it },
                            onAbrirPropuestas = { abrirPropuestas(it) },
                            onFavoritos = { abrirGuardados("favoritos") },
                            onItinerarios = { abrirGuardados("itinerarios") },
                            modoNegocio = !esCuentaAdmin,
                            modoAdministracion = esCuentaAdmin,
                        )
                    }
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
                            onVolver = { abrirCuentaDelModo() }
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun GuardadosConSesion(
    usuario: Usuario?,
    cambiandoSesion: Boolean,
    onSalir: () -> Unit,
    contenido: @Composable (Usuario) -> Unit,
) {
    when {
        usuario != null -> contenido(usuario)
        cambiandoSesion -> Text("Recuperando sesión…", modifier = Modifier.padding(ViajandoEspacios.pantalla))
        else -> LaunchedEffect(Unit) { onSalir() }
    }
}
