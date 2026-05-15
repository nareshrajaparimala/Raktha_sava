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
import com.raktaseva.data.model.Donor
import com.raktaseva.data.model.User
import com.raktaseva.ui.theme.*
import com.raktaseva.utils.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: User?,
    donor: Donor?,
    onToggleAvailability: () -> Unit,
    onMarkDonated: () -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    var showDonateDialog by remember { mutableStateOf(false) }

    if (showDonateDialog) {
        AlertDialog(
            onDismissRequest = { showDonateDialog = false },
            title = { Text("Mark Donation") },
            text = { Text("Are you sure you donated today? This will start a 90-day cooldown period during which you won't receive blood requests.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDonateDialog = false
                        onMarkDonated()
                    }
                ) {
                    Text("Yes, I Donated", color = Green)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDonateDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.Bold) },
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
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Profile Avatar
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(PrimaryRedLight.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = donor?.bloodGroup ?: user?.name?.firstOrNull()?.uppercase() ?: "?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = PrimaryRed
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(user?.name ?: "", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(user?.email ?: "", fontSize = 14.sp, color = Color.Gray)
            if (user != null) {
                Text(
                    user.role.name,
                    fontSize = 12.sp,
                    color = PrimaryRed,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Donor Info Card
            if (donor != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Donor Information", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        ProfileInfoRow("Blood Group", donor.bloodGroup)
                        ProfileInfoRow("Phone", donor.phone)
                        if (donor.city.isNotBlank()) ProfileInfoRow("City", donor.city)
                        if (donor.gender.isNotBlank()) ProfileInfoRow("Gender", donor.gender)
                        if (donor.age > 0) ProfileInfoRow("Age", "${donor.age} years")
                        if (donor.weight > 0) ProfileInfoRow("Weight", "${donor.weight} kg")
                        ProfileInfoRow("Registered", DateUtils.formatDate(donor.registeredAt))

                        if (donor.lastDonationDate > 0) {
                            ProfileInfoRow("Last Donation", DateUtils.formatDate(donor.lastDonationDate))
                            if (!DateUtils.isEligibleToDonate(donor.lastDonationDate)) {
                                ProfileInfoRow(
                                    "Cooldown",
                                    "${DateUtils.daysUntilEligible(donor.lastDonationDate)} days remaining"
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Availability Toggle
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Available to Donate", fontWeight = FontWeight.Bold)
                            Text(
                                if (donor.isAvailable) "You will receive blood requests"
                                else "You won't receive requests",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                        Switch(
                            checked = donor.isAvailable,
                            onCheckedChange = { onToggleAvailability() },
                            colors = SwitchDefaults.colors(checkedTrackColor = Green)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Mark as Donated
                Button(
                    onClick = { showDonateDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Green),
                    enabled = donor.isAvailable
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("I Donated Today", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Logout
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryRed)
            ) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = Color.Gray)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
