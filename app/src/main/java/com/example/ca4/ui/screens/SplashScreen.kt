package com.example.ca4.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var startAnimation by remember { mutableStateOf(false) }
    val scaleAnimation = remember { Animatable(0.5f) }

    // Pulse animation for loading glow ring
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        scaleAnimation.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(
                durationMillis = 800,
                easing = FastOutSlowInEasing
            )
        )
        // 2-second splash screen delay
        delay(2000)
        onSplashFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF06151B),
                        Color(0xFF0E2931),
                        Color(0xFF12484C)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            AnimatedVisibility(
                visible = startAnimation,
                enter = scaleIn(animationSpec = tween(800)) + fadeIn(animationSpec = tween(800))
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.scale(scaleAnimation.value * pulseScale)
                ) {
                    // Pulsing Outer Glow Ring
                    Surface(
                        modifier = Modifier.size(190.dp),
                        shape = RoundedCornerShape(36.dp),
                        color = Color(0xFF10B981).copy(alpha = 0.25f)
                    ) {}

                    // CampusFind Logo Container with appicon.jpeg
                    Surface(
                        modifier = Modifier.size(170.dp),
                        shape = RoundedCornerShape(32.dp),
                        color = Color(0xFF081C22),
                        shadowElevation = 16.dp,
                        tonalElevation = 8.dp
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = com.example.ca4.R.drawable.appicon),
                                contentDescription = "CampusFind App Logo",
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // App Brand Name & Subtitle
            Text(
                text = "CampusFind",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 32.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Campus Lost & Found Portal",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF10B981),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(48.dp))

            // 2-Second Loading Progress Indicator
            CircularProgressIndicator(
                color = Color(0xFF10B981),
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Loading Portal Data...",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun CampusFindLogoGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Outer Green Map Pinhead
        drawCircle(
            color = Color(0xFF10B981),
            radius = w * 0.4f,
            center = Offset(w * 0.5f, h * 0.42f)
        )

        // Inner Light Cream Circle
        drawCircle(
            color = Color(0xFFFFFBEB),
            radius = w * 0.28f,
            center = Offset(w * 0.5f, h * 0.42f)
        )

        // Inner Backpack Icon Shadow & Shape
        drawRoundRect(
            color = Color(0xFF0E2931),
            topLeft = Offset(w * 0.38f, h * 0.32f),
            size = Size(w * 0.24f, h * 0.22f),
            cornerRadius = CornerRadius(12f, 12f)
        )

        // Green Verified Check Badge at bottom right of pin
        drawCircle(
            color = Color(0xFF10B981),
            radius = w * 0.08f,
            center = Offset(w * 0.62f, h * 0.52f)
        )

        // White Checkmark lines
        drawLine(
            color = Color.White,
            start = Offset(w * 0.58f, h * 0.52f),
            end = Offset(w * 0.61f, h * 0.55f),
            strokeWidth = 5f
        )
        drawLine(
            color = Color.White,
            start = Offset(w * 0.61f, h * 0.55f),
            end = Offset(w * 0.66f, h * 0.49f),
            strokeWidth = 5f
        )

        // Magnifying Glass Handle
        drawLine(
            color = Color(0xFFFFE082),
            start = Offset(w * 0.62f, h * 0.54f),
            end = Offset(w * 0.82f, h * 0.72f),
            strokeWidth = 10f
        )

        // Yellow Sunbeam Accents top right
        drawLine(
            color = Color(0xFFFFD54F),
            start = Offset(w * 0.75f, h * 0.22f),
            end = Offset(w * 0.82f, h * 0.15f),
            strokeWidth = 6f
        )
        drawLine(
            color = Color(0xFFFFD54F),
            start = Offset(w * 0.82f, h * 0.28f),
            end = Offset(w * 0.90f, h * 0.25f),
            strokeWidth = 6f
        )
    }
}
