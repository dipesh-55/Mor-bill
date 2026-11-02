package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.Bill
import com.example.data.model.SyncStatus
import com.example.data.model.Vehicle
import org.json.JSONObject

data class DraftBillData(
    val bill: Bill,
    val isEditing: Boolean,
    val editingBillId: String?
)

/**
 * Manages persistent state across app closes, process kills, and minimizes.
 * Restores user navigation screen, draft bill inputs, and active selections.
 */
class AppStateRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("smart_bill_app_state", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LAST_ROUTE = "key_last_route"
        private const val KEY_SHOW_REPORTS = "key_show_reports"
        private const val KEY_ACTIVE_VEHICLE_ID = "key_active_vehicle_id"
        private const val KEY_HAS_DRAFT = "key_has_draft"
        private const val KEY_IS_EDITING = "key_is_editing"
        private const val KEY_EDITING_BILL_ID = "key_editing_bill_id"
        private const val KEY_DRAFT_BILL_JSON = "key_draft_bill_json"
        private const val KEY_HISTORY_FILTER = "key_history_filter"
        private const val KEY_HISTORY_QUERY = "key_history_query"
    }

    fun saveNavigationState(route: String, showReports: Boolean) {
        prefs.edit()
            .putString(KEY_LAST_ROUTE, route)
            .putBoolean(KEY_SHOW_REPORTS, showReports)
            .apply()
    }

    fun getLastRoute(): String {
        return prefs.getString(KEY_LAST_ROUTE, "home") ?: "home"
    }

    fun getShowReports(): Boolean {
        return prefs.getBoolean(KEY_SHOW_REPORTS, false)
    }

    fun saveActiveVehicleId(vehicleId: String) {
        prefs.edit().putString(KEY_ACTIVE_VEHICLE_ID, vehicleId).apply()
    }

    fun getActiveVehicleId(): String? {
        return prefs.getString(KEY_ACTIVE_VEHICLE_ID, null)
    }

    fun saveHistoryState(filterVehicleId: String, query: String) {
        prefs.edit()
            .putString(KEY_HISTORY_FILTER, filterVehicleId)
            .putString(KEY_HISTORY_QUERY, query)
            .apply()
    }

    fun getHistoryFilter(): String {
        return prefs.getString(KEY_HISTORY_FILTER, "ALL") ?: "ALL"
    }

    fun getHistoryQuery(): String {
        return prefs.getString(KEY_HISTORY_QUERY, "") ?: ""
    }

    fun hasDraft(): Boolean {
        return prefs.getBoolean(KEY_HAS_DRAFT, false) && prefs.contains(KEY_DRAFT_BILL_JSON)
    }

    fun saveDraftBill(bill: Bill, isEditing: Boolean, editingBillId: String?) {
        try {
            val jsonStr = billToJson(bill).toString()
            prefs.edit()
                .putBoolean(KEY_HAS_DRAFT, true)
                .putBoolean(KEY_IS_EDITING, isEditing)
                .putString(KEY_EDITING_BILL_ID, editingBillId)
                .putString(KEY_DRAFT_BILL_JSON, jsonStr)
                .apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadDraftBill(): DraftBillData? {
        if (!hasDraft()) return null
        val jsonStr = prefs.getString(KEY_DRAFT_BILL_JSON, null) ?: return null
        return try {
            val json = JSONObject(jsonStr)
            val bill = jsonToBill(json)
            val isEditing = prefs.getBoolean(KEY_IS_EDITING, false)
            val editingBillId = prefs.getString(KEY_EDITING_BILL_ID, null)
            DraftBillData(bill, isEditing, editingBillId)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun clearDraftBill() {
        prefs.edit()
            .putBoolean(KEY_HAS_DRAFT, false)
            .putBoolean(KEY_IS_EDITING, false)
            .remove(KEY_EDITING_BILL_ID)
            .remove(KEY_DRAFT_BILL_JSON)
            .apply()
    }

    private fun vehicleToJson(v: Vehicle): JSONObject {
        return JSONObject().apply {
            put("id", v.id)
            put("ownerName", v.ownerName)
            put("billHeaderName", v.billHeaderName ?: "")
            put("vehicleNo", v.vehicleNo)
            put("panNo", v.panNo)
            put("gstin", v.gstin)
            put("vendorNo", v.vendorNo)
            put("gstEnabled", v.gstEnabled)
            put("driverCount", v.driverCount)
            put("extraRate", v.extraRate)
            put("monthlyCharges", v.monthlyCharges)
            put("ownerAddress", v.ownerAddress)
            put("toAddress", v.toAddress)
            put("orderNo", v.orderNo)
            put("orderDate", v.orderDate)
            put("uoNo", v.uoNo)
            put("uoDate", v.uoDate)
            put("receiverName", v.receiverName)
            put("subDivisionName", v.subDivisionName)
            put("itemDescription", v.itemDescription)
            put("billMonth", v.billMonth)
            put("billYear", v.billYear)
            put("refNo", v.refNo)
            put("billDate", v.billDate)
            put("openingDate", v.openingDate)
            put("closingDate", v.closingDate)
            put("openingKm", v.openingKm)
            put("closingKm", v.closingKm)
            put("logbookVol", v.logbookVol)
            put("logbookPageFrom", v.logbookPageFrom)
            put("logbookPageTo", v.logbookPageTo)
            put("coveringPeriodText", v.coveringPeriodText)
            put("driver1Name", v.driver1Name)
            put("driver2Name", v.driver2Name)
            put("driver3Name", v.driver3Name)
            put("salaryPayDate", v.salaryPayDate)
            put("salaryPayMode", v.salaryPayMode)
            put("bankName", v.bankName)
            put("bankAccount", v.bankAccount)
            put("ifscCode", v.ifscCode)
            put("branchName", v.branchName)
        }
    }

    private fun jsonToVehicle(json: JSONObject): Vehicle {
        val billHeader = json.optString("billHeaderName", "")
        return Vehicle(
            id = json.optString("id", "v1"),
            ownerName = json.optString("ownerName", ""),
            billHeaderName = if (billHeader.isNotBlank()) billHeader else null,
            vehicleNo = json.optString("vehicleNo", ""),
            panNo = json.optString("panNo", ""),
            gstin = json.optString("gstin", ""),
            vendorNo = json.optString("vendorNo", ""),
            gstEnabled = json.optBoolean("gstEnabled", true),
            driverCount = json.optInt("driverCount", 0),
            extraRate = json.optDouble("extraRate", 11.40),
            monthlyCharges = json.optDouble("monthlyCharges", 43800.0),
            ownerAddress = json.optString("ownerAddress", ""),
            toAddress = json.optString("toAddress", ""),
            orderNo = json.optString("orderNo", ""),
            orderDate = json.optString("orderDate", ""),
            uoNo = json.optString("uoNo", ""),
            uoDate = json.optString("uoDate", ""),
            receiverName = json.optString("receiverName", ""),
            subDivisionName = json.optString("subDivisionName", ""),
            itemDescription = json.optString("itemDescription", ""),
            billMonth = json.optString("billMonth", "MARCH"),
            billYear = json.optString("billYear", "2026"),
            refNo = json.optString("refNo", "01"),
            billDate = json.optString("billDate", ""),
            openingDate = json.optString("openingDate", ""),
            closingDate = json.optString("closingDate", ""),
            openingKm = json.optDouble("openingKm", 0.0),
            closingKm = json.optDouble("closingKm", 0.0),
            logbookVol = json.optString("logbookVol", "01"),
            logbookPageFrom = json.optString("logbookPageFrom", "01"),
            logbookPageTo = json.optString("logbookPageTo", "10"),
            coveringPeriodText = json.optString("coveringPeriodText", ""),
            driver1Name = json.optString("driver1Name", ""),
            driver2Name = json.optString("driver2Name", ""),
            driver3Name = json.optString("driver3Name", ""),
            salaryPayDate = json.optString("salaryPayDate", ""),
            salaryPayMode = json.optString("salaryPayMode", "CASH"),
            bankName = json.optString("bankName", ""),
            bankAccount = json.optString("bankAccount", ""),
            ifscCode = json.optString("ifscCode", ""),
            branchName = json.optString("branchName", "")
        )
    }

    private fun billToJson(b: Bill): JSONObject {
        return JSONObject().apply {
            put("id", b.id)
            put("vehicleId", b.vehicleId)
            put("vehicle", vehicleToJson(b.vehicle))
            put("includeCovering", b.includeCovering)
            put("billMonth", b.billMonth)
            put("billYear", b.billYear)
            put("refNo", b.refNo)
            put("billDate", b.billDate)
            put("orderNo", b.orderNo)
            put("orderDate", b.orderDate)
            put("uoNo", b.uoNo)
            put("uoDate", b.uoDate)
            put("receiverName", b.receiverName)
            put("subDivisionName", b.subDivisionName)
            put("coveringPeriodText", b.coveringPeriodText)
            put("itemDescription", b.itemDescription)
            put("driver1Name", b.driver1Name)
            put("driver2Name", b.driver2Name)
            put("driver3Name", b.driver3Name)
            put("salaryPayDate", b.salaryPayDate)
            put("salaryPayMode", b.salaryPayMode)
            put("openingDate", b.openingDate)
            put("closingDate", b.closingDate)
            put("openingKm", b.openingKm)
            put("closingKm", b.closingKm)
            put("totalRun", b.totalRun)
            put("extraRun", b.extraRun)
            put("extraAmount", b.extraAmount)
            put("totalA", b.totalA)
            put("extraRate", b.extraRate)
            put("monthlyCharges", b.monthlyCharges)
            put("dailyWages", b.dailyWages)
            put("epfAmount", b.epfAmount)
            put("esicAmount", b.esicAmount)
            put("bonusAmount", b.bonusAmount)
            put("totalB", b.totalB)
            put("additionalDriverCount", b.additionalDriverCount)
            put("totalC", b.totalC)
            put("totalAC", b.totalAC)
            put("cgst", b.cgst)
            put("sgst", b.sgst)
            put("grandTotal", b.grandTotal)
            put("inWords", b.inWords)
            put("driverSalaryGross", b.driverSalaryGross)
            put("driverSalaryDeductions", b.driverSalaryDeductions)
            put("driverSalaryNet", b.driverSalaryNet)
            put("driverSalaryInWords", b.driverSalaryInWords)
            put("logbookVol", b.logbookVol)
            put("logbookPageFrom", b.logbookPageFrom)
            put("logbookPageTo", b.logbookPageTo)
            put("savedAt", b.savedAt)
            put("createdAt", b.createdAt)
            put("syncStatus", b.syncStatus.name)
        }
    }

    private fun jsonToBill(json: JSONObject): Bill {
        val vehicleObj = json.optJSONObject("vehicle") ?: JSONObject()
        val v = jsonToVehicle(vehicleObj)
        val syncStatusStr = json.optString("syncStatus", SyncStatus.SAVED_LOCALLY.name)
        val syncStatus = try {
            SyncStatus.valueOf(syncStatusStr)
        } catch (_: Exception) {
            SyncStatus.SAVED_LOCALLY
        }
        return Bill(
            id = json.optString("id", "BILL-" + System.currentTimeMillis()),
            vehicleId = json.optString("vehicleId", v.id),
            vehicle = v,
            includeCovering = json.optBoolean("includeCovering", true),
            billMonth = json.optString("billMonth", "MARCH"),
            billYear = json.optString("billYear", "2026"),
            refNo = json.optString("refNo", "01"),
            billDate = json.optString("billDate", ""),
            orderNo = json.optString("orderNo", ""),
            orderDate = json.optString("orderDate", ""),
            uoNo = json.optString("uoNo", ""),
            uoDate = json.optString("uoDate", ""),
            receiverName = json.optString("receiverName", ""),
            subDivisionName = json.optString("subDivisionName", ""),
            coveringPeriodText = json.optString("coveringPeriodText", ""),
            itemDescription = json.optString("itemDescription", ""),
            driver1Name = json.optString("driver1Name", ""),
            driver2Name = json.optString("driver2Name", ""),
            driver3Name = json.optString("driver3Name", ""),
            salaryPayDate = json.optString("salaryPayDate", ""),
            salaryPayMode = json.optString("salaryPayMode", "CASH"),
            openingDate = json.optString("openingDate", ""),
            closingDate = json.optString("closingDate", ""),
            openingKm = json.optDouble("openingKm", 0.0),
            closingKm = json.optDouble("closingKm", 0.0),
            totalRun = json.optDouble("totalRun", 0.0),
            extraRun = json.optDouble("extraRun", 0.0),
            extraAmount = json.optDouble("extraAmount", 0.0),
            totalA = json.optDouble("totalA", 0.0),
            extraRate = json.optDouble("extraRate", 11.40),
            monthlyCharges = json.optDouble("monthlyCharges", 43800.0),
            dailyWages = json.optDouble("dailyWages", 11810.0),
            epfAmount = json.optDouble("epfAmount", 1535.30),
            esicAmount = json.optDouble("esicAmount", 383.83),
            bonusAmount = json.optDouble("bonusAmount", 983.77),
            totalB = json.optDouble("totalB", 14712.90),
            additionalDriverCount = json.optInt("additionalDriverCount", 0),
            totalC = json.optDouble("totalC", 0.0),
            totalAC = json.optDouble("totalAC", 0.0),
            cgst = json.optDouble("cgst", 0.0),
            sgst = json.optDouble("sgst", 0.0),
            grandTotal = json.optDouble("grandTotal", 0.0),
            inWords = json.optString("inWords", ""),
            driverSalaryGross = json.optDouble("driverSalaryGross", 0.0),
            driverSalaryDeductions = json.optDouble("driverSalaryDeductions", 0.0),
            driverSalaryNet = json.optDouble("driverSalaryNet", 0.0),
            driverSalaryInWords = json.optString("driverSalaryInWords", ""),
            logbookVol = json.optString("logbookVol", "01"),
            logbookPageFrom = json.optString("logbookPageFrom", "01"),
            logbookPageTo = json.optString("logbookPageTo", "10"),
            savedAt = json.optString("savedAt", ""),
            createdAt = json.optLong("createdAt", System.currentTimeMillis()),
            syncStatus = syncStatus
        )
    }
}
