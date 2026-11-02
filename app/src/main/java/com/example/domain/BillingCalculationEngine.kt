package com.example.domain

import com.example.data.model.Bill
import com.example.data.model.Vehicle
import kotlin.math.roundToLong

object BillingCalculationEngine {

    const val DAILY_WAGES = 11810.00
    const val EPF_RATE = 0.13
    const val ESIC_AMOUNT = 383.83
    const val BONUS_RATE = 0.0833
    const val GST_RATE = 0.09

    data class CalculationResult(
        val totalRun: Double,
        val extraRun: Double,
        val extraAmount: Double,
        val totalA: Double,
        val dailyWages: Double,
        val epfAmount: Double,
        val esicAmount: Double,
        val bonusAmount: Double,
        val totalB: Double,
        val additionalDriverCount: Int,
        val totalC: Double,
        val totalAC: Double,
        val cgst: Double,
        val sgst: Double,
        val grandTotal: Double,
        val grandTotalInWords: String,
        val driverSalaryGross: Double,
        val driverSalaryDeductions: Double,
        val driverSalaryNet: Double,
        val driverSalaryInWords: String
    )

    fun calculate(
        openingKm: Double,
        closingKm: Double,
        monthlyCharges: Double,
        extraRate: Double,
        driverCount: Int,
        gstEnabled: Boolean
    ): CalculationResult {
        val totalRun = maxOf(0.0, closingKm - openingKm)
        val extraRun = maxOf(0.0, totalRun - 1250.0)
        val extraAmount = extraRun * extraRate
        val totalA = monthlyCharges + extraAmount

        val epfAmount = DAILY_WAGES * EPF_RATE
        val esicAmount = ESIC_AMOUNT
        val bonusAmount = DAILY_WAGES * BONUS_RATE
        val totalB = DAILY_WAGES + epfAmount + esicAmount + bonusAmount

        // Driver count formula: Primary driver is included in monthly charge,
        // so additional drivers = max(0, driverCount - 1)
        val additionalDriverCount = if (driverCount > 0) maxOf(0, driverCount - 1) else 0
        val totalC = totalB * additionalDriverCount
        val totalAC = totalA + totalC

        val cgst: Double
        val sgst: Double
        val grandTotal: Double
        if (gstEnabled) {
            cgst = totalAC * GST_RATE
            sgst = totalAC * GST_RATE
            grandTotal = totalAC + cgst + sgst
        } else {
            cgst = 0.0
            sgst = 0.0
            grandTotal = totalAC
        }

        val inWords = numberToWordsIndian(grandTotal)
        val driverSalaryGross = DAILY_WAGES + bonusAmount
        val driverSalaryDeductions = epfAmount + esicAmount
        val driverSalaryNet = driverSalaryGross - driverSalaryDeductions
        val driverSalaryInWords = numberToWordsIndian(driverSalaryNet)

        return CalculationResult(
            totalRun = totalRun,
            extraRun = extraRun,
            extraAmount = extraAmount,
            totalA = totalA,
            dailyWages = DAILY_WAGES,
            epfAmount = epfAmount,
            esicAmount = esicAmount,
            bonusAmount = bonusAmount,
            totalB = totalB,
            additionalDriverCount = additionalDriverCount,
            totalC = totalC,
            totalAC = totalAC,
            cgst = cgst,
            sgst = sgst,
            grandTotal = grandTotal,
            grandTotalInWords = inWords,
            driverSalaryGross = driverSalaryGross,
            driverSalaryDeductions = driverSalaryDeductions,
            driverSalaryNet = driverSalaryNet,
            driverSalaryInWords = driverSalaryInWords
        )
    }

    /**
     * Exact Indian Number To Words conversion as implemented in index.html
     */
    fun numberToWordsIndian(numDouble: Double): String {
        var num = numDouble.roundToLong()
        if (num <= 0L) return "Zero Rupees Only"

        val a = arrayOf(
            "", "One ", "Two ", "Three ", "Four ", "Five ", "Six ", "Seven ", "Eight ", "Nine ",
            "Ten ", "Eleven ", "Twelve ", "Thirteen ", "Fourteen ", "Fifteen ", "Sixteen ",
            "Seventeen ", "Eighteen ", "Nineteen "
        )
        val b = arrayOf("", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety")

        fun inWords(n: Long): String {
            var str = ""
            var temp = n
            if (temp > 99) {
                val h = (temp / 100).toInt()
                str += a[h] + "Hundred "
                temp %= 100
            }
            if (temp > 0) {
                if (str.isNotEmpty()) str += "and "
                val tInt = temp.toInt()
                str += if (tInt < 20) {
                    a[tInt]
                } else {
                    b[tInt / 10] + " " + a[tInt % 10]
                }
            }
            return str
        }

        var result = ""
        val crore = num / 10000000L
        num %= 10000000L
        val lakh = num / 100000L
        num %= 100000L
        val thousand = num / 1000L
        num %= 1000L

        if (crore > 0) result += inWords(crore) + "Crore "
        if (lakh > 0) result += inWords(lakh) + "Lakh "
        if (thousand > 0) result += inWords(thousand) + "Thousand "
        if (num > 0) result += inWords(num)

        return "RUPEES " + result.trim() + " ONLY"
    }

    /**
     * Helper to re-evaluate calculations on a Bill instance
     */
    fun updateCalculations(bill: Bill, vehicle: Vehicle): Bill {
        val res = calculate(
            openingKm = bill.openingKm,
            closingKm = bill.closingKm,
            monthlyCharges = vehicle.monthlyCharges,
            extraRate = vehicle.extraRate,
            driverCount = vehicle.driverCount,
            gstEnabled = vehicle.gstEnabled
        )
        return bill.copy(
            vehicle = vehicle,
            totalRun = res.totalRun,
            extraRun = res.extraRun,
            extraAmount = res.extraAmount,
            totalA = res.totalA,
            extraRate = vehicle.extraRate,
            monthlyCharges = vehicle.monthlyCharges,
            dailyWages = res.dailyWages,
            epfAmount = res.epfAmount,
            esicAmount = res.esicAmount,
            bonusAmount = res.bonusAmount,
            totalB = res.totalB,
            additionalDriverCount = res.additionalDriverCount,
            totalC = res.totalC,
            totalAC = res.totalAC,
            cgst = res.cgst,
            sgst = res.sgst,
            grandTotal = res.grandTotal,
            inWords = res.grandTotalInWords,
            driverSalaryGross = res.driverSalaryGross,
            driverSalaryDeductions = res.driverSalaryDeductions,
            driverSalaryNet = res.driverSalaryNet,
            driverSalaryInWords = res.driverSalaryInWords
        )
    }
}
