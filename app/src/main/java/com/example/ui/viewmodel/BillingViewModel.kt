package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Bill
import com.example.data.model.SyncStatus
import com.example.data.model.Vehicle
import com.example.data.repository.AppStateRepository
import com.example.data.repository.BillingRepository
import com.example.domain.BillingCalculationEngine
import com.example.domain.CloneBillUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BillingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BillingRepository(application)
    val appStateRepository = AppStateRepository(application)

    val vehicles: StateFlow<List<Vehicle>> = repository.vehiclesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val bills: StateFlow<List<Bill>> = repository.billsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val billingRates: StateFlow<com.example.data.model.BillingRates> = repository.billingRatesFlow

    private val initialDraft = appStateRepository.loadDraftBill()

    private val _activeVehicleId = MutableStateFlow<String>(
        initialDraft?.bill?.vehicleId
            ?: appStateRepository.getActiveVehicleId()
            ?: "v1"
    )
    val activeVehicleId: StateFlow<String> = _activeVehicleId.asStateFlow()

    private val _currentFormBill = MutableStateFlow<Bill>(
        initialDraft?.bill ?: createDefaultFormBill(Vehicle.getDefaultVehicles()[0])
    )
    val currentFormBill: StateFlow<Bill> = _currentFormBill.asStateFlow()

    private val _editingBillId = MutableStateFlow<String?>(initialDraft?.editingBillId)
    val editingBillId: StateFlow<String?> = _editingBillId.asStateFlow()

    private val _historyVehicleFilter = MutableStateFlow<String>(appStateRepository.getHistoryFilter())
    val historyVehicleFilter: StateFlow<String> = _historyVehicleFilter.asStateFlow()

    private val _historySearchQuery = MutableStateFlow<String>(appStateRepository.getHistoryQuery())
    val historySearchQuery: StateFlow<String> = _historySearchQuery.asStateFlow()

    private val _selectedBillIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedBillIds: StateFlow<Set<String>> = _selectedBillIds.asStateFlow()

    val currentUser = repository.firebaseSyncManager.currentUserState
    val isSyncing = repository.firebaseSyncManager.isSyncing

    val filteredBills: StateFlow<List<Bill>> = combine(
        bills,
        _historyVehicleFilter,
        _historySearchQuery
    ) { allBills, filterId, query ->
        var list = allBills
        if (filterId != "ALL") {
            list = list.filter { it.vehicleId == filterId }
        }
        if (query.isNotBlank()) {
            val q = query.trim().lowercase(Locale.ROOT)
            list = list.filter { b ->
                b.vehicle.vehicleNo.lowercase(Locale.ROOT).contains(q) ||
                b.vehicle.ownerName.lowercase(Locale.ROOT).contains(q) ||
                b.billMonth.lowercase(Locale.ROOT).contains(q) ||
                b.refNo.lowercase(Locale.ROOT).contains(q) ||
                b.billYear.lowercase(Locale.ROOT).contains(q)
            }
        }
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.initializeDefaultsIfNeeded()
            // Auto cloud sync if already logged in on cold start
            if (repository.firebaseSyncManager.isUserLoggedIn) {
                repository.syncAllWithCloud()
            }
            vehicles.collect { list ->
                if (list.isNotEmpty()) {
                    val currentId = _activeVehicleId.value
                    val found = list.find { it.id == currentId } ?: list.first()
                    _activeVehicleId.value = found.id
                    // Only reset to default bill if NO draft exists and not editing
                    if (_editingBillId.value == null && !appStateRepository.hasDraft()) {
                        _currentFormBill.value = createDefaultFormBill(found)
                    }
                }
            }
        }
    }

    fun saveNavigationState(route: String, showReports: Boolean) {
        appStateRepository.saveNavigationState(route, showReports)
    }

    fun getLastRoute(): String = appStateRepository.getLastRoute()
    fun getShowReports(): Boolean = appStateRepository.getShowReports()

    fun switchActiveVehicle(vehicleId: String) {
        _activeVehicleId.value = vehicleId
        _historyVehicleFilter.value = vehicleId
        appStateRepository.saveActiveVehicleId(vehicleId)
        appStateRepository.saveHistoryState(vehicleId, _historySearchQuery.value)
        val v = vehicles.value.find { it.id == vehicleId } ?: return
        if (_editingBillId.value == null) {
            val current = _currentFormBill.value
            if (current.vehicleId != vehicleId) {
                val newBill = createDefaultFormBill(v)
                _currentFormBill.value = newBill
                appStateRepository.saveDraftBill(newBill, isEditing = false, editingBillId = null)
            }
        }
    }

    fun setHistoryFilter(vehicleId: String) {
        _historyVehicleFilter.value = vehicleId
        appStateRepository.saveHistoryState(vehicleId, _historySearchQuery.value)
    }

    fun setHistorySearchQuery(query: String) {
        _historySearchQuery.value = query
        appStateRepository.saveHistoryState(_historyVehicleFilter.value, query)
    }

    fun toggleBillSelection(billId: String) {
        val current = _selectedBillIds.value.toMutableSet()
        if (current.contains(billId)) {
            current.remove(billId)
        } else {
            current.add(billId)
        }
        _selectedBillIds.value = current
    }

    fun selectAllBills(selectAll: Boolean) {
        if (selectAll) {
            _selectedBillIds.value = filteredBills.value.map { it.id }.toSet()
        } else {
            _selectedBillIds.value = emptySet()
        }
    }

    fun updateFormBill(transform: (Bill) -> Bill) {
        val current = _currentFormBill.value
        val updated = transform(current)
        val v = vehicles.value.find { it.id == updated.vehicleId } ?: current.vehicle
        val calculated = BillingCalculationEngine.updateCalculations(updated, v, billingRates.value)
        _currentFormBill.value = calculated
        appStateRepository.saveDraftBill(calculated, isEditing = (_editingBillId.value != null), editingBillId = _editingBillId.value)
    }

    fun saveBillingRates(rates: com.example.data.model.BillingRates, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.saveBillingRates(rates)
            val current = _currentFormBill.value
            val v = vehicles.value.find { it.id == current.vehicleId } ?: current.vehicle
            val calculated = BillingCalculationEngine.updateCalculations(current, v, rates)
            _currentFormBill.value = calculated
            if (appStateRepository.hasDraft()) {
                appStateRepository.saveDraftBill(calculated, isEditing = (_editingBillId.value != null), editingBillId = _editingBillId.value)
            }
            onSuccess()
        }
    }

    fun resetBillingRates(onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.resetBillingRatesToDefault()
            val current = _currentFormBill.value
            val v = vehicles.value.find { it.id == current.vehicleId } ?: current.vehicle
            val calculated = BillingCalculationEngine.updateCalculations(current, v, com.example.data.model.BillingRates.DEFAULT)
            _currentFormBill.value = calculated
            if (appStateRepository.hasDraft()) {
                appStateRepository.saveDraftBill(calculated, isEditing = (_editingBillId.value != null), editingBillId = _editingBillId.value)
            }
            onSuccess()
        }
    }

    fun updateVehicleRates(
        vehicleId: String,
        monthlyCharges: Double,
        extraRate: Double,
        gstEnabled: Boolean,
        driverCount: Int,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.updateVehicleRates(vehicleId, monthlyCharges, extraRate, gstEnabled, driverCount)
            if (_activeVehicleId.value == vehicleId) {
                val current = _currentFormBill.value
                val updatedVehicle = current.vehicle.copy(
                    monthlyCharges = monthlyCharges,
                    extraRate = extraRate,
                    gstEnabled = gstEnabled,
                    driverCount = driverCount
                )
                val calculated = BillingCalculationEngine.updateCalculations(
                    current.copy(
                        vehicle = updatedVehicle,
                        monthlyCharges = monthlyCharges,
                        extraRate = extraRate
                    ),
                    updatedVehicle,
                    billingRates.value
                )
                _currentFormBill.value = calculated
                if (appStateRepository.hasDraft()) {
                    appStateRepository.saveDraftBill(calculated, isEditing = (_editingBillId.value != null), editingBillId = _editingBillId.value)
                }
            }
            onSuccess()
        }
    }

    fun cloneToNextMonth() {
        val current = _currentFormBill.value
        val cloned = CloneBillUseCase.cloneToNextMonth(current)
        _currentFormBill.value = cloned
        appStateRepository.saveDraftBill(cloned, isEditing = (_editingBillId.value != null), editingBillId = _editingBillId.value)
    }

    fun saveCurrentBill(onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            val current = _currentFormBill.value
            val timeString = SimpleDateFormat("dd/MM/yyyy, hh:mm a", Locale.getDefault()).format(Date())
            val billToSave = current.copy(savedAt = timeString)
            repository.saveBill(billToSave)

            val isEdit = _editingBillId.value != null
            _editingBillId.value = null
            appStateRepository.clearDraftBill()
            val vehicle = vehicles.value.find { it.id == _activeVehicleId.value } ?: current.vehicle
            _currentFormBill.value = createDefaultFormBill(vehicle)
            onSuccess(if (isEdit) "बिल सफलतापूर्वक अपडेट हो गया!" else "बिल सफलतापूर्वक सहेजा गया!")
        }
    }

    fun editBill(bill: Bill) {
        _editingBillId.value = bill.id
        _activeVehicleId.value = bill.vehicleId
        _currentFormBill.value = bill
        appStateRepository.saveActiveVehicleId(bill.vehicleId)
        appStateRepository.saveDraftBill(bill, isEditing = true, editingBillId = bill.id)
    }

    fun cancelEdit() {
        _editingBillId.value = null
        appStateRepository.clearDraftBill()
        val v = vehicles.value.find { it.id == _activeVehicleId.value } ?: vehicles.value.firstOrNull()
        if (v != null) {
            _currentFormBill.value = createDefaultFormBill(v)
        }
    }

    fun deleteBill(billId: String) {
        viewModelScope.launch {
            repository.deleteBill(billId)
            val current = _selectedBillIds.value.toMutableSet()
            current.remove(billId)
            _selectedBillIds.value = current
        }
    }

    fun deleteSelectedBills() {
        val ids = _selectedBillIds.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.deleteBills(ids)
            _selectedBillIds.value = emptySet()
        }
    }

    fun restoreDefaultVehicles(onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.restoreDefaultVehicles()
            switchActiveVehicle("v1")
            onSuccess()
        }
    }

    fun saveVehicle(vehicle: Vehicle, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.saveVehicle(vehicle)
            switchActiveVehicle(vehicle.id)
            onSuccess()
        }
    }

    fun deleteVehicle(vehicleId: String) {
        viewModelScope.launch {
            repository.deleteVehicle(vehicleId)
            val remaining = vehicles.value.filter { it.id != vehicleId }
            if (remaining.isNotEmpty()) {
                switchActiveVehicle(remaining.first().id)
            }
        }
    }

    fun signInFirebase(email: String, pass: String, onResult: (Result<Pair<Int, Int>>) -> Unit) {
        viewModelScope.launch {
            val res = repository.firebaseSyncManager.signIn(email, pass)
            if (res.isSuccess) {
                val syncResult = repository.syncAllWithCloud()
                onResult(syncResult)
            } else {
                onResult(Result.failure(res.exceptionOrNull() ?: Exception("Login error")))
            }
        }
    }

    fun registerFirebase(email: String, pass: String, onResult: (Result<Pair<Int, Int>>) -> Unit) {
        viewModelScope.launch {
            val res = repository.firebaseSyncManager.register(email, pass)
            if (res.isSuccess) {
                val syncResult = repository.syncAllWithCloud()
                onResult(syncResult)
            } else {
                onResult(Result.failure(res.exceptionOrNull() ?: Exception("Register error")))
            }
        }
    }

    fun signOutFirebase() {
        repository.firebaseSyncManager.signOut()
    }

    fun syncAllWithCloud(onResult: ((Result<Pair<Int, Int>>) -> Unit)? = null) {
        viewModelScope.launch {
            val result = repository.syncAllWithCloud()
            onResult?.invoke(result)
        }
    }

    fun syncPendingBills() {
        viewModelScope.launch {
            repository.syncPendingBills()
        }
    }

    suspend fun exportCsv(billsList: List<Bill>): String {
        return repository.exportBillsToCsv(billsList)
    }

    companion object {
        fun createDefaultFormBill(v: Vehicle): Bill {
            val base = Bill(
                id = "BILL-" + System.currentTimeMillis(),
                vehicleId = v.id,
                vehicle = v,
                includeCovering = true,
                billMonth = v.billMonth.ifBlank { "MARCH" },
                billYear = v.billYear.ifBlank { "2026" },
                refNo = v.refNo.ifBlank { "01" },
                billDate = v.billDate,
                orderNo = v.orderNo,
                orderDate = v.orderDate,
                uoNo = v.uoNo,
                uoDate = v.uoDate,
                receiverName = v.receiverName.ifBlank { "Assistant Engineer (Dn.)" },
                subDivisionName = v.subDivisionName.ifBlank { "उपसंभाग सक्ती (Dn.)" },
                coveringPeriodText = v.coveringPeriodText,
                itemDescription = v.itemDescription,
                driver1Name = v.driver1Name,
                driver2Name = v.driver2Name,
                driver3Name = v.driver3Name,
                salaryPayDate = v.salaryPayDate,
                salaryPayMode = v.salaryPayMode,
                openingDate = v.openingDate,
                closingDate = v.closingDate,
                openingKm = v.openingKm,
                closingKm = v.closingKm,
                logbookVol = v.logbookVol.ifBlank { "01" },
                logbookPageFrom = v.logbookPageFrom.ifBlank { "01" },
                logbookPageTo = v.logbookPageTo.ifBlank { "10" }
            )
            return BillingCalculationEngine.updateCalculations(base, v)
        }
    }
}
