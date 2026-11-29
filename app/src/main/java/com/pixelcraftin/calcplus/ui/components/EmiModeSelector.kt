package com.pixelcraftin.calcplus.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import com.pixelcraftin.calcplus.data.EmiInputMode
import com.pixelcraftin.calcplus.data.InterestRateInputType
import com.pixelcraftin.calcplus.ui.theme.DotoFontFamily

@Composable
fun EmiModeSelector(
    selectedMode: EmiInputMode,
    onModeSelected: (EmiInputMode) -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val modes = listOf(
        EmiInputMode.STANDARD to "Standard",
        EmiInputMode.BIWEEKLY to "Biweekly",
        EmiInputMode.WEEKLY to "Weekly"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isDark) Color(0xFF1B1B1E) else Color(0xFFF2F2F4))
            .border(
                BorderStroke(
                    1.dp,
                    if (isDark) Color(0xFF333336) else Color(0xFFE5E5EA)
                ),
                RoundedCornerShape(12.dp)
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        modes.forEach { (mode, label) ->
            val isSelected = mode == selectedMode
            val bg = if (isSelected) {
                if (isDark) Color.White else Color.Black
            } else {
                Color.Transparent
            }
            val textColor = if (isSelected) {
                if (isDark) Color.Black else Color.White
            } else {
                if (isDark) Color(0xFFB0B0B4) else Color(0xFF555558)
            }
            val isDoto = MaterialTheme.typography.labelSmall.fontFamily == DotoFontFamily

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(bg)
                    .clickable { onModeSelected(mode) }
                    .padding(vertical = 9.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) {
                            if (isDoto) FontWeight.Bold else FontWeight.SemiBold
                        } else {
                            FontWeight.Medium
                        },
                        fontSize = 11.5.sp,
                        letterSpacing = 0.2.sp
                    ),
                    color = textColor,
                    textAlign = TextAlign.Center,
                    minLines = 1,
                    maxLines = 1,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
fun EmiRateTypeSelector(
    selectedType: InterestRateInputType,
    onTypeSelected: (InterestRateInputType) -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val types = listOf(
        InterestRateInputType.ANNUAL to "Annual Rate (%)",
        InterestRateInputType.MONTHLY to "Monthly Rate (%)"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isDark) Color(0xFF1B1B1E) else Color(0xFFF2F2F4))
            .border(
                BorderStroke(
                    1.dp,
                    if (isDark) Color(0xFF333336) else Color(0xFFE5E5EA)
                ),
                RoundedCornerShape(10.dp)
            )
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        types.forEach { (type, label) ->
            val isSelected = type == selectedType
            val bg = if (isSelected) {
                if (isDark) Color.White else Color.Black
            } else {
                Color.Transparent
            }
            val textColor = if (isSelected) {
                if (isDark) Color.Black else Color.White
            } else {
                if (isDark) Color(0xFFB0B0B4) else Color(0xFF555558)
            }
            val isDoto = MaterialTheme.typography.labelSmall.fontFamily == DotoFontFamily

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(7.dp))
                    .background(bg)
                    .clickable { onTypeSelected(type) }
                    .padding(vertical = 7.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) {
                            if (isDoto) FontWeight.Bold else FontWeight.SemiBold
                        } else {
                            FontWeight.Medium
                        },
                        fontSize = 11.5.sp,
                        letterSpacing = 0.2.sp
                    ),
                    color = textColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}
