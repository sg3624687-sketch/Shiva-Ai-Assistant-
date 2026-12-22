package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.OtherHouses
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PermissionCheckItem
import com.example.ui.components.GlassCard
import com.example.ui.theme.ElectricAzure
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.SlateBlueText
import com.example.ui.theme.StatusAppAiAmber
import com.example.ui.theme.StatusChaluGreen

@Composable
fun FeatureDoctorScreen(
    items: List<PermissionCheckItem>,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onItemAction: (PermissionCheckItem) -> Unit,
    modifier: Modifier = Modifier
) {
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("doctor_back_button")) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button),
                        tint = MidnightNavy
                    )
                }
                Icon(Icons.Rounded.MedicalServices, contentDescription = null, tint = ElectricAzure)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Feature Doctor",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = MidnightNavy,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = "Kaunsi permission chahiye aur kyun — 1-tap fix",
                        style = MaterialTheme.typography.bodySmall.copy(color = SlateBlueText)
                    )
                }
                IconButton(onClick = onRefresh, modifier = Modifier.testTag("doctor_refresh_button")) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh status", tint = ElectricAzure)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.forEach { item ->
                    GlassCard(cornerRadius = 20, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (item.isGranted) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = if (item.isGranted) StatusChaluGreen else StatusAppAiAmber,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = MidnightNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.bodySmall.copy(color = SlateBlueText)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onItemAction(item) },
                                enabled = !item.isGranted || item.isSystemSetting,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (item.isGranted) StatusChaluGreen else ElectricAzure
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("doctor_action_${item.id}")
                            ) {
                                Text(item.actionLabel)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(110.dp))
        }
    }
}

@Composable
fun SmartHomeScreen(
    webhookUrl: String,
    onBack: () -> Unit,
    onSaveWebhook: (String) -> Unit,
    onTriggerDevice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var urlInput by remember(webhookUrl) { mutableStateOf(webhookUrl) }
    val devices = listOf("Room Light", "Fan", "AC", "Smart TV", "Night Lamp")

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
                .widthIn(max = 640.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MidnightNavy)
                }
                Icon(Icons.Rounded.OtherHouses, contentDescription = null, tint = ElectricAzure)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Shiva Smart Home",
                    style = MaterialTheme.typography.titleLarge.copy(color = MidnightNavy, fontWeight = FontWeight.ExtraBold)
                )
            }

            GlassCard(cornerRadius = 20, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Home Assistant / Webhook URL jodein",
                        style = MaterialTheme.typography.titleSmall.copy(color = MidnightNavy)
                    )
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("https://your-home-webhook...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSaveWebhook(urlInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricAzure),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Save Webhook")
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                devices.forEach { dev ->
                    GlassCard(cornerRadius = 18, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(dev, style = MaterialTheme.typography.titleSmall.copy(color = MidnightNavy), modifier = Modifier.weight(1f))
                            Button(
                                onClick = { onTriggerDevice(dev) },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricAzure),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Toggle")
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(110.dp))
        }
    }
}

@Composable
fun InfoPageScreen(
    title: String,
    iconType: String,
    points: List<Pair<String, String>>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (iconType) {
        "rules" -> Icons.Rounded.Shield
        "privacy" -> Icons.Rounded.Lock
        else -> Icons.Rounded.Info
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
                .widthIn(max = 640.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MidnightNavy)
                }
                Icon(icon, contentDescription = null, tint = ElectricAzure)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge.copy(color = MidnightNavy, fontWeight = FontWeight.ExtraBold)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                points.forEach { (heading, body) ->
                    GlassCard(cornerRadius = 20, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                heading,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = ElectricAzure,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                body,
                                style = MaterialTheme.typography.bodyMedium.copy(color = MidnightNavy)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(110.dp))
        }
    }
}
