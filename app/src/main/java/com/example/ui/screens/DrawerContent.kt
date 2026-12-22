package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OtherHouses
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ShivaDestination
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.CardWhiteSolid
import com.example.ui.theme.ElectricAzure
import com.example.ui.theme.FrostSkyTop
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MutedLabel
import com.example.ui.theme.SlateBlueText
import com.example.ui.theme.SoftSkyTint

private data class DrawerNavItem(
    val section: String,
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun ShivaDrawerContent(
    currentDestination: ShivaDestination,
    onNavigate: (ShivaDestination) -> Unit,
    onOpenGames: () -> Unit,
    onOpenTerminal: () -> Unit,
    onSendPrompt: (String) -> Unit,
    onCloseDrawer: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val items = remember(currentDestination) {
        listOf(
            DrawerNavItem("HOME", "Home", Icons.Rounded.Home) { onNavigate(ShivaDestination.HOME) },
            DrawerNavItem("HOME", "Shiva Ultra Features (171)", Icons.Rounded.RocketLaunch) { onNavigate(ShivaDestination.ULTRA_FEATURES) },
            DrawerNavItem("HOME", "Shiva Smart Home", Icons.Rounded.OtherHouses) { onNavigate(ShivaDestination.SMART_HOME) },

            DrawerNavItem("KAAM-KAAJ", "Documents & Notes", Icons.Rounded.Description) { onNavigate(ShivaDestination.YAADEIN) },
            DrawerNavItem("KAAM-KAAJ", "Meri Photos (Vision AI)", Icons.Rounded.PhotoLibrary) { onNavigate(ShivaDestination.SCAN) },
            DrawerNavItem("KAAM-KAAJ", "Website / Coding", Icons.Rounded.Code) {
                onSendPrompt("Mujhe ek clean modern Kotlin ya HTML project idea batao")
            },
            DrawerNavItem("KAAM-KAAJ", "Terminal Commands", Icons.Rounded.Terminal, onOpenTerminal),
            DrawerNavItem("KAAM-KAAJ", "Games with Shiva", Icons.Rounded.SportsEsports, onOpenGames),
            DrawerNavItem("KAAM-KAAJ", "Browser / Search", Icons.Rounded.Public) {
                onSendPrompt("Latest tech highlights Hinglish me batao")
            },
            DrawerNavItem("KAAM-KAAJ", "Feature Doctor & Accessibility", Icons.Rounded.AccessibilityNew) {
                onNavigate(ShivaDestination.FEATURE_DOCTOR)
            },

            DrawerNavItem("SYSTEM", "Settings & 10 Voices", Icons.Rounded.Settings) { onNavigate(ShivaDestination.SETTINGS) },
            DrawerNavItem("SYSTEM", "Shiva AI ke Rules", Icons.Rounded.Shield) { onNavigate(ShivaDestination.RULES) },
            DrawerNavItem("SYSTEM", "Privacy Dashboard", Icons.Rounded.Lock) { onNavigate(ShivaDestination.PRIVACY) },
            DrawerNavItem("SYSTEM", "About Shiva AI", Icons.Rounded.Info) { onNavigate(ShivaDestination.ABOUT) }
        )
    }

    val filtered = remember(searchQuery, items) {
        if (searchQuery.isBlank()) items
        else items.filter { it.title.contains(searchQuery.trim(), ignoreCase = true) }
    }

    ModalDrawerSheet(
        drawerContainerColor = FrostSkyTop,
        modifier = Modifier.width(308.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Drawer Header matching screenshots
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 6.dp, bottom = 14.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_shiva_avatar),
                    contentDescription = stringResource(R.string.cd_shiva_avatar),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Shiva AI",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = MidnightNavy,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = ElectricAzure,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "Personal Voice Companion",
                        style = MaterialTheme.typography.bodySmall.copy(color = SlateBlueText)
                    )
                }
            }

            // Search box: "Settings me dhundo"
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SoftSkyTint,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = SlateBlueText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_hint_drawer),
                                style = MaterialTheme.typography.bodyMedium.copy(color = SlateBlueText)
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MidnightNavy),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("drawer_search_input")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val grouped = filtered.groupBy { it.section }
                grouped.forEach { (section, sectionItems) ->
                    Text(
                        text = section,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MutedLabel,
                            letterSpacing = 1.sp
                        ),
                        modifier = Modifier.padding(start = 6.dp, top = 8.dp, bottom = 2.dp)
                    )
                    sectionItems.forEach { item ->
                        val isHomeSelected = item.title == "Home" && currentDestination == ShivaDestination.HOME
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isHomeSelected) ElectricAzure else CardWhiteSolid,
                            border = if (isHomeSelected) null else BorderStroke(1.dp, CardBorderSubtle),
                            shadowElevation = if (isHomeSelected) 4.dp else 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clickable {
                                    onCloseDrawer()
                                    item.onClick()
                                }
                                .testTag("drawer_item_${item.title.lowercase().replace(Regex("[^a-z0-9]+"), "_")}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = if (isHomeSelected) Color.White else ElectricAzure,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = if (isHomeSelected) Color.White else MidnightNavy,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Shiva AI · v1.0 · Built-in Gemini",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MutedLabel,
                    fontSize = 11.sp
                ),
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )
        }
    }
}
