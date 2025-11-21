package com.code4galaxy.splitvise.presentation.view.feature.friend

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.launch

@Composable
fun SwipeToDeleteFriend(
    modifier: Modifier = Modifier,
    swipeThreshold: Float = 120f,
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    var offsetX by remember { mutableStateOf(0f) }
    var isDismissed by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val animatedOffset by animateFloatAsState(
        targetValue = if (isDismissed) {
            if (offsetX > 0) 1000f else -1000f
        } else offsetX,
        animationSpec = tween(durationMillis = 200),
        label = "offset"
    )

    AnimatedVisibility(
        visible = !isDismissed,
        exit = shrinkVertically() + fadeOut()
    ) {

        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(Color.Red.copy(alpha = 0.2f))
        ) {

            val iconAlignment =
                if (offsetX > 0) Alignment.CenterStart
                else Alignment.CenterEnd

            Icon(
                Icons.Default.Delete,
                tint = Color.Red,
                contentDescription = "Delete",
                modifier = Modifier
                    .align(iconAlignment)
                    .padding(16.dp)
            )

            Box(
                modifier = Modifier
                    .offset { IntOffset(animatedOffset.toInt(), 0) }
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { _, dragAmount ->
                                offsetX += dragAmount
                            },
                            onDragEnd = {
                                if (kotlin.math.abs(offsetX) > swipeThreshold) {
                                    isDismissed = true
                                    scope.launch {
                                        onDelete()
                                    }
                                } else {
                                    offsetX = 0f
                                }
                            }
                        )
                    }
            ) {
                content()
            }
        }
    }
}
