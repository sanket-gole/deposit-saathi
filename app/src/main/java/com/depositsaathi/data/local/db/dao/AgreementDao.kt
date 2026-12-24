package com.depositsaathi.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.depositsaathi.data.local.entity.AgreementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AgreementDao {
    @Query("SELECT * FROM agreements WHERE tenantUid = :uid ORDER BY moveInDateEpoch DESC")
    fun observeByTenant(uid: String): Flow<List<AgreementEntity>>

    @Query("SELECT * FROM agreements WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): AgreementEntity?

    @Query("SELECT * FROM agreements WHERE token = :token LIMIT 1")
    suspend fun getByToken(token: String): AgreementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AgreementEntity)

    @Update
    suspend fun update(entity: AgreementEntity)

    @Query("DELETE FROM agreements WHERE id = :id")
    suspend fun delete(id: String)
}
