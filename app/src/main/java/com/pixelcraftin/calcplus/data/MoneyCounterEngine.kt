package com.pixelcraftin.calcplus.data

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class MoneyCurrency(
    val code: String,
    val symbol: String,
    val displayName: String
) {
    INR("INR", "₹", "Indian Rupee"),
    USD("USD", "$", "US Dollar"),
    EUR("EUR", "€", "Euro"),
    GBP("GBP", "£", "British Pound")
}

data class MoneyDenomination(
    val id: String,
    val label: String,
    val valueInMinorUnits: Long,
    val isBill: Boolean
)

data class MoneyBreakdownItem(
    val denomination: MoneyDenomination,
    val count: Long,
    val subtotalInMinorUnits: Long
)

data class MoneyCountResult(
    val currency: MoneyCurrency,
    val billsTotalMinor: Long,
    val coinsTotalMinor: Long,
    val grandTotalMinor: Long,
    val totalBillsCount: Long,
    val totalCoinsCount: Long,
    val breakdown: List<MoneyBreakdownItem>
) {
    val totalPieces: Long get() = totalBillsCount + totalCoinsCount
}

object MoneyCounterEngine {

    private val inrBills = listOf(
        MoneyDenomination("inr_b_2000", "₹2000", 200_000L, isBill = true),
        MoneyDenomination("inr_b_500", "₹500", 50_000L, isBill = true),
        MoneyDenomination("inr_b_200", "₹200", 20_000L, isBill = true),
        MoneyDenomination("inr_b_100", "₹100", 10_000L, isBill = true),
        MoneyDenomination("inr_b_50", "₹50", 5_000L, isBill = true),
        MoneyDenomination("inr_b_20", "₹20", 2_000L, isBill = true),
        MoneyDenomination("inr_b_10", "₹10", 1_000L, isBill = true)
    )

    private val inrCoins = listOf(
        MoneyDenomination("inr_c_20", "₹20", 2_000L, isBill = false),
        MoneyDenomination("inr_c_10", "₹10", 1_000L, isBill = false),
        MoneyDenomination("inr_c_5", "₹5", 500L, isBill = false),
        MoneyDenomination("inr_c_2", "₹2", 200L, isBill = false),
        MoneyDenomination("inr_c_1", "₹1", 100L, isBill = false),
        MoneyDenomination("inr_c_50p", "50p", 50L, isBill = false)
    )

    private val usdBills = listOf(
        MoneyDenomination("usd_b_100", "$100", 10_000L, isBill = true),
        MoneyDenomination("usd_b_50", "$50", 5_000L, isBill = true),
        MoneyDenomination("usd_b_20", "$20", 2_000L, isBill = true),
        MoneyDenomination("usd_b_10", "$10", 1_000L, isBill = true),
        MoneyDenomination("usd_b_5", "$5", 500L, isBill = true),
        MoneyDenomination("usd_b_2", "$2", 200L, isBill = true),
        MoneyDenomination("usd_b_1", "$1", 100L, isBill = true)
    )

    private val usdCoins = listOf(
        MoneyDenomination("usd_c_100", "100¢", 100L, isBill = false),
        MoneyDenomination("usd_c_50", "50¢", 50L, isBill = false),
        MoneyDenomination("usd_c_25", "25¢", 25L, isBill = false),
        MoneyDenomination("usd_c_10", "10¢", 10L, isBill = false),
        MoneyDenomination("usd_c_5", "5¢", 5L, isBill = false),
        MoneyDenomination("usd_c_1", "1¢", 1L, isBill = false)
    )

    private val eurBills = listOf(
        MoneyDenomination("eur_b_500", "€500", 50_000L, isBill = true),
        MoneyDenomination("eur_b_200", "€200", 20_000L, isBill = true),
        MoneyDenomination("eur_b_100", "€100", 10_000L, isBill = true),
        MoneyDenomination("eur_b_50", "€50", 5_000L, isBill = true),
        MoneyDenomination("eur_b_20", "€20", 2_000L, isBill = true),
        MoneyDenomination("eur_b_10", "€10", 1_000L, isBill = true),
        MoneyDenomination("eur_b_5", "€5", 500L, isBill = true)
    )

