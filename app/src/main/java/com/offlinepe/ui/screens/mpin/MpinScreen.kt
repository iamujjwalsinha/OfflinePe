package com.offlinepe.ui.screens.mpin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.offlinepe.ui.components.NumPad
import com.offlinepe.ui.components.PinDots
import com.offlinepe.ui.theme.AppColors
import com.offlinepe.ui.theme.AppType
import com.offlinepe.ui.theme.InterFontFamily

@Composable
fun MpinScreen(
    upiId: String,
    merchantName: String,
    amount: String,
    onBack: () -> Unit,
    onMpinEntered: () -> Unit,          // MPIN never leaves this screen
    viewModel: MpinViewModel = hiltViewModel()
) {
    val mpin by viewModel.mpin.collectAsState()

    // When 6 digits entered: fire payment inside ViewModel, then navigate
    LaunchedEffect(mpin) {
        if (mpin.length == 6) {
            viewModel.firePayment(upiId, merchantName, amount) {
                onMpinEntered()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Black)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Back only allowed before PIN entry starts
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "←",
                style = AppType.H2,
                modifier = Modifier.clickable(enabled = mpin.isEmpty()) { onBack() }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(text = "Enter MPIN", style = AppType.H2)

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Paying ₹$amount to $merchantName",
            style = AppType.Dim
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Secure box
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.Scanner),
            border = BorderStroke(0.5.dp, AppColors.Surface3)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "SECURE · OFFLINE",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 7.sp,
                    letterSpacing = 2.sp,
                    color = AppColors.Dim2
                )

                Spacer(modifier = Modifier.height(14.dp))

                PinDots(filledCount = mpin.length)

                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        Spacer(modifier = Modifier.weight(0.4f))

        // NumPad
        NumPad(
            onDigit = { viewModel.onDigit(it) },
            onDecimal = null,
            onBackspace = { viewModel.onBackspace() }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "MPIN NEVER STORED ON DEVICE",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 7.5.sp,
            letterSpacing = 1.sp,
            color = AppColors.Dim2
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}
