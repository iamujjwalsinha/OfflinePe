package com.offlinepe.ui.screens.simsetup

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.offlinepe.ui.components.AppButtonPrimary
import com.offlinepe.ui.theme.AppColors
import com.offlinepe.ui.theme.AppType
import com.offlinepe.ui.theme.InterFontFamily

@Composable
fun SimSetupScreen(
    onConfirm: () -> Unit,
    viewModel: SimSetupViewModel = hiltViewModel()
) {
    val simCards by viewModel.simCards.collectAsState()
    val selectedSlot by viewModel.selectedSlot.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Black)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Which SIM\nis your bank\non?",
            style = AppType.H1
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Select the SIM linked to your bank account",
            style = AppType.Dim
        )

        Spacer(modifier = Modifier.height(20.dp))

        simCards.forEach { sim ->
            val isSelected = selectedSlot == sim.slot
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clickable { viewModel.selectSim(sim.slot) },
                shape = RoundedCornerShape(6.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.Black),
                border = BorderStroke(
                    0.5.dp,
                    if (isSelected) AppColors.White else AppColors.Surface3
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row {
                        Text(
                            text = "SIM ${sim.slot + 1}",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = AppColors.White
                        )
                        Text(
                            text = " · ${sim.carrier}",
                            fontFamily = InterFontFamily,
                            fontSize = 9.sp,
                            color = AppColors.Dim
                        )
                    }
                    if (sim.bankName != null) {
                        Text(
                            text = sim.bankName,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            color = if (isSelected) AppColors.Blue else AppColors.Dim
                        )
                    } else {
                        Text(
                            text = "No bank detected",
                            fontFamily = InterFontFamily,
                            fontSize = 9.sp,
                            color = AppColors.Dim
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "* 99# always dials via selected SIM",
            style = AppType.Dim
        )

        Spacer(modifier = Modifier.weight(1f))

        AppButtonPrimary(
            text = "Confirm",
            onClick = { viewModel.confirmAndContinue(onConfirm) }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
