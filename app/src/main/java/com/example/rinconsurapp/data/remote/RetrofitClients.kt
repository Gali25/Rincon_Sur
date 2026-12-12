package com.example.rinconsurapp.data.remote

import android.os.Build
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClients {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    /**
     * IP de tu PC en la red WiFi (se obtiene con "ipconfig", campo "Dirección IPv4").
     * Se usa cuando la app corre en un celular físico. CÁMBIALA por la tuya antes de generar el APK.
     */
    private const val IP_PC = "192.168.1.6"

    /** Detecta si la app corre en el emulador de Android Studio. */
    private val esEmulador: Boolean =
        Build.PRODUCT.orEmpty().contains("sdk") ||
                Build.HARDWARE.orEmpty().contains("ranchu") ||
                Build.HARDWARE.orEmpty().contains("goldfish") ||
                Build.FINGERPRINT.orEmpty().contains("generic")

    /** En el emulador, 10.0.2.2 apunta al PC; en un celular real se usa la IP del PC. */
    private val HOST = if (esEmulador) "10.0.2.2" else IP_PC

    private val URL_USUARIOS = "http://$HOST:8081/"
    private val URL_FLUJOS = "http://$HOST:8082/"
    private const val URL_CLIMA = "https://api.open-meteo.com/"

    val usuarioApi: UsuarioApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_USUARIOS)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UsuarioApi::class.java)
    }

    val flujoApi: FlujoApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_FLUJOS)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FlujoApi::class.java)
    }

    val climaApi: ClimaApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_CLIMA)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClimaApi::class.java)
    }
}