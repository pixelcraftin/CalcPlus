package com.pixelcraftin.calcplus

import com.pixelcraftin.calcplus.data.EmiInputMode
import com.pixelcraftin.calcplus.data.InterestRateInputType
import com.pixelcraftin.calcplus.data.MathEngine
import org.junit.Assert.assertEquals
import org.junit.Test

class EmiCalculationTest {

    @Test
    fun testStandardEmiCalculation() {
        val principal = 100000.0
        val annualRate = 12.0
        val tenureMonths = 12

        val result = MathEngine.calculateEmi(principal, annualRate, tenureMonths)
        // Expected EMI for 100,000 at 12% for 12 months is ~8884.88
        assertEquals(8884.88, result.monthlyPayment, 0.05)
        assertEquals(106618.55, result.totalPayment, 0.5)
        assertEquals(6618.55, result.totalInterest, 0.5)
        assertEquals(principal, result.principal, 0.01)
        assertEquals(1.0, result.monthlyInterestRate, 0.001)
        assertEquals(12.0, result.installments, 0.001)
    }

    @Test
    fun testMonthlyRateInputEmiCalculation() {
        val principal = 100000.0
        val monthlyRate = 1.0
        val tenureMonths = 12

        val result = MathEngine.calculateEmiWithMonthlyRate(principal, monthlyRate, tenureMonths)
        // Expected EMI for 100,000 at 1% monthly for 12 months matches 12% annual (~8884.88)
        assertEquals(8884.88, result.monthlyPayment, 0.05)
        assertEquals(106618.55, result.totalPayment, 0.5)
        assertEquals(6618.55, result.totalInterest, 0.5)
        assertEquals(principal, result.principal, 0.01)
        assertEquals(1.0, result.monthlyInterestRate, 0.001)
    }

    @Test
    fun testBiweeklyEmiCalculation() {
        val principal = 100000.0
        val annualRate = 12.0
        val tenureMonths = 12

        val result = MathEngine.calculateBiweeklyEmi(principal, annualRate, tenureMonths)
        // 12 months = 26 biweekly payments; periodic rate = 12 / 26 = 0.461538%
        assertEquals(26.0, result.installments, 0.001)
        assertEquals(12.0 / 26.0, result.periodicInterestRate, 0.001)
        assertEquals(4090.40, result.monthlyPayment, 0.05)
        assertEquals(106350.29, result.totalPayment, 0.5)
        assertEquals(6350.29, result.totalInterest, 0.5)
    }

    @Test
    fun testWeeklyEmiCalculation() {
        val principal = 100000.0
        val annualRate = 12.0
        val tenureMonths = 12

        val result = MathEngine.calculateWeeklyEmi(principal, annualRate, tenureMonths)
        // 12 months = 52 weekly payments; periodic rate = 12 / 52 = 0.230769%
        assertEquals(52.0, result.installments, 0.001)
        assertEquals(12.0 / 52.0, result.periodicInterestRate, 0.001)
        assertEquals(2042.98, result.monthlyPayment, 0.05)
        assertEquals(106235.17, result.totalPayment, 0.5)
        assertEquals(6235.17, result.totalInterest, 0.5)
    }

    @Test
    fun testModeWithMonthlyRateAndZeroInterest() {
        val biweeklyMonthlyInput = MathEngine.calculateEmiByMode(
            principal = 100000.0,
            rate = 1.0,
            tenureMonths = 12,
            mode = EmiInputMode.BIWEEKLY,
            rateType = InterestRateInputType.MONTHLY
        )
        val biweeklyAnnualInput = MathEngine.calculateBiweeklyEmi(100000.0, 12.0, 12)
        assertEquals(biweeklyAnnualInput.monthlyPayment, biweeklyMonthlyInput.monthlyPayment, 0.001)

        val zeroInterestWeekly = MathEngine.calculateEmiByMode(
            principal = 52000.0,
            rate = 0.0,
            tenureMonths = 12,
            mode = EmiInputMode.WEEKLY,
            rateType = InterestRateInputType.ANNUAL
        )
        assertEquals(1000.0, zeroInterestWeekly.monthlyPayment, 0.001)
        assertEquals(52000.0, zeroInterestWeekly.totalPayment, 0.001)
        assertEquals(0.0, zeroInterestWeekly.totalInterest, 0.001)
    }

    @Test
    fun testZeroTenureHandling() {
        val resultStandard = MathEngine.calculateEmi(100000.0, 10.0, 0)
        assertEquals(0.0, resultStandard.monthlyPayment, 0.001)

        val resultMonthly = MathEngine.calculateEmiWithMonthlyRate(100000.0, 1.0, 0)
        assertEquals(0.0, resultMonthly.monthlyPayment, 0.001)

        val resultBiweekly = MathEngine.calculateBiweeklyEmi(100000.0, 10.0, 0)
        assertEquals(0.0, resultBiweekly.monthlyPayment, 0.001)

        val resultWeekly = MathEngine.calculateWeeklyEmi(100000.0, 10.0, 0)
        assertEquals(0.0, resultWeekly.monthlyPayment, 0.001)
    }
}
