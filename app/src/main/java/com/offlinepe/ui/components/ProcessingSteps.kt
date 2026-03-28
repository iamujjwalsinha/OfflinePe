package com.offlinepe.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offlinepe.ui.theme.AppColors
import com.offlinepe.ui.theme.InterFontFamily

enum class StepStatus { DONE, ACTIVE, PENDING }

data class ProcessingStep(
    val label: String,
    val status: StepStatus
)

@Composable
fun ProcessingStepsList(
    steps: List<ProcessingStep>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        steps.forEach { step ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(
                            when (step.status) {
                                StepStatus.DONE -> AppColors.Green
                                StepStatus.ACTIVE -> AppColors.Blue
                                StepStatus.PENDING -> AppColors.Border2
                            },
                            CircleShape
                        )
                )
                Text(
                    text = step.label,
                    fontFamily = InterFontFamily,
                    fontSize = 9.sp,
                    fontWeight = if (step.status == StepStatus.ACTIVE) FontWeight.Bold else FontWeight.Normal,
                    color = when (step.status) {
                        StepStatus.DONE -> AppColors.Green
                        StepStatus.ACTIVE -> AppColors.White
                        StepStatus.PENDING -> AppColors.Dim2
                    }
                )
            }
        }
    }
}
