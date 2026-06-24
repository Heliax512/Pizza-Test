package com.cpunkstest.testapp.ui.main

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.cpunkstest.testapp.R
import com.cpunkstest.testapp.ui.common.ErrorScreen
import kotlin.math.abs
import kotlin.math.roundToInt

private fun pizzaScaleForVariant(size: String): Float = when (size) {
    "S" -> 0.68f
    "M" -> 0.84f
    "L" -> 1f
    else -> 0.84f
}

private fun computeArcCenterYPx(heightPx: Float, xFraction: Float): Float {
    val curveDepth = heightPx * 0.14f
    val y0 = heightPx - curveDepth * 1.6f
    val yc = heightPx + curveDepth * 0.5f
    val t = 1f - xFraction.coerceIn(0f, 1f)
    return y0 + 2f * (1f - t) * t * (yc - y0)
}

private fun bananaTopPx(
    peachHeightPx: Float,
    mButtonSize: Dp,
    density: androidx.compose.ui.unit.Density,
): Float {
    val arcCenterY = computeArcCenterYPx(peachHeightPx, 0.5f)
    val bananaGapPx = with(density) { (mButtonSize / 2 + 50.dp).toPx() }
    return arcCenterY - bananaGapPx
}

private fun Modifier.pinchToZoom(
    scale: androidx.compose.runtime.MutableFloatState,
    offset: androidx.compose.runtime.MutableState<Offset>,
    enabled: Boolean,
): Modifier = pointerInput(enabled) {
    if (!enabled) return@pointerInput
    awaitEachGesture {
        var zooming = false
        do {
            val event = awaitPointerEvent()
            val pressedCount = event.changes.count { it.pressed }
            if (!zooming && pressedCount >= 2) {
                zooming = true
            }
            if (zooming) {
                val zoomChange = event.calculateZoom()
                val panChange = event.calculatePan()
                val newScale = (scale.floatValue * zoomChange).coerceIn(1f, 4f)
                scale.floatValue = newScale
                if (newScale > 1f) {
                    offset.value += panChange
                } else {
                    offset.value = Offset.Zero
                }
                event.changes.forEach { if (it.pressed) it.consume() }
            }
        } while (event.changes.any { it.pressed })
    }
}

@Composable
fun PizzaMainScreen(
    viewModel: PizzaViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when {
        uiState.error != null -> {
            ErrorScreen(
                error = uiState.error!!,
                onRetry = viewModel::retry,
                backgroundColor = Color.White,
            )
        }

        !uiState.isReadyForMain -> Unit

        else -> {
            PizzaContent(
                uiState = uiState,
                onPizzaSelected = viewModel::onPizzaSelected,
                onSizeSelected = viewModel::onSizeSelected,
                onQuantityIncrease = viewModel::onQuantityIncrease,
                onQuantityDecrease = viewModel::onQuantityDecrease,
            )
        }
    }
}

