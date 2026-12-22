package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ActivityLogEntity
import com.example.ui.theme.CardWhiteSolid
import com.example.ui.theme.ElectricAzure
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.SlateBlueText
import com.example.ui.theme.SoftSkyTint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsActivitySheet(
    logs: List<ActivityLogEntity>,
    onDismiss: () -> Unit,
    onClearLogs: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CardWhiteSolid
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Shiva Activity & Tips",
                    style = MaterialTheme.typography.titleLarge.copy(color = MidnightNavy, fontWeight = FontWeight.ExtraBold),
                    modifier = Modifier.weight(1f)
                )
                if (logs.isNotEmpty()) {
                    IconButton(onClick = onClearLogs) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear activity logs", tint = SlateBlueText)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (logs.isEmpty()) {
                Text(
                    "Abhi koi action log nahi hai. Torch, Battery, Yaadein ya Voice Orb try karo!",
                    style = MaterialTheme.typography.bodyMedium.copy(color = SlateBlueText),
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    items(logs, key = { it.id }) { log ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SoftSkyTint,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(log.title, style = MaterialTheme.typography.titleSmall.copy(color = ElectricAzure))
                                Text(log.detail, style = MaterialTheme.typography.bodySmall.copy(color = MidnightNavy))
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun GamesWithShivaDialog(
    onDismiss: () -> Unit,
    onStartGamePrompt: (String) -> Unit
) {
    val games = listOf(
        "GK Trivia Quiz" to "Chalo Shiva, mujhse 1 mazedaar India/Tech trivia quiz poochho aur score track karo!",
        "Paheli / Riddles" to "Mujhse ek tricky Hinglish paheli poochho! Abhi jawab mat dena.",
        "Word Chain" to "Antakshari / Word Chain khelte hain! Tum pehla English word bolo.",
        "20 Questions" to "20 Questions game khelte hain! Tum koi cheez socho aur hints do."
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhiteSolid,
        icon = { Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = ElectricAzure) },
        title = { Text("Games with Shiva", color = MidnightNavy) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                games.forEach { (title, prompt) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SoftSkyTint,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable {
                                onDismiss()
                                onStartGamePrompt(prompt)
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Text(title, style = MaterialTheme.typography.titleSmall.copy(color = MidnightNavy))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun TerminalCommandDialog(
    onDismiss: () -> Unit,
    onRunCommand: (String) -> Unit
) {
    var cmd by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhiteSolid,
        icon = { Icon(Icons.Rounded.Terminal, contentDescription = null, tint = ElectricAzure) },
        title = { Text("Quick Command Tester", color = MidnightNavy) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Instant offline/AI commands test karo (jaise: torch chalu karo, battery kitni hai, time kya hua, YouTube kholo)",
                    style = MaterialTheme.typography.bodySmall.copy(color = SlateBlueText)
                )
                OutlinedTextField(
                    value = cmd,
                    onValueChange = { cmd = it },
                    label = { Text("Command...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = {
                            onDismiss()
                            onRunCommand("torch chalu karo")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftSkyTint, contentColor = ElectricAzure),
                        modifier = Modifier.weight(1f)
                    ) { Text("Torch") }
                    Spacer(modifier = Modifier.width(4.dp))
                    Button(
                        onClick = {
                            onDismiss()
                            onRunCommand("battery kitni hai")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftSkyTint, contentColor = ElectricAzure),
                        modifier = Modifier.weight(1f)
                    ) { Text("Battery") }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (cmd.isNotBlank()) {
                        onDismiss()
                        onRunCommand(cmd)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricAzure)
            ) { Text("Run") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
