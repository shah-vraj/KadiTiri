package com.vraj.kaaditiri.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.R

val PoppinsFontFamily = FontFamily(
    Font(R.font.poppins_thin, FontWeight.Thin),
    Font(R.font.poppins_extra_light, FontWeight.ExtraLight),
    Font(R.font.poppins_light, FontWeight.Light),
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semi_bold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
    Font(R.font.poppins_extra_bold, FontWeight.ExtraBold),
    Font(R.font.poppins_black, FontWeight.Black)
)

// Redesign type scale: h1/h2/h3/body/body-bold/caption + tabular variant.
// Exposed as an object so screens can use semantic names directly.
object KtType {
    val h1 = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    )
    val h2 = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 30.sp
    )
    val h3 = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 26.sp
    )
    val body = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp
    )
    val bodyBold = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 22.sp
    )
    val caption = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 18.sp
    )

    // tabular: use for room codes and scores so digits align in monospace
    val tabularH1 = h1.copy(fontFeatureSettings = "tnum")
    val tabularH2 = h2.copy(fontFeatureSettings = "tnum")
    val tabularH3 = h3.copy(fontFeatureSettings = "tnum")
    val tabularBody = body.copy(fontFeatureSettings = "tnum")
    val tabularBodyBold = bodyBold.copy(fontFeatureSettings = "tnum")
}

// Material3 Typography mapped to the new scale so existing typography.* calls render correctly
// during the migration. Each slot is set to a sensible analogue of the new tokens.
val PoppinsTypography = Typography(
    headlineLarge = KtType.h1,
    headlineMedium = KtType.h2,
    headlineSmall = KtType.h3,
    titleLarge = KtType.h2,
    titleMedium = KtType.h3,
    titleSmall = KtType.bodyBold,
    labelLarge = KtType.bodyBold,
    labelMedium = KtType.bodyBold,
    labelSmall = KtType.caption,
    bodyLarge = KtType.bodyBold,
    bodyMedium = KtType.body,
    bodySmall = KtType.caption,
    displayLarge = TextStyle(
        fontFamily = PoppinsFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
        lineHeight = 56.sp
    )
)
