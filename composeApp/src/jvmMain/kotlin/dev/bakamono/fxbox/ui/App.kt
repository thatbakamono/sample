package dev.bakamono.fxbox.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import org.jetbrains.compose.ui.tooling.preview.Preview

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
@Preview
fun App() {
    var value by remember { mutableStateOf(0.5f) }

    MaterialTheme {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Knob(
                value = value,
                minValue = 0.0f,
                maxValue = 1.0f,
                onValueChange = { newValue ->
                    value = newValue
                }
            )
        }
    }
}


@Composable
fun Knob(value: Float, minValue: Float, maxValue: Float, onValueChange: (Float) -> Unit) {
    val localValue = remember(value) { mutableStateOf(value) }
    val t = (localValue.value.clamp(minValue, maxValue) - minValue) / (maxValue - minValue)
    val indicatorAngle = lerp(30.0f.toRadians(), 330.0f.toRadians(), t)

    Canvas(
        modifier = Modifier
            .size(100.dp)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .pointerInput(value) {
                detectDragGestures(
                    onDrag = { _, dragAmount ->
                        val delta = -dragAmount.y / size.height
                        println("dragAmount: $dragAmount, delta: $delta")

                        if (delta != 0.0f) {
                            val newValue = (localValue.value + delta * (maxValue - minValue)).clamp(minValue, maxValue)

                            println("$value -> $newValue")
                            localValue.value = newValue
                        }
                    },
                    onDragEnd = {
                        onValueChange(localValue.value)
                    }
                )
            }
    ) {
        val canvasSize = size.minDimension
        val center = Offset(canvasSize / 2, canvasSize / 2)
        val radius = canvasSize / 2

        drawCircle(
            color = Color(0xFF4D92FF),
            radius = radius
        )

        drawLine(
            color = Color(0xFF000000),
            start = Offset(
                x = center.x + (radius / 3.0f * cos(-indicatorAngle - (PI / 2.0).toFloat())),
                y = center.y - (radius / 3.0f * sin(-indicatorAngle - (PI / 2.0).toFloat()))
            ),
            end = Offset(
                x = center.x + (radius * cos(-indicatorAngle - (PI / 2.0).toFloat())),
                y = center.y - (radius * sin(-indicatorAngle - (PI / 2.0).toFloat()))
            ),
            strokeWidth = 6.dp.toPx()
        )
    }
}

fun Float.toRadians(): Float = this * (PI / 180.0).toFloat()

fun Float.clamp(min: Float, max: Float): Float = when {
    this < min -> min
    this > max -> max
    else -> this
}
