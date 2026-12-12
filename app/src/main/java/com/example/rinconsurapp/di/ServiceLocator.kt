package com.example.rinconsurapp.di

import android.content.Context
import com.example.rinconsurapp.data.AppDatabase
import com.example.rinconsurapp.data.remote.RetrofitClients
import com.example.rinconsurapp.repository.ClimaRepository
import com.example.rinconsurapp.repository.FlujoRepository
import com.example.rinconsurapp.repository.UsuarioRepository
import com.example.rinconsurapp.sesion.SesionManager
import com.example.rinconsurapp.sesion.SesionPrefs

/** Punto único donde se construyen los repositorios reales. Los tests inyectan mocks directamente. */
object ServiceLocator {

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
        // Persistencia local de la sesión (solo el último usuario, sin contraseña).
        SesionManager.global.almacen = SesionPrefs(appContext)
    }

    val usuarioRepository: UsuarioRepository by lazy {
        UsuarioRepository(RetrofitClients.usuarioApi)
    }

    val flujoRepository: FlujoRepository by lazy {
        FlujoRepository(
            RetrofitClients.flujoApi,
            AppDatabase.getInstance(appContext).registroFlujoDao()
        )
    }

    val climaRepository: ClimaRepository by lazy {
        ClimaRepository(RetrofitClients.climaApi)
    }
}
