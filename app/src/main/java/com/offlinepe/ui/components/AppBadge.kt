package com.offlinepe.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.offlinepe.ui.theme.AppColors
import com.offlinepe.ui.theme.AppType

@Composable
fun AppBadge(
    text: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val bgColor = when (color) {
        AppColors.Green -> AppColors.Green.copy(alpha = 0.15f)
        AppColors.Red -> AppColors.Red.copy(alpha = 0.15f)
        else -> AppColors.Dim.copy(alpha = 0.15f)
    }
    Text(
        text = text.uppercase(),
        modifier = modifier
            .background(bgColor, RoundedCornerShape(3.dp))
            .padding(horizontal = 4.dp, vertical = 2.dp),
        style = AppType.Badge,
        color = color
    )
}
