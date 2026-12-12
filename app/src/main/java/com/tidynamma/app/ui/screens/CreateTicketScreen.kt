package com.tidynamma.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.tidynamma.app.data.model.DebrisType
import com.tidynamma.app.ui.theme.*
import com.tidynamma.app.viewmodel.TicketViewModel

@Composable
fun CreateTicketScreen(
    onReviewTicket: () -> Unit,
    onBack: () -> Unit,
    viewModel: TicketViewModel = hiltViewModel()
) {
    val draft by viewModel.draft.collectAsState()
    val locationStatus by viewModel.locationStatus.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GreenPrimary)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = White)
            }
            Text("New Ticket", color = White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Photo thumbnail
            draft.photoUri?.let { uri ->
                AsyncImage(
                    model = uri,
                    contentDescription = "Debris photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            } ?: Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceGray)
                    .border(1.dp, DividerGray, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(40.dp))
                    Text("No photo captured", color = TextSecondary, fontSize = 13.sp)
                }
            }

            // Location
            InfoRow(icon = "📍", label = "Location", value = locationStatus)

            HorizontalDivider(color = DividerGray)

            // Debris type selector
            Text("Debris Type", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextSecondary)
            DebrisType.entries.forEach { type ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { viewModel.updateDebrisType(type) }
                        .background(
                            if (draft.debrisType == type) GreenContainer else White
                        )
                        .border(
                            width = if (draft.debrisType == type) 1.5.dp else 1.dp,
                            color = if (draft.debrisType == type) GreenPrimary else DividerGray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = draft.debrisType == type,
                        onClick = { viewModel.updateDebrisType(type) },
                        colors = RadioButtonDefaults.colors(selectedColor = GreenPrimary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${type.emoji} ${type.displayName}", fontSize = 14.sp)
                }
            }

            HorizontalDivider(color = DividerGray)

            // Description
            Text("Description (optional)", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextSecondary)
            OutlinedTextField(
                value = draft.description,
                onValueChange = { viewModel.updateDescription(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Describe the debris…", color = TextSecondary) },
                minLines = 3,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GreenPrimary,
                    unfocusedBorderColor = DividerGray
                )
            )

            HorizontalDivider(color = DividerGray)

            // Assigned vendor
            draft.vendor?.let { vendor ->
                Text("Assigned Vendor", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextSecondary)
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceGray),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(GreenContainer, RoundedCornerShape(22.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🏢", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(vendor.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Text(vendor.phone, color = TextSecondary, fontSize = 13.sp)
                            Text(vendor.category.displayName, color = GreenPrimary, fontSize = 12.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("⭐", fontSize = 14.sp)
                            Text(vendor.rating.toString(), fontSize = 12.sp, color = TextSecondary)
                        }
                    }
                }
            } ?: Text("Loading vendor…", color = TextSecondary, fontSize = 13.sp)

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onReviewTicket,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                enabled = draft.ward != null && draft.vendor != null
            ) {
                Icon(Icons.Default.Visibility, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Review Ticket", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun InfoRow(icon: String, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 18.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(label, fontSize = 11.sp, color = TextSecondary)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}
