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

import com.example.data.model.BillingRates
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BillingRepository(
    context: Context,
    val firebaseSyncManager: FirebaseSyncManager = FirebaseSyncManager(context)
) {
    private val database = AppDatabase.getInstance(context)
    private val vehicleDao = database.vehicleDao()
    private val billDao = database.billDao()
    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    private val prefs = context.getSharedPreferences("smart_bill_rates_prefs", Context.MODE_PRIVATE)
    private val _billingRatesFlow = MutableStateFlow(loadBillingRates())
    val billingRatesFlow: StateFlow<BillingRates> = _billingRatesFlow.asStateFlow()

    private fun loadBillingRates(): BillingRates {
        return BillingRates(
            dailyWages = prefs.getFloat("daily_wages", 11810.00f).toDouble(),
            epfRatePercent = prefs.getFloat("epf_rate_percent", 13.00f).toDouble(),
            esicAmount = prefs.getFloat("esic_amount", 383.83f).toDouble(),
            bonusRatePercent = prefs.getFloat("bonus_rate_percent", 8.33f).toDouble(),
            cgstRatePercent = prefs.getFloat("cgst_rate_percent", 9.00f).toDouble(),
            sgstRatePercent = prefs.getFloat("sgst_rate_percent", 9.00f).toDouble()
        )
    }

    suspend fun saveBillingRates(rates: BillingRates) {
        withContext(Dispatchers.IO) {
            prefs.edit()
                .putFloat("daily_wages", rates.dailyWages.toFloat())
                .putFloat("epf_rate_percent", rates.epfRatePercent.toFloat())
                .putFloat("esic_amount", rates.esicAmount.toFloat())
                .putFloat("bonus_rate_percent", rates.bonusRatePercent.toFloat())
                .putFloat("cgst_rate_percent", rates.cgstRatePercent.toFloat())
                .putFloat("sgst_rate_percent", rates.sgstRatePercent.toFloat())
                .apply()
            _billingRatesFlow.value = rates
        }
    }

    suspend fun resetBillingRatesToDefault() {
        saveBillingRates(BillingRates.DEFAULT)
    }

    suspend fun updateVehicleRates(
        vehicleId: String,
        monthlyCharges: Double,
        extraRate: Double,
        gstEnabled: Boolean,
        driverCount: Int
    ) {
        withContext(Dispatchers.IO) {
            val entity = vehicleDao.getVehicleById(vehicleId) ?: return@withContext
            val updated = entity.copy(
                monthlyCharges = monthlyCharges,
                extraRate = extraRate,
                gstEnabled = gstEnabled,
                driverCount = driverCount
            )
            vehicleDao.insertOrUpdate(updated)
        }
    }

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

    suspend fun syncAllWithCloud(): Result<Pair<Int, Int>> {
        return withContext(Dispatchers.IO) {
            if (!firebaseSyncManager.isUserLoggedIn) {
                return@withContext Result.failure(Exception("लॉगिन नहीं हैं। कृपया पहले लॉगिन करें।"))
            }
            try {
                // 1. Upload local bills to cloud
                val allLocal = billDao.getAllBillsList()
                for (b in allLocal) {
                    firebaseSyncManager.uploadBill(b.toDomain())
                }

                // 2. Upload local vehicles to cloud
                val allLocalVehicles = vehicleDao.getAllVehiclesList()
                for (v in allLocalVehicles) {
                    firebaseSyncManager.uploadVehicle(v.toDomain())
                }

                // 3. Download cloud vehicles and merge
                val cloudVehiclesRes = firebaseSyncManager.downloadVehicles()
                if (cloudVehiclesRes.isSuccess) {
                    val cloudVehicles = cloudVehiclesRes.getOrNull().orEmpty()
                    if (cloudVehicles.isNotEmpty()) {
                        vehicleDao.insertAll(cloudVehicles)
                    }
                }

                // 4. Download cloud bills and merge into Room
                val cloudBillsRes = firebaseSyncManager.downloadBills()
                if (cloudBillsRes.isSuccess) {
                    val cloudBills = cloudBillsRes.getOrNull().orEmpty()
                    if (cloudBills.isNotEmpty()) {
                        billDao.insertAll(cloudBills)
                    }
                    Log.i(TAG, "syncAllWithCloud complete. Cloud bills: ${cloudBills.size}, Local: ${allLocal.size}")
                    Result.success(Pair(cloudBills.size, allLocal.size))
                } else {
                    Result.failure(cloudBillsRes.exceptionOrNull() ?: Exception("Cloud bills download failed"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "syncAllWithCloud error", e)
                Result.failure(e)
            }
        }
    }

    suspend fun syncPendingBills() {
        withContext(Dispatchers.IO) {
            if (!firebaseSyncManager.isUserLoggedIn) return@withContext
            syncAllWithCloud()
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
