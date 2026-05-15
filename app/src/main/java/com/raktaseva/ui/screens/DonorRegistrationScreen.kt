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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raktaseva.data.model.Donor
import com.raktaseva.ui.theme.PrimaryRed
import com.raktaseva.utils.LocationHelper
import com.raktaseva.utils.Validators
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorRegistrationScreen(
    userId: String,
    userName: String,
    onRegisterDonor: (Donor) -> Unit,
    isLoading: Boolean = false,
    error: String? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var phone by remember { mutableStateOf("") }
    var selectedBloodGroup by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("") }
    var bloodGroupExpanded by remember { mutableStateOf(false) }
    var genderExpanded by remember { mutableStateOf(false) }

    var phoneError by remember { mutableStateOf<String?>(null) }
    var bloodGroupError by remember { mutableStateOf<String?>(null) }
    var cityError by remember { mutableStateOf<String?>(null) }
    var ageError by remember { mutableStateOf<String?>(null) }
    var weightError by remember { mutableStateOf<String?>(null) }
    var genderError by remember { mutableStateOf<String?>(null) }

    var latitude by remember { mutableStateOf(LocationHelper.DEFAULT_LATITUDE) }
    var longitude by remember { mutableStateOf(LocationHelper.DEFAULT_LONGITUDE) }
    var locationFetched by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            scope.launch {
                val location = LocationHelper.getCurrentLocation(context)
                if (location != null) {
                    latitude = location.latitude
                    longitude = location.longitude
                    locationFetched = true
                }
            }
        }
    }

    // Request location on first load
    LaunchedEffect(Unit) {
        if (LocationHelper.hasLocationPermission(context)) {
            val location = LocationHelper.getCurrentLocation(context)
            if (location != null) {
                latitude = location.latitude
                longitude = location.longitude
                locationFetched = true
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Donor Profile Setup",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryRed
        )
        Text(
            text = "Complete your donor profile to start saving lives",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Phone
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it; phoneError = null },
            label = { Text("Phone Number") },
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
            isError = phoneError != null,
            supportingText = phoneError?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Blood Group Dropdown
        ExposedDropdownMenuBox(
            expanded = bloodGroupExpanded,
            onExpandedChange = { bloodGroupExpanded = !bloodGroupExpanded }
        ) {
            OutlinedTextField(
                value = selectedBloodGroup,
                onValueChange = {},
                readOnly = true,
                label = { Text("Blood Group") },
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
                            selectedBloodGroup = group
                            bloodGroupExpanded = false
                            bloodGroupError = null
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Gender Dropdown
        ExposedDropdownMenuBox(
            expanded = genderExpanded,
            onExpandedChange = { genderExpanded = !genderExpanded }
        ) {
            OutlinedTextField(
                value = selectedGender,
                onValueChange = {},
                readOnly = true,
                label = { Text("Gender") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                isError = genderError != null,
                supportingText = genderError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                shape = RoundedCornerShape(12.dp)
            )
            ExposedDropdownMenu(
                expanded = genderExpanded,
                onDismissRequest = { genderExpanded = false }
            ) {
                listOf("Male", "Female", "Other").forEach { g ->
                    DropdownMenuItem(
                        text = { Text(g) },
                        onClick = {
                            selectedGender = g
                            genderExpanded = false
                            genderError = null
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Age and Weight row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = age,
                onValueChange = { age = it; ageError = null },
                label = { Text("Age") },
                isError = ageError != null,
                supportingText = ageError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it; weightError = null },
                label = { Text("Weight (kg)") },
                isError = weightError != null,
                supportingText = weightError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // City
        OutlinedTextField(
            value = city,
            onValueChange = { city = it; cityError = null },
            label = { Text("City") },
            leadingIcon = { Icon(Icons.Default.LocationCity, contentDescription = null) },
            isError = cityError != null,
            supportingText = cityError?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Location status
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Icon(
                Icons.Default.LocationOn,
                contentDescription = null,
                tint = if (locationFetched) Color(0xFF4CAF50) else Color.Gray,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (locationFetched) "Location detected" else "Using default location (Bangalore)",
                fontSize = 12.sp,
                color = if (locationFetched) Color(0xFF4CAF50) else Color.Gray
            )
        }

        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                // Validate all fields
                phoneError = if (!Validators.isValidPhone(phone)) "Enter valid 10-digit phone" else null
                bloodGroupError = if (selectedBloodGroup.isEmpty()) "Select blood group" else null
                cityError = if (city.trim().length < 2) "Enter a valid city" else null
                genderError = if (selectedGender.isEmpty()) "Select gender" else null

                val ageInt = age.toIntOrNull()
                ageError = when {
                    ageInt == null -> "Enter valid age"
                    ageInt < 18 -> "Must be 18+"
                    ageInt > 65 -> "Must be under 65"
                    else -> null
                }

                val weightDouble = weight.toDoubleOrNull()
                weightError = when {
                    weightDouble == null -> "Enter valid weight"
                    weightDouble < 45 -> "Must be 45+ kg"
                    weightDouble > 200 -> "Invalid weight"
                    else -> null
                }

                if (phoneError == null && bloodGroupError == null && cityError == null &&
                    genderError == null && ageError == null && weightError == null
                ) {
                    val donor = Donor(
                        id = "",
                        userId = userId,
                        name = userName,
                        bloodGroup = selectedBloodGroup,
                        phone = phone,
                        city = city.trim(),
                        age = ageInt!!,
                        weight = weightDouble!!,
                        gender = selectedGender,
                        latitude = latitude,
                        longitude = longitude
                    )
                    onRegisterDonor(donor)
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
                Text("Complete Registration", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
