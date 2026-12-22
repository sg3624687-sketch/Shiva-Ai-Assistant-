package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ShivaLanguage
import com.example.data.model.ShivaPersonality
import com.example.data.model.ShivaPreferencesState
import com.example.data.model.VoiceCatalog
import com.example.data.model.VoiceGender
import com.example.data.model.VoicePreset
import com.example.ui.components.GlassCard
import com.example.ui.theme.CardBorderSky
import com.example.ui.theme.CardWhiteSolid
import com.example.ui.theme.ElectricAzure
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.SlateBlueText
import com.example.ui.theme.SoftSkyTint

@Composable
fun SettingsVoicesScreen(
    prefs: ShivaPreferencesState,
    onBack: () -> Unit,
    onSelectVoice: (VoicePreset) -> Unit,
    onPreviewVoice: (VoicePreset) -> Unit,
    onSelectPersonality: (ShivaPersonality) -> Unit,
    onSelectLanguage: (ShivaLanguage) -> Unit,
    onToggleHonesty: (Boolean) -> Unit,
    onToggleEmotional: (Boolean) -> Unit,
    onToggleBubble: (Boolean) -> Unit,
    onSaveCity: (String) -> Unit,
    onOpenDoctor: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedGenderTab by remember { mutableStateOf(VoiceGender.GIRL) }
    var cityInput by remember(prefs.userCity) { mutableStateOf(prefs.userCity) }

    val voicesToShow = remember(selectedGenderTab) {
        VoiceCatalog.allVoices.filter { it.gender == selectedGenderTab }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 660.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button),
                        tint = MidnightNavy
                    )
                }
                Icon(Icons.Rounded.Settings, contentDescription = null, tint = ElectricAzure)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Settings & 10 Voices",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = MidnightNavy,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }

            // 10 Voices Studio Section
            SectionLabel("10 VOICES STUDIO (5 GIRLS + 5 BOYS)")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VoiceGender.entries.forEach { tab ->
                    val selected = selectedGenderTab == tab
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) ElectricAzure else CardWhiteSolid,
                        border = if (selected) null else BorderStroke(1.dp, CardBorderSky),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable { selectedGenderTab = tab }
                            .testTag("voice_tab_${tab.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (selected) Color.White else MidnightNavy
                                )
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                voicesToShow.forEach { voice ->
                    val isSelected = prefs.selectedVoiceId == voice.id
                    GlassCard(
                        cornerRadius = 18,
                        onClick = { onSelectVoice(voice) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_card_${voice.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = if (isSelected) ElectricAzure else SlateBlueText,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = voice.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = MidnightNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = voice.roleLabel,
                                    style = MaterialTheme.typography.bodySmall.copy(color = SlateBlueText)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SoftSkyTint,
                                modifier = Modifier
                                    .height(48.dp)
                                    .clickable { onPreviewVoice(voice) }
                                    .testTag("preview_voice_${voice.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Preview ${voice.name}",
                                        tint = ElectricAzure,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "Suno",
                                        style = MaterialTheme.typography.labelMedium.copy(color = ElectricAzure)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            SectionLabel("PERSONALITY MODE")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShivaPersonality.entries.forEach { p ->
                    val selected = prefs.personality == p
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) ElectricAzure else CardWhiteSolid,
                        border = if (selected) null else BorderStroke(1.dp, CardBorderSky),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onSelectPersonality(p) }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(
                                text = p.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (selected) Color.White else MidnightNavy
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            SectionLabel("DEFAULT LANGUAGE")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShivaLanguage.entries.forEach { lang ->
                    val selected = prefs.language == lang
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) ElectricAzure else CardWhiteSolid,
                        border = if (selected) null else BorderStroke(1.dp, CardBorderSky),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable { onSelectLanguage(lang) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = lang.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (selected) Color.White else MidnightNavy
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            SectionLabel("MODES & OVERLAY")
            GlassCard(cornerRadius = 20, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                    ToggleSettingRow(
                        title = "Floating Shiva Bubble",
                        subtitle = "Gemini jaisa minimize hone wala pill over other apps",
                        checked = prefs.floatingBubbleEnabled,
                        onCheckedChange = onToggleBubble
                    )
                    ToggleSettingRow(
                        title = "Honesty Mode",
                        subtitle = "Pata na ho to Shiva seedha 'pata nahi' bolti hai",
                        checked = prefs.honestyMode,
                        onCheckedChange = onToggleHonesty
                    )
                    ToggleSettingRow(
                        title = "Emotional Mode",
                        subtitle = "Bye par udaas aur tareef par khush reaction",
                        checked = prefs.emotionalMode,
                        onCheckedChange = onToggleEmotional
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            SectionLabel("MAUSAM CITY")
            GlassCard(cornerRadius = 20, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = cityInput,
                        onValueChange = { cityInput = it },
                        label = { Text("City (jaise: Jaipur, Delhi, Mumbai)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSaveCity(cityInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricAzure),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Save")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onOpenDoctor,
                colors = ButtonDefaults.buttonColors(containerColor = MidnightNavy),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Open Feature Doctor (Permissions)")
            }

            Spacer(modifier = Modifier.height(110.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            color = ElectricAzure,
            fontWeight = FontWeight.ExtraBold
        ),
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(color = MidnightNavy))
            Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = SlateBlueText))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = ElectricAzure)
        )
    }
}
