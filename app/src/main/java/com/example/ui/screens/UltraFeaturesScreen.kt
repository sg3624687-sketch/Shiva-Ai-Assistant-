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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.FeatureStatus
import com.example.data.model.UltraFeature
import com.example.data.model.UltraFeaturesCatalog
import com.example.ui.components.FeatureStatusBadge
import com.example.ui.components.GlassCard
import com.example.ui.theme.CardBorderSky
import com.example.ui.theme.CardWhiteSolid
import com.example.ui.theme.ElectricAzure
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.SlateBlueText
import com.example.ui.theme.SoftSkyTint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UltraFeaturesScreen(
    onBack: () -> Unit,
    onTryFeature: (UltraFeature) -> Unit,
    onOpenDoctor: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf<FeatureStatus?>(null) }
    var activeFeature by remember { mutableStateOf<UltraFeature?>(null) }

    val allFeatures = remember { UltraFeaturesCatalog.allFeatures }

    val groupedFiltered by remember {
        derivedStateOf {
            allFeatures.filter { feature ->
                val matchesStatus = selectedFilter == null || feature.status == selectedFilter
                val q = searchQuery.trim()
                val matchesQuery = q.isEmpty() ||
                    feature.title.contains(q, ignoreCase = true) ||
                    feature.subtitle.contains(q, ignoreCase = true) ||
                    feature.category.contains(q, ignoreCase = true) ||
                    feature.sampleCommand.contains(q, ignoreCase = true)
                matchesStatus && matchesQuery
            }.groupBy { it.category }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Header matching screenshots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("ultra_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button),
                        tint = MidnightNavy
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.RocketLaunch,
                    contentDescription = null,
                    tint = ElectricAzure,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Shiva Ultra Features",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = MidnightNavy,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }

            Text(
                text = "Kul ${UltraFeaturesCatalog.totalCount} Features — CHALU ${UltraFeaturesCatalog.chaluCount} · NAYA ${UltraFeaturesCatalog.nayaCount} · APP + AI ${UltraFeaturesCatalog.appAiCount}",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MidnightNavy.copy(alpha = 0.78f),
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.padding(start = 8.dp, bottom = 10.dp)
            )

            // Search box with underline matching screenshots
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
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = ElectricAzure, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_hint_features),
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
                                .testTag("ultra_search_input")
                        )
                    }
                }
            }
            HorizontalDivider(
                thickness = 1.5.dp,
                color = ElectricAzure.copy(alpha = 0.65f),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )

            // Status filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChipPill("ALL (${UltraFeaturesCatalog.totalCount})", selectedFilter == null) { selectedFilter = null }
                FilterChipPill("CHALU (${UltraFeaturesCatalog.chaluCount})", selectedFilter == FeatureStatus.CHALU) {
                    selectedFilter = FeatureStatus.CHALU
                }
                FilterChipPill("NAYA (${UltraFeaturesCatalog.nayaCount})", selectedFilter == FeatureStatus.NAYA) {
                    selectedFilter = FeatureStatus.NAYA
                }
                FilterChipPill("APP + AI (${UltraFeaturesCatalog.appAiCount})", selectedFilter == FeatureStatus.APP_AI) {
                    selectedFilter = FeatureStatus.APP_AI
                }
            }

            // Features list grouped by category
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                contentPadding = PaddingValues(bottom = 110.dp, top = 4.dp)
            ) {
                if (groupedFiltered.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Koi feature nahi mila",
                                style = MaterialTheme.typography.titleMedium.copy(color = MidnightNavy)
                            )
                            Text(
                                text = "Search ya filter clear karke dobara dekho.",
                                style = MaterialTheme.typography.bodySmall.copy(color = SlateBlueText)
                            )
                        }
                    }
                }

                groupedFiltered.forEach { (category, list) ->
                    item(key = "cat_$category") {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = ElectricAzure,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            modifier = Modifier.padding(top = 10.dp, bottom = 2.dp, start = 4.dp)
                        )
                    }

                    items(list, key = { it.id }) { feature ->
                        GlassCard(
                            cornerRadius = 18,
                            onClick = { activeFeature = feature },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("feature_card_${feature.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = feature.emoji,
                                    fontSize = 20.sp,
                                    modifier = Modifier.padding(end = 10.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = feature.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = MidnightNavy,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = feature.subtitle,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = SlateBlueText
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                FeatureStatusBadge(status = feature.status)
                            }
                        }
                    }
                }
            }
        }
    }

    // Interactive Feature Detail & Try Now bottom sheet
    activeFeature?.let { feature ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeFeature = null },
            sheetState = sheetState,
            containerColor = CardWhiteSolid
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(feature.emoji, fontSize = 30.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = feature.title,
                            style = MaterialTheme.typography.titleLarge.copy(color = MidnightNavy)
                        )
                        Text(
                            text = feature.category,
                            style = MaterialTheme.typography.bodySmall.copy(color = ElectricAzure)
                        )
                    }
                    FeatureStatusBadge(status = feature.status)
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = feature.subtitle,
                    style = MaterialTheme.typography.bodyLarge.copy(color = MidnightNavy)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SoftSkyTint)
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "Try Command:",
                            style = MaterialTheme.typography.labelSmall.copy(color = ElectricAzure)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "\"${feature.sampleCommand}\"",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MidnightNavy,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                if (!feature.permissionNote.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = SlateBlueText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Needs: ${feature.permissionNote}",
                            style = MaterialTheme.typography.bodySmall.copy(color = SlateBlueText)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!feature.permissionNote.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SoftSkyTint,
                            modifier = Modifier
                                .height(48.dp)
                                .weight(1f)
                                .clickable {
                                    activeFeature = null
                                    onOpenDoctor()
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    "Feature Doctor",
                                    style = MaterialTheme.typography.labelLarge.copy(color = ElectricAzure)
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            val selected = feature
                            activeFeature = null
                            onTryFeature(selected)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricAzure),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .weight(1f)
                            .testTag("try_feature_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Try Now")
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) ElectricAzure else CardWhiteSolid,
        border = if (selected) null else BorderStroke(1.dp, CardBorderSky),
        modifier = Modifier
            .height(48.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (selected) Color.White else MidnightNavy,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
