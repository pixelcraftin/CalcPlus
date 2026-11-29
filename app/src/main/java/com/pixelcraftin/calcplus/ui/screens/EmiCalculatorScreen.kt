package com.pixelcraftin.calcplus.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pixelcraftin.calcplus.data.EmiInputMode
import com.pixelcraftin.calcplus.data.InterestRateInputType
import com.pixelcraftin.calcplus.data.MathEngine
import com.pixelcraftin.calcplus.data.model.CurrencyData
import com.pixelcraftin.calcplus.data.model.CurrencyModel
import com.pixelcraftin.calcplus.ui.components.CurrencyPickerDialog
import com.pixelcraftin.calcplus.ui.components.EmiModeSelector
import com.pixelcraftin.calcplus.ui.components.EmiRateTypeSelector
import com.pixelcraftin.calcplus.ui.theme.DotoFontFamily
import com.pixelcraftin.calcplus.ui.theme.GrayText
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
fun EmiCalculatorScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val isDoto = MaterialTheme.typography.titleLarge.fontFamily == DotoFontFamily
    var selectedCurrency by remember { mutableStateOf(CurrencyData.currencies[0]) }
    var showCurrencyDialog by remember { mutableStateOf(false) }

    var emiMode by remember { mutableStateOf(EmiInputMode.STANDARD) }
    var rateInputType by remember { mutableStateOf(InterestRateInputType.ANNUAL) }
    var principalStr by remember { mutableStateOf("") }
    var interestRateStr by remember { mutableStateOf("") }
    var tenureStr by remember { mutableStateOf("") }

    val formatter = remember { DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US)) }
    val rateFormatter = remember { DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US)) }
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE || configuration.screenWidthDp > 600

    val emiResult = remember(emiMode, rateInputType, principalStr, interestRateStr, tenureStr) {
        val p = principalStr.toDoubleOrNull() ?: 0.0
        val r = interestRateStr.toDoubleOrNull() ?: 0.0
        val t = tenureStr.toIntOrNull() ?: 0
        MathEngine.calculateEmiByMode(p, r, t, emiMode, rateInputType)
    }

    fun onRateTypeChanged(newType: InterestRateInputType) {
        if (rateInputType != newType) {
            val current = interestRateStr.toDoubleOrNull()
            if (current != null && current > 0.0) {
                val converted = if (newType == InterestRateInputType.MONTHLY) {
                    current / 12.0
                } else {
                    current * 12.0
                }
                interestRateStr = BigDecimal.valueOf(converted)
                    .setScale(2, RoundingMode.HALF_UP)
                    .stripTrailingZeros()
                    .toPlainString()
            }
            rateInputType = newType
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Nothing OS Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "EMI CALCULATOR",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (isDoto) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 17.sp,
                    letterSpacing = 1.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        HorizontalDivider(color = GrayText.copy(alpha = 0.2f), thickness = 0.5.dp)

        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Left Column (Currency, Mode Selector & Inputs)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Currency Selector Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDark) Color(0xFF1E1E20) else Color(0xFFF2F2F4))
                            .border(
                                BorderStroke(
                                    1.dp,
                                    if (isDark) Color(0xFF333336) else Color(0xFFE5E5EA)
                                ),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { showCurrencyDialog = true }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CURRENCY SYMBOL",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isDoto) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                                letterSpacing = 1.sp
                            ),
                            color = GrayText
                        )
                        Text(
                            text = "${selectedCurrency.name} (${selectedCurrency.symbol})",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isDoto) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.5.sp
                            ),
                            color = if (isDark) Color.White else Color(0xFF111111)
                        )
                    }

                    // Mode Selector
                    EmiModeSelector(
                        selectedMode = emiMode,
                        onModeSelected = { emiMode = it },
                        isDark = isDark
                    )

                    NothingOSTextField(
                        value = principalStr,
                        onValueChange = { principalStr = it },
                        placeholder = "Loan Amount / Principal",
                        isDark = isDark,
                        prefix = "${selectedCurrency.symbol} "
                    )

                    EmiRateTypeSelector(
                        selectedType = rateInputType,
                        onTypeSelected = ::onRateTypeChanged,
                        isDark = isDark
                    )

                    NothingOSTextField(
                        value = interestRateStr,
                        onValueChange = { interestRateStr = it },
                        placeholder = if (rateInputType == InterestRateInputType.ANNUAL) "Annual Interest Rate (%)" else "Monthly Interest Rate (%)",
                        isDark = isDark
                    )

                    NothingOSTextField(
                        value = tenureStr,
                        onValueChange = { tenureStr = it },
                        placeholder = "Tenure (Months)",
                        isDark = isDark,
                        keyboardType = KeyboardType.Number
                    )
                }

                // Right Column (Breakdown Summary)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Top
                ) {
                    EmiBreakdownSummaryCard(
                        emiMode = emiMode,
                        emiResult = emiResult,
                        currencySymbol = selectedCurrency.symbol,
                        formatter = formatter,
                        rateFormatter = rateFormatter,
                        isDark = isDark
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Currency Selector Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF1E1E20) else Color(0xFFF2F2F4))
                        .border(
                            BorderStroke(
                                1.dp,
                                if (isDark) Color(0xFF333336) else Color(0xFFE5E5EA)
                            ),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { showCurrencyDialog = true }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CURRENCY SYMBOL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isDoto) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp
                        ),
                        color = GrayText
                    )
                    Text(
                        text = "${selectedCurrency.name} (${selectedCurrency.symbol})",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isDoto) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.5.sp
                        ),
                        color = if (isDark) Color.White else Color(0xFF111111)
                    )
                }

                // Mode Selector
                EmiModeSelector(
                    selectedMode = emiMode,
                    onModeSelected = { emiMode = it },
                    isDark = isDark
                )

                NothingOSTextField(
                    value = principalStr,
                    onValueChange = { principalStr = it },
                    placeholder = "Loan Amount / Principal",
                    isDark = isDark,
                    prefix = "${selectedCurrency.symbol} "
                )

                EmiRateTypeSelector(
                    selectedType = rateInputType,
                    onTypeSelected = ::onRateTypeChanged,
                    isDark = isDark
                )

                NothingOSTextField(
                    value = interestRateStr,
                    onValueChange = { interestRateStr = it },
                    placeholder = if (rateInputType == InterestRateInputType.ANNUAL) "Annual Interest Rate (%)" else "Monthly Interest Rate (%)",
                    isDark = isDark
                )

                NothingOSTextField(
                    value = tenureStr,
                    onValueChange = { tenureStr = it },
                    placeholder = "Tenure (Months)",
                    isDark = isDark,
                    keyboardType = KeyboardType.Number
                )

                Spacer(modifier = Modifier.height(4.dp))

                EmiBreakdownSummaryCard(
                    emiMode = emiMode,
                    emiResult = emiResult,
                    currencySymbol = selectedCurrency.symbol,
                    formatter = formatter,
                    rateFormatter = rateFormatter,
                    isDark = isDark
                )
            }
        }
    }

    if (showCurrencyDialog) {
        CurrencyPickerDialog(
            selectedCurrency = selectedCurrency,
            onDismiss = { showCurrencyDialog = false },
            onSelect = {
                selectedCurrency = it
                showCurrencyDialog = false
            }
        )
    }
}

