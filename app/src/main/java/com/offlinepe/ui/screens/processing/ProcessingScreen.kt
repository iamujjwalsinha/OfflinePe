package com.offlinepe.ui.screens.processing

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.offlinepe.model.PaymentState
import com.offlinepe.ui.components.ProcessingStepsList
import com.offlinepe.ui.theme.AppColors
import com.offlinepe.ui.theme.AppType
import com.offlinepe.ui.theme.InterFontFamily

@Composable
fun ProcessingScreen(
    onSuccess: (txnId: String, amount: String, merchantName: String, bankName: String) -> Unit,
    onFailure: (String) -> Unit,
    viewModel: ProcessingViewModel = hiltViewModel()
) {
    val paymentState by viewModel.paymentState.collectAsState()
    val steps by viewModel.steps.collectAsState()

    // Disable back navigation during processing
    BackHandler(enabled = true) { /* intentionally blocked */ }

    // Keep screen awake
    val view = LocalView.current
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    // Navigate on terminal states
    LaunchedEffect(paymentState) {
        when (val state = paymentState) {
            is PaymentState.Success -> {
                viewModel.persistTransaction(state)
                val amount = viewModel.lastAmount
                val merchant = viewModel.lastMerchantName
                val bank = viewModel.lastBankNameForUi
                onSuccess(state.txnId, amount, merchant, bank)
            }
            is PaymentState.Failed -> {
                viewModel.persistTransaction(state)
                onFailure(state.reason)
            }
            else -> {}
        }
    }

    // Spinner animation
    val infiniteTransition = rememberInfiniteTransition(label = "spinner")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing)
        ),
        label = "rotation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Black)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(18.dp))

        // Spinner
        Canvas(
            modifier = Modifier
                .size(36.dp)
                .rotate(rotation)
        ) {
            drawCircle(
                color = AppColors.Surface3,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawArc(
                color = AppColors.White,
                startAngle = 0f,
                sweepAngle = 90f,
                useCenter = false,
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(text = "Processing", style = AppType.H2)

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Do not close the app",
            style = AppType.Dim
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Progress bar
        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp),
            color = AppColors.Blue,
            trackColor = AppColors.Surface3
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Steps
        ProcessingStepsList(steps = steps)

        Spacer(modifier = Modifier.weight(1f))

        // Warning box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 0.5.dp,
                    color = AppColors.DarkBlue,
                    shape = RoundedCornerShape(4.dp)
                )
                .background(AppColors.DarkBlue, RoundedCornerShape(4.dp))
                .padding(start = 1.5.dp)
                .background(AppColors.DarkBlue, RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            Text(
                text = "Avoid incoming calls during payment",
                fontFamily = InterFontFamily,
                fontSize = 8.sp,
                color = AppColors.Blue
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
