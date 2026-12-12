package com.tidynamma.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tidynamma.app.ui.theme.*
import com.tidynamma.app.viewmodel.TicketViewModel

@Composable
fun TicketSubmittedScreen(
    onViewMyTickets: () -> Unit,
    onGoHome: () -> Unit,
    viewModel: TicketViewModel = hiltViewModel()
) {
    val ticket by viewModel.submittedTicket.collectAsState()
    val uploadStatus by viewModel.uploadStatus.collectAsState()

    // Pulse animation for the checkmark
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Animated checkmark
        Box(
            modifier = Modifier
                .size(100.dp)
                .scale(scale)
                .background(GreenContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = GreenPrimary,
                modifier = Modifier.size(64.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Ticket Submitted!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        ticket?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = it.ticketNumber,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = GreenPrimary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceGray),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ticket?.let { t ->
                    InfoLine("📍", t.wardName)
                    InfoLine(t.debrisType.emoji, t.debrisType.displayName)
                    InfoLine("🏢", t.vendorName)
                    InfoLine("📞", t.vendorPhone)
                }
                HorizontalDivider(color = DividerGray, modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    text = "⏰ Expected response: 24 hours",
                    fontSize = 13.sp,
                    color = AmberProgress,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                // Cloud sync status
                uploadStatus?.let { status ->
                    HorizontalDivider(color = DividerGray, modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = status,
                        fontSize = 12.sp,
                        color = if (status.startsWith("✅")) GreenPrimary else TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                viewModel.resetDraft()
                onViewMyTickets()
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
        ) {
            Icon(Icons.Default.Assignment, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("View My Tickets", fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                viewModel.resetDraft()
                onGoHome()
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = GreenPrimary)
        ) {
            Icon(Icons.Default.Home, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Go Home")
        }
    }
}

@Composable
private fun InfoLine(emoji: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(emoji, fontSize = 15.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, fontSize = 14.sp, color = TextPrimary)
    }
}
