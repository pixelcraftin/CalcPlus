package com.pixelcraftin.calcplus

import androidx.compose.runtime.mutableStateMapOf
import com.pixelcraftin.calcplus.data.MoneyCounterEngine
import com.pixelcraftin.calcplus.data.MoneyCurrency
import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyCounterTest {

    @Test
    fun testIndianRupeeCalculationAndFormatting() {
        val counts = mapOf(
            "inr_b_500" to 200L, // 1,00,000.00
            "inr_b_200" to 10L,  // 2,000.00
            "inr_c_10" to 5L,    // 50.00
            "inr_c_50p" to 3L    // 1.50
        )
        val result = MoneyCounterEngine.calculate(MoneyCurrency.INR, counts)

        assertEquals(10_200_000L, result.billsTotalMinor)
        assertEquals(5_150L, result.coinsTotalMinor)
        assertEquals(10_205_150L, result.grandTotalMinor)
        assertEquals(210L, result.totalBillsCount)
        assertEquals(8L, result.totalCoinsCount)
        assertEquals(218L, result.totalPieces)
        assertEquals("₹ 1,02,051.50", MoneyCounterEngine.formatMinorAmount(MoneyCurrency.INR, result.grandTotalMinor))
    }

    @Test
    fun testUsdCalculationAndFormatting() {
        val counts = mapOf(
            "usd_b_100" to 2L,
            "usd_b_20" to 3L,
            "usd_c_25" to 3L,
            "usd_c_1" to 4L
        )
        val result = MoneyCounterEngine.calculate(MoneyCurrency.USD, counts)

        assertEquals(26_000L, result.billsTotalMinor)
        assertEquals(79L, result.coinsTotalMinor)
        assertEquals(26_079L, result.grandTotalMinor)
        assertEquals("$ 260.79", MoneyCounterEngine.formatMinorAmount(MoneyCurrency.USD, result.grandTotalMinor))
    }

    @Test
    fun testEmptyAndNegativeCountsIgnored() {
        val result = MoneyCounterEngine.calculate(
            MoneyCurrency.EUR,
            mapOf("eur_b_50" to -5L, "eur_c_2" to 0L)
        )
        assertEquals(0L, result.grandTotalMinor)
        assertEquals(0L, result.totalPieces)
        assertEquals(0, result.breakdown.size)
        assertEquals("€ 0.00", MoneyCounterEngine.formatMinorAmount(MoneyCurrency.EUR, result.grandTotalMinor))
    }

    @Test
    fun testIndependentDenominationStateRetentionAndReset() {
        val counts = mutableStateMapOf<String, String>()
        val currency = MoneyCurrency.INR

        // Simulate entering values across multiple bills and coins sequentially
        counts["${currency.code}_inr_b_2000"] = "3"
        counts["${currency.code}_inr_b_500"] = "4"
        counts["${currency.code}_inr_c_20"] = "10"

        assertEquals("3", counts["${currency.code}_inr_b_2000"])
        assertEquals("4", counts["${currency.code}_inr_b_500"])
        assertEquals("10", counts["${currency.code}_inr_c_20"])

        val activeDenoms = MoneyCounterEngine.getBills(currency) + MoneyCounterEngine.getCoins(currency)
        val parsed = buildMap {
            for (denom in activeDenoms) {
                val v = counts["${currency.code}_${denom.id}"]?.toLongOrNull() ?: 0L
                if (v > 0L) put(denom.id, v)
            }
        }
        val result = MoneyCounterEngine.calculate(currency, parsed)

        assertEquals(800_000L, result.billsTotalMinor) // 3*2000 + 4*500 = 8000
        assertEquals(20_000L, result.coinsTotalMinor) // 10*20 = 200
        assertEquals(820_000L, result.grandTotalMinor) // 8200
        assertEquals(17L, result.totalPieces)

        // Reset / currency switch clears counts
        counts.clear()
        assertEquals(0, counts.size)
    }
}
