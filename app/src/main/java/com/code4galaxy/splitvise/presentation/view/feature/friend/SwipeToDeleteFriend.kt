package com.code4galaxy.splitvise.presentation.view.feature.friend

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun SwipeToDeleteFriend(
    modifier: Modifier = Modifier,
    swipeThreshold: Float = 120f,
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    var offsetX by remember { mutableStateOf(0f) }
    var isDismissed by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val animatedOffset by animateFloatAsState(
        targetValue = if (isDismissed) {
            if (offsetX > 0) 1000f else -1000f
        } else offsetX,
        animationSpec = tween(durationMillis = 200),
        label = "offset"
    )

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = {
                showConfirmDialog = false
                offsetX = 0f
            },
            title = { Text("Delete Friend") },
            text = { Text("Are you sure you want to delete this friend?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmDialog = false
                        isDismissed = true
                        scope.launch { onDelete() }
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showConfirmDialog = false
                        offsetX = 0f
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    AnimatedVisibility(
        visible = !isDismissed,
        exit = shrinkVertically() + fadeOut()
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Red.copy(alpha = 0.2f))
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = Color.Red,
                    modifier = Modifier
                        .align(if (offsetX > 0) Alignment.CenterStart else Alignment.CenterEnd)
                        .padding(16.dp)
                )
            }

            Box(
                modifier = Modifier
                    .offset { IntOffset(animatedOffset.toInt(), 0) }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { _, dragAmount ->
                                offsetX += dragAmount
                            },
                            onDragEnd = {
                                if (abs(offsetX) > swipeThreshold) {
                                    showConfirmDialog = true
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
