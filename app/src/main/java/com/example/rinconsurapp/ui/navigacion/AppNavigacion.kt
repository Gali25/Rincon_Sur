package com.example.rinconsurapp.ui.navigacion

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.rinconsurapp.model.Rol
import com.example.rinconsurapp.model.Usuario
import com.example.rinconsurapp.ui.screens.DetalleFlujoScreen
import com.example.rinconsurapp.ui.screens.HomeScreen
import com.example.rinconsurapp.ui.screens.LoginScreen
import com.example.rinconsurapp.ui.screens.PerfilScreen
import com.example.rinconsurapp.ui.screens.RecuperarContrasenaScreen
import com.example.rinconsurapp.ui.screens.RegistroFlujoScreen
import com.example.rinconsurapp.ui.screens.RegistroPersonalScreen
import com.example.rinconsurapp.ui.screens.UsuariosAdminScreen
import com.example.rinconsurapp.viewmodel.SesionViewModel

object Rutas {
    const val LOGIN = "login"
    const val RECUPERAR = "recuperar_contrasena"
    const val HOME = "home"
    const val REGISTRO = "registro"
    const val REGISTRO_PERSONAL = "registro_personal"
    const val DETALLE = "detalle_flujo"
    const val PERFIL = "perfil"
    const val USUARIOS = "usuarios"
}

/**
 * Protege una ruta: sin sesión vuelve al login; si el rol no tiene permiso, vuelve a la pantalla anterior.
 * Así un usuario no puede llegar a una pantalla que su rol no incluye.
 */
@Composable
private fun ConPermiso(
    usuario: Usuario?,
    permitido: (Rol) -> Boolean = { true },
    onSinSesion: () -> Unit,
    onDenegado: () -> Unit,
    contenido: @Composable (Usuario) -> Unit
) {
    when {
        usuario == null -> LaunchedEffect(Unit) { onSinSesion() }
        !permitido(usuario.rol) -> LaunchedEffect(Unit) { onDenegado() }
        else -> contenido(usuario)
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    sesionViewModel: SesionViewModel = viewModel()
) {
    val usuario by sesionViewModel.usuario.collectAsStateWithLifecycle()

    val irALogin: () -> Unit = {
        navController.navigate(Rutas.LOGIN) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }
    val cerrarSesion: () -> Unit = {
        sesionViewModel.cerrarSesion()
        irALogin()
    }
    val volver: () -> Unit = { navController.popBackStack() }

    NavHost(
        navController = navController,
        startDestination = Rutas.LOGIN,
        enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 8 } },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(300)) },
        popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(300)) { it / 8 } }
    ) {

        composable(Rutas.LOGIN) {
            LoginScreen(
                onIrARegistroPersonal = { navController.navigate(Rutas.REGISTRO_PERSONAL) },
                onOlvideContrasena = { navController.navigate(Rutas.RECUPERAR) },
                onLoginExitoso = {
                    navController.navigate(Rutas.HOME) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Rutas.RECUPERAR) {
            RecuperarContrasenaScreen(onVolver = volver, onRestablecida = volver)
        }

        composable(Rutas.REGISTRO_PERSONAL) {
            RegistroPersonalScreen(onVolver = volver)
        }

        composable(Rutas.HOME) {
            ConPermiso(usuario, onSinSesion = irALogin, onDenegado = volver) { u ->
                HomeScreen(
                    usuario = u,
                    onRegistrarFlujo = { navController.navigate(Rutas.REGISTRO) },
                    onEstadisticas = { navController.navigate(Rutas.DETALLE) },
                    onGestionUsuarios = { navController.navigate(Rutas.USUARIOS) },
                    onPerfil = { navController.navigate(Rutas.PERFIL) },
                    onCerrarSesion = cerrarSesion
                )
            }
        }

        composable(Rutas.REGISTRO) {
            ConPermiso(usuario, { it.puedeRegistrarFlujo }, irALogin, volver) { u ->
                RegistroFlujoScreen(
                    onCerrarSesion = cerrarSesion,
                    onVerDetalle = { navController.navigate(Rutas.DETALLE) },
                    puedeVerDetalle = u.rol.puedeVerEstadisticas,
                    onVolver = volver
                )
            }
        }

        composable(Rutas.DETALLE) {
            ConPermiso(usuario, { it.puedeVerEstadisticas }, irALogin, volver) { u ->
                DetalleFlujoScreen(
                    onVolver = volver,
                    puedeEditar = u.rol.puedeEditarRegistros,
                    puedeExportar = u.rol.puedeExportarReportes
                )
            }
        }

        composable(Rutas.PERFIL) {
            ConPermiso(usuario, onSinSesion = irALogin, onDenegado = volver) {
                PerfilScreen(onVolver = volver)
            }
        }

        composable(Rutas.USUARIOS) {
            ConPermiso(usuario, { it.puedeGestionarUsuarios }, irALogin, volver) {
                UsuariosAdminScreen(onVolver = volver)
            }
        }
    }
}
