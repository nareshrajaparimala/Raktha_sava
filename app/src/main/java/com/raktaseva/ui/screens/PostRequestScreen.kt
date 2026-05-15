package com.raktaseva.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raktaseva.data.model.BloodRequest
import com.raktaseva.data.model.UrgencyLevel
import com.raktaseva.ui.theme.PrimaryRed
import com.raktaseva.utils.LocationHelper
import com.raktaseva.utils.Validators
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostRequestScreen(
    userId: String,
    onPost: (BloodRequest) -> Unit,
    onBack: () -> Unit,
    isLoading: Boolean = false,
    error: String? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var patientName by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }
    var unitsNeeded by remember { mutableStateOf("1") }
    var hospitalName by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var urgency by remember { mutableStateOf(UrgencyLevel.URGENT) }
    var bloodGroupExpanded by remember { mutableStateOf(false) }

    var patientNameError by remember { mutableStateOf<String?>(null) }
    var bloodGroupError by remember { mutableStateOf<String?>(null) }
    var unitsError by remember { mutableStateOf<String?>(null) }
    var hospitalNameError by remember { mutableStateOf<String?>(null) }
    var contactPhoneError by remember { mutableStateOf<String?>(null) }

    var hospitalLat by remember { mutableStateOf(LocationHelper.DEFAULT_LATITUDE) }
    var hospitalLng by remember { mutableStateOf(LocationHelper.DEFAULT_LONGITUDE) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            scope.launch {
                val location = LocationHelper.getCurrentLocation(context)
                if (location != null) {
                    hospitalLat = location.latitude
                    hospitalLng = location.longitude
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (LocationHelper.hasLocationPermission(context)) {
            val location = LocationHelper.getCurrentLocation(context)
            if (location != null) {
                hospitalLat = location.latitude
                hospitalLng = location.longitude
            }
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Post Blood Request", fontWeight = FontWeight.Bold) },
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
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Urgency Selection
            Text("Urgency Level", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UrgencyLevel.entries.forEach { level ->
                    val color = when (level) {
                        UrgencyLevel.CRITICAL -> Color(0xFFD32F2F)
                        UrgencyLevel.URGENT -> Color(0xFFFF9800)
                        UrgencyLevel.NORMAL -> Color(0xFF4CAF50)
                    }
                    FilterChip(
                        onClick = { urgency = level },
                        label = { Text(level.name, fontSize = 12.sp) },
                        selected = urgency == level,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = color.copy(alpha = 0.2f),
                            selectedLabelColor = color
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Patient Name
            OutlinedTextField(
                value = patientName,
                onValueChange = { patientName = it; patientNameError = null },
                label = { Text("Patient Name") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                isError = patientNameError != null,
                supportingText = patientNameError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Blood Group
            ExposedDropdownMenuBox(
                expanded = bloodGroupExpanded,
                onExpandedChange = { bloodGroupExpanded = !bloodGroupExpanded }
            ) {
                OutlinedTextField(
                    value = bloodGroup,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Blood Group Needed") },
                    leadingIcon = { Icon(Icons.Default.Bloodtype, contentDescription = null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bloodGroupExpanded) },
                    isError = bloodGroupError != null,
                    supportingText = bloodGroupError?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = bloodGroupExpanded,
                    onDismissRequest = { bloodGroupExpanded = false }
                ) {
                    Validators.BLOOD_GROUPS.forEach { group ->
                        DropdownMenuItem(
                            text = { Text(group) },
                            onClick = {
                                bloodGroup = group
                                bloodGroupExpanded = false
                                bloodGroupError = null
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Units
            OutlinedTextField(
                value = unitsNeeded,
                onValueChange = { unitsNeeded = it; unitsError = null },
                label = { Text("Units Needed") },
                isError = unitsError != null,
                supportingText = unitsError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Hospital Name
            OutlinedTextField(
                value = hospitalName,
                onValueChange = { hospitalName = it; hospitalNameError = null },
                label = { Text("Hospital Name") },
                leadingIcon = { Icon(Icons.Default.LocalHospital, contentDescription = null) },
                isError = hospitalNameError != null,
                supportingText = hospitalNameError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Contact Phone
            OutlinedTextField(
                value = contactPhone,
                onValueChange = { contactPhone = it; contactPhoneError = null },
                label = { Text("Contact Phone") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                isError = contactPhoneError != null,
                supportingText = contactPhoneError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Notes
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Additional Notes (optional)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            if (error != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = error, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    // Validate all fields
                    patientNameError = if (patientName.trim().length < 2) "Enter patient name" else null
                    bloodGroupError = if (bloodGroup.isEmpty()) "Select blood group" else null
                    hospitalNameError = if (hospitalName.trim().length < 2) "Enter hospital name" else null
                    contactPhoneError = if (!Validators.isValidPhone(contactPhone)) "Enter valid 10-digit phone" else null

                    val units = unitsNeeded.toIntOrNull()
                    unitsError = when {
                        units == null -> "Enter valid number"
                        units < 1 -> "Minimum 1 unit"
                        units > 10 -> "Maximum 10 units"
                        else -> null
                    }

                    if (patientNameError == null && bloodGroupError == null && hospitalNameError == null &&
                        contactPhoneError == null && unitsError == null
                    ) {
                        val request = BloodRequest(
                            requestId = "",
                            requestedBy = userId,
                            patientName = patientName.trim(),
                            bloodGroup = bloodGroup,
                            unitsNeeded = units!!,
                            hospitalName = hospitalName.trim(),
                            hospitalLatitude = hospitalLat,
                            hospitalLongitude = hospitalLng,
                            urgency = urgency,
                            contactPhone = contactPhone,
                            notes = notes.trim()
                        )
                        onPost(request)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Post Emergency Request", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
