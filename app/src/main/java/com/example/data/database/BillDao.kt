package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDao {
    @Query("SELECT * FROM bills ORDER BY createdAt DESC")
    fun getAllBills(): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills WHERE id = :id LIMIT 1")
    suspend fun getBillById(id: String): BillEntity?

    @Query("SELECT * FROM bills WHERE vehicleId = :vehicleId ORDER BY createdAt DESC")
    fun getBillsByVehicleId(vehicleId: String): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills WHERE syncStatus = 'SYNC_PENDING' OR syncStatus = 'SAVED_LOCALLY'")
    suspend fun getPendingSyncBills(): List<BillEntity>

    @Query("SELECT * FROM bills")
    suspend fun getAllBillsList(): List<BillEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(bill: BillEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(bills: List<BillEntity>)

    @Query("DELETE FROM bills WHERE id = :id")
    suspend fun deleteBillById(id: String)

    @Query("DELETE FROM bills WHERE id IN (:ids)")
    suspend fun deleteBillsByIds(ids: List<String>)

    @Query("DELETE FROM bills")
    suspend fun deleteAll()
}
