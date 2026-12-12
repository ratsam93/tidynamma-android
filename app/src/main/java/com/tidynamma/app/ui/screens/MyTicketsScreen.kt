package com.tidynamma.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.tidynamma.app.data.model.Ticket
import com.tidynamma.app.data.model.TicketStatus
import com.tidynamma.app.ui.theme.*
import com.tidynamma.app.viewmodel.MyTicketsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MyTicketsScreen(
    onBack: () -> Unit,
    onTicketClick: (Long) -> Unit,
    viewModel: MyTicketsViewModel = hiltViewModel()
) {
    val tickets by viewModel.tickets.collectAsState(initial = emptyList())

    Column(modifier = Modifier.fillMaxSize().background(White)) {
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
            Text("My Tickets", color = White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                "${tickets.size} total",
                color = White.copy(alpha = 0.8f),
                fontSize = 13.sp,
                modifier = Modifier.padding(end = 16.dp)
            )
        }

        if (tickets.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📋", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No tickets yet", fontSize = 18.sp, color = TextSecondary)
                    Text("Report your first debris!", fontSize = 14.sp, color = TextSecondary)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(tickets) { ticket ->
                    TicketCard(ticket = ticket, onTicketClick = onTicketClick)
                }
            }
        }
    }
}

@Composable
private fun TicketCard(ticket: Ticket, onTicketClick: (Long) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTicketClick(ticket.id) },
        colors = CardDefaults.cardColors(containerColor = SurfaceGray),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Photo thumbnail — fall back to emoji if photoPath is blank
            if (ticket.photoPath.isNotBlank()) {
                AsyncImage(
                    model = ticket.photoPath,
                    contentDescription = "Ticket photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(
                            when (ticket.status) {
                                TicketStatus.OPEN        -> RedOpen.copy(alpha = 0.1f)
                                TicketStatus.IN_PROGRESS -> AmberProgress.copy(alpha = 0.1f)
                                TicketStatus.RESOLVED    -> GreenResolved.copy(alpha = 0.1f)
                            },
                            RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(ticket.debrisType.emoji, fontSize = 26.sp)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        ticket.ticketNumber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = GreenPrimary
                    )
                    StatusChip(ticket.status)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "${ticket.debrisType.displayName} · ${ticket.wardName}",
                    fontSize = 13.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(ticket.createdAt)),
                    fontSize = 11.sp,
                    color = TextSecondary
                )
                if (ticket.description.isNotBlank()) {
                    Text(
                        ticket.description,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Open button
            TextButton(
                onClick = { onTicketClick(ticket.id) },
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
            ) {
                Text(
                    "Open →",
                    fontSize = 12.sp,
                    color = GreenPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun StatusChip(status: TicketStatus) {
    val (color, label) = when (status) {
        TicketStatus.OPEN        -> RedOpen to "Open"
        TicketStatus.IN_PROGRESS -> AmberProgress to "In Progress"
        TicketStatus.RESOLVED    -> GreenResolved to "Resolved"
    }
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = color,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
