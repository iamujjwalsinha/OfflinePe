package com.offlinepe.ui.screens.home

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.offlinepe.R
import com.offlinepe.ui.components.AppBadge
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
fun HomeScreen(
    onScanPay: () -> Unit,
    onHistory: () -> Unit,
    onEnterUpi: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showA11yHelpDialog by remember { mutableStateOf(false) }

    if (showA11yHelpDialog) {
        AlertDialog(
            onDismissRequest = { showA11yHelpDialog = false },
            containerColor = AppColors.Surface,
            titleContentColor = AppColors.White,
            textContentColor = AppColors.Dim,
            title = {
                Text(
                    text = context.getString(R.string.a11y_help_dialog_title),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            },
            text = {
                Text(
                    text = context.getString(R.string.a11y_help_dialog_body),
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                        )
                    }
                ) {
                    Text(
                        text = context.getString(R.string.a11y_help_open_app_info),
                        color = AppColors.Blue,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showA11yHelpDialog = false }) {
                    Text(
                        text = context.getString(R.string.a11y_help_got_it),
                        color = AppColors.White,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp
                    )
                }
            }
        )
    }
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    // Re-check accessibility status every time this screen is composed (covers returning from Settings)
    LaunchedEffect(Unit) {
        viewModel.checkAccessibilityService()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Black)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "OfflinePe",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = AppColors.White
            )
            AppBadge(text = "No internet", color = AppColors.Dim)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Accessibility banner — shown when service not enabled
        if (!state.isAccessibilityEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, AppColors.Red.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                    .background(AppColors.Red.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Accessibility service not enabled",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.sp,
                                color = AppColors.White
                            )
                            Text(
                                text = "Required for USSD automation",
                                fontFamily = InterFontFamily,
                                fontSize = 8.sp,
                                color = AppColors.Dim
                            )
                        }
                        Text(
                            text = "Enable Now →",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp,
                            color = AppColors.Blue,
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .clickable {
                                    context.startActivity(
                                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                    )
                                }
                        )
                    }
                    Text(
                        text = context.getString(R.string.a11y_help_link),
                        fontFamily = InterFontFamily,
                        fontSize = 8.sp,
                        color = AppColors.Blue,
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .clickable { showA11yHelpDialog = true }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // UPI Card
        AppCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "YOUR UPI",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 7.5.sp,
                letterSpacing = 2.sp,
                color = AppColors.Dim
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = state.upiId.ifEmpty { "Not set up yet" },
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = AppColors.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            Divider(color = AppColors.Surface3, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "SIM ${state.simSlot + 1} · ${state.bankName.ifEmpty { "Unknown bank" }}",
                style = AppType.Dim
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        AppButtonPrimary(
            text = "Scan & Pay",
            onClick = onScanPay,
            height = 44,
            enabled = state.isAccessibilityEnabled
        )

        Spacer(modifier = Modifier.height(6.dp))

        AppButtonSecondary(
            text = "Enter UPI ID",
            onClick = onEnterUpi
        )

        Spacer(modifier = Modifier.height(20.dp))

        // RECENT header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "RECENT",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 7.5.sp,
                letterSpacing = 2.sp,
                color = AppColors.Dim
            )
            if (state.recentTransactions.isNotEmpty()) {
                Text(
                    text = "View all →",
                    fontFamily = InterFontFamily,
                    fontSize = 8.sp,
                    color = AppColors.Dim,
                    modifier = Modifier.clickable { onHistory() }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (state.recentTransactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "No transactions yet", style = AppType.Dim)
            }
        } else {
            LazyColumn {
                items(state.recentTransactions) { txn ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = txn.merchantName,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = AppColors.White
                            )
                            Text(
                                text = timeFormat.format(Date(txn.timestamp)),
                                style = AppType.Dim
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = currencyFormat.format(txn.amount),
                                fontFamily = InterFontFamily,
                                fontSize = 10.sp,
                                color = if (txn.status == "SUCCESS") AppColors.White else AppColors.Dim2
                            )
                            AppBadge(
                                text = txn.status,
                                color = if (txn.status == "SUCCESS") AppColors.Green else AppColors.Red
                            )
                        }
                    }
                    Divider(color = AppColors.Surface2, thickness = 0.5.dp)
                }
            }
        }
    }
}
