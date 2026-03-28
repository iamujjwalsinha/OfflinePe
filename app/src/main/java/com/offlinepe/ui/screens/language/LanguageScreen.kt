package com.offlinepe.ui.screens.language

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.offlinepe.ui.components.AppButtonPrimary
import com.offlinepe.ui.theme.AppColors
import com.offlinepe.ui.theme.AppType
import com.offlinepe.ui.theme.InterFontFamily

@Composable
fun LanguageScreen(
    onContinueToSimSetup: () -> Unit,
    onContinueToHome: () -> Unit,
    viewModel: LanguageViewModel = hiltViewModel()
) {
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Black)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Select\nlanguage.",
            style = AppType.H1
        )

        Spacer(modifier = Modifier.height(24.dp))

        viewModel.languages.forEach { lang ->
            val isSelected = selectedLanguage == lang.name
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clickable { viewModel.selectLanguage(lang.name) },
                shape = RoundedCornerShape(6.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.Black),
                border = BorderStroke(
                    0.5.dp,
                    if (isSelected) AppColors.White else AppColors.Surface3
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = lang.nativeName,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = AppColors.White
                        )
                        Text(
                            text = lang.name,
                            fontFamily = InterFontFamily,
                            fontSize = 9.sp,
                            color = AppColors.Dim
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .then(
                                if (isSelected) {
                                    Modifier.background(AppColors.White, CircleShape)
                                } else {
                                    Modifier
                                        .background(AppColors.Black, CircleShape)
                                        .then(
                                            Modifier.padding(1.dp)
                                        )
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(AppColors.Black, CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(AppColors.Black)
                                    .padding(0.5.dp)
                                    .clip(CircleShape)
                                    .background(AppColors.Border2)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(AppColors.Black)
                                        .align(Alignment.Center)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        AppButtonPrimary(
            text = "Continue",
            onClick = {
                viewModel.saveAndContinue(onContinueToSimSetup, onContinueToHome)
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
