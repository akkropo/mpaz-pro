
package com.example.prueba2.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface UsuarioDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: Usuario): Long

    @Query("SELECT * FROM usuarios ORDER BY nombre ASC")
    suspend fun obtenerTodos(): List<Usuario>

    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): Usuario?

    @Query(
        "SELECT * FROM usuarios " +
                "WHERE nombreUsuario = :nombreUsuario LIMIT 1"
    )
    suspend fun buscarPorNombreUsuario(
        nombreUsuario: String
    ): Usuario?

    @Query(
        "SELECT * FROM usuarios " +
                "WHERE nombreUsuario = :nombreUsuario " +
                "AND clave = :clave LIMIT 1"
    )
    suspend fun validarLogin(
        nombreUsuario: String,
        clave: String
    ): Usuario?

    @Update
    suspend fun actualizar(usuario: Usuario): Int

    @Delete
    suspend fun eliminar(usuario: Usuario): Int
}
