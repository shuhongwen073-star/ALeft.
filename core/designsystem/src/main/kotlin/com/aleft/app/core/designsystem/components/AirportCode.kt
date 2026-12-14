package com.aleft.app.core.designsystem.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/** 机场代码大字（航空标识感，UI_DESIGN §3 Overline）。 */
@Composable
fun AirportCode(
    code: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 28.sp,
) {
    Text(
        text = code,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
        ),
        textAlign = TextAlign.Center,
        modifier = modifier,
    )
}
