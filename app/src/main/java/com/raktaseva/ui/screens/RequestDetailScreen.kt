package com.raktaseva.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raktaseva.data.model.*
import com.raktaseva.ui.theme.*
import com.raktaseva.utils.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestDetailScreen(
    request: BloodRequest?,
    responses: List<DonorResponse>,
    currentDonor: Donor?,
    currentUser: User? = null,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onCancel: () -> Unit = {},
    onBack: () -> Unit
) {
    if (request == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PrimaryRed)
        }
        return
    }

    val urgencyColor = when (request.urgency) {
        UrgencyLevel.CRITICAL -> Color(0xFFD32F2F)
        UrgencyLevel.URGENT -> Orange
        UrgencyLevel.NORMAL -> Green
    }

    // Check if current donor already responded
    val alreadyResponded = currentDonor != null && responses.any { it.donorId == currentDonor.id }
    // Check if this is the request owner (donor or hospital user)
    val isOwnRequest = when {
        currentDonor != null && request.requestedBy == currentDonor.userId -> true
        currentUser != null && request.requestedBy == currentUser.id -> true
        else -> false
    }

    var showCancelDialog by remember { mutableStateOf(false) }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Cancel Request") },
            text = { Text("Are you sure you want to cancel this blood request?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                        onCancel()
                    }
                ) {
                    Text("Yes, Cancel", color = PrimaryRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("No")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Request Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LightGray)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(urgencyColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                request.bloodGroup,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = urgencyColor
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = urgencyColor.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = request.urgency.name,
                                    color = urgencyColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            if (request.status != RequestStatus.ACTIVE) {
                                Spacer(modifier = Modifier.height(4.dp))
                                val statusColor = when (request.status) {
                                    RequestStatus.FULFILLED -> Color(0xFF2196F3)
                                    RequestStatus.EXPIRED -> Color.Gray
                                    RequestStatus.CANCELLED -> Orange
                                    else -> Green
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = statusColor.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = request.status.name,
                                        color = statusColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        "${request.bloodGroup} Blood Needed - ${request.unitsNeeded} Unit(s)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    DetailRow(Icons.Default.Person, "Patient", request.patientName)
                    DetailRow(Icons.Default.LocalHospital, "Hospital", request.hospitalName)
                    DetailRow(
                        Icons.Default.Phone,
                        "Contact",
                        if (isOwnRequest || alreadyResponded) request.contactPhone else "Hidden until accepted"
                    )
                    DetailRow(Icons.Default.AccessTime, "Posted", DateUtils.formatTimeAgo(request.createdAt))

                    if (request.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Notes:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(request.notes, fontSize = 13.sp, color = Color.Gray)
                    }
                }
            }

            // Action Buttons (only for donors who haven't responded, it's not their own request, and request is active)
            if (currentDonor != null && !alreadyResponded && !isOwnRequest && request.status == RequestStatus.ACTIVE) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Can you help?", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Your phone number will be shared with the requester only if you accept.",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDecline,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Decline")
                            }
                            Button(
                                onClick = onAccept,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
                            ) {
                                Text("Accept")
                            }
                        }
                    }
                }
            }

            if (alreadyResponded) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Green.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Green)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("You have already responded to this request", color = Green)
                    }
                }
            }

            // Cancel button for own active requests
            if (isOwnRequest && request.status == RequestStatus.ACTIVE) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { showCancelDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryRed)
                ) {
                    Icon(Icons.Default.Cancel, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cancel Request", fontWeight = FontWeight.Bold)
                }
            }

            // Responses Section (visible to request owner)
            if (isOwnRequest && responses.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Responses (${responses.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                responses.forEach { response ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (response.status == ResponseStatus.ACCEPTED)
                                            Green.copy(alpha = 0.15f)
                                        else Orange.copy(alpha = 0.15f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    response.donorBloodGroup,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (response.status == ResponseStatus.ACCEPTED) Green else Orange
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(response.donorName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (response.status == ResponseStatus.ACCEPTED && response.donorPhone.isNotBlank()) {
                                    Text("Phone: ${response.donorPhone}", fontSize = 12.sp, color = Green)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (response.status == ResponseStatus.ACCEPTED)
                                    Green.copy(alpha = 0.15f) else Orange.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    response.status.name,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (response.status == ResponseStatus.ACCEPTED) Green else Orange,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DetailRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("$label: ", fontSize = 13.sp, color = Color.Gray)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
