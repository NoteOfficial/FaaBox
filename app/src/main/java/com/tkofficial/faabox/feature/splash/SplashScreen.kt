package com.tkofficial.faabox.feature.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.tkofficial.faabox.core.components.FaaBoxLogoMark
import com.tkofficial.faabox.core.theme.FaaBoxThemeTokens
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val palette = FaaBoxThemeTokens.palette
    val animConfig = FaaBoxThemeTokens.animations
    var visible by remember { mutableStateOf(false) }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(if (animConfig.effectiveTransitions) 500 else 0),
        label = "splash_alpha"
    )
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.88f,
        animationSpec = tween(if (animConfig.effectiveTransitions) 550 else 0),
        label = "splash_scale"
    )

    val currentOnFinished by androidx.compose.runtime.rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        visible = true
        delay(950L)
        currentOnFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = 0.22f),
                        palette.background
                    ),
                    radius = 900f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .alpha(alpha)
                .scale(scale),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            FaaBoxLogoMark(size = 86.dp)
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "FaaBox",
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(width = 200.dp, height = 80.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.developer_credit),
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary.copy(alpha = 0.7f)
            )
        }
    }
}
