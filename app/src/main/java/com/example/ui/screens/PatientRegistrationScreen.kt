package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Transgender
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.components.HealthConnectStackTopBar
import com.example.ui.theme.OnPrimary
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.Outline
import com.example.ui.theme.OutlineVariant
import com.example.ui.theme.Primary
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.Secondary
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.Surface
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerHighest
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.Tertiary
import com.example.ui.theme.TertiaryContainer

@Composable
fun PatientRegistrationScreen(
    onNavigateBack: () -> Unit,
    onCompleteRegistration: (
        fullName: String,
        mobileNumber: String,
        dob: String,
        gender: String,
        bloodGroup: String,
        emergencyPhone: String,
        emergencyRelation: String,
        abhaLinked: Boolean,
        abhaNumber: String
    ) -> Unit,
    onShowToast: (String) -> Unit
) {
    var fullName by remember { mutableStateOf("Prerna Sharma") }
    var mobileNumber by remember { mutableStateOf("9876543210") }
    var mobileVerified by remember { mutableStateOf(false) }
    var dob by remember { mutableStateOf("14 / 05 / 1992") }
    var selectedGender by remember { mutableStateOf("Female") }
    var bloodGroup by remember { mutableStateOf("O+ (O RhD positive)") }
    var bloodDropdownOpen by remember { mutableStateOf(false) }
    var emergencyPhone by remember { mutableStateOf("+91 98450 11223") }
    var emergencyRelation by remember { mutableStateOf("Spouse") }
    var relationDropdownOpen by remember { mutableStateOf(false) }
    var abhaEnabled by remember { mutableStateOf(false) }
    var showAbhaTooltip by remember { mutableStateOf(false) }
    var abhaNumber by remember { mutableStateOf("91-4521-8890-1204") }
    var consentChecked by remember { mutableStateOf(true) }

    val bloodGroups = listOf(
        "A+ (A RhD positive)", "A- (A RhD negative)",
        "B+ (B RhD positive)", "B- (B RhD negative)",
        "O+ (O RhD positive)", "O- (O RhD negative)",
        "AB+ (AB RhD positive)", "AB- (AB RhD negative)"
    )
    val relations = listOf("Parent", "Spouse", "Sibling", "Child", "Legal Guardian", "Other")

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = SurfaceContainerLowest,
        unfocusedContainerColor = SurfaceContainerLowest,
        focusedBorderColor = Color.Transparent,
        unfocusedBorderColor = Color.Transparent,
        focusedTextColor = OnSurface,
        unfocusedTextColor = OnSurface
    )

    Scaffold(
        containerColor = Surface,
        topBar = {
            HealthConnectStackTopBar(onBackClick = onNavigateBack)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Progress Header
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Create Patient Profile",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Primary,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SecondaryContainer.copy(alpha = 0.45f)
                        ) {
                            Text(
                                text = "STEP 1 OF 3",
                                style = MaterialTheme.typography.labelSmall,
                                color = Secondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Basic Details & Identity",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(SurfaceContainerHigh)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.34f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Secondary)
                        )
                    }
                }

                // Full Legal Name
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Full Legal Name *",
                            style = MaterialTheme.typography.labelMedium,
                            color = OnSurfaceVariant
                        )
                        Text(
                            text = "As per Govt. ID",
                            style = MaterialTheme.typography.labelSmall,
                            color = Outline
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceContainerLowest,
                        shadowElevation = 1.dp
                    ) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            placeholder = { Text("e.g. Prerna Sharma", color = OutlineVariant) },
                            leadingIcon = {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = OnSurfaceVariant)
                            },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_name_input")
                        )
                    }
                }

                // Mobile Number with SMS Instant Verify
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mobile Number *",
                            style = MaterialTheme.typography.labelMedium,
                            color = OnSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SurfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = Secondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (mobileVerified) "Verified" else "SMS Instant Verify",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Secondary
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceContainerLowest,
                        shadowElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "+91",
                                style = MaterialTheme.typography.labelLarge,
                                color = Primary,
                                fontWeight = FontWeight.Bold
                            )
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 10.dp)
                                    .width(1.dp)
                                    .height(22.dp)
                                    .background(OutlineVariant.copy(alpha = 0.6f))
                            )
                            OutlinedTextField(
                                value = mobileNumber,
                                onValueChange = { mobileNumber = it.filter { c -> c.isDigit() }.take(10) },
                                placeholder = { Text("98765 43210", color = OutlineVariant) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = fieldColors,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reg_mobile_input")
                            )
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        mobileVerified = true
                                        onShowToast("Mobile +91 $mobileNumber verified!")
                                    }
                                    .testTag("reg_verify_mobile_btn"),
                                color = Secondary.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (mobileVerified) "Done" else "Verify",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Secondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // Date of Birth
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Date of Birth *",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceContainerLowest,
                        shadowElevation = 1.dp
                    ) {
                        OutlinedTextField(
                            value = dob,
                            onValueChange = { dob = it },
                            placeholder = { Text("DD / MM / YYYY", color = OutlineVariant) },
                            leadingIcon = {
                                Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = OnSurfaceVariant)
                            },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Gender Selector Chips
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Gender *",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val genders = listOf(
                            "Female" to Icons.Filled.Female,
                            "Male" to Icons.Filled.Male,
                            "Other" to Icons.Filled.Transgender
                        )
                        genders.forEach { (label, icon) ->
                            val selected = selectedGender == label
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedGender = label }
                                    .testTag("gender_chip_$label"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) PrimaryContainer else SurfaceContainerLowest,
                                shadowElevation = 1.dp
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) OnPrimary else OnSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) OnPrimary else OnSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Blood Group Dropdown
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Blood Group", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
                        Text("Optional", style = MaterialTheme.typography.labelSmall, color = Outline)
                    }
                    Box {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { bloodDropdownOpen = true },
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceContainerLowest,
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bloodtype,
                                    contentDescription = null,
                                    tint = TertiaryContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = bloodGroup.ifBlank { "Select blood type" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Filled.KeyboardArrowDown,
                                    contentDescription = "Select blood group",
                                    tint = OnSurfaceVariant
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = bloodDropdownOpen,
                            onDismissRequest = { bloodDropdownOpen = false }
                        ) {
                            bloodGroups.forEach { bg ->
                                DropdownMenuItem(
                                    text = { Text(bg) },
                                    onClick = {
                                        bloodGroup = bg
                                        bloodDropdownOpen = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Emergency Contact Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceContainerLowest,
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(34.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = TertiaryContainer.copy(alpha = 0.14f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Emergency,
                                        contentDescription = null,
                                        tint = TertiaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Emergency Contact",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Designate a family member or guardian",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceContainerLow
                        ) {
                            OutlinedTextField(
                                value = emergencyPhone,
                                onValueChange = { emergencyPhone = it },
                                placeholder = { Text("Emergency Contact Phone", color = Outline) },
                                leadingIcon = {
                                    Icon(Icons.Filled.Call, contentDescription = null, tint = OnSurfaceVariant)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = fieldColors.copy(
                                    focusedContainerColor = SurfaceContainerLow,
                                    unfocusedContainerColor = SurfaceContainerLow
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Box {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { relationDropdownOpen = true },
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceContainerLow
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Group,
                                        contentDescription = null,
                                        tint = OnSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = emergencyRelation.ifBlank { "Relationship to Patient" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OnSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = OnSurfaceVariant
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = relationDropdownOpen,
                                onDismissRequest = { relationDropdownOpen = false }
                            ) {
                                relations.forEach { rel ->
                                    DropdownMenuItem(
                                        text = { Text(rel) },
                                        onClick = {
                                            emergencyRelation = rel
                                            relationDropdownOpen = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Link ABHA Toggle Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceContainerLowest,
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    modifier = Modifier.size(36.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = SecondaryContainer.copy(alpha = 0.45f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Badge,
                                            contentDescription = null,
                                            tint = Secondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Link Ayushman Bharat (ABHA)",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(
                                            onClick = { showAbhaTooltip = !showAbhaTooltip },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Info,
                                                contentDescription = "About ABHA ID",
                                                tint = Outline,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Instant records synchronization via ABDM",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = abhaEnabled,
                                onCheckedChange = { abhaEnabled = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Secondary,
                                    uncheckedTrackColor = SurfaceContainerHighest
                                )
                            )
                        }

                        AnimatedVisibility(visible = showAbhaTooltip) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lightbulb,
                                        contentDescription = null,
                                        tint = Secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "ABHA (Ayushman Bharat Health Account) is a 14-digit identifier that links digital lab tests, medical history, and prescriptions safely across all verified hospitals in India.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = abhaEnabled) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceContainerLow
                            ) {
                                OutlinedTextField(
                                    value = abhaNumber,
                                    onValueChange = { abhaNumber = it.take(17) },
                                    placeholder = { Text("XX-XXXX-XXXX-XXXX", color = Outline) },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Numbers, contentDescription = null, tint = OnSurfaceVariant)
                                    },
                                    singleLine = true,
                                    colors = fieldColors.copy(
                                        focusedContainerColor = SurfaceContainerLow,
                                        unfocusedContainerColor = SurfaceContainerLow
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Consent Checkbox
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { consentChecked = !consentChecked }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier.size(22.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = if (consentChecked) PrimaryContainer else SurfaceContainerLowest,
                            shadowElevation = 1.dp
                        ) {
                            if (consentChecked) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Consent accepted",
                                        tint = OnPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = "I agree to HealthConnect Medical Privacy Policy & ABDM consent terms for encrypted health record access.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant,
                        modifier = Modifier.padding(top = 10.dp, end = 8.dp)
                    )
                }

                // Primary CTA
                Button(
                    onClick = {
                        when {
                            fullName.isBlank() -> onShowToast("Please enter your full legal name")
                            mobileNumber.length < 10 -> onShowToast("Please enter a valid 10-digit mobile number")
                            !consentChecked -> onShowToast("Please accept the ABDM consent terms")
                            else -> onCompleteRegistration(
                                fullName,
                                mobileNumber,
                                dob,
                                selectedGender,
                                bloodGroup,
                                emergencyPhone,
                                emergencyRelation,
                                abhaEnabled,
                                abhaNumber
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("reg_continue_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryContainer)
                ) {
                    Text(
                        text = "Continue to Medical History",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Sign In Alternative Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Already have an account?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant
                    )
                    TextButton(onClick = onNavigateBack) {
                        Text(
                            text = "Sign In",
                            style = MaterialTheme.typography.labelLarge,
                            color = Secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
