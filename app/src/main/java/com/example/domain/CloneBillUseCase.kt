package com.example.domain

import com.example.data.model.Bill

object CloneBillUseCase {

    val MONTH_NAMES = listOf(
        "JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE",
        "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER"
    )

    fun cloneToNextMonth(currentBill: Bill): Bill {
        // Month increment
        val currentMonthUpper = currentBill.billMonth.uppercase()
        val idx = MONTH_NAMES.indexOf(currentMonthUpper)
        val nextMonth = if (idx != -1) MONTH_NAMES[(idx + 1) % 12] else currentBill.billMonth
        val currentYearInt = currentBill.billYear.toIntOrNull() ?: 2026
        val nextYear = if (idx == 11) (currentYearInt + 1).toString() else currentBill.billYear

        val newOpeningDate = addOneMonthToDateString(currentBill.openingDate)
        val newClosingDate = addOneMonthToDateString(currentBill.closingDate)
        val newBillDate = addOneMonthToDateString(currentBill.billDate)
        val newSalaryPayDate = addOneMonthToDateString(currentBill.salaryPayDate)

        // Carry forward KM: closing KM becomes opening KM, closing KM estimated at +1500
        val newOpeningKm = currentBill.closingKm
        val newClosingKm = newOpeningKm + 1500.0

        val currentRefInt = currentBill.refNo.toIntOrNull() ?: 1
        val newRefNo = (currentRefInt + 1).toString().padStart(2, '0')

        // Logbook pages advancement
        val pFrom = currentBill.logbookPageFrom.toIntOrNull() ?: 0
        val pTo = currentBill.logbookPageTo.toIntOrNull() ?: 0
        val (newPageFrom, newPageTo) = if (pTo > 0 && pFrom > 0) {
            val diff = pTo - pFrom
            val newFrom = pTo + 1
            val newTo = newFrom + if (diff > 0) diff else 17
            Pair(newFrom.toString().padStart(2, '0'), newTo.toString().padStart(2, '0'))
        } else {
            Pair(currentBill.logbookPageFrom, currentBill.logbookPageTo)
        }

        val baseBill = currentBill.copy(
            id = "BILL-" + System.currentTimeMillis(),
            billMonth = nextMonth,
            billYear = nextYear,
            refNo = newRefNo,
            billDate = newBillDate,
            openingDate = newOpeningDate,
            closingDate = newClosingDate,
            openingKm = newOpeningKm,
            closingKm = newClosingKm,
            salaryPayDate = newSalaryPayDate,
            logbookPageFrom = newPageFrom,
            logbookPageTo = newPageTo,
            createdAt = System.currentTimeMillis()
        )

        return BillingCalculationEngine.updateCalculations(baseBill, currentBill.vehicle)
    }

    fun addOneMonthToDateString(dateStr: String): String {
        if (dateStr.isBlank()) return dateStr
        val sep = when {
            dateStr.contains('/') -> "/"
            dateStr.contains('.') -> "."
            dateStr.contains('-') -> "-"
            else -> return dateStr
        }
        val parts = dateStr.split(sep)
        if (parts.size != 3) return dateStr

        var d = parts[0].toIntOrNull() ?: return dateStr
        var m = parts[1].toIntOrNull() ?: return dateStr
        var y = parts[2].toIntOrNull() ?: return dateStr

        m++
        if (m > 12) {
            m = 1
            y++
        }

        val maxDays = when (m) {
            2 -> if (y % 4 == 0 && (y % 100 != 0 || y % 400 == 0)) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }
        if (d > maxDays) d = maxDays

        return String.format("%02d%s%02d%s%04d", d, sep, m, sep, y)
    }
}
