package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AssistantActivityState
import com.example.data.model.FeatureStatus
import com.example.data.model.ShivaDestination
import com.example.data.model.ShivaMood
import com.example.ui.theme.ActivePillSky
import com.example.ui.theme.CardBorderSky
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CardWhiteSolid
import com.example.ui.theme.ElectricAzure
import com.example.ui.theme.FrostSkyBottom
import com.example.ui.theme.FrostSkyMid
import com.example.ui.theme.FrostSkyTop
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.OrbAzureEnd
import com.example.ui.theme.OrbCyanStart
import com.example.ui.theme.SlateBlueText
import com.example.ui.theme.SoftVioletLight
import com.example.ui.theme.SoftVioletWave
import com.example.ui.theme.StatusAppAiAmber
import com.example.ui.theme.StatusAppAiBg
import com.example.ui.theme.StatusChaluBg
import com.example.ui.theme.StatusChaluGreen
import com.example.ui.theme.StatusNayaBg
import com.example.ui.theme.StatusNayaTeal
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FrostSkyBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(FrostSkyTop, FrostSkyMid, FrostSkyBottom)
                )
            )
    ) {
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 22,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius.dp)
    Surface(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = ElectricAzure.copy(alpha = 0.08f),
                spotColor = ElectricAzure.copy(alpha = 0.12f)
            )
            .let { base -> if (onClick != null) base.clickable(onClick = onClick) else base },
        shape = shape,
        color = CardWhite,
        border = BorderStroke(1.dp, CardBorderSky)
    ) {
        content()
    }
}

@Composable
fun FeatureStatusBadge(status: FeatureStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        FeatureStatus.CHALU -> StatusChaluBg to StatusChaluGreen
        FeatureStatus.NAYA -> StatusNayaBg to StatusNayaTeal
        FeatureStatus.APP_AI -> StatusAppAiBg to StatusAppAiAmber
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = status.badgeText,
            style = MaterialTheme.typography.labelSmall.copy(
                color = fg,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp
            )
        )
    }
}

