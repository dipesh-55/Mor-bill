package com.example.data.firebase

import android.util.Log
import com.example.data.model.Bill
import com.example.data.model.SyncStatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class FirebaseSyncManager {

    private val auth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (e: Exception) {
        Log.w(TAG, "FirebaseAuth initialization fallback: ${e.message}")
        null
    }

    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (e: Exception) {
        Log.w(TAG, "FirebaseFirestore initialization fallback: ${e.message}")
        null
    }

    private val _currentUserState = MutableStateFlow<FirebaseUser?>(auth?.currentUser)
    val currentUserState: StateFlow<FirebaseUser?> = _currentUserState.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    init {
        try {
            auth?.addAuthStateListener { firebaseAuth ->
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
            val result = a.signInWithEmailAndPassword(email, pass).await()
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
            val result = a.createUserWithEmailAndPassword(email, pass).await()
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
            val data = hashMapOf(
                "id" to bill.id,
                "vehicleId" to bill.vehicleId,
                "billMonth" to bill.billMonth,
                "billYear" to bill.billYear,
                "refNo" to bill.refNo,
                "billDate" to bill.billDate,
                "orderNo" to bill.orderNo,
                "orderDate" to bill.orderDate,
                "uoNo" to bill.uoNo,
                "uoDate" to bill.uoDate,
                "receiverName" to bill.receiverName,
                "subDivisionName" to bill.subDivisionName,
                "coveringPeriodText" to bill.coveringPeriodText,
                "itemDescription" to bill.itemDescription,
                "openingDate" to bill.openingDate,
                "closingDate" to bill.closingDate,
                "openingKm" to bill.openingKm,
                "closingKm" to bill.closingKm,
                "totalRun" to bill.totalRun,
                "extraRun" to bill.extraRun,
                "extraAmount" to bill.extraAmount,
                "grandTotal" to bill.grandTotal,
                "inWords" to bill.inWords,
                "driver1Name" to bill.driver1Name,
                "driver2Name" to bill.driver2Name,
                "driver3Name" to bill.driver3Name,
                "salaryPayDate" to bill.salaryPayDate,
                "salaryPayMode" to bill.salaryPayMode,
                "logbookVol" to bill.logbookVol,
                "logbookPageFrom" to bill.logbookPageFrom,
                "logbookPageTo" to bill.logbookPageTo,
                "savedAt" to bill.savedAt,
                "createdAt" to bill.createdAt,
                "vehicleNo" to bill.vehicle.vehicleNo,
                "ownerName" to bill.vehicle.ownerName,
                "billHeaderName" to bill.vehicle.billHeaderName,
                "gstEnabled" to bill.vehicle.gstEnabled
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
            Result.failure(e)
        } finally {
            _isSyncing.value = false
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

    companion object {
        private const val TAG = "FirebaseSyncManager"
    }
}
