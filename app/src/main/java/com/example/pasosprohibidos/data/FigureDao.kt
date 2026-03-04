package com.example.pasosprohibidos.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FigureDao {
    @Query("SELECT * FROM figures ORDER BY name ASC")
    fun getAllFigures(): Flow<List<Figure>>

    @Query("SELECT * FROM figures WHERE id = :id")
    suspend fun getFigureById(id: Long): Figure?

    @Insert
    suspend fun insert(figure: Figure): Long

    @Update
    suspend fun update(figure: Figure)

    @Delete
    suspend fun delete(figure: Figure)
}
