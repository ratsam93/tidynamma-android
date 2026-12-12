package com.tidynamma.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.tidynamma.app.data.model.Ticket
import com.tidynamma.app.data.model.TicketStatus
import com.tidynamma.app.ui.theme.*
import com.tidynamma.app.viewmodel.TicketDetailViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TicketDetailScreen(
    ticketId: Long,
    onBack: () -> Unit,
    viewModel: TicketDetailViewModel = hiltViewModel()
) {
    val ticket by viewModel.ticket.collectAsState()

    LaunchedEffect(ticketId) {
        viewModel.loadTicket(ticketId)
    }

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
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = White
                )
            }
            Text(
                "Ticket Detail",
                color = White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp
            )
        }

        if (ticket == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = GreenPrimary)
            }
        } else {
            TicketDetailContent(ticket = ticket!!)
        }
    }
}

@Composable
private fun TicketDetailContent(ticket: Ticket) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        // Live status banner
        StatusBanner(ticket.status)

        // Full-size photo
        if (ticket.photoPath.isNotBlank()) {
            AsyncImage(
                model = ticket.photoPath,
                contentDescription = "Ticket photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceGray),
                contentAlignment = Alignment.Center
            ) {
                Text(ticket.debrisType.emoji, fontSize = 64.sp)
            }
        }

        // Sync indicator
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp),
            color = GreenContainer,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                "🔄  Status syncs live from dashboard",
                fontSize = 12.sp,
                color = GreenPrimary,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Spacer(modifier = Modifier.height(4.dp))

            // Ticket number
            DetailRow(label = "Ticket #", value = ticket.ticketNumber)

            HorizontalDivider(color = DividerGray, modifier = Modifier.padding(vertical = 8.dp))

            // Ward
            DetailRow(label = "Ward", value = ticket.wardName)

            HorizontalDivider(color = DividerGray, modifier = Modifier.padding(vertical = 8.dp))

            // GPS coordinates
            DetailRow(
                label = "GPS",
                value = "%.6f, %.6f".format(ticket.latitude, ticket.longitude)
            )

            HorizontalDivider(color = DividerGray, modifier = Modifier.padding(vertical = 8.dp))

            // Debris type
            DetailRow(
                label = "Type",
                value = "${ticket.debrisType.emoji}  ${ticket.debrisType.displayName}"
            )

            HorizontalDivider(color = DividerGray, modifier = Modifier.padding(vertical = 8.dp))

            // Description
            if (ticket.description.isNotBlank()) {
                Text(
                    "Description",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    ticket.description,
                    fontSize = 14.sp,
                    color = TextPrimary,
                    lineHeight = 20.sp
                )
                HorizontalDivider(
                    color = DividerGray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // Vendor
            DetailRow(label = "Vendor", value = ticket.vendorName)
            Spacer(modifier = Modifier.height(4.dp))
            DetailRow(label = "Phone", value = ticket.vendorPhone)

            HorizontalDivider(color = DividerGray, modifier = Modifier.padding(vertical = 8.dp))

            // Status chip
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Status",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.width(90.dp)
                )
                StatusChip(ticket.status)
            }

            HorizontalDivider(color = DividerGray, modifier = Modifier.padding(vertical = 8.dp))

            // Created date
            DetailRow(
                label = "Reported on",
                value = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                    .format(Date(ticket.createdAt))
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun StatusBanner(status: TicketStatus) {
    val (bgColor, label) = when (status) {
        TicketStatus.OPEN        -> RedOpen to "🔴  Open — Awaiting assignment"
        TicketStatus.IN_PROGRESS -> AmberProgress to "🟡  In Progress — Crew dispatched"
        TicketStatus.RESOLVED    -> GreenResolved to "🟢  Resolved — Debris cleared"
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor.copy(alpha = 0.12f))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = bgColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            label,
            fontSize = 12.sp,
            color = TextSecondary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(90.dp)
        )
        Text(
            value,
            fontSize = 14.sp,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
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