    private val eurCoins = listOf(
        MoneyDenomination("eur_c_2", "€2", 200L, isBill = false),
        MoneyDenomination("eur_c_1", "€1", 100L, isBill = false),
        MoneyDenomination("eur_c_50", "50c", 50L, isBill = false),
        MoneyDenomination("eur_c_20", "20c", 20L, isBill = false),
        MoneyDenomination("eur_c_10", "10c", 10L, isBill = false),
        MoneyDenomination("eur_c_5", "5c", 5L, isBill = false),
        MoneyDenomination("eur_c_2", "2c", 2L, isBill = false),
        MoneyDenomination("eur_c_1", "1c", 1L, isBill = false)
    )

    private val gbpBills = listOf(
        MoneyDenomination("gbp_b_50", "£50", 5_000L, isBill = true),
        MoneyDenomination("gbp_b_20", "£20", 2_000L, isBill = true),
        MoneyDenomination("gbp_b_10", "£10", 1_000L, isBill = true),
        MoneyDenomination("gbp_b_5", "£5", 500L, isBill = true)
    )

    private val gbpCoins = listOf(
        MoneyDenomination("gbp_c_2", "£2", 200L, isBill = false),
        MoneyDenomination("gbp_c_1", "£1", 100L, isBill = false),
        MoneyDenomination("gbp_c_50p", "50p", 50L, isBill = false),
        MoneyDenomination("gbp_c_20p", "20p", 20L, isBill = false),
        MoneyDenomination("gbp_c_10p", "10p", 10L, isBill = false),
        MoneyDenomination("gbp_c_5p", "5p", 5L, isBill = false),
        MoneyDenomination("gbp_c_2p", "2p", 2L, isBill = false),
        MoneyDenomination("gbp_c_1p", "1p", 1L, isBill = false)
    )

    fun getBills(currency: MoneyCurrency): List<MoneyDenomination> = when (currency) {
        MoneyCurrency.INR -> inrBills
        MoneyCurrency.USD -> usdBills
        MoneyCurrency.EUR -> eurBills
        MoneyCurrency.GBP -> gbpBills
    }

    fun getCoins(currency: MoneyCurrency): List<MoneyDenomination> = when (currency) {
        MoneyCurrency.INR -> inrCoins
        MoneyCurrency.USD -> usdCoins
        MoneyCurrency.EUR -> eurCoins
        MoneyCurrency.GBP -> gbpCoins
    }

    fun calculate(currency: MoneyCurrency, counts: Map<String, Long>): MoneyCountResult {
        val bills = getBills(currency)
        val coins = getCoins(currency)

        var billsTotal = 0L
        var coinsTotal = 0L
        var billsCount = 0L
        var coinsCount = 0L
        val breakdown = mutableListOf<MoneyBreakdownItem>()

        for (denom in bills + coins) {
            val count = (counts[denom.id] ?: 0L).coerceAtLeast(0L)
            if (count > 0L) {
                val subtotal = denom.valueInMinorUnits * count
                if (denom.isBill) {
                    billsTotal += subtotal
                    billsCount += count
                } else {
                    coinsTotal += subtotal
                    coinsCount += count
                }
                breakdown.add(MoneyBreakdownItem(denom, count, subtotal))
            }
        }

        return MoneyCountResult(
            currency = currency,
            billsTotalMinor = billsTotal,
            coinsTotalMinor = coinsTotal,
            grandTotalMinor = billsTotal + coinsTotal,
            totalBillsCount = billsCount,
            totalCoinsCount = coinsCount,
            breakdown = breakdown
        )
    }

    fun formatMinorAmount(currency: MoneyCurrency, amountMinor: Long): String {
        val major = BigDecimal.valueOf(amountMinor, 2).setScale(2, RoundingMode.HALF_UP)
        val formattedNumber = if (currency == MoneyCurrency.INR) {
            formatIndianNumber(major)
        } else {
            DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US)).format(major)
        }
        return "${currency.symbol} $formattedNumber"
    }

    private fun formatIndianNumber(value: BigDecimal): String {
        val plain = value.setScale(2, RoundingMode.HALF_UP).toPlainString()
        val parts = plain.split(".")
        val intPart = parts[0]
        val decPart = parts[1]
        if (intPart.length <= 3) return "$intPart.$decPart"

        val lastThree = intPart.substring(intPart.length - 3)
        val remaining = intPart.substring(0, intPart.length - 3)
        val grouped = StringBuilder()
        var i = remaining.length
        while (i > 0) {
            val start = (i - 2).coerceAtLeast(0)
            if (grouped.isNotEmpty()) grouped.insert(0, ",")
            grouped.insert(0, remaining.substring(start, i))
            i -= 2
        }
        return "$grouped,$lastThree.$decPart"
    }
}
