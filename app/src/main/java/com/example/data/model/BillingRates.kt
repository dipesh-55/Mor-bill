package com.example.data.model

data class BillingRates(
    val dailyWages: Double = 11810.00,
    val epfRatePercent: Double = 13.00,
    val esicAmount: Double = 383.83,
    val bonusRatePercent: Double = 8.33,
    val cgstRatePercent: Double = 9.00,
    val sgstRatePercent: Double = 9.00
) {
    val epfMultiplier: Double get() = epfRatePercent / 100.0
    val bonusMultiplier: Double get() = bonusRatePercent / 100.0
    val cgstMultiplier: Double get() = cgstRatePercent / 100.0
    val sgstMultiplier: Double get() = sgstRatePercent / 100.0

    companion object {
        val DEFAULT = BillingRates(
            dailyWages = 11810.00,
            epfRatePercent = 13.00,
            esicAmount = 383.83,
            bonusRatePercent = 8.33,
            cgstRatePercent = 9.00,
            sgstRatePercent = 9.00
        )
    }
}
