package com.example.rinconsurapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistroFlujoDao {

    @Query("SELECT * FROM registros_flujo ORDER BY timestamp DESC")
    fun obtenerTodos(): Flow<List<RegistroFlujoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(registro: RegistroFlujoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(registros: List<RegistroFlujoEntity>)

    @Query("DELETE FROM registros_flujo")
    suspend fun eliminarTodos()

    @Transaction
    suspend fun reemplazarTodos(registros: List<RegistroFlujoEntity>) {
        eliminarTodos()
        insertarTodos(registros)
    }

    @Query("DELETE FROM registros_flujo WHERE id = :id")
    suspend fun eliminarPorId(id: Long)
}
