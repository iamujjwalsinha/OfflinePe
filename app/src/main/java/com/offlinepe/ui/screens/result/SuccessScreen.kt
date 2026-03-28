package com.offlinepe.ui.screens.result

import android.content.Intent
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offlinepe.ui.components.AppButtonPrimary
import com.offlinepe.ui.components.AppButtonSecondary
import com.offlinepe.ui.components.AppCard
import com.offlinepe.ui.theme.AppColors
import com.offlinepe.ui.theme.AppType
import com.offlinepe.ui.theme.InterFontFamily
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SuccessScreen(
    txnId: String,
    amount: String,
    merchantName: String,
    bankName: String,
    onDone: () -> Unit,
    onShare: () -> Unit
) {
    val context = LocalContext.current
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    val amountDouble = amount.toDoubleOrNull() ?: 0.0
    val timeFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val viaLine = if (bankName.isNotBlank()) {
        "$bankName · *99# USSD"
    } else {
        "*99# USSD"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Black)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Green ring icon
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(AppColors.DarkGreen, CircleShape)
                .border(1.5.dp, AppColors.Green, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "✓",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = AppColors.Green
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "PAYMENT DONE",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            color = AppColors.Green
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = currencyFormat.format(amountDouble),
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Light,
            fontSize = 32.sp,
            color = AppColors.White
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "to $merchantName",
            style = AppType.Dim
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Receipt card
        AppCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "UPI Ref",
                    fontFamily = InterFontFamily,
                    fontSize = 8.sp,
                    color = AppColors.Dim
                )
                Text(
                    text = txnId,
                    fontFamily = InterFontFamily,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Normal,
                    color = AppColors.White
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Divider(color = AppColors.Surface3, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Via",
                    fontFamily = InterFontFamily,
                    fontSize = 8.sp,
                    color = AppColors.Dim
                )
                Text(
                    text = viaLine,
                    fontFamily = InterFontFamily,
                    fontSize = 8.sp,
                    color = AppColors.White
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Divider(color = AppColors.Surface3, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Time",
                    fontFamily = InterFontFamily,
                    fontSize = 8.sp,
                    color = AppColors.Dim
                )
                Text(
                    text = timeFormat.format(Date()),
                    fontFamily = InterFontFamily,
                    fontSize = 8.sp,
                    color = AppColors.White
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            AppButtonSecondary(
                text = "Share",
                onClick = {
                    val shareText = buildString {
                        append("Paid ${currencyFormat.format(amountDouble)} to $merchantName via OfflinePe")
                        if (bankName.isNotBlank()) append(" ($bankName · *99# USSD)") else append(" (*99# USSD)")
                        append(". Ref: $txnId")
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share receipt"))
                },
                modifier = Modifier.weight(1f),
                height = 30
            )
            AppButtonPrimary(
                text = "Done",
                onClick = onDone,
                modifier = Modifier.weight(1f),
                height = 30
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
