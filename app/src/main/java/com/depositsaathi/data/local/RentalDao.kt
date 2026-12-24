package com.depositsaathi.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface RentalDao {
    @Query("SELECT * FROM rentals ORDER BY moveInEpochDay DESC, createdAtMillis DESC")
    fun observeAll(): Flow<List<RentalEntity>>

    @Query("SELECT * FROM rentals WHERE id = :id")
    fun observe(id: String): Flow<RentalEntity?>

    // Not REPLACE: that deletes the row first, which would also delete rows that point to it.
    @Upsert
    suspend fun upsert(rental: RentalEntity)

    @Query("DELETE FROM rentals WHERE id = :id")
    suspend fun delete(id: String)
}
