package com.flowerlauncher.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * Apple iOS continuous-corner squircle (G2 superellipse approximation, ~22.37% corner ratio).
 */
fun IosSquircleShape(cornerFraction: Float = 0.2237f): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val minDim = min(w, h)
    val r = (minDim * cornerFraction).coerceAtMost(minDim / 2f)
    val smooth = (r * 1.28f).coerceAtMost(minDim / 2f)
    val cp = r * 0.42f

    moveTo(smooth, 0f)
    lineTo(w - smooth, 0f)
    cubicTo(w - cp, 0f, w, cp, w, smooth)
    lineTo(w, h - smooth)
    cubicTo(w, h - cp, w - cp, h, w - smooth, h)
    lineTo(smooth, h)
    cubicTo(cp, h, 0f, h - cp, 0f, h - smooth)
    lineTo(0f, smooth)
    cubicTo(0f, cp, cp, 0f, smooth, 0f)
    close()
}

/**
 * Continuous-corner squircle using an explicit Dp radius (ideal for widgets, folders, & cards).
 */
fun IosContinuousRoundedShape(radius: Dp): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val minDim = min(w, h)
    val r = (radius.value * 2.6f).coerceAtMost(minDim / 2f)
    val smooth = (r * 1.24f).coerceAtMost(minDim / 2f)
    val cp = r * 0.40f

    moveTo(smooth, 0f)
    lineTo(w - smooth, 0f)
    cubicTo(w - cp, 0f, w, cp, w, smooth)
    lineTo(w, h - smooth)
    cubicTo(w, h - cp, w - cp, h, w - smooth, h)
    lineTo(smooth, h)
    cubicTo(cp, h, 0f, h - cp, 0f, h - smooth)
    lineTo(0f, smooth)
    cubicTo(0f, cp, cp, 0f, smooth, 0f)
    close()
}

/**
 * Replaces Android circular Material ripples with native iOS spring scale-down (0.93x) + subtle dim.
 */
fun Modifier.iosPressable(
    pressedScale: Float = 0.93f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "iosPressScale"
    )

    val dimAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.14f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "iosPressDim"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .drawWithContent {
            drawContent()
            if (dimAlpha > 0.005f) {
                drawRect(Color.Black.copy(alpha = dimAlpha))
            }
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

@OptIn(ExperimentalFoundationApi::class)
fun Modifier.iosCombinedPressable(
    pressedScale: Float = 0.92f,
    onClick: () -> Unit,
    onLongClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "iosCombinedScale"
    )

    val dimAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.16f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "iosCombinedDim"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .drawWithContent {
            drawContent()
            if (dimAlpha > 0.005f) {
                drawRect(Color.Black.copy(alpha = dimAlpha))
            }
        }
        .combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
            onLongClick = onLongClick
        )
}

/**
 * Native iOS UISwitch-style capsule toggle (no Material 3 Switch).
 */
@Composable
fun IosToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) Color(0xFF34C759) else Color(0x4D787880),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "iosSwitchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "iosSwitchThumb"
    )

    Box(
        modifier = modifier
            .width(51.dp)
            .height(31.dp)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(27.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}
