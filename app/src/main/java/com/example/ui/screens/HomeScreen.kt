package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AssistantActivityState
import com.example.data.model.ShivaMood
import com.example.data.model.WeatherUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.ShivaAvatarStage
import com.example.ui.theme.BlushHeart
import com.example.ui.theme.CardWhiteSolid
import com.example.ui.theme.ElectricAzure
import com.example.ui.theme.EnergyAmber
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MutedLabel
import com.example.ui.theme.SlateBlueText

@Composable
fun HomeScreen(
    greeting: String,
    batteryPercent: Int,
    dayNumber: String,
    daySubtitle: String,
    currentMood: ShivaMood,
    activityState: AssistantActivityState,
    weatherState: WeatherUiState,
    attachedImageUri: Uri?,
    onOpenDrawer: () -> Unit,
    onOpenNotifications: () -> Unit,
    onAvatarTap: () -> Unit,
    onMusicClick: () -> Unit,
    onStudyClick: () -> Unit,
    onSketchClick: () -> Unit,
    onWeatherClick: () -> Unit,
    onMoodClick: () -> Unit,
    onAttachClick: () -> Unit,
    onClearAttachment: () -> Unit,
    onSendPrompt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var queryText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Top bar matching screenshots: menu circle, Shiva AI + sparkle, bell circle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = CardWhiteSolid,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("home_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = stringResource(R.string.cd_menu_button),
                            tint = MidnightNavy
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Shiva AI",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MidnightNavy
                    )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = ElectricAzure,
                    modifier = Modifier.size(22.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                Surface(
                    shape = CircleShape,
                    color = CardWhiteSolid,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsNone,
                            contentDescription = stringResource(R.string.cd_notifications_button),
                            tint = MidnightNavy
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Greeting row + live Energy battery pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = MidnightNavy,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "dost",
                        style = MaterialTheme.typography.displayLarge.copy(
                            color = MidnightNavy,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 38.sp,
                            lineHeight = 42.sp
                        )
                    )
                    // Signature curved electric-blue underline
                    Canvas(
                        modifier = Modifier
                            .width(90.dp)
                            .height(10.dp)
                    ) {
                        val path = Path().apply {
                            moveTo(2f, 4f)
                            quadraticTo(size.width * 0.45f, -2f, size.width - 2f, 6f)
                        }
                        drawPath(
                            path = path,
                            color = ElectricAzure,
                            style = Stroke(width = 7f, cap = StrokeCap.Round)
                        )
                    }
                }

                GlassCard(
                    cornerRadius = 22,
                    modifier = Modifier.padding(start = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Battery level",
                            tint = EnergyAmber,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "$batteryPercent%",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = MidnightNavy,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Text(
                                text = "Energy",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = SlateBlueText,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }

            // Centerpiece anime companion avatar + soundwaves
            ShivaAvatarStage(
                mood = currentMood,
                activityState = activityState,
                onAvatarTap = onAvatarTap
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Quick Action Pills Row: MUSIC | STUDY | SKETCH
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionPill(
                    label = "MUSIC",
                    icon = Icons.Rounded.MusicNote,
                    testTag = "quick_music",
                    onClick = onMusicClick,
                    modifier = Modifier.weight(1f)
                )
                QuickActionPill(
                    label = "STUDY",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    testTag = "quick_study",
                    onClick = onStudyClick,
                    modifier = Modifier.weight(1f)
                )
                QuickActionPill(
                    label = "SKETCH",
                    icon = Icons.Rounded.Edit,
                    testTag = "quick_sketch",
                    onClick = onSketchClick,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3 Live Status Cards: Mausam | Aaj | Mood
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Mausam Card
                val tempText = when (weatherState) {
                    is WeatherUiState.Loaded -> "${weatherState.tempCelsius}°C"
                    is WeatherUiState.Loading -> "..."
                    is WeatherUiState.Unavailable -> "--°C"
                    is WeatherUiState.Idle -> "--°C"
                }
                val citySub = when (weatherState) {
                    is WeatherUiState.Loaded -> weatherState.city
                    is WeatherUiState.Loading -> "Loading"
                    is WeatherUiState.Unavailable -> weatherState.reason
                    is WeatherUiState.Idle -> "Tap refresh"
                }
                StatusMiniCard(
                    label = "Mausam",
                    icon = Icons.Rounded.Cloud,
                    primaryValue = tempText,
                    subtitle = citySub,
                    showHeart = false,
                    onClick = onWeatherClick,
                    testTag = "card_mausam",
                    modifier = Modifier.weight(1f)
                )

                // Aaj Card
                StatusMiniCard(
                    label = "Aaj",
                    icon = Icons.Rounded.CalendarMonth,
                    primaryValue = dayNumber,
                    subtitle = daySubtitle,
                    showHeart = false,
                    onClick = { onSendPrompt("Aaj ka best productivity schedule suggest karo") },
                    testTag = "card_aaj",
                    modifier = Modifier.weight(1f)
                )

                // Mood Card
                StatusMiniCard(
                    label = "Mood",
                    icon = Icons.Rounded.Favorite,
                    primaryValue = currentMood.displayTitle,
                    subtitle = currentMood.subtitle,
                    showHeart = currentMood.showHeart,
                    onClick = onMoodClick,
                    testTag = "card_mood",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Optional attached photo thumbnail preview
            if (attachedImageUri != null) {
                Row(
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardWhiteSolid)
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = attachedImageUri,
                        contentDescription = "Attached photo preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Photo attached · Poochho!",
                        style = MaterialTheme.typography.labelMedium.copy(color = MidnightNavy)
                    )
                    IconButton(
                        onClick = onClearAttachment,
                        modifier = Modifier.testTag("clear_attachment_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove attached photo",
                            tint = SlateBlueText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Bottom floating query pill: "Shiva se kuch bhi poochho..."
            GlassCard(
                cornerRadius = 32,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onAttachClick,
                        modifier = Modifier.testTag("home_attach_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AttachFile,
                            contentDescription = stringResource(R.string.cd_attach_photo),
                            tint = MidnightNavy
                        )
                    }

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (queryText.isEmpty()) {
                            Text(
                                text = stringResource(R.string.home_ask_placeholder),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = SlateBlueText,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = queryText,
                            onValueChange = { queryText = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MidnightNavy,
                                fontWeight = FontWeight.Medium
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (queryText.isNotBlank() || attachedImageUri != null) {
                                        onSendPrompt(queryText)
                                        queryText = ""
                                    }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
                                .testTag("home_query_input")
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFEDF4FF),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (queryText.isNotBlank() || attachedImageUri != null) {
                                    onSendPrompt(queryText)
                                    queryText = ""
                                } else {
                                    onAvatarTap()
                                }
                            },
                            modifier = Modifier.testTag("home_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = stringResource(R.string.cd_send_message),
                                tint = MidnightNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(104.dp))
        }
    }
}

@Composable
private fun QuickActionPill(
    label: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        cornerRadius = 26,
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = ElectricAzure,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = MidnightNavy,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StatusMiniCard(
    label: String,
    icon: ImageVector,
    primaryValue: String,
    subtitle: String,
    showHeart: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    GlassCard(
        cornerRadius = 22,
        onClick = onClick,
        modifier = modifier
            .height(94.dp)
            .testTag(testTag)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (showHeart) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = BlushHeart.copy(alpha = 0.28f),
                    modifier = Modifier
                        .size(46.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = (-4).dp, y = (-12).dp)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 11.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = ElectricAzure,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = MidnightNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        maxLines = 1
                    )
                }

                Text(
                    text = primaryValue,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = MidnightNavy,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MutedLabel,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
