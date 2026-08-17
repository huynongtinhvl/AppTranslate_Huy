package com.example.translatorappproject.presentation.ext

import android.graphics.Shader
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.translatorappproject.presentation.theme.colorGradient
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun Modifier.rawClickable(
    enabled: Boolean = true,
    onClickLabel: String? = null,
    role: Role? = null,
    debounceTime: Long = 500L, // Prevent spam click
    onClick: () -> Unit
): Modifier = composed {
    var lastClickTime by remember { mutableLongStateOf(0L) }

    this.clickable(
        enabled = enabled,
        onClickLabel = onClickLabel,
        role = role,
        interactionSource = remember { MutableInteractionSource() },
        indication = null
    ) {
        val currentTime = System.currentTimeMillis()
        if ((currentTime - lastClickTime) >= debounceTime) {
            lastClickTime = currentTime
            onClick()
        }
    }
}

fun Modifier.allowSystemNavigationGestures(): Modifier = this.pointerInput(Unit) {
    detectVerticalDragGestures(
        onVerticalDrag = { change, dragAmount ->
            change.consume()
        },
        onDragStart = { offset ->

            val screenHeight = size.height.toFloat()
            val gestureStartY = offset.y

            if (gestureStartY > screenHeight - 48.dp.toPx()) {
                return@detectVerticalDragGestures
            }
        }
    )
}

fun Modifier.iconBlendGradient(): Modifier = this
    .graphicsLayer { alpha = 0.99f }
    .drawWithCache {
        val brush = Brush.linearGradient(
            colorGradient
        )
        onDrawWithContent {
            drawContent()
            drawRect(
                brush = brush,
                blendMode = BlendMode.SrcAtop
            )
        }
    }


fun Modifier.dashedBorder(
    color: Color,
    strokeWidth: Dp,
    cornerRadius: Dp,
    dashWidth: Dp,
    dashGap: Dp
) = drawBehind {
    val strokePx = strokeWidth.toPx()
    val dashPx = dashWidth.toPx()
    val gapPx = dashGap.toPx()

    drawRoundRect(
        color = color,
        topLeft = Offset(strokePx / 2, strokePx / 2),
        size = Size(
            size.width - strokePx,
            size.height - strokePx
        ),
        cornerRadius = CornerRadius(cornerRadius.toPx()),
        style = Stroke(
            width = strokePx,
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(dashPx, gapPx),
                0f
            )
        )
    )
}

fun Brush.Companion.linearGradientByAngle(
    colors: List<Color>,
    angleInDegrees: Float
): Brush = object : ShaderBrush() {

    override fun createShader(size: Size): Shader {

        val angleInRadians = Math.toRadians(angleInDegrees.toDouble())

        val x = cos(angleInRadians).toFloat()
        val y = sin(angleInRadians).toFloat()

        val center = Offset(size.width / 2f, size.height / 2f)

        val radius = hypot(size.width, size.height) / 2f

        val start = Offset(
            center.x - x * radius,
            center.y - y * radius
        )

        val end = Offset(
            center.x + x * radius,
            center.y + y * radius
        )

        return LinearGradientShader(
            from = start,
            to = end,
            colors = colors,
            tileMode = TileMode.Clamp
        )
    }
}
