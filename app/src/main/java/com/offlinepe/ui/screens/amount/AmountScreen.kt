package com.offlinepe.ui.screens.amount

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.offlinepe.ui.components.AppButtonPrimary
import com.offlinepe.ui.components.NumPad
import com.offlinepe.ui.theme.AppColors
import com.offlinepe.ui.theme.AppType
import com.offlinepe.ui.theme.InterFontFamily

@Composable
fun AmountScreen(
    upiId: String,
    merchantName: String,
    prefilledAmount: String?,
    onBack: () -> Unit,
    onProceed: (String) -> Unit,
    viewModel: AmountViewModel = hiltViewModel()
) {
    val amountString by viewModel.amountString.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    LaunchedEffect(prefilledAmount) {
        prefilledAmount?.let { raw ->
            viewModel.setPrefilledAmount(raw)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Black)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "←",
                style = AppType.H2,
                modifier = Modifier.clickable { onBack() }
            )
            Text(text = "Amount", style = AppType.H2)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Merchant row
        Divider(color = AppColors.Surface2, thickness = 0.5.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(AppColors.White, RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = merchantName.take(1).uppercase(),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = AppColors.Black
                )
            }
            Column {
                Text(
                    text = merchantName,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = AppColors.White
                )
                Text(
                    text = upiId,
                    style = AppType.Dim
                )
            }
        }
        Divider(color = AppColors.Surface2, thickness = 0.5.dp)

        Spacer(modifier = Modifier.weight(0.3f))

        // Amount display
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "PAY",
                fontFamily = InterFontFamily,
                fontSize = 8.sp,
                letterSpacing = 1.sp,
                color = AppColors.Dim
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = viewModel.displayAmount,
                style = AppType.AmountDisplay
            )
            Text(
                text = "Use the keypad below",
                fontFamily = InterFontFamily,
                fontSize = 8.sp,
                color = AppColors.Dim2,
                modifier = Modifier.padding(top = 6.dp)
            )
            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    fontFamily = InterFontFamily,
                    fontSize = 9.sp,
                    color = AppColors.Red,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.3f))

        // NumPad
        NumPad(
            onDigit = { viewModel.onDigit(it) },
            onDecimal = { viewModel.onDecimal() },
            onBackspace = { viewModel.onBackspace() }
        )

        Spacer(modifier = Modifier.height(12.dp))

        AppButtonPrimary(
            text = "Proceed",
            onClick = {
                if (viewModel.validateAndProceed()) {
                    onProceed(viewModel.amountString.value)
                }
            },
            enabled = viewModel.canProceed(amountString)
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}
