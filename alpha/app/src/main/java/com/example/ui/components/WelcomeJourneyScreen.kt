package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.theme.CairoFontFamily

@Composable
fun WelcomeJourneyScreen(
    appLanguage: AppLanguage,
    onToggleLanguage: () -> Unit,
    onStartJourney: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = appLanguage == AppLanguage.ARABIC
    val startLabel = if (isArabic) "ابدأ الرحلة!" else "Start the Journey!"
    val interactionSource = remember { MutableInteractionSource() }

    // Unified single-page launch splash:
    // Upper deep mauve/purple background behind full uncropped logo, transitioning rapidly
    // over a tight band into pure black right beneath the enlarged credit banner.
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0.0f to Color(0xFF421568),
                    0.32f to Color(0xFF2D0B4C),
                    0.43f to Color(0xFF10041C),
                    0.50f to Color(0xFF000000),
                    1.0f to Color(0xFF000000)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("opening_logo_splash")
    ) {
        // Discreet language toggle at top corner
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0x4D1A0B2E))
                .border(1.dp, Color(0x80F6C453), RoundedCornerShape(50))
                .clickable(onClick = onToggleLanguage)
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .testTag("splash_language_toggle"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = if (isArabic) "تبديل اللغة" else "Switch Language",
                tint = Color(0xFFF6C453),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isArabic) "EN" else "عربي",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFFFFE599)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.weight(0.22f))

            // Full uncropped Alpha Go Icon raised smoothly in the mauve/purple zone
            Box(
                modifier = Modifier
                    .size(166.dp)
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(32.dp),
                        ambientColor = Color(0x99F6C453),
                        spotColor = Color(0x99F6C453)
                    )
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color(0xFF280D42))
                    .border(1.5.dp, Color(0x99F6C453), RoundedCornerShape(32.dp))
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.alpha_go_logo),
                    contentDescription = if (isArabic) "شعار ألفا جو" else "Alpha Go Logo",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(26.dp)),
                    contentScale = ContentScale.Fit
                )
            }

            // Tight proximity right into the rapid transition to black
            Spacer(modifier = Modifier.height(10.dp))

            // Enlarged transparent "Developed by Ahmed Tarek" artwork directly below the logo
            Image(
                painter = painterResource(id = R.drawable.developed_by_ahmed_tarek_clean),
                contentDescription = "Developed by Ahmed Tarek",
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .widthIn(max = 360.dp)
                    .aspectRatio(1901f / 1016f),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.weight(0.45f))

            // Glossy Gold Pill CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .widthIn(max = 340.dp)
                    .heightIn(min = 54.dp)
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(50),
                        ambientColor = Color(0x88F6C453),
                        spotColor = Color(0x88F6C453)
                    )
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFFDE08D),
                                Color(0xFFE8A829),
                                Color(0xFFBD7B10)
                            )
                        )
                    )
                    .border(1.5.dp, Color(0xFFFFF4C8), RoundedCornerShape(50))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = Color(0xFFFFF8E1)),
                        role = Role.Button,
                        onClickLabel = startLabel,
                        onClick = onStartJourney
                    )
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .semantics {
                        contentDescription = startLabel
                    }
                    .testTag("start_journey_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = startLabel,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = Color(0xFF220A38)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

