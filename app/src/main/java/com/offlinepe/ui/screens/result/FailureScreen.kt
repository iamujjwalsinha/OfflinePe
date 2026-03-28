package com.offlinepe.ui.screens.result

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offlinepe.ui.components.AppButtonGhost
import com.offlinepe.ui.components.AppButtonPrimary
import com.offlinepe.ui.components.AppCard
import com.offlinepe.ui.theme.AppColors
import com.offlinepe.ui.theme.AppType
import com.offlinepe.ui.theme.InterFontFamily

@Composable
fun FailureScreen(
    reason: String,
    onRetry: () -> Unit,
    onGoHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Black)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Red ring icon
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(AppColors.DarkRed, CircleShape)
                .border(1.5.dp, AppColors.Red, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "✕",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = AppColors.Red
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "PAYMENT FAILED",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            color = AppColors.Red
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = reason,
            style = AppType.Dim
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Reasons card
        AppCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "POSSIBLE REASONS",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 7.5.sp,
                letterSpacing = 1.5.sp,
                color = AppColors.Dim2
            )
            Spacer(modifier = Modifier.height(8.dp))

            ReasonRow(
                dotColor = AppColors.Red,
                text = "Incoming call interrupted session"
            )
            Spacer(modifier = Modifier.height(6.dp))
            ReasonRow(
                dotColor = AppColors.Blue,
                text = "Weak signal — needs 2G minimum"
            )
            Spacer(modifier = Modifier.height(6.dp))
            ReasonRow(
                dotColor = AppColors.Dim,
                text = "Bank server timeout"
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Info box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.DarkBlue, RoundedCornerShape(4.dp))
                .padding(start = 1.5.dp)
                .background(AppColors.DarkBlue, RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            Text(
                text = "No money deducted — check SMS to confirm",
                fontFamily = InterFontFamily,
                fontSize = 8.sp,
                color = AppColors.Blue
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        AppButtonPrimary(
            text = "Try Again",
            onClick = onRetry,
            height = 34
        )

        Spacer(modifier = Modifier.height(6.dp))

        AppButtonGhost(
            text = "Go Home",
            onClick = onGoHome,
            height = 26
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ReasonRow(dotColor: androidx.compose.ui.graphics.Color, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(4.dp)
                .background(dotColor, CircleShape)
        )
        Text(
            text = text,
            fontFamily = InterFontFamily,
            fontSize = 8.5.sp,
            color = AppColors.White
        )
    }
}
