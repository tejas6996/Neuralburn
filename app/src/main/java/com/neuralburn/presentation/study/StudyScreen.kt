package com.neuralburn.presentation.study

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.LaunchedEffect
import com.neuralburn.core.ui.theme.NbTheme
import com.neuralburn.domain.model.DatasetItem
import com.neuralburn.presentation.components.LoadingState
import com.neuralburn.presentation.components.MessageState
import com.neuralburn.presentation.components.NbBackground
import com.neuralburn.presentation.components.Pill
import com.neuralburn.presentation.components.TimerBar
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun StudyScreen(
    onStartQuiz: (datasetId: String, difficulty: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StudyViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is StudyEvent.StartQuiz -> onStartQuiz(event.datasetId, event.difficulty)
            }
        }
    }

    NbBackground {
        when (val s = state) {
            is StudyUiState.Loading -> LoadingState()
            is StudyUiState.Error -> MessageState(s.message)
            is StudyUiState.Studying -> StudyContent(s, viewModel::onSwipeNext, modifier)
        }
    }
}

@Composable
private fun StudyContent(
    state: StudyUiState.Studying,
    onSwipeNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
    ) {
        // Timer bar — turns red as the clock drains.
        TimerBar(fraction = state.timeFraction)
        Spacer16()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(state.title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
            Text("${state.secondsLeft}s", style = MaterialTheme.typography.titleMedium, color = NbTheme.colors.textSecondary)
        }
        Spacer16()
        Text(
            "Study every card — you only see them once.",
            style = MaterialTheme.typography.bodyMedium,
            color = NbTheme.colors.textMuted,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            if (state.countingDown) {
                CountdownOverlay(state.countdownValue)
            } else {
                CardDeck(state = state, onSwipeNext = onSwipeNext)
            }
        }

        Text(
            text = "Card ${state.index + 1} of ${state.total}  ·  swipe to continue",
            style = MaterialTheme.typography.labelMedium,
            color = NbTheme.colors.textMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun CardDeck(
    state: StudyUiState.Studying,
    onSwipeNext: () -> Unit,
) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        // Up to two cards peeking behind for depth.
        for (depth in minOf(2, state.total - state.index - 1) downTo 1) {
            val item = state.items[state.index + depth]
            StudyCardSurface(
                item = item,
                modifier = Modifier
                    .fillMaxWidth(1f - depth * 0.05f)
                    .graphicsLayer { translationY = depth * 18f.dp.toPx() },
                dimmed = true,
            )
        }
        // Active, swipeable card (keyed by index so gesture state resets).
        SwipeableCard(index = state.index, onSwiped = onSwipeNext) {
            StudyCardSurface(item = state.items[state.index], modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun SwipeableCard(
    index: Int,
    onSwiped: () -> Unit,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val thresholdPx = with(density) { 120.dp.toPx() }
    val offsetX = remember(index) { Animatable(0f) }
    val offsetY = remember(index) { Animatable(0f) }

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
            .graphicsLayer { rotationZ = (offsetX.value / 45f).coerceIn(-12f, 12f) }
            .pointerInput(index) {
                detectDragGestures(
                    onDrag = { change, drag ->
                        change.consume()
                        scope.launch { offsetX.snapTo(offsetX.value + drag.x) }
                        scope.launch { offsetY.snapTo(offsetY.value + drag.y) }
                    },
                    onDragEnd = {
                        val distance = hypot(offsetX.value, offsetY.value)
                        if (distance > thresholdPx) {
                            scope.launch {
                                val dir = if (offsetX.value >= 0) 1f else -1f
                                offsetX.animateTo(dir * 1600f, tween(220))
                                onSwiped()
                            }
                        } else {
                            scope.launch { offsetX.animateTo(0f) }
                            scope.launch { offsetY.animateTo(0f) }
                        }
                    },
                )
            },
    ) { content() }
}

@Composable
private fun StudyCardSurface(
    item: DatasetItem,
    modifier: Modifier = Modifier,
    dimmed: Boolean = false,
) {
    val container = if (dimmed) NbTheme.colors.surfaceHigh.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
    Column(
        modifier = modifier
            .height(280.dp)
            .background(container, RoundedCornerShape(28.dp))
            .padding(26.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Pill(text = item.type.name, color = NbTheme.colors.accent)
        Text(
            text = item.content,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer16()
    }
}

@Composable
private fun CountdownOverlay(value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Quiz starts in", style = MaterialTheme.typography.titleMedium, color = NbTheme.colors.textSecondary)
        AnimatedContent(
            targetState = value,
            transitionSpec = { (scaleIn() + fadeIn()) togetherWith fadeOut() },
            label = "countdown",
        ) { n ->
            Text(
                text = n.toString(),
                style = MaterialTheme.typography.displayLarge,
                color = NbTheme.colors.accent,
            )
        }
    }
}

@Composable
private fun Spacer16() {
    Box(Modifier.height(16.dp))
}
