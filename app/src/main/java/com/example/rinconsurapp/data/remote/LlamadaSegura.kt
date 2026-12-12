package com.example.rinconsurapp.data.remote

import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

inline fun <T> llamadaSegura(block: () -> T): Result<T> {
    return try {
        Result.success(block())
    } catch (e: HttpException) {
        val errorBody = try {
            e.response()?.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        val mensaje = if (!errorBody.isNullOrBlank()) {
            try {
                val map = Gson().fromJson(errorBody, Map::class.java)
                map["mensaje"]?.toString() ?: map["message"]?.toString() ?: errorBody
            } catch (_: Exception) {
                errorBody
            }
        } else {
            e.message() ?: "Error en el servidor"
        }
        Result.failure(RuntimeException(mensaje, e))
    } catch (e: IOException) {
        Result.failure(RuntimeException("No se pudo conectar con el servidor. Verifique su conexión.", e))
    } catch (e: Exception) {
        Result.failure(e)
    }
}
