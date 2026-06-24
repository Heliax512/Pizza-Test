package com.cpunkstest.testapp.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cpunkstest.testapp.R
import com.cpunkstest.testapp.data.error.PizzaError

@Composable
fun PizzaError.message(): String = when (this) {
    PizzaError.Network -> stringResource(R.string.error_network)
    PizzaError.Empty -> stringResource(R.string.error_empty)
    is PizzaError.Http -> stringResource(R.string.error_http, code)
    PizzaError.Unknown -> stringResource(R.string.error_unknown)
}

@Composable
fun ErrorScreen(
    error: PizzaError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = colorResource(R.color.splash_color),
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.error_title),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center,
        )
        Text(
            text = error.message(),
            modifier = Modifier.padding(top = 12.dp),
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = Color.Black.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
        )
        Box(
            modifier = Modifier
                .padding(top = 28.dp)
                .fillMaxWidth(0.6f)
                .height(52.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(colorResource(R.color.add_button_color))
                .noRippleClickable(onClick = onRetry),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.retry),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }
    }
}
