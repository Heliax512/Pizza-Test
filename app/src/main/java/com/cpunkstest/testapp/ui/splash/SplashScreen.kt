package com.cpunkstest.testapp.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.cpunkstest.testapp.R
import com.cpunkstest.testapp.data.error.PizzaError
import com.cpunkstest.testapp.ui.common.ErrorScreen

private val pizzaImages = listOf(
    R.drawable.pizza_1,
    R.drawable.pizza_2,
    R.drawable.pizza_3,
    R.drawable.pizza_4,
    R.drawable.pizza_5,
    R.drawable.pizza_6,
    R.drawable.pizza_7,
    R.drawable.pizza_8,
)

private const val ASSEMBLY_DURATION_MS = 3200

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    isDataReady: Boolean = false,
    error: PizzaError? = null,
    onRetry: () -> Unit = {},
    onFinished: () -> Unit = {},
) {
    val progress = remember { Animatable(0f) }
    val currentIsDataReady by rememberUpdatedState(isDataReady)
    val currentError by rememberUpdatedState(error)

    LaunchedEffect(Unit) {
        while (!currentIsDataReady && currentError == null) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = pizzaImages.lastIndex.toFloat(),
                animationSpec = tween(
                    durationMillis = ASSEMBLY_DURATION_MS,
                    easing = LinearEasing,
                ),
            )
        }
        if (currentIsDataReady) {
            onFinished()
        }
    }

    val splashColor = colorResource(R.color.splash_color)

    if (error != null) {
        ErrorScreen(
            error = error,
            onRetry = onRetry,
            modifier = modifier,
            backgroundColor = splashColor,
        )
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(splashColor),
        contentAlignment = Alignment.Center,
    ) {
        SmoothPizzaAssembly(progress = progress.value)
    }
}

@Composable
private fun SmoothPizzaAssembly(progress: Float) {
    val lower = progress.toInt().coerceIn(0, pizzaImages.lastIndex)
    val upper = (lower + 1).coerceAtMost(pizzaImages.lastIndex)
    val blend = (progress - lower).coerceIn(0f, 1f)

    Box(
        modifier = Modifier.size(240.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(pizzaImages[lower]),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 1f - blend },
            contentScale = ContentScale.Fit,
        )
        if (blend > 0f && lower < upper) {
            Image(
                painter = painterResource(pizzaImages[upper]),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = blend },
                contentScale = ContentScale.Fit,
            )
        }
    }
}
