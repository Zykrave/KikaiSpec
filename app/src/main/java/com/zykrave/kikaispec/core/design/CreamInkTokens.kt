package com.zykrave.kikaispec.core.design

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * Centralized Cream Ink v1.1 design tokens for spacing, shapes, borders, elevations, and motion.
 */
object CreamInkSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val screenHorizontal = 20.dp
    val touchTarget = 48.dp
}

object CreamInkRadius {
    val sm = RoundedCornerShape(12.dp)
    val md = RoundedCornerShape(16.dp)
    val lg = RoundedCornerShape(22.dp)
    val xl = RoundedCornerShape(28.dp)
    val pill = RoundedCornerShape(999.dp)
}

object CreamInkBorder {
    val hairline = 1.dp
    val active = 1.5.dp
}

object CreamInkElevation {
    val flat = 0.dp
    val subtle = 1.dp
    val floating = 2.dp
}

object CreamInkMotion {
    const val transitionMs = 240
    const val themeMs = 260
    fun <T> calmSpring() = spring<T>(
        dampingRatio = 0.88f,
        stiffness = Spring.StiffnessMediumLow
    )
    fun <T> snappySpring() = spring<T>(
        dampingRatio = 0.85f,
        stiffness = 380f
    )
    fun <T> fadeSpec() = tween<T>(durationMillis = transitionMs)
}
