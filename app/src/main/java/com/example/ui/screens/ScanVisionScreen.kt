package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.theme.ElectricAzure
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.SlateBlueText

@Composable
fun ScanVisionScreen(
    attachedImageUri: Uri?,
    onBack: () -> Unit,
    onPickPhoto: () -> Unit,
    onOpenCamera: () -> Unit,
    onAnalyzeWithPrompt: (String) -> Unit,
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
                .widthIn(max = 620.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("scan_back_button")) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button),
                        tint = MidnightNavy
                    )
                }
                Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = ElectricAzure)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Scan & Vision AI",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = MidnightNavy,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = "OCR, QR, Objects, Notes — Gemini Vision se turant samjho",
                        style = MaterialTheme.typography.bodySmall.copy(color = SlateBlueText)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            GlassCard(cornerRadius = 26, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (attachedImageUri != null) {
                        AsyncImage(
                            model = attachedImageUri,
                            contentDescription = "Selected photo to scan",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    } else {
                        Icon(
                            Icons.Rounded.DocumentScanner,
                            contentDescription = null,
                            tint = ElectricAzure,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Photo chuno ya Camera kholo",
                            style = MaterialTheme.typography.titleMedium.copy(color = MidnightNavy)
                        )
                        Text(
                            text = "Zero-permission Android Photo Picker se seedha safe image upload karo.",
                            style = MaterialTheme.typography.bodySmall.copy(color = SlateBlueText)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onPickPhoto,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricAzure),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("scan_pick_photo_button")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Gallery")
                        }
                        OutlinedButton(
                            onClick = onOpenCamera,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("scan_camera_button")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Camera")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Quick Vision Actions",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = MidnightNavy,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )

            val actions = listOf(
                Triple("OCR · Photo ka Text Padho", "Is photo ke andar jo bhi text likha hai use clearly nikal kar do.", Icons.Rounded.DocumentScanner),
                Triple("QR / Barcode Inspect", "Is image me koi QR code, barcode, link ya UPI details hain to safe tareeke se explain karo.", Icons.Rounded.QrCodeScanner),
                Triple("Smart Explain (Object / Study)", "Is photo me kya hai clearly Hinglish me samjhao aur agar koi question ya diagram ho to solve karo.", Icons.Rounded.AutoAwesome)
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                actions.forEach { (title, prompt, icon) ->
                    GlassCard(
                        cornerRadius = 18,
                        onClick = {
                            if (attachedImageUri != null) {
                                onAnalyzeWithPrompt(prompt)
                            } else {
                                onPickPhoto()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, contentDescription = null, tint = ElectricAzure)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleSmall.copy(color = MidnightNavy))
                                Text(
                                    if (attachedImageUri != null) "Tap to run with selected photo" else "Pehle photo select karo",
                                    style = MaterialTheme.typography.bodySmall.copy(color = SlateBlueText)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(110.dp))
        }
    }
}
