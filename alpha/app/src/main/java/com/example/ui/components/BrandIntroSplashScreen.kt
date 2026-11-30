package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.R
import com.example.data.model.AppLanguage
import kotlinx.coroutines.delay

/**
 * Branded pre-welcome splash screen shown between launching the app icon
 * and entering the Welcome ("ابدأ الرحلة!") screen.
 *
 * Features a smooth dark mauve/purple -> pure black vertical gradient,
 * the full uncropped Alpha Go icon raised in the upper section,
 * and the exact "DEVELOPED BY AHMED TARCK" artwork blended onto the black bottom.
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
        delay(2300L)
        onFinished()
    }

    val contentAlpha by animateFloatAsState(
        targetValue = if (revealStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "brandSplashAlpha"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (revealStarted) 1f else 0.92f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "brandSplashScale"
    )

    val gradientBrush = remember {
        Brush.verticalGradient(
            0.00f to Color(0xFF3E1463), // Deep mauve-purple top behind raised icon
            0.28f to Color(0xFF2D0B4B), // Rich dark purple
            0.48f to Color(0xFF1B062E), // Mid plum fade
            0.62f to Color(0xFF0A0212), // Near-black violet taper
            0.72f to Color(0xFF000000), // Pure black before credit banner
            1.00f to Color(0xFF000000)
        )
    }

    val haloBrush = remember {
        Brush.radialGradient(
            colors = listOf(
                Color(0x669C4DFF),
                Color(0x223E1463),
                Color.Transparent
            )
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(gradientBrush)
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
                    "Alpha Go Splash Screen - Developed by Ahmed Tarek"
                }
            }
            .testTag("brand_intro_splash")
    ) {
        val iconSize = min(maxWidth * 0.56f, maxHeight * 0.30f).coerceIn(156.dp, 240.dp)
        val haloSize = iconSize * 1.42f

        Column(
            modifier = Modifier
                .fillMaxSize()
                .alpha(contentAlpha),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Keep icon clearly raised toward the upper half of the screen
            Spacer(modifier = Modifier.weight(0.28f))

            Box(
                modifier = Modifier
                    .size(haloSize)
                    .scale(iconScale),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(haloBrush)
                )

                // Full uncropped Alpha Go rounded-square app icon
                Image(
                    painter = painterResource(id = R.drawable.alpha_go_logo),
                    contentDescription = if (isArabic) "أيقونة برنامج ألفا جو" else "Alpha Go App Icon",
                    modifier = Modifier
                        .size(iconSize)
                        .clip(RoundedCornerShape(percent = 18))
                        .testTag("brand_intro_logo"),
                    contentScale = ContentScale.Fit
                )
            }

            // Generous dark-purple -> pure-black transition space
            Spacer(modifier = Modifier.weight(1.05f))

            // Exact user-provided "DEVELOPED BY AHMED TARCK" artwork on pure #000000 black
            Image(
                painter = painterResource(id = R.drawable.developed_by_ahmed_tarek),
                contentDescription = "Developed by Ahmed Tarek",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 350.dp)
                    .padding(horizontal = 36.dp)
                    .aspectRatio(2048f / 1140f)
                    .testTag("brand_intro_credit"),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.weight(0.18f))
        }
    }
}
