package com.example

import com.example.data.model.Vehicle
import com.example.domain.BillingCalculationEngine
import com.example.domain.CloneBillUseCase
import org.junit.Assert.*
import org.junit.Test

class BillingCalculationEngineTest {

    @Test
    fun testVehicle1Calculation() {
        // Vehicle 1: 5970, Monthly: 52800, Rate: 14.20, Drivers: 0, GST: true
        val openingKm = 225473.0
        val closingKm = 227961.0
        val monthlyCharges = 52800.00
        val extraRate = 14.20
        val driverCount = 0
        val gstEnabled = true

        val res = BillingCalculationEngine.calculate(
            openingKm, closingKm, monthlyCharges, extraRate, driverCount, gstEnabled
        )

        assertEquals(2488.0, res.totalRun, 0.01)
        assertEquals(1238.0, res.extraRun, 0.01) // 2488 - 1250 = 1238
        assertEquals(17579.60, res.extraAmount, 0.01) // 1238 * 14.20 = 17579.60
        assertEquals(70379.60, res.totalA, 0.01) // 52800 + 17579.60 = 70379.60
        assertEquals(0, res.additionalDriverCount)
        assertEquals(0.0, res.totalC, 0.01)
        assertEquals(70379.60, res.totalAC, 0.01)
        assertEquals(6334.164, res.cgst, 0.01) // 9% of 70379.60
        assertEquals(6334.164, res.sgst, 0.01) // 9% of 70379.60
        assertEquals(83047.928, res.grandTotal, 0.01)
    }

    @Test
    fun testVehicle4SpecialHeaderAndNonGst() {
        val v4 = Vehicle.getDefaultVehicles().first { it.id == "v4" }
        assertEquals("MONGRA BAI", v4.ownerName)
        assertEquals("MISS M. RATHORE", v4.getMainBillHeaderTitle()) // Special requirement verification!
        assertFalse(v4.gstEnabled)

        val res = BillingCalculationEngine.calculate(
            openingKm = 98117.0,
            closingKm = 100073.0,
            monthlyCharges = 43800.0,
            extraRate = 11.40,
            driverCount = 3,
            gstEnabled = false
        )

        assertEquals(1956.0, res.totalRun, 0.01)
        assertEquals(706.0, res.extraRun, 0.01) // 1956 - 1250
        assertEquals(8048.40, res.extraAmount, 0.01)
        assertEquals(2, res.additionalDriverCount) // 3 - 1 = 2
        assertEquals(0.0, res.cgst, 0.001) // Non-GST vehicle!
        assertEquals(0.0, res.sgst, 0.001)
        assertEquals(res.totalAC, res.grandTotal, 0.01)
    }

    @Test
    fun testNumberToWordsIndian() {
        val words = BillingCalculationEngine.numberToWordsIndian(43800.0)
        assertTrue(words.contains("Forty Three Thousand Eight Hundred"))
        assertTrue(words.endsWith("ONLY"))
    }

    @Test
    fun testAddOneMonthToDateString() {
        assertEquals("22/04/2026", CloneBillUseCase.addOneMonthToDateString("22/03/2026"))
        assertEquals("01/01/2027", CloneBillUseCase.addOneMonthToDateString("01/12/2026"))
    }
}