@Composable
fun ShivaAvatarStage(
    mood: ShivaMood,
    activityState: AssistantActivityState,
    onAvatarTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = activityState is AssistantActivityState.Listening ||
        activityState is AssistantActivityState.Speaking ||
        activityState is AssistantActivityState.Thinking

    val infiniteTransition = rememberInfiniteTransition(label = "avatar_wave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(if (isActive) 1400 else 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = if (isActive) 1.07f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isActive) 700 else 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_pulse"
    )

    val ringColor = when {
        activityState is AssistantActivityState.Listening -> OrbCyanStart
        activityState is AssistantActivityState.Speaking -> SoftVioletWave
        activityState is AssistantActivityState.Thinking -> ElectricAzure
        mood == ShivaMood.SAD -> Color(0xFF94A3B8)
        mood == ShivaMood.PYAAR -> Color(0xFF93C5FD)
        else -> Color(0xFF9CC8FF)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .clickable(onClick = onAvatarTap)
            .testTag("shiva_avatar_stage"),
        contentAlignment = Alignment.Center
    ) {
        // Sweeping soundwave lines behind the circular avatar (matching screenshots)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.Center)
                .offset(y = 28.dp)
        ) {
            val midY = size.height / 2f
            val waveCount = 7
            for (i in 0 until waveCount) {
                val path = Path()
                val amp = (if (isActive) 22f else 9f) * (1f - i * 0.1f)
                val freq = 0.015f + i * 0.0018f
                val alpha = 0.45f - i * 0.05f
                val strokeColor = if (i % 2 == 0) SoftVioletWave.copy(alpha = alpha)
                else SoftVioletLight.copy(alpha = alpha + 0.1f)
                var x = 0f
                while (x <= size.width) {
                    val envelope = sin((x / size.width) * PI).toFloat()
                    val y = midY + sin(x * freq + phase + i * 0.5f) * amp * envelope
                    if (x == 0f) path.moveTo(x, y) else path.lineTo(x, y)
                    x += 8f
                }
                drawPath(path, color = strokeColor, style = Stroke(width = 2.2f))
            }
        }

        // Soft glowing outer halo
        Box(
            modifier = Modifier
                .size((246 * pulse).dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ringColor.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Main circular anime companion portrait
        Box(
            modifier = Modifier
                .size(228.dp)
                .shadow(18.dp, CircleShape, ambientColor = ElectricAzure.copy(alpha = 0.18f))
                .clip(CircleShape)
                .background(CardWhiteSolid)
                .border(4.dp, ringColor.copy(alpha = 0.85f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_shiva_avatar),
                contentDescription = stringResource(R.string.cd_shiva_avatar),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }

        // Subtle live listening/speaking/thinking pill chip anchored below avatar
        if (isActive) {
            val label = when (activityState) {
                is AssistantActivityState.Listening -> activityState.partialText.ifBlank { "Sun raha hoon..." }
                is AssistantActivityState.Thinking -> "Soch raha hoon..."
                is AssistantActivityState.Speaking -> "Bol raha hoon · Tap to interrupt"
                else -> ""
            }
            if (label.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MidnightNavy.copy(alpha = 0.88f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 24.dp)
                ) {
                    Text(
                        text = label.take(44),
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ShivaBottomBar(
    currentDestination: ShivaDestination,
    activityState: AssistantActivityState,
    onNavigate: (ShivaDestination) -> Unit,
    onVoiceOrbClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isListening = activityState is AssistantActivityState.Listening
    val isSpeaking = activityState is AssistantActivityState.Speaking

    val infiniteTransition = rememberInfiniteTransition(label = "orb_rays")
    val rayAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isListening || isSpeaking) 2800 else 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ray_angle"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // White pill navigation container
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(34.dp),
                    ambientColor = ElectricAzure.copy(alpha = 0.14f),
                    spotColor = ElectricAzure.copy(alpha = 0.18f)
                ),
            shape = RoundedCornerShape(34.dp),
            color = CardWhiteSolid,
            border = BorderStroke(1.dp, CardBorderSky.copy(alpha = 0.8f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BottomNavItem(
                    label = "Home",
                    icon = Icons.Rounded.Home,
                    selected = currentDestination == ShivaDestination.HOME,
                    testTag = "nav_home",
                    onClick = { onNavigate(ShivaDestination.HOME) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    label = "Scan",
                    icon = Icons.Rounded.QrCodeScanner,
                    selected = currentDestination == ShivaDestination.SCAN,
                    testTag = "nav_scan",
                    onClick = { onNavigate(ShivaDestination.SCAN) },
                    modifier = Modifier.weight(1f)
                )
                // Reserve space for floating center orb
                Spacer(modifier = Modifier.width(76.dp))
                BottomNavItem(
                    label = "Yaadein",
                    icon = Icons.Rounded.Psychology,
                    selected = currentDestination == ShivaDestination.YAADEIN,
                    testTag = "nav_yaadein",
                    onClick = { onNavigate(ShivaDestination.YAADEIN) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    label = "Chat",
                    icon = Icons.Rounded.ChatBubble,
                    selected = currentDestination == ShivaDestination.CHAT,
                    testTag = "nav_chat",
                    onClick = { onNavigate(ShivaDestination.CHAT) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Center glowing SHIVA voice orb with radial equalizer rays
        Box(
            modifier = Modifier
                .offset(y = (-6).dp)
                .size(86.dp)
                .clickable(onClick = onVoiceOrbClick)
                .testTag("voice_orb_button"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val innerR = size.minDimension * 0.34f
                val rays = 24
                for (i in 0 until rays) {
                    val deg = i * (360f / rays) + rayAngle * 0.2f
                    val rad = Math.toRadians(deg.toDouble())
                    val boost = if (isListening || isSpeaking) {
                        10f + 8f * kotlin.math.abs(sin(rad * 3 + Math.toRadians(rayAngle.toDouble()))).toFloat()
                    } else {
                        5f + 4f * (i % 3)
                    }
                    val start = Offset(
                        center.x + (innerR * cos(rad)).toFloat(),
                        center.y + (innerR * sin(rad)).toFloat()
                    )
                    val end = Offset(
                        center.x + ((innerR + boost) * cos(rad)).toFloat(),
                        center.y + ((innerR + boost) * sin(rad)).toFloat()
                    )
                    drawLine(
                        color = if (isSpeaking) SoftVioletWave else OrbCyanStart,
                        start = start,
                        end = end,
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(14.dp, CircleShape, ambientColor = OrbCyanStart.copy(alpha = 0.6f))
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = if (isSpeaking) listOf(SoftVioletWave, ElectricAzure)
                            else if (isListening) listOf(Color(0xFF00F0FF), ElectricAzure)
                            else listOf(OrbCyanStart, OrbAzureEnd)
                        )
                    )
                    .border(2.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isListening) "MIC" else "SHIVA",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.3.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) ActivePillSky.copy(alpha = 0.55f) else Color.Transparent
    val tint = if (selected) MidnightNavy else SlateBlueText
    Column(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .testTag(testTag),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = tint
            ),
            maxLines = 1
        )
    }
}

@Composable
fun ShivaNavigationRail(
    currentDestination: ShivaDestination,
    onNavigate: (ShivaDestination) -> Unit,
    onVoiceOrbClick: () -> Unit
) {
    NavigationRail(
        containerColor = CardWhiteSolid,
        contentColor = MidnightNavy
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        NavigationRailItem(
            selected = currentDestination == ShivaDestination.HOME,
            onClick = { onNavigate(ShivaDestination.HOME) },
            icon = { Icon(Icons.Rounded.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationRailItem(
            selected = currentDestination == ShivaDestination.SCAN,
            onClick = { onNavigate(ShivaDestination.SCAN) },
            icon = { Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan") },
            label = { Text("Scan") }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(OrbCyanStart, OrbAzureEnd)))
                .clickable(onClick = onVoiceOrbClick),
            contentAlignment = Alignment.Center
        ) {
            Text("SHIVA", color = Color.White, style = MaterialTheme.typography.labelSmall)
        }
        Spacer(modifier = Modifier.height(8.dp))
        NavigationRailItem(
            selected = currentDestination == ShivaDestination.YAADEIN,
            onClick = { onNavigate(ShivaDestination.YAADEIN) },
            icon = { Icon(Icons.Rounded.Psychology, contentDescription = "Yaadein") },
            label = { Text("Yaadein") }
        )
        NavigationRailItem(
            selected = currentDestination == ShivaDestination.CHAT,
            onClick = { onNavigate(ShivaDestination.CHAT) },
            icon = { Icon(Icons.Rounded.ChatBubble, contentDescription = "Chat") },
            label = { Text("Chat") }
        )
    }
}