@Composable
private fun PizzaContent(
    uiState: PizzaUiState,
    onPizzaSelected: (Int) -> Unit,
    onSizeSelected: (String) -> Unit,
    onQuantityIncrease: () -> Unit,
    onQuantityDecrease: () -> Unit,
) {
    val splashColor = colorResource(R.color.splash_color)
    val animatedVariantScale by animateFloatAsState(
        targetValue = pizzaScaleForVariant(uiState.selectedSize),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
        label = "pizza_variant_scale",
    )
    val pizzaCount = uiState.pizzas.size
    val pagerState = rememberPagerState(
        initialPage = Int.MAX_VALUE / 2 - (Int.MAX_VALUE / 2 % pizzaCount) + uiState.selectedPizzaIndex,
        pageCount = { Int.MAX_VALUE },
    )

    LaunchedEffect(pagerState, pizzaCount) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            onPizzaSelected(page.mod(pizzaCount))
        }
    }

    val displayPizzaIndex = pagerState.currentPage.mod(pizzaCount)
    val userZoomScale = remember { mutableFloatStateOf(1f) }
    val userZoomOffset = remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.isScrollInProgress }.collect { scrolling ->
            if (scrolling) {
                userZoomScale.floatValue = 1f
                userZoomOffset.value = Offset.Zero
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.62f),
        ) {
            val density = LocalDensity.current
            val peachHeightPx = with(density) { maxHeight.toPx() }
            var headerHeightPx by remember { mutableIntStateOf(0) }
            val statusBarPx = with(density) {
                WindowInsets.statusBars.asPaddingValues().calculateTopPadding().toPx()
            }
            val mButtonSize = if (uiState.selectedSize == "M") 54.dp else 46.dp
            val bananaTopFromPeachTopPx = bananaTopPx(peachHeightPx, mButtonSize, density)
            val headerFallbackPx = with(density) { 72.dp.toPx() }
            val effectiveHeaderPx = if (headerHeightPx > 0) headerHeightPx.toFloat() else headerFallbackPx
            val nameBottomPx = statusBarPx + effectiveHeaderPx

            CurvedTopBackground(
                color = splashColor,
                modifier = Modifier.fillMaxSize(),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PizzaHeader(
                    pizzaName = uiState.pizzas[displayPizzaIndex].name,
                    modifier = Modifier.onSizeChanged { headerHeightPx = it.height },
                )

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    val pageWidth = maxWidth * 0.58f
                    val sidePadding = (maxWidth - pageWidth) / 2
                    val basePizzaSize = minOf(pageWidth * 1.12f, maxHeight * 0.92f)
                    val basePizzaSizePx = with(density) { basePizzaSize.toPx() }
                    val pizzaTopOffsetPx = (nameBottomPx + bananaTopFromPeachTopPx) / 2f -
                        nameBottomPx - basePizzaSizePx / 2f
                    val pizzaTopOffset = with(density) { pizzaTopOffsetPx.toDp().coerceAtLeast(0.dp) }

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = sidePadding),
                        pageSpacing = (-28).dp,
                        pageSize = PageSize.Fixed(pageWidth),
                        beyondViewportPageCount = 2,
                        flingBehavior = PagerDefaults.flingBehavior(state = pagerState),
                    ) { page ->
                        val actualIndex = page.mod(pizzaCount)
                        val pageOffset =
                            (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                        val carouselScale = (1f - abs(pageOffset) * 0.5f).coerceAtLeast(0.48f)
                        val alpha = 1f - (abs(pageOffset) * 0.4f).coerceIn(0f, 0.4f)
                        val isCurrentPage = pagerState.currentPage == page

                        Box(
                            modifier = Modifier
                                .width(pageWidth)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    scaleX = carouselScale
                                    scaleY = carouselScale
                                    this.alpha = alpha
                                    clip = false
                                },
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Box(
                                modifier = Modifier.padding(top = pizzaTopOffset),
                                contentAlignment = Alignment.Center,
                            ) {
                                ZoomablePizzaImage(
                                    imageUrl = uiState.pizzas[actualIndex].imageUrl,
                                    contentDescription = uiState.pizzas[actualIndex].name,
                                    size = basePizzaSize,
                                    variantScale = if (isCurrentPage) {
                                        animatedVariantScale
                                    } else {
                                        pizzaScaleForVariant(uiState.selectedSize) * 0.78f
                                    },
                                    userScale = userZoomScale,
                                    offset = userZoomOffset,
                                    enabled = isCurrentPage,
                                )

                                if (isCurrentPage && abs(pageOffset) < 0.5f) {
                                    Image(
                                        painter = painterResource(R.drawable.zoom),
                                        contentDescription = null,
                                        modifier = Modifier.size(28.dp),
                                        contentScale = ContentScale.Fit,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(1f),
            ) {
                val arcCenterY: (Float) -> Dp = { xFraction ->
                    with(density) { computeArcCenterYPx(peachHeightPx, xFraction).toDp() }
                }

                BananaArcSizeSelector(
                    selectedSize = uiState.selectedSize,
                    onSizeSelected = onSizeSelected,
                    arcCenterY = arcCenterY,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.38f),
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = uiState.selectedPizza?.description.orEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                fontSize = 15.sp,
                lineHeight = 23.sp,
                color = Color.Black,
                textAlign = TextAlign.Start,
            )

            BottomActionBar(
                quantity = uiState.quantity,
                totalPrice = uiState.totalPrice,
                splashColor = splashColor,
                onQuantityIncrease = onQuantityIncrease,
                onQuantityDecrease = onQuantityDecrease,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun ZoomablePizzaImage(
    imageUrl: String,
    contentDescription: String,
    size: Dp,
    variantScale: Float,
    userScale: androidx.compose.runtime.MutableFloatState,
    offset: androidx.compose.runtime.MutableState<Offset>,
    enabled: Boolean,
) {
    AsyncImage(
        model = imageUrl,
        contentDescription = contentDescription,
        modifier = Modifier
            .size(size)
            .pinchToZoom(userScale, offset, enabled)
            .graphicsLayer {
                val zoomScale = if (enabled) userScale.floatValue else 1f
                val zoomOffset = if (enabled) offset.value else Offset.Zero
                val totalScale = variantScale * zoomScale
                scaleX = totalScale
                scaleY = totalScale
                translationX = zoomOffset.x
                translationY = zoomOffset.y
                clip = false
            },
        contentScale = ContentScale.Fit,
    )
}

@Composable
private fun CurvedTopBackground(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val curveDepth = size.height * 0.14f
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height - curveDepth * 1.6f)
            quadraticTo(
                size.width / 2f,
                size.height + curveDepth * 0.5f,
                0f,
                size.height - curveDepth * 1.6f,
            )
            close()
        }
        drawPath(path, color)
    }
}

@Composable
private fun PizzaHeader(
    pizzaName: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StaticCircleIconButton {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(20.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Pizzas",
                fontSize = 12.sp,
                color = colorResource(R.color.text_secondary),
                fontWeight = FontWeight.Normal,
            )
            Text(
                text = pizzaName,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                lineHeight = 28.sp,
            )
        }

        StaticCircleIconButton {
            Icon(
                imageVector = Icons.Filled.FavoriteBorder,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun StaticCircleIconButton(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .shadow(6.dp, CircleShape, clip = false)
            .clip(CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

private data class ArcButtonPosition(
    val xFraction: Float,
)

private val arcButtonPositions = mapOf(
    "S" to ArcButtonPosition(xFraction = 0.19f),
    "M" to ArcButtonPosition(xFraction = 0.5f),
    "L" to ArcButtonPosition(xFraction = 0.81f),
)

@Composable
private fun BananaArcSizeSelector(
    selectedSize: String,
    onSizeSelected: (String) -> Unit,
    arcCenterY: (Float) -> Dp,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val density = LocalDensity.current
        val mPosition = arcButtonPositions.getValue("M")
        val mButtonSize = if ("M" == selectedSize) 54.dp else 46.dp
        val mCenterY = arcCenterY(mPosition.xFraction)
        val bananaHeight = 46.dp
        val bananaTop = mCenterY - mButtonSize / 2 - bananaHeight - 4.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = bananaTop),
            contentAlignment = Alignment.TopCenter,
        ) {
            Image(
                painter = painterResource(R.drawable.banana),
                contentDescription = null,
                modifier = Modifier.height(bananaHeight),
                contentScale = ContentScale.Fit,
            )
        }

        arcButtonPositions.forEach { (size, position) ->
            val isSelected = size == selectedSize
            val buttonSize = if (isSelected) 54.dp else 46.dp
            val centerY = arcCenterY(position.xFraction)
            val xPx = with(density) { (maxWidth * position.xFraction - buttonSize / 2).toPx() }
            val yPx = with(density) { (centerY - buttonSize / 2).toPx() }

            SizeButton(
                size = size,
                isSelected = isSelected,
                onClick = { onSizeSelected(size) },
                modifier = Modifier.offset {
                    IntOffset(
                        x = xPx.roundToInt(),
                        y = yPx.roundToInt(),
                    )
                },
            )
        }
    }
}

@Composable
private fun SizeButton(
    size: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(if (isSelected) 54.dp else 46.dp)
            .shadow(if (isSelected) 2.dp else 6.dp, CircleShape, clip = false)
            .clip(CircleShape)
            .background(if (isSelected) Color.Black else Color.White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = size,
            fontSize = if (isSelected) 19.sp else 16.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color.White else Color.Black,
        )
    }
}

@Composable
private fun BottomActionBar(
    quantity: Int,
    totalPrice: Double,
    splashColor: Color,
    onQuantityIncrease: () -> Unit,
    onQuantityDecrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.height(64.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuantitySelector(
            quantity = quantity,
            splashColor = splashColor,
            onDecrease = onQuantityDecrease,
            onIncrease = onQuantityIncrease,
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "$${"%.2f".format(totalPrice)}",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(horizontal = 10.dp),
        )

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .width(118.dp)
                .height(50.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(colorResource(R.color.add_button_color)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Add",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun QuantitySelector(
    quantity: Int,
    splashColor: Color,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .width(138.dp)
            .height(56.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp)
                .height(50.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(splashColor),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = quantity.toString(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
            )
        }

        QuantityButton(
            onClick = onDecrease,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .zIndex(1f),
        ) {
            Icon(Icons.Filled.Remove, contentDescription = null, tint = Color.Black, modifier = Modifier.size(22.dp))
        }

        QuantityButton(
            onClick = onIncrease,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .zIndex(1f),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun QuantityButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(52.dp)
            .shadow(4.dp, CircleShape, clip = false)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
