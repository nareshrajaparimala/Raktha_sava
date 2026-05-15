package com.raktaseva.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.raktaseva.data.model.BloodRequest
import com.raktaseva.data.model.Donor
import com.raktaseva.data.model.UrgencyLevel
import com.raktaseva.ui.theme.*
import com.raktaseva.utils.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    donor: Donor?,
    activeRequests: List<BloodRequest>,
    isHospital: Boolean = false,
    onPostRequest: () -> Unit,
    onRequestClick: (String) -> Unit,
    onMyRequests: () -> Unit,
    onProfile: () -> Unit,
    onLogout: () -> Unit,
    onRefresh: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Rakta Seva Connect", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        if (donor != null) {
                            Text(
                                "Hi, ${donor.name} | ${donor.bloodGroup}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        } else if (isHospital) {
                            Text(
                                "Hospital Dashboard",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    if (!isHospital) {
                        IconButton(onClick = onProfile) {
                            Icon(Icons.Default.Person, contentDescription = "Profile")
                        }
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onPostRequest,
                containerColor = PrimaryRed,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Request Blood")
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Home") },
                    selected = true,
                    onClick = { }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = null) },
                    label = { Text("My Requests") },
                    selected = false,
                    onClick = onMyRequests
                )
                if (!isHospital) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = null) },
                        label = { Text("Profile") },
                        selected = false,
                        onClick = onProfile
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LightGray)
        ) {
            // Donor Status Card (only for donors)
            if (donor != null) {
                DonorStatusCard(donor)
            }

            // Active Requests Header
            Text(
                text = "Active Emergency Requests",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = PrimaryRed,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )

            if (activeRequests.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Green,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No active requests nearby", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(activeRequests, key = { it.requestId }) { request ->
                        EmergencyRequestCard(
                            request = request,
                            onClick = { onRequestClick(request.requestId) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun DonorStatusCard(donor: Donor) {
    val isInCooldown = !donor.isAvailable && donor.lastDonationDate > 0 &&
            !DateUtils.isEligibleToDonate(donor.lastDonationDate)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Blood group badge
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(PrimaryRedLight.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = donor.bloodGroup,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = PrimaryRed
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(donor.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    donor.isAvailable -> Green
                                    isInCooldown -> Orange
                                    else -> Color.Gray
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            donor.isAvailable -> "Available to donate"
                            isInCooldown -> "Cooldown: ${DateUtils.daysUntilEligible(donor.lastDonationDate)} days left"
                            else -> "Currently unavailable"
                        },
                        fontSize = 13.sp,
                        color = when {
                            donor.isAvailable -> Green
                            isInCooldown -> Orange
                            else -> Color.Gray
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyRequestCard(
    request: BloodRequest,
    onClick: () -> Unit
) {
    val urgencyColor = when (request.urgency) {
        UrgencyLevel.CRITICAL -> Color(0xFFD32F2F)
        UrgencyLevel.URGENT -> Orange
        UrgencyLevel.NORMAL -> Green
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Blood group needed
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(urgencyColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            request.bloodGroup,
                            fontWeight = FontWeight.Bold,
                            color = urgencyColor,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            "${request.bloodGroup} Blood Needed",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            "${request.unitsNeeded} unit(s)",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Urgency badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = urgencyColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = request.urgency.name,
                        color = urgencyColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Hospital info
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocalHospital, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(request.hospitalName, fontSize = 13.sp, color = DarkGray)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Patient: ${request.patientName}", fontSize = 13.sp, color = DarkGray)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(DateUtils.formatTimeAgo(request.createdAt), fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}
