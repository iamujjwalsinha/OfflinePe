package com.offlinepe.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offlinepe.ui.theme.AppColors
import com.offlinepe.ui.theme.InterFontFamily

@Composable
fun AppButtonPrimary(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Int = 38
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(height.dp),
        enabled = enabled,
        shape = RoundedCornerShape(6.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppColors.White,
            contentColor = AppColors.Black,
            disabledContainerColor = AppColors.Dim2,
            disabledContentColor = AppColors.Dim
        )
    ) {
        Text(
            text = text,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}

@Composable
fun AppButtonSecondary(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Int = 34
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(height.dp),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, AppColors.Border2),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = AppColors.Black,
            contentColor = AppColors.White
        )
    ) {
        Text(
            text = text,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

@Composable
fun AppButtonGhost(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Int = 30
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(height.dp),
    ) {
        Text(
            text = text,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 10.sp,
            color = AppColors.Dim
        )
    }
}
