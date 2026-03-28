package com.offlinepe.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offlinepe.ui.theme.AppColors
import com.offlinepe.ui.theme.InterFontFamily

@Composable
fun NumPad(
    onDigit: (String) -> Unit,
    onDecimal: (() -> Unit)? = null,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(if (onDecimal != null) "." else "", "0", "⌫")
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        keys.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                row.forEach { key ->
                    OutlinedButton(
                        onClick = {
                            when (key) {
                                "⌫" -> onBackspace()
                                "." -> onDecimal?.invoke()
                                "" -> {}
                                else -> onDigit(key)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .minimumInteractiveComponentSize(),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(0.5.dp, AppColors.Surface3),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = AppColors.Black,
                            contentColor = AppColors.White
                        ),
                        enabled = key.isNotEmpty()
                    ) {
                        Text(
                            text = key,
                            fontFamily = InterFontFamily,
                            fontWeight = if (key == "." || key == "⌫") FontWeight.Normal else FontWeight.Light,
                            fontSize = if (key == "." || key == "⌫") 9.sp else 13.sp,
                            color = if (key == "." || key == "⌫") AppColors.Dim2 else AppColors.White
                        )
                    }
                }
            }
        }
    }
}
