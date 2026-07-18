package com.neuralburn.core.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * NeuralBurn palette.
 *
 * Dark-first, high-end-game aesthetic: a deep navy/black base with an electric
 * cyan accent and a secondary acid-yellow used for combos and warnings.
 */
object NbColors {
    // Base surfaces
    val Base = Color(0xFF0A0E1A)       // deep navy/black background
    val Surface = Color(0xFF141929)    // card surface
    val SurfaceHigh = Color(0xFF1C2336) // elevated card / pressed
    val Outline = Color(0xFF2A3350)

    // Accents
    val Cyan = Color(0xFF00F5FF)       // primary electric accent
    val CyanDim = Color(0xFF0BB8C2)
    val AcidYellow = Color(0xFFE8FF3A) // secondary accent (combo / speed)
    val Magenta = Color(0xFFFF3DCB)    // tertiary highlight

    // Text
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB6C0DA)
    val TextMuted = Color(0xFF6C779A)

    // Feedback
    val Correct = Color(0xFF2BE08B)
    val Wrong = Color(0xFFFF4D5E)
    val Warning = Color(0xFFFFC24B)

    // Timer gradient stops (green → yellow → red)
    val TimerGreen = Color(0xFF2BE08B)
    val TimerYellow = Color(0xFFFFC24B)
    val TimerRed = Color(0xFFFF4D5E)

    // ---- "Inferno Mode" unlockable theme (30-day streak) ----
    object Inferno {
        val Base = Color(0xFF1A0606)
        val Surface = Color(0xFF2A0B0B)
        val SurfaceHigh = Color(0xFF3A1010)
        val Accent = Color(0xFFFF5722)
        val AccentDim = Color(0xFFB23A12)
        val Outline = Color(0xFF52201A)
    }

    // ---- "Aurora" unlockable theme (60-day streak) ----
    object Aurora {
        val Base = Color(0xFF071318)
        val Surface = Color(0xFF0C2027)
        val SurfaceHigh = Color(0xFF103039)
        val Accent = Color(0xFF53FFB8)
        val AccentDim = Color(0xFF2FB585)
        val Outline = Color(0xFF1C3D44)
    }
}
