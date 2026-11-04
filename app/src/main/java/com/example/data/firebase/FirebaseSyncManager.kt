package com.example.data.firebase

import android.content.Context
import android.util.Log
import com.example.data.database.BillEntity
import com.example.data.database.VehicleEntity
import com.example.data.model.Bill
import com.example.data.model.SyncStatus
import com.example.data.model.Vehicle
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class FirebaseSyncManager(context: Context? = null) {

    init {
        context?.let {
            ensureFirebaseConfigured(it.applicationContext)
        }
    }

    private val auth: FirebaseAuth?
        get() = try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            Log.w(TAG, "FirebaseAuth initialization fallback: ${e.message}")
            null
        }

    private val firestore: FirebaseFirestore?
        get() = try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            Log.w(TAG, "FirebaseFirestore initialization fallback: ${e.message}")
            null
        }

    private val _currentUserState = MutableStateFlow<FirebaseUser?>(null)
    val currentUserState: StateFlow<FirebaseUser?> = _currentUserState.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    init {
        try {
            val currentA = auth
            _currentUserState.value = currentA?.currentUser
            currentA?.addAuthStateListener { firebaseAuth ->
                _currentUserState.value = firebaseAuth.currentUser
            }
        } catch (e: Exception) {
            Log.w(TAG, "Auth listener error: ${e.message}")
        }
    }

    val isConfigured: Boolean
        get() = auth != null && firestore != null

    val isUserLoggedIn: Boolean
        get() = _currentUserState.value != null

    suspend fun signIn(email: String, pass: String): Result<FirebaseUser> {
        val a = auth ?: return Result.failure(Exception("Firebase Auth not initialized."))
        return try {
            val result = a.signInWithEmailAndPassword(email.trim(), pass.trim()).await()
            val user = result.user ?: throw Exception("User is null after sign in.")
            _currentUserState.value = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(email: String, pass: String): Result<FirebaseUser> {
        val a = auth ?: return Result.failure(Exception("Firebase Auth not initialized."))
        return try {
            val result = a.createUserWithEmailAndPassword(email.trim(), pass.trim()).await()
            val user = result.user ?: throw Exception("User is null after registration.")
            _currentUserState.value = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut() {
        try {
            auth?.signOut()
            _currentUserState.value = null
        } catch (e: Exception) {
            Log.e(TAG, "Sign out error", e)
        }
    }

    suspend fun uploadBill(bill: Bill): Result<Bill> {
        val fs = firestore ?: return Result.failure(Exception("Firestore not available."))
        val uid = _currentUserState.value?.uid
            ?: return Result.failure(Exception("No user logged in. Save locally."))

        return try {
            _isSyncing.value = true
            val entity = BillEntity.fromDomain(bill)
            val data = hashMapOf(
                "id" to entity.id,
                "vehicleId" to entity.vehicleId,
                "ownerName" to entity.ownerName,
                "billHeaderName" to (entity.billHeaderName ?: ""),
                "vehicleNo" to entity.vehicleNo,
                "panNo" to entity.panNo,
                "gstin" to entity.gstin,
                "vendorNo" to entity.vendorNo,
                "gstEnabled" to entity.gstEnabled,
                "driverCount" to entity.driverCount,
                "ownerAddress" to entity.ownerAddress,
                "toAddress" to entity.toAddress,
                "bankName" to entity.bankName,
                "bankAccount" to entity.bankAccount,
                "ifscCode" to entity.ifscCode,
                "branchName" to entity.branchName,
                "includeCovering" to entity.includeCovering,
                "billMonth" to entity.billMonth,
                "billYear" to entity.billYear,
                "refNo" to entity.refNo,
                "billDate" to entity.billDate,
                "orderNo" to entity.orderNo,
                "orderDate" to entity.orderDate,
                "uoNo" to entity.uoNo,
                "uoDate" to entity.uoDate,
                "receiverName" to entity.receiverName,
                "subDivisionName" to entity.subDivisionName,
                "coveringPeriodText" to entity.coveringPeriodText,
                "itemDescription" to entity.itemDescription,
                "driver1Name" to entity.driver1Name,
                "driver2Name" to entity.driver2Name,
                "driver3Name" to entity.driver3Name,
                "salaryPayDate" to entity.salaryPayDate,
                "salaryPayMode" to entity.salaryPayMode,
                "openingDate" to entity.openingDate,
                "closingDate" to entity.closingDate,
                "openingKm" to entity.openingKm,
                "closingKm" to entity.closingKm,
                "totalRun" to entity.totalRun,
                "extraRun" to entity.extraRun,
                "extraAmount" to entity.extraAmount,
                "totalA" to entity.totalA,
                "extraRate" to entity.extraRate,
                "monthlyCharges" to entity.monthlyCharges,
                "dailyWages" to entity.dailyWages,
                "epfAmount" to entity.epfAmount,
                "esicAmount" to entity.esicAmount,
                "bonusAmount" to entity.bonusAmount,
                "totalB" to entity.totalB,
                "additionalDriverCount" to entity.additionalDriverCount,
                "totalC" to entity.totalC,
                "totalAC" to entity.totalAC,
                "cgst" to entity.cgst,
                "sgst" to entity.sgst,
                "grandTotal" to entity.grandTotal,
                "inWords" to entity.inWords,
                "driverSalaryGross" to entity.driverSalaryGross,
                "driverSalaryDeductions" to entity.driverSalaryDeductions,
                "driverSalaryNet" to entity.driverSalaryNet,
                "driverSalaryInWords" to entity.driverSalaryInWords,
                "logbookVol" to entity.logbookVol,
                "logbookPageFrom" to entity.logbookPageFrom,
                "logbookPageTo" to entity.logbookPageTo,
                "savedAt" to entity.savedAt,
                "createdAt" to entity.createdAt,
                "syncStatus" to SyncStatus.SYNCED_SUCCESSFULLY.name,
                "updatedAtCloud" to System.currentTimeMillis()
            )

            fs.collection("users")
                .document(uid)
                .collection("bills")
                .document(bill.id)
                .set(data, SetOptions.merge())
                .await()

            Result.success(bill.copy(syncStatus = SyncStatus.SYNCED_SUCCESSFULLY))
        } catch (e: Exception) {
            Log.e(TAG, "Firestore sync failed for ${bill.id}", e)
            val msg = e.message ?: ""
            val ex = if (msg.contains("PERMISSION_DENIED") || msg.contains("insufficient permissions")) {
                Exception("PERMISSION_DENIED: Firebase Console में जाकर Firestore Database > Rules में 'allow read, write: if request.auth != null;' प्रकाशित करें (सेटिंग्स में गाइड देखें)।")
            } else e
            Result.failure(ex)
        } finally {
            _isSyncing.value = false
        }
    }

    suspend fun downloadBills(): Result<List<BillEntity>> {
        val fs = firestore ?: return Result.failure(Exception("Firestore not available."))
        val uid = _currentUserState.value?.uid ?: return Result.failure(Exception("No user logged in."))

        return try {
            _isSyncing.value = true
            val snapshot = fs.collection("users")
                .document(uid)
                .collection("bills")
                .get()
                .await()

            val list = mutableListOf<BillEntity>()
            for (doc in snapshot.documents) {
                try {
                    val billEntity = parseBillEntity(doc)
                    list.add(billEntity)
                } catch (e: Exception) {
                    Log.w(TAG, "Failed parsing cloud bill ${doc.id}: ${e.message}")
                }
            }
            Log.i(TAG, "Successfully downloaded ${list.size} bills from cloud")
            Result.success(list)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to download bills from cloud", e)
            val msg = e.message ?: ""
            val ex = if (msg.contains("PERMISSION_DENIED") || msg.contains("insufficient permissions")) {
                Exception("PERMISSION_DENIED: Firebase Console में जाकर Firestore Database > Rules में 'allow read, write: if request.auth != null;' प्रकाशित करें।")
            } else e
            Result.failure(ex)
        } finally {
            _isSyncing.value = false
        }
    }

    suspend fun uploadVehicle(vehicle: Vehicle): Result<Unit> {
        val fs = firestore ?: return Result.failure(Exception("Firestore not available."))
        val uid = _currentUserState.value?.uid ?: return Result.failure(Exception("No user logged in."))

        return try {
            val entity = VehicleEntity.fromDomain(vehicle)
            val data = hashMapOf(
                "id" to entity.id,
                "ownerName" to entity.ownerName,
                "billHeaderName" to (entity.billHeaderName ?: ""),
                "vehicleNo" to entity.vehicleNo,
                "panNo" to entity.panNo,
                "gstin" to entity.gstin,
                "vendorNo" to entity.vendorNo,
                "gstEnabled" to entity.gstEnabled,
                "driverCount" to entity.driverCount,
                "extraRate" to entity.extraRate,
                "monthlyCharges" to entity.monthlyCharges,
                "ownerAddress" to entity.ownerAddress,
                "toAddress" to entity.toAddress,
                "orderNo" to entity.orderNo,
                "orderDate" to entity.orderDate,
                "uoNo" to entity.uoNo,
                "uoDate" to entity.uoDate,
                "receiverName" to entity.receiverName,
                "subDivisionName" to entity.subDivisionName,
                "itemDescription" to entity.itemDescription,
                "billMonth" to entity.billMonth,
                "billYear" to entity.billYear,
                "refNo" to entity.refNo,
                "billDate" to entity.billDate,
                "openingDate" to entity.openingDate,
                "closingDate" to entity.closingDate,
                "openingKm" to entity.openingKm,
                "closingKm" to entity.closingKm,
                "logbookVol" to entity.logbookVol,
                "logbookPageFrom" to entity.logbookPageFrom,
                "logbookPageTo" to entity.logbookPageTo,
                "coveringPeriodText" to entity.coveringPeriodText,
                "driver1Name" to entity.driver1Name,
                "driver2Name" to entity.driver2Name,
                "driver3Name" to entity.driver3Name,
                "salaryPayDate" to entity.salaryPayDate,
                "salaryPayMode" to entity.salaryPayMode,
                "bankName" to entity.bankName,
                "bankAccount" to entity.bankAccount,
                "ifscCode" to entity.ifscCode,
                "branchName" to entity.branchName
            )

            fs.collection("users")
                .document(uid)
                .collection("vehicles")
                .document(vehicle.id)
                .set(data, SetOptions.merge())
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed uploading vehicle ${vehicle.id}", e)
            Result.failure(e)
        }
    }

    suspend fun downloadVehicles(): Result<List<VehicleEntity>> {
        val fs = firestore ?: return Result.failure(Exception("Firestore not available."))
        val uid = _currentUserState.value?.uid ?: return Result.failure(Exception("No user logged in."))

        return try {
            val snapshot = fs.collection("users")
                .document(uid)
                .collection("vehicles")
                .get()
                .await()

            val list = mutableListOf<VehicleEntity>()
            for (doc in snapshot.documents) {
                try {
                    val v = parseVehicleEntity(doc)
                    list.add(v)
                } catch (e: Exception) {
                    Log.w(TAG, "Failed parsing cloud vehicle ${doc.id}: ${e.message}")
                }
            }
            Result.success(list)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to download vehicles from cloud", e)
            Result.failure(e)
        }
    }

    suspend fun deleteBill(billId: String): Result<Unit> {
        val fs = firestore ?: return Result.failure(Exception("Firestore not available."))
        val uid = _currentUserState.value?.uid ?: return Result.success(Unit)

        return try {
            fs.collection("users")
                .document(uid)
                .collection("bills")
                .document(billId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseBillEntity(doc: DocumentSnapshot): BillEntity {
        fun s(key: String, def: String = ""): String = doc.getString(key) ?: def
        fun d(key: String, def: Double = 0.0): Double = (doc.get(key) as? Number)?.toDouble() ?: def
        fun i(key: String, def: Int = 0): Int = (doc.get(key) as? Number)?.toInt() ?: def
        fun l(key: String, def: Long = 0L): Long = (doc.get(key) as? Number)?.toLong() ?: def
        fun b(key: String, def: Boolean = false): Boolean = doc.getBoolean(key) ?: def

        return BillEntity(
            id = doc.id,
            vehicleId = s("vehicleId", "v1"),
            ownerName = s("ownerName"),
            billHeaderName = doc.getString("billHeaderName"),
            vehicleNo = s("vehicleNo"),
            panNo = s("panNo"),
            gstin = s("gstin"),
            vendorNo = s("vendorNo"),
            gstEnabled = b("gstEnabled", false),
            driverCount = i("driverCount", 1),
            ownerAddress = s("ownerAddress"),
            toAddress = s("toAddress"),
            bankName = s("bankName"),
            bankAccount = s("bankAccount"),
            ifscCode = s("ifscCode"),
            branchName = s("branchName"),
            includeCovering = b("includeCovering", true),
            billMonth = s("billMonth"),
            billYear = s("billYear"),
            refNo = s("refNo"),
            billDate = s("billDate"),
            orderNo = s("orderNo"),
            orderDate = s("orderDate"),
            uoNo = s("uoNo"),
            uoDate = s("uoDate"),
            receiverName = s("receiverName"),
            subDivisionName = s("subDivisionName"),
            coveringPeriodText = s("coveringPeriodText"),
            itemDescription = s("itemDescription"),
            driver1Name = s("driver1Name"),
            driver2Name = s("driver2Name"),
            driver3Name = s("driver3Name"),
            salaryPayDate = s("salaryPayDate"),
            salaryPayMode = s("salaryPayMode"),
            openingDate = s("openingDate"),
            closingDate = s("closingDate"),
            openingKm = d("openingKm"),
            closingKm = d("closingKm"),
            totalRun = d("totalRun"),
            extraRun = d("extraRun"),
            extraAmount = d("extraAmount"),
            totalA = d("totalA"),
            extraRate = d("extraRate"),
            monthlyCharges = d("monthlyCharges"),
            dailyWages = d("dailyWages"),
            epfAmount = d("epfAmount"),
            esicAmount = d("esicAmount"),
            bonusAmount = d("bonusAmount"),
            totalB = d("totalB"),
            additionalDriverCount = i("additionalDriverCount", 0),
            totalC = d("totalC"),
            totalAC = d("totalAC"),
            cgst = d("cgst"),
            sgst = d("sgst"),
            grandTotal = d("grandTotal"),
            inWords = s("inWords"),
            driverSalaryGross = d("driverSalaryGross"),
            driverSalaryDeductions = d("driverSalaryDeductions"),
            driverSalaryNet = d("driverSalaryNet"),
            driverSalaryInWords = s("driverSalaryInWords"),
            logbookVol = s("logbookVol"),
            logbookPageFrom = s("logbookPageFrom"),
            logbookPageTo = s("logbookPageTo"),
            savedAt = s("savedAt"),
            createdAt = if (l("createdAt") > 0) l("createdAt") else System.currentTimeMillis(),
            syncStatus = SyncStatus.SYNCED_SUCCESSFULLY.name
        )
    }

    private fun parseVehicleEntity(doc: DocumentSnapshot): VehicleEntity {
        fun s(key: String, def: String = ""): String = doc.getString(key) ?: def
        fun d(key: String, def: Double = 0.0): Double = (doc.get(key) as? Number)?.toDouble() ?: def
        fun i(key: String, def: Int = 0): Int = (doc.get(key) as? Number)?.toInt() ?: def
        fun b(key: String, def: Boolean = false): Boolean = doc.getBoolean(key) ?: def

        return VehicleEntity(
            id = doc.id,
            ownerName = s("ownerName"),
            billHeaderName = doc.getString("billHeaderName"),
            vehicleNo = s("vehicleNo"),
            panNo = s("panNo"),
            gstin = s("gstin"),
            vendorNo = s("vendorNo"),
            gstEnabled = b("gstEnabled", false),
            driverCount = i("driverCount", 1),
            extraRate = d("extraRate"),
            monthlyCharges = d("monthlyCharges"),
            ownerAddress = s("ownerAddress"),
            toAddress = s("toAddress"),
            orderNo = s("orderNo"),
            orderDate = s("orderDate"),
            uoNo = s("uoNo"),
            uoDate = s("uoDate"),
            receiverName = s("receiverName"),
            subDivisionName = s("subDivisionName"),
            itemDescription = s("itemDescription"),
            billMonth = s("billMonth"),
            billYear = s("billYear"),
            refNo = s("refNo"),
            billDate = s("billDate"),
            openingDate = s("openingDate"),
            closingDate = s("closingDate"),
            openingKm = d("openingKm"),
            closingKm = d("closingKm"),
            logbookVol = s("logbookVol"),
            logbookPageFrom = s("logbookPageFrom"),
            logbookPageTo = s("logbookPageTo"),
            coveringPeriodText = s("coveringPeriodText"),
            driver1Name = s("driver1Name"),
            driver2Name = s("driver2Name"),
            driver3Name = s("driver3Name"),
            salaryPayDate = s("salaryPayDate"),
            salaryPayMode = s("salaryPayMode"),
            bankName = s("bankName"),
            bankAccount = s("bankAccount"),
            ifscCode = s("ifscCode"),
            branchName = s("branchName")
        )
    }

    companion object {
        private const val TAG = "FirebaseSyncManager"

        const val FIREBASE_API_KEY = "AIzaSyCq6YLvP92Q4-tHSfJROgJPq1rxTfcbpqE"
        const val FIREBASE_PROJECT_ID = "smartbillpro-bc979"
        const val FIREBASE_APP_ID = "1:710923214463:android:9354da3fd664a456b7294a"
        const val FIREBASE_STORAGE_BUCKET = "smartbillpro-bc979.firebasestorage.app"
        const val FIREBASE_GCM_SENDER_ID = "710923214463"

        @Synchronized
        fun ensureFirebaseConfigured(context: Context) {
            try {
                val app = try { FirebaseApp.getInstance() } catch (e: Exception) { null }
                if (app == null) {
                    val options = FirebaseOptions.Builder()
                        .setApiKey(FIREBASE_API_KEY)
                        .setApplicationId(FIREBASE_APP_ID)
                        .setProjectId(FIREBASE_PROJECT_ID)
                        .setStorageBucket(FIREBASE_STORAGE_BUCKET)
                        .setGcmSenderId(FIREBASE_GCM_SENDER_ID)
                        .build()
                    FirebaseApp.initializeApp(context.applicationContext, options)
                    Log.i(TAG, "FirebaseApp initialized with project $FIREBASE_PROJECT_ID")
                } else if (app.options.apiKey != FIREBASE_API_KEY) {
                    Log.i(TAG, "Re-initializing FirebaseApp to update API key")
                    try { app.delete() } catch (_: Exception) {}
                    val options = FirebaseOptions.Builder()
                        .setApiKey(FIREBASE_API_KEY)
                        .setApplicationId(FIREBASE_APP_ID)
                        .setProjectId(FIREBASE_PROJECT_ID)
                        .setStorageBucket(FIREBASE_STORAGE_BUCKET)
                        .setGcmSenderId(FIREBASE_GCM_SENDER_ID)
                        .build()
                    FirebaseApp.initializeApp(context.applicationContext, options)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to configure FirebaseApp: ${e.message}")
            }
        }
    }
}
