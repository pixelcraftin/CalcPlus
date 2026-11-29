package com.pixelcraftin.calcplus.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pixelcraftin.calcplus.data.MoneyCountResult
import com.pixelcraftin.calcplus.data.MoneyCounterEngine
import com.pixelcraftin.calcplus.data.MoneyCurrency
import com.pixelcraftin.calcplus.data.MoneyDenomination
import com.pixelcraftin.calcplus.ui.theme.DotoFontFamily
import com.pixelcraftin.calcplus.ui.theme.GrayText
import com.pixelcraftin.calcplus.ui.theme.RedAccent
import kotlinx.coroutines.launch

@Composable
fun MoneyCounterScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val isDoto = MaterialTheme.typography.titleLarge.fontFamily == DotoFontFamily
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE || configuration.screenWidthDp > 600

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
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
                text = "MONEY COUNTER",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (isDoto) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 17.sp,
                    letterSpacing = 1.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        HorizontalDivider(color = GrayText.copy(alpha = 0.2f), thickness = 0.5.dp)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            MoneyCounterNothingOSContent(isDark = isDark, isLandscape = isLandscape)
        }
    }
}

@Composable
fun MoneyCounterNothingOSContent(isDark: Boolean, isLandscape: Boolean = false) {
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Default currency: Indian Rupee (INR)
    var selectedCurrency by remember { mutableStateOf(MoneyCurrency.INR) }
    // Independent per-denomination map keyed by "<CURRENCY>_<DENOM_ID>"
    val counts = remember { mutableStateMapOf<String, String>() }

    val bills = remember(selectedCurrency) { MoneyCounterEngine.getBills(selectedCurrency) }
    val coins = remember(selectedCurrency) { MoneyCounterEngine.getCoins(selectedCurrency) }

    val result by remember {
        derivedStateOf {
            val activeCurrency = selectedCurrency
            val activeDenoms = MoneyCounterEngine.getBills(activeCurrency) +
                MoneyCounterEngine.getCoins(activeCurrency)
            val parsed = buildMap<String, Long> {
                for (denom in activeDenoms) {
                    val raw = counts["${activeCurrency.code}_${denom.id}"]
                    val count = raw?.toLongOrNull() ?: 0L
                    if (count > 0L) {
                        put(denom.id, count)
                    }
                }
            }
            MoneyCounterEngine.calculate(activeCurrency, parsed)
        }
    }

    val onCurrencySelected: (MoneyCurrency) -> Unit = { newCurrency ->
        if (newCurrency != selectedCurrency) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            counts.clear()
            selectedCurrency = newCurrency
        }
    }

    val onReset: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        counts.clear()
    }

    if (isLandscape) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MoneyCurrencySelectorBar(
                    selectedCurrency = selectedCurrency,
                    onCurrencySelected = onCurrencySelected,
                    isDark = isDark
                )

                DenominationGridSection(
                    title = "Bills",
                    currency = selectedCurrency,
                    denominations = bills,
                    counts = counts,
                    isDark = isDark
                )

                DenominationGridSection(
                    title = "Coins",
                    currency = selectedCurrency,
                    denominations = coins,
                    counts = counts,
                    isDark = isDark
                )

                MoneyCounterActionButtons(
                    onCalculate = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onReset = onReset,
                    isDark = isDark
                )
            }

            Column(
                modifier = Modifier
                    .weight(0.8f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Top
            ) {
                MoneyCounterSummaryCard(result = result, isDark = isDark)
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MoneyCurrencySelectorBar(
                selectedCurrency = selectedCurrency,
                onCurrencySelected = onCurrencySelected,
                isDark = isDark
            )

            DenominationGridSection(
                title = "Bills",
                currency = selectedCurrency,
                denominations = bills,
                counts = counts,
                isDark = isDark
            )

            DenominationGridSection(
                title = "Coins",
                currency = selectedCurrency,
                denominations = coins,
                counts = counts,
                isDark = isDark
            )

            MoneyCounterActionButtons(
                onCalculate = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    coroutineScope.launch {
                        scrollState.animateScrollTo(scrollState.maxValue)
                    }
                },
                onReset = onReset,
                isDark = isDark
            )

            MoneyCounterSummaryCard(result = result, isDark = isDark)
        }
    }
}

