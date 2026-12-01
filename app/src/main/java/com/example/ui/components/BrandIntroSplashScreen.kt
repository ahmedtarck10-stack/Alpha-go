package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.R
import com.example.data.model.AppLanguage
import kotlinx.coroutines.delay

/**
 * Branded opening splash screen displaying the Alpha Go brand intro image
 * immediately when the app opens, before transitioning to the IMG_1049 welcome screen.
 */
@Composable
fun BrandIntroSplashScreen(
    appLanguage: AppLanguage,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = appLanguage == AppLanguage.ARABIC
    var revealStarted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        revealStarted = true
        delay(2000L)
        onFinished()
    }

    val contentAlpha by animateFloatAsState(
        targetValue = if (revealStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "brandSplashAlpha"
    )

    val backgroundBrush = remember {
        Brush.verticalGradient(
            0.00f to Color(0xFF2D013C),
            0.48f to Color(0xFF22012E),
            0.66f to Color(0xFF0A000E),
            0.80f to Color(0xFF000000),
            1.00f to Color(0xFF000000)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .semantics {
                contentDescription = if (isArabic) {
                    "شاشة شعار ألفا جو - تطوير أحمد طارق"
                } else {
                    "Alpha Go Splash Screen - Developed by Ahmed Tarck"
                }
            }
            .testTag("brand_intro_splash"),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.splash_brand_intro),
            contentDescription = if (isArabic) {
                "شعار ألفا جو - تطوير أحمد طارق"
            } else {
                "Alpha Go - Developed by Ahmed Tarck"
            },
            modifier = Modifier
                .fillMaxSize()
                .alpha(contentAlpha)
                .testTag("brand_intro_logo"),
            contentScale = ContentScale.Fit
        )
    }
}
