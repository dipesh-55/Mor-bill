package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.database.AppDatabase
import com.example.data.database.BillEntity
import com.example.data.database.VehicleEntity
import com.example.data.firebase.FirebaseSyncManager
import com.example.data.model.Bill
import com.example.data.model.SyncStatus
import com.example.data.model.Vehicle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BillingRepository(
    context: Context,
    val firebaseSyncManager: FirebaseSyncManager = FirebaseSyncManager()
) {
    private val database = AppDatabase.getInstance(context)
    private val vehicleDao = database.vehicleDao()
    private val billDao = database.billDao()
    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    val vehiclesFlow: Flow<List<Vehicle>> = vehicleDao.getAllVehicles().map { entities ->
        entities.map { it.toDomain() }
    }

    val billsFlow: Flow<List<Bill>> = billDao.getAllBills().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun initializeDefaultsIfNeeded() {
        withContext(Dispatchers.IO) {
            val count = vehicleDao.getCount()
            if (count == 0) {
                val defaults = Vehicle.getDefaultVehicles().map { VehicleEntity.fromDomain(it) }
                vehicleDao.insertAll(defaults)
                Log.d(TAG, "Seeded 4 default vehicles into Room database")
            }
        }
    }

    suspend fun restoreDefaultVehicles() {
        withContext(Dispatchers.IO) {
            val defaults = Vehicle.getDefaultVehicles().map { VehicleEntity.fromDomain(it) }
            vehicleDao.insertAll(defaults)
        }
    }

    suspend fun saveVehicle(vehicle: Vehicle) {
        withContext(Dispatchers.IO) {
            vehicleDao.insertOrUpdate(VehicleEntity.fromDomain(vehicle))
        }
    }

    suspend fun deleteVehicle(vehicleId: String) {
        withContext(Dispatchers.IO) {
            vehicleDao.deleteVehicleById(vehicleId)
        }
    }

    suspend fun saveBill(bill: Bill, syncToCloud: Boolean = true): Bill {
        return withContext(Dispatchers.IO) {
            val initialStatus = if (firebaseSyncManager.isUserLoggedIn) {
                SyncStatus.SYNC_PENDING
            } else {
                SyncStatus.SAVED_LOCALLY
            }
            val billWithStatus = bill.copy(syncStatus = initialStatus)
            billDao.insertOrUpdate(BillEntity.fromDomain(billWithStatus))

            if (syncToCloud && firebaseSyncManager.isUserLoggedIn) {
                val syncResult = firebaseSyncManager.uploadBill(billWithStatus)
                if (syncResult.isSuccess) {
                    val synced = billWithStatus.copy(syncStatus = SyncStatus.SYNCED_SUCCESSFULLY)
                    billDao.insertOrUpdate(BillEntity.fromDomain(synced))
                    return@withContext synced
                }
            }
            billWithStatus
        }
    }

    suspend fun deleteBill(billId: String) {
        withContext(Dispatchers.IO) {
            billDao.deleteBillById(billId)
            if (firebaseSyncManager.isUserLoggedIn) {
                firebaseSyncManager.deleteBill(billId)
            }
        }
    }

    suspend fun deleteBills(billIds: List<String>) {
        withContext(Dispatchers.IO) {
            billDao.deleteBillsByIds(billIds)
            if (firebaseSyncManager.isUserLoggedIn) {
                billIds.forEach { id -> firebaseSyncManager.deleteBill(id) }
            }
        }
    }

    suspend fun syncPendingBills() {
        withContext(Dispatchers.IO) {
            if (!firebaseSyncManager.isUserLoggedIn) return@withContext
            val pendings = billDao.getPendingSyncBills()
            for (p in pendings) {
                val bill = p.toDomain()
                val res = firebaseSyncManager.uploadBill(bill)
                if (res.isSuccess) {
                    billDao.insertOrUpdate(BillEntity.fromDomain(bill.copy(syncStatus = SyncStatus.SYNCED_SUCCESSFULLY)))
                }
            }
        }
    }

    suspend fun exportBillsToCsv(bills: List<Bill>): String {
        return withContext(Dispatchers.Default) {
            val sb = StringBuilder()
            sb.append("Vehicle No,Owner Name,Bill Month,Year,Ref No,Opening KM,Closing KM,Total Run,Extra Run,Grand Total,Saved At\n")
            for (b in bills) {
                sb.append("\"${b.vehicle.vehicleNo}\",")
                sb.append("\"${b.vehicle.ownerName}\",")
                sb.append("\"${b.billMonth}\",")
                sb.append("\"${b.billYear}\",")
                sb.append("\"${b.refNo}\",")
                sb.append("${b.openingKm},")
                sb.append("${b.closingKm},")
                sb.append("${b.totalRun},")
                sb.append("${b.extraRun},")
                sb.append("${b.grandTotal},")
                sb.append("\"${b.savedAt}\"\n")
            }
            sb.toString()
        }
    }

    companion object {
        private const val TAG = "BillingRepository"
    }
}