@Composable
internal fun EmiBreakdownSummaryCard(
    emiMode: EmiInputMode,
    emiResult: com.pixelcraftin.calcplus.data.EmiResult,
    currencySymbol: String,
    formatter: DecimalFormat,
    rateFormatter: DecimalFormat,
    isDark: Boolean
) {
    val paymentLabel = when (emiMode) {
        EmiInputMode.STANDARD -> "Monthly EMI"
        EmiInputMode.BIWEEKLY -> "Biweekly EMI"
        EmiInputMode.WEEKLY -> "Weekly EMI"
    }
    val rateLabel = when (emiMode) {
        EmiInputMode.STANDARD -> "Monthly Interest Rate"
        EmiInputMode.BIWEEKLY -> "Biweekly Interest Rate"
        EmiInputMode.WEEKLY -> "Weekly Interest Rate"
    }
    val installmentsFormatted = BigDecimal.valueOf(emiResult.installments)
        .setScale(2, RoundingMode.HALF_UP)
        .stripTrailingZeros()
        .toPlainString()

    NothingOSSummaryCard(title = "Breakdown Summary", isDark = isDark) {
        NothingOSMetricRow(
            label = paymentLabel,
            value = "$currencySymbol ${formatter.format(emiResult.monthlyPayment)}",
            isProminent = true
        )
        NothingOSMetricRow(
            label = "Total Installments",
            value = installmentsFormatted
        )
        NothingOSMetricRow(
            label = "Principal Amount",
            value = "$currencySymbol ${formatter.format(emiResult.principal)}"
        )
        NothingOSMetricRow(
            label = "Total Interest Payable",
            value = "$currencySymbol ${formatter.format(emiResult.totalInterest)}"
        )
        NothingOSMetricRow(
            label = "Total Payment",
            value = "$currencySymbol ${formatter.format(emiResult.totalPayment)}"
        )
        NothingOSMetricRow(
            label = rateLabel,
            value = "${rateFormatter.format(emiResult.periodicInterestRate)}%"
        )
    }
}

