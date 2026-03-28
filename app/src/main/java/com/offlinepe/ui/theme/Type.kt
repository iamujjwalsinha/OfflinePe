package com.offlinepe.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp

val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = com.offlinepe.R.array.com_google_android_gms_fonts_certs
)

val InterFontFamily = FontFamily(
    Font(googleFont = GoogleFont("Inter"), fontProvider = provider, weight = FontWeight.Light),
    Font(googleFont = GoogleFont("Inter"), fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Inter"), fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = GoogleFont("Inter"), fontProvider = provider, weight = FontWeight.Bold),
)

object AppType {
    val H1 = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        color = AppColors.White
    )
    val H2 = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp,
        color = AppColors.White
    )
    val H3 = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
        color = AppColors.White
    )
    val Body = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.Normal,
        color = AppColors.White
    )
    val Dim = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 8.5.sp,
        fontWeight = FontWeight.Normal,
        color = AppColors.Dim
    )
    val AmountDisplay = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 30.sp,
        fontWeight = FontWeight.Light,
        letterSpacing = (-1).sp,
        color = AppColors.White
    )
    /** Uppercase badge labels; set `color` on `Text` for Green/Red/Dim variants. */
    val Badge = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 6.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp,
        color = AppColors.White
    )
}
