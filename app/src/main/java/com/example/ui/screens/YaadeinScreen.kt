package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MemoryEntity
import com.example.ui.components.GlassCard
import com.example.ui.theme.CardBorderSky
import com.example.ui.theme.CardWhiteSolid
import com.example.ui.theme.ElectricAzure
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.SlateBlueText
import com.example.ui.theme.SoftSkyTint
import com.example.ui.theme.StatusErrorRed

@Composable
fun YaadeinScreen(
    memories: List<MemoryEntity>,
    onBack: () -> Unit,
    onAddMemory: (String, String, String) -> Unit,
    onUpdateMemory: (MemoryEntity) -> Unit,
    onDeleteMemory: (MemoryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingMemory by remember { mutableStateOf<MemoryEntity?>(null) }

    val categories = listOf("All", "Profile", "Habit", "Preference", "Note", "Auto")

    val filtered = remember(memories, searchQuery, selectedCategory) {
        memories.filter { m ->
            val catOk = selectedCategory == "All" || m.category.equals(selectedCategory, ignoreCase = true)
            val q = searchQuery.trim()
            val qOk = q.isEmpty() || m.title.contains(q, ignoreCase = true) || m.content.contains(q, ignoreCase = true)
            catOk && qOk
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 660.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("yaadein_back_button")) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_button),
                            tint = MidnightNavy
                        )
                    }
                    Icon(Icons.Rounded.Psychology, contentDescription = null, tint = ElectricAzure)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Yaadein (Memory Vault)",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = MidnightNavy,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Text(
                            text = "On-device saved · Shiva inhe har baat me yaad rakhta hai",
                            style = MaterialTheme.typography.bodySmall.copy(color = SlateBlueText)
                        )
                    }
                }

                // Search bar
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardWhiteSolid,
                    border = BorderStroke(1.dp, CardBorderSky),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = ElectricAzure, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text("Yaadein search karo...", style = MaterialTheme.typography.bodyMedium.copy(color = SlateBlueText))
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MidnightNavy),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("yaadein_search_input")
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val active = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) ElectricAzure else CardWhiteSolid,
                            border = if (active) null else BorderStroke(1.dp, CardBorderSky),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { selectedCategory = cat }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (active) Color.White else MidnightNavy
                                    )
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 120.dp, top = 4.dp)
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 48.dp, start = 24.dp, end = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Rounded.Psychology,
                                    contentDescription = null,
                                    tint = ElectricAzure.copy(alpha = 0.6f),
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Abhi koi yaad save nahi hai",
                                    style = MaterialTheme.typography.titleMedium.copy(color = MidnightNavy)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "+ button dabao ya chat me bolo: \"Yaad rakhna mujhe morning walk pasand hai\"",
                                    style = MaterialTheme.typography.bodySmall.copy(color = SlateBlueText)
                                )
                            }
                        }
                    }

                    items(filtered, key = { it.id }) { mem ->
                        GlassCard(cornerRadius = 20, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(SoftSkyTint)
                                            .padding(horizontal = 10.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = mem.category,
                                            style = MaterialTheme.typography.labelSmall.copy(color = ElectricAzure)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = mem.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = MidnightNavy,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { editingMemory = mem }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit memory", tint = ElectricAzure, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onDeleteMemory(mem) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete memory", tint = StatusErrorRed, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = mem.content,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = SlateBlueText)
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = ElectricAzure,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 108.dp)
                .testTag("yaadein_add_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add memory")
        }
    }

    if (showAddDialog) {
        MemoryEditorDialog(
            initialTitle = "",
            initialContent = "",
            initialCategory = "Note",
            dialogTitle = "Nayi Yaad Jodo",
            onDismiss = { showAddDialog = false },
            onSave = { t, c, cat ->
                onAddMemory(t, c, cat)
                showAddDialog = false
            }
        )
    }

    editingMemory?.let { mem ->
        MemoryEditorDialog(
            initialTitle = mem.title,
            initialContent = mem.content,
            initialCategory = mem.category,
            dialogTitle = "Yaad Edit Karo",
            onDismiss = { editingMemory = null },
            onSave = { t, c, cat ->
                onUpdateMemory(mem.copy(title = t, content = c, category = cat))
                editingMemory = null
            }
        )
    }
}

@Composable
private fun MemoryEditorDialog(
    initialTitle: String,
    initialContent: String,
    initialCategory: String,
    dialogTitle: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var content by remember { mutableStateOf(initialContent) }
    var category by remember { mutableStateOf(initialCategory) }
    val cats = listOf("Profile", "Habit", "Preference", "Note")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhiteSolid,
        title = { Text(dialogTitle, style = MaterialTheme.typography.titleLarge.copy(color = MidnightNavy)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (jaise: Coffee Preference)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Shiva kya yaad rakhe?") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    cats.forEach { cat ->
                        val active = category == cat
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) ElectricAzure else SoftSkyTint,
                            modifier = Modifier
                                .height(48.dp)
                                .weight(1f)
                                .clickable { category = cat }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    cat,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (active) Color.White else MidnightNavy
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank() && content.isNotBlank()) onSave(title, content, category) },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricAzure)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
