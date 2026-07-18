package com.neuralburn.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.neuralburn.R

/**
 * Typography is loaded via the Google Fonts downloadable-fonts API:
 *   - "Space Grotesk" (bold, futuristic) for headings
 *   - "DM Sans" (clean, readable) for body
 *
 * Each [GoogleFont] is paired with a system-font fallback so the UI still
 * renders correctly if the provider/certs are unavailable (see font_certs.xml).
 */
private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

private val spaceGroteskGF = GoogleFont("Space Grotesk")
private val dmSansGF = GoogleFont("DM Sans")

private fun gf(font: GoogleFont, weight: FontWeight) =
    Font(googleFont = font, fontProvider = provider, weight = weight, style = FontStyle.Normal)

/** Heading family — Space Grotesk, falling back to the platform sans-serif. */
val DisplayFontFamily = FontFamily(
    gf(spaceGroteskGF, FontWeight.Medium),
    gf(spaceGroteskGF, FontWeight.SemiBold),
    gf(spaceGroteskGF, FontWeight.Bold),
    // Fallback so text never disappears if the download fails.
    androidx.compose.ui.text.font.Font(
        familyName = androidx.compose.ui.text.font.DeviceFontFamilyName("sans-serif-medium"),
    ),
)

/** Body family — DM Sans, falling back to the platform sans-serif. */
val BodyFontFamily = FontFamily(
    gf(dmSansGF, FontWeight.Normal),
    gf(dmSansGF, FontWeight.Medium),
    gf(dmSansGF, FontWeight.Bold),
    androidx.compose.ui.text.font.Font(
        familyName = androidx.compose.ui.text.font.DeviceFontFamilyName("sans-serif"),
    ),
)

/**
 * Builds the Material3 [Typography]. Kept as a function (vs. a top-level val)
 * so the [LocalContext] is available — required by the downloadable fonts API
 * on some configurations — and so previews can override it.
 */
@Composable
fun nbTypography(): Typography {
    // Touch the context so Compose tooling wires the font request handler.
    LocalContext.current
    return remember { buildTypography() }
}

private fun buildTypography(): Typography {
    val display = DisplayFontFamily
    val body = BodyFontFamily
    return Typography(
        displayLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 48.sp, lineHeight = 54.sp, letterSpacing = (-1).sp),
        displayMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 38.sp, lineHeight = 44.sp, letterSpacing = (-0.5).sp),
        displaySmall = TextStyle(fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 36.sp),
        headlineLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp),
        headlineMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp),
        headlineSmall = TextStyle(fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
        titleLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
        titleMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp),
        titleSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
        bodyLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 26.sp),
        bodyMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
        bodySmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
        labelLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = 0.4.sp),
        labelMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
        labelSmall = TextStyle(fontFamily = display, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.5.sp),
    )
}