@Composable
private fun MoneyCurrencySelectorBar(
    selectedCurrency: MoneyCurrency,
    onCurrencySelected: (MoneyCurrency) -> Unit,
    isDark: Boolean
) {
    val isDoto = MaterialTheme.typography.labelSmall.fontFamily == DotoFontFamily
    val containerBg = if (isDark) Color(0xFF1B1B1E) else Color(0xFFF2F2F4)
    val borderColor = if (isDark) Color(0xFF333336) else Color(0xFFE5E5EA)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "CURRENCY",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isDoto) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp
                ),
                color = GrayText
            )
            Text(
                text = "${selectedCurrency.displayName} (${selectedCurrency.symbol})",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = if (isDoto) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = if (isDark) Color.White else Color(0xFF111111)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(containerBg)
                .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MoneyCurrency.entries.forEach { currency ->
                val isSelected = currency == selectedCurrency
                val pillBg = if (isSelected) {
                    if (isDark) Color.White else Color.Black
                } else {
                    Color.Transparent
                }
                val textColor = if (isSelected) {
                    if (isDark) Color.Black else Color.White
                } else {
                    if (isDark) Color(0xFFB0B0B4) else Color(0xFF555558)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(pillBg)
                        .clickable { onCurrencySelected(currency) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currency.symbol,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 16.sp
                        ),
                        color = textColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DenominationGridSection(
    title: String,
    currency: MoneyCurrency,
    denominations: List<MoneyDenomination>,
    counts: SnapshotStateMap<String, String>,
    isDark: Boolean
) {
    val isDoto = MaterialTheme.typography.titleMedium.fontFamily == DotoFontFamily

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (isDoto) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 13.sp,
                letterSpacing = 1.2.sp
            ),
            color = RedAccent
        )

        val rows = denominations.chunked(4)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { denom ->
                        val stateKey = "${currency.code}_${denom.id}"
                        key(stateKey) {
                            DenominationCell(
                                denomination = denom,
                                value = counts[stateKey] ?: "",
                                onValueChange = { rawValue ->
                                    val digitsOnly = rawValue.filter { it.isDigit() }.take(7)
                                    if (digitsOnly.isEmpty()) {
                                        counts.remove(stateKey)
                                    } else {
                                        counts[stateKey] = digitsOnly
                                    }
                                },
                                isDark = isDark,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    repeat(4 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DenominationCell(
    denomination: MoneyDenomination,
    value: String,
    onValueChange: (String) -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val isDoto = MaterialTheme.typography.bodyMedium.fontFamily == DotoFontFamily
    val outerBg = if (isDark) Color(0xFF1B1B1E) else Color(0xFFF7F7F8)
    val outerBorder = if (value.isNotEmpty()) {
        if (isDark) Color.White.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.55f)
    } else {
        if (isDark) Color(0xFF333336) else Color(0xFFE5E5EA)
    }
    val innerBg = if (isDark) Color(0xFF141416) else Color.White
    val innerBorder = if (isDark) Color(0xFF3A3A3D) else Color(0xFFD1D1D6)
    val textColor = if (isDark) Color.White else Color(0xFF111111)
    val focusRequester = remember { FocusRequester() }
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(outerBg)
            .border(BorderStroke(1.dp, outerBorder), RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                focusRequester.requestFocus()
            }
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = denomination.label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isDoto) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 12.5.sp
            ),
            color = textColor,
            maxLines = 1
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(innerBg)
                .border(BorderStroke(1.dp, innerBorder), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            if (value.isEmpty()) {
                Text(
                    text = "0",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = if (isDoto) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = GrayText
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = if (isDoto) FontWeight.Bold else FontWeight.Medium,
                    color = textColor,
                    textAlign = TextAlign.Start
                ),
                cursorBrush = SolidColor(if (isDark) Color.White else Color.Black),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
        }
    }
}

@Composable
private fun MoneyCounterActionButtons(
    onCalculate: () -> Unit,
    onReset: () -> Unit,
    isDark: Boolean
) {
    val isDoto = MaterialTheme.typography.bodyMedium.fontFamily == DotoFontFamily
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = onCalculate,
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isDark) Color.White else Color.Black,
                contentColor = if (isDark) Color.Black else Color.White
            ),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Calculate,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "CALCULATE",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isDoto) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 14.sp
                )
            )
        }

        Button(
            onClick = onReset,
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RedAccent,
                contentColor = Color.White
            ),
            modifier = Modifier.height(48.dp)
        ) {
            Text(
                text = "RESET",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isDoto) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 14.sp
                )
            )
        }
    }
}

@Composable
private fun MoneyCounterSummaryCard(
    result: MoneyCountResult,
    isDark: Boolean
) {
    val currency = result.currency
    NothingOSSummaryCard(title = "Money Summary", isDark = isDark) {
        NothingOSMetricRow(
            label = "Total Amount",
            value = MoneyCounterEngine.formatMinorAmount(currency, result.grandTotalMinor),
            isProminent = true
        )
        NothingOSMetricRow(
            label = "Bills (${result.totalBillsCount})",
            value = MoneyCounterEngine.formatMinorAmount(currency, result.billsTotalMinor)
        )
        NothingOSMetricRow(
            label = "Coins (${result.totalCoinsCount})",
            value = MoneyCounterEngine.formatMinorAmount(currency, result.coinsTotalMinor)
        )
        NothingOSMetricRow(
            label = "Total Pieces",
            value = result.totalPieces.toString()
        )

        if (result.breakdown.isNotEmpty()) {
            HorizontalDivider(
                color = GrayText.copy(alpha = 0.2f),
                thickness = 0.5.dp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            result.breakdown.forEach { item ->
                NothingOSMetricRow(
                    label = "${item.denomination.label} × ${item.count}",
                    value = MoneyCounterEngine.formatMinorAmount(currency, item.subtotalInMinorUnits)
                )
            }
        }
    }
}
