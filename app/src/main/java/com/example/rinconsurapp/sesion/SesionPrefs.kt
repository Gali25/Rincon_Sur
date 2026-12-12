package com.example.rinconsurapp.sesion

import android.content.Context
import com.example.rinconsurapp.model.Rol
import com.example.rinconsurapp.model.Usuario

/** SharedPreferences: clave-valor mínimo (id, nombre, email, rol) del último usuario. Sin contraseña ni tokens. */
class SesionPrefs(context: Context) : SesionAlmacen {

    private val prefs = context.applicationContext
        .getSharedPreferences("sesion_rincon_sur", Context.MODE_PRIVATE)

    override fun leerUltimo(): Usuario? {
        val id = prefs.getLong(CLAVE_ID, -1L)
        val email = prefs.getString(CLAVE_EMAIL, null)
        if (id < 0 || email == null) return null
        return Usuario(
            nombre = prefs.getString(CLAVE_NOMBRE, "") ?: "",
            email = email,
            contraseña = "",
            id = id,
            rol = Rol.desde(prefs.getString(CLAVE_ROL, null))
        )
    }

    override fun guardarUltimo(usuario: Usuario) {
        prefs.edit()
            .putLong(CLAVE_ID, usuario.id)
            .putString(CLAVE_NOMBRE, usuario.nombre)
            .putString(CLAVE_EMAIL, usuario.email)
            .putString(CLAVE_ROL, usuario.rol.name)
            .apply()
    }

    private companion object {
        const val CLAVE_ID = "id"
        const val CLAVE_NOMBRE = "nombre"
        const val CLAVE_EMAIL = "email"
        const val CLAVE_ROL = "rol"
    }
}
