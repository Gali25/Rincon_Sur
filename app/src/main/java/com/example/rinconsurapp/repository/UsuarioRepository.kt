package com.example.rinconsurapp.repository

import com.example.rinconsurapp.data.remote.UsuarioApi
import com.example.rinconsurapp.data.remote.dto.ActualizarUsuarioRequestDto
import com.example.rinconsurapp.data.remote.dto.CambiarContrasenaRequestDto
import com.example.rinconsurapp.data.remote.dto.CambiarRolRequestDto
import com.example.rinconsurapp.data.remote.dto.ConfirmarRecuperacionRequestDto
import com.example.rinconsurapp.data.remote.dto.LoginRequestDto
import com.example.rinconsurapp.data.remote.dto.RecuperarRequestDto
import com.example.rinconsurapp.data.remote.dto.RegistroRequestDto
import com.example.rinconsurapp.data.remote.dto.UsuarioDto
import com.example.rinconsurapp.data.remote.llamadaSegura
import com.example.rinconsurapp.model.RecuperacionResultado
import com.example.rinconsurapp.model.Rol
import com.example.rinconsurapp.model.Usuario

/** Cuentas de personal contra usuarios-service: login, registro, perfil, roles y recuperación de contraseña. */
class UsuarioRepository(private val api: UsuarioApi) {

    suspend fun login(email: String, contraseña: String): Result<Usuario> =
        llamadaSegura { api.login(LoginRequestDto(email, contraseña)) }
            .map { it.aModelo() }

    suspend fun registrar(nombre: String, email: String, contraseña: String): Result<Usuario> =
        llamadaSegura { api.registrar(RegistroRequestDto(nombre, email, contraseña)) }
            .map { it.aModelo() }

    suspend fun listar(): Result<List<Usuario>> =
        llamadaSegura { api.listar() }.map { lista -> lista.map { it.aModelo() } }

    suspend fun obtener(id: Long): Result<Usuario> =
        llamadaSegura { api.obtener(id) }.map { it.aModelo() }

    suspend fun actualizarPerfil(id: Long, nombre: String, email: String): Result<Usuario> =
        llamadaSegura { api.actualizar(id, ActualizarUsuarioRequestDto(nombre, email)) }
            .map { it.aModelo() }

    suspend fun cambiarContrasena(id: Long, actual: String, nueva: String): Result<Unit> =
        llamadaSegura { api.cambiarContrasena(id, CambiarContrasenaRequestDto(actual, nueva)) }

    suspend fun cambiarRol(solicitanteId: Long, id: Long, rol: Rol): Result<Usuario> =
        llamadaSegura { api.cambiarRol(id, solicitanteId, CambiarRolRequestDto(rol.name)) }
            .map { it.aModelo() }

    suspend fun eliminar(id: Long): Result<Unit> =
        llamadaSegura { api.eliminar(id) }

    suspend fun solicitarRecuperacion(email: String): Result<RecuperacionResultado> =
        llamadaSegura { api.recuperar(RecuperarRequestDto(email)) }
            .map { RecuperacionResultado(it.mensaje, it.codigo) }

    suspend fun confirmarRecuperacion(email: String, codigo: String, nuevaContrasena: String): Result<Unit> =
        llamadaSegura { api.confirmarRecuperacion(ConfirmarRecuperacionRequestDto(email, codigo, nuevaContrasena)) }

    // La app nunca guarda la contraseña: el servidor solo devuelve id, nombre, email y rol.
    private fun UsuarioDto.aModelo() =
        Usuario(nombre = nombre, email = email, contraseña = "", id = id, rol = Rol.desde(rol))
}
