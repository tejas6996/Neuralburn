package com.neuralburn.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Navigation destinations. Routes carry their args inline; the typed `build`
 * helpers keep call-sites from hand-concatenating paths.
 */
object Routes {
    const val HOME = "home"

    const val STUDY = "study/{datasetId}"
    fun study(datasetId: String) = "study/$datasetId"

    const val QUIZ = "quiz/{datasetId}/{difficulty}"
    fun quiz(datasetId: String, difficulty: String) = "quiz/$datasetId/$difficulty"

    const val RESULT = "result/{sessionId}"
    fun result(sessionId: String) = "result/$sessionId"

    const val PROGRESS = "progress"
    const val PROFILE = "profile"

    object Args {
        const val DATASET_ID = "datasetId"
        const val DIFFICULTY = "difficulty"
        const val SESSION_ID = "sessionId"
    }
}

/** The three bottom-navigation tabs. */
enum class BottomTab(val route: String, val label: String, val icon: ImageVector) {
    PLAY(Routes.HOME, "Play", Icons.Filled.SportsEsports),
    PROGRESS(Routes.PROGRESS, "Progress", Icons.Filled.BarChart),
    PROFILE(Routes.PROFILE, "Profile", Icons.Filled.Person),
}

/** Routes that show the bottom bar (the immersive game flow hides it). */
val BOTTOM_BAR_ROUTES = setOf(Routes.HOME, Routes.PROGRESS, Routes.PROFILE)
