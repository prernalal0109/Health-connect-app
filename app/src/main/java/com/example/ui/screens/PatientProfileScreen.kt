package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContactEmergency
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.PatientProfileEntity
import com.example.ui.components.dialPhoneNumber
import com.example.ui.theme.Error
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnPrimary
import com.example.ui.theme.OnPrimaryContainer
import com.example.ui.theme.OnSecondary
import com.example.ui.theme.OnSecondaryFixed
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.Outline
import com.example.ui.theme.Primary
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.Secondary
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryFixed
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceVariant
import com.example.ui.theme.TertiaryContainer

@Composable
fun PatientProfileScreen(
    profile: PatientProfileEntity,
    biometricLockEnabled: Boolean,
    onToggleBiometricLock: (Boolean) -> Unit,
    onUpdateProfileDetails: (
        fullName: String,
        bloodGroup: String,
        emergencyPhone: String,
        emergencyRelation: String
    ) -> Unit,
    onSignOut: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var showEditDialog by remember { mutableStateOf(false) }
    var showCarePassDialog by remember { mutableStateOf(false) }
    var infoDialogTitle by remember { mutableStateOf<String?>(null) }
    var infoDialogBody by remember { mutableStateOf("") }

    var editName by remember(profile.fullName) { mutableStateOf(profile.fullName) }
    var editBloodGroup by remember(profile.bloodGroup) { mutableStateOf(profile.bloodGroup) }
    var editEmergencyPhone by remember(profile.emergencyContactPhone) { mutableStateOf(profile.emergencyContactPhone) }
    var editEmergencyRelation by remember(profile.emergencyContactRelation) { mutableStateOf(profile.emergencyContactRelation) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Identity & CarePass Tier Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLowest,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box {
                        Box(
                            modifier = Modifier
                                .size(130.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = 32.dp, y = (-32).dp)
                                .clip(CircleShape)
                                .background(SecondaryContainer.copy(alpha = 0.25f))
                        )

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box {
                                    AsyncImage(
                                        model = profile.portraitUrl,
                                        contentDescription = profile.fullName,
                                        modifier = Modifier
                                            .size(66.dp)
                                            .clip(CircleShape)
                                            .background(SurfaceContainerLow),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .align(Alignment.BottomEnd)
                                            .clip(CircleShape)
                                            .background(Secondary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = "Verified Identity",
                                            tint = OnSecondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = profile.fullName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Primary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { showEditDialog = true },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("edit_profile_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Edit,
                                                contentDescription = "Edit Profile Details",
                                                tint = OnSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${profile.ageYears} yrs • ${profile.gender} • ${profile.bloodGroup.substringBefore(" ")} Positive",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Interactive ABHA Copy Pill
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = SurfaceContainerLow,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable {
                                                clipboardManager.setText(AnnotatedString(profile.abhaNumber))
                                                onShowToast("ABHA ID copied to clipboard")
                                            }
                                            .testTag("copy_abha_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.MonitorHeart,
                                                contentDescription = null,
                                                tint = Secondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "ABHA: ${profile.abhaNumber}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OnSurfaceVariant,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = Secondary.copy(alpha = 0.12f)
                                            ) {
                                                Text(
                                                    text = "VERIFIED",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Secondary,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Filled.ContentCopy,
                                                contentDescription = "Copy ABHA ID",
                                                tint = OnSurfaceVariant,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // CarePass Gold Membership Banner
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.horizontalGradient(listOf(PrimaryContainer, Primary)))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(SurfaceContainerLowest.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.HealthAndSafety,
                                                contentDescription = null,
                                                tint = SecondaryFixed,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = profile.carePassTier,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = OnPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = SecondaryFixed
                                                ) {
                                                    Text(
                                                        text = "ACTIVE",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = OnSecondaryFixed,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = profile.policyNumber,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnPrimaryContainer,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = SurfaceContainerLowest.copy(alpha = 0.2f),
                                        modifier = Modifier
                                            .clickable { showCarePassDialog = true }
                                            .testTag("carepass_cards_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Cards", style = MaterialTheme.typography.labelSmall, color = OnPrimary, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = OnPrimary, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3-Col Quick Health Metrics
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileMetricTile("BMI", profile.bmi, "Normal", Modifier.weight(1f))
                    ProfileMetricTile("Last BP", profile.lastBp, "Optimal", Modifier.weight(1f))
                    ProfileMetricTile("Adherence", "${profile.adherencePercent}%", "On Track", Modifier.weight(1f))
                }
            }

            // Section 1: Health & Medical Profile
            item {
                ProfileSectionGroup(title = "HEALTH & MEDICAL PROFILE") {
                    ProfileNavRow(
                        icon = Icons.Filled.MonitorHeart,
                        title = "Health Profile & Vitals History",
                        subtitle = "Weight, Blood Group (${profile.bloodGroup.substringBefore(" ")}), Organ Donor status",
                        onClick = {
                            infoDialogTitle = "Health Profile & Vitals History"
                            infoDialogBody = "Blood Group: ${profile.bloodGroup}\nBMI: ${profile.bmi} (Normal)\nLatest BP: ${profile.lastBp} mmHg • Resting Pulse: ${profile.restingPulse} bpm\nOrgan Donor Registry: Opted In"
                        }
                    )
                    SectionHairlineDivider()
                    ProfileNavRow(
                        icon = Icons.Filled.ContactEmergency,
                        title = "Emergency Contacts",
                        subtitle = "Rajesh Sharma (${profile.emergencyContactRelation}), Dr. Roy",
                        badgeText = "2",
                        onClick = {
                            infoDialogTitle = "Emergency Contacts"
                            infoDialogBody = "1. Rajesh Sharma (${profile.emergencyContactRelation})\nPhone: ${profile.emergencyContactPhone}\n\n2. Dr. Ananya Sharma (Primary Cardiologist)\nManipal Hospital Emergency Desk"
                        }
                    )
                    SectionHairlineDivider()
                    ProfileAllergiesRow(
                        onClick = {
                            infoDialogTitle = "Allergies & Chronic Conditions"
                            infoDialogBody = "Drug Allergies: Penicillin (Moderate rash)\nChronic Conditions: Mild Asthma (Seasonal, controlled with rescue inhaler)"
                        }
                    )
                }
            }

            // Section 2: Care Circle & Permissions
            item {
                ProfileSectionGroup(title = "CARE CIRCLE & PERMISSIONS") {
                    ProfileNavRow(
                        icon = Icons.Filled.Group,
                        title = "Family Members & Dependents",
                        subtitle = "Aarav (Son, 6y), Sunita (Mother, 64y)",
                        badgeText = "2 linked",
                        badgeHighlight = true,
                        onClick = {
                            infoDialogTitle = "Linked Family Members"
                            infoDialogBody = "• Aarav Sharma (Son, 6 yrs) — Pediatrics & Immunization active\n• Sunita Sharma (Mother, 64 yrs) — Senior Cardio Care active"
                        }
                    )
                    SectionHairlineDivider()
                    ProfileNavRow(
                        icon = Icons.Filled.MedicalServices,
                        title = "Doctor Permissions & Data Sharing",
                        subtitle = "3 active consulting clinicians",
                        onClick = {
                            infoDialogTitle = "Active Clinician Access"
                            infoDialogBody = "Records currently shared via encrypted ABHA token with:\n• Dr. Ananya Sharma (Manipal Hospital)\n• Dr. Rajesh Kulkarni (Fortis Hospital)\n• Dr. Meera Nambiar (Narayana Health)"
                        }
                    )
                }
            }

            // Section 3: Preferences & Governance
            item {
                ProfileSectionGroup(title = "PREFERENCES & GOVERNANCE") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Fingerprint, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Biometric App Lock",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OnSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Fingerprint / FaceID unlock",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = biometricLockEnabled,
                            onCheckedChange = onToggleBiometricLock,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SurfaceContainerLowest,
                                checkedTrackColor = Primary
                            ),
                            modifier = Modifier.testTag("biometric_lock_switch")
                        )
                    }
                    SectionHairlineDivider()
                    ProfileNavRow(
                        icon = Icons.Filled.Alarm,
                        title = "Notification & Pill Reminders",
                        subtitle = "Audio chimes, push alerts, morning summary",
                        onClick = {
                            infoDialogTitle = "Notification & Pill Reminders"
                            infoDialogBody = "Morning Summary: 8:00 AM daily\nDose Chimes: Active for Morning, Afternoon & Night schedules\nRefill Alerts: Enabled at 5 days remaining"
                        }
                    )
                    SectionHairlineDivider()
                    ProfileNavRow(
                        icon = Icons.Filled.VerifiedUser,
                        title = "ABDM Consent Manager",
                        subtitle = "Digital records sharing log & revocation",
                        badgeText = "GOVT. CERTIFIED",
                        badgeHighlight = true,
                        onClick = {
                            infoDialogTitle = "ABDM Consent Manager"
                            infoDialogBody = "All health record exchanges are logged with patient cryptographic consent under Ayushman Bharat Digital Mission (ABDM) standards."
                        }
                    )
                }
            }

            // Section 4: Assistance & Policies
            item {
                ProfileSectionGroup(title = "ASSISTANCE & POLICIES") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { dialPhoneNumber(context, "108") }
                            .padding(16.dp)
                            .testTag("profile_helpline_108"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ErrorContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Emergency, contentDescription = null, tint = Error, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "24x7 Medical Helpline",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = OnSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(shape = RoundedCornerShape(999.dp), color = ErrorContainer) {
                                        Text(
                                            text = "108",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Error,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Toll-free emergency dispatch & triage",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Call", style = MaterialTheme.typography.labelMedium, color = Error, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Filled.Call, contentDescription = "Call 108", tint = Error, modifier = Modifier.size(16.dp))
                        }
                    }
                    SectionHairlineDivider()
                    ProfileNavRow(
                        icon = Icons.Filled.Policy,
                        title = "Privacy Policy & Terms of Care",
                        subtitle = "HIPAA, DISHA & ISO 27001 compliance",
                        onClick = {
                            infoDialogTitle = "Privacy Policy & Compliance"
                            infoDialogBody = "HealthConnect uses AES-256 device-level encryption and complies with DISHA, ABDM, and ISO 27001 clinical data security frameworks."
                        }
                    )
                }
            }

            // Sign Out & Version Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onSignOut)
                            .testTag("sign_out_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                tint = Error,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Sign Out from Device",
                                style = MaterialTheme.typography.labelLarge,
                                color = Error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Secondary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "HealthConnect v3.4.2 (Secure Build #4208)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Outline
                        )
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Patient Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editBloodGroup,
                        onValueChange = { editBloodGroup = it },
                        label = { Text("Blood Group") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editEmergencyPhone,
                        onValueChange = { editEmergencyPhone = it },
                        label = { Text("Emergency Phone") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editEmergencyRelation,
                        onValueChange = { editEmergencyRelation = it },
                        label = { Text("Relation") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfileDetails(
                            editName.trim().ifEmpty { profile.fullName },
                            editBloodGroup.trim().ifEmpty { profile.bloodGroup },
                            editEmergencyPhone.trim().ifEmpty { profile.emergencyContactPhone },
                            editEmergencyRelation.trim().ifEmpty { profile.emergencyContactRelation }
                        )
                        showEditDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showCarePassDialog) {
        AlertDialog(
            onDismissRequest = { showCarePassDialog = false },
            title = { Text("${profile.carePassTier} E-Card") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Member: ${profile.fullName}", fontWeight = FontWeight.Bold, color = Primary)
                    Text(profile.policyNumber, style = MaterialTheme.typography.bodyMedium)
                    Text("ABHA ID: ${profile.abhaNumber}", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                    Text("Coverage: Cashless OPD + ₹50 Service Fee Waiver + Priority Triage", style = MaterialTheme.typography.bodySmall, color = Secondary)
                }
            },
            confirmButton = {
                Button(onClick = { showCarePassDialog = false }) { Text("Done") }
            }
        )
    }

    infoDialogTitle?.let { title ->
        AlertDialog(
            onDismissRequest = { infoDialogTitle = null },
            title = { Text(title) },
            text = { Text(infoDialogBody, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                Button(onClick = { infoDialogTitle = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ProfileMetricTile(
    label: String,
    value: String,
    statusBadge: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceContainerLowest,
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = Primary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Secondary.copy(alpha = 0.1f)
            ) {
                Text(
                    text = statusBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = Secondary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileSectionGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceContainerLowest,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun ProfileNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    badgeHighlight: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = OnSurface,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (badgeText != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (badgeHighlight) SecondaryFixed else SurfaceContainer
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (badgeHighlight) OnSecondaryFixed else Primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Outline,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ProfileAllergiesRow(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = TertiaryContainer, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Allergies & Chronic Conditions",
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(999.dp), color = ErrorContainer) {
                        Text(
                            text = "Penicillin",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnErrorContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(999.dp), color = SurfaceContainer) {
                        Text(
                            text = "Mild Asthma",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Outline,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SectionHairlineDivider() {
    HorizontalDivider(
        color = SurfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.padding(start = 68.dp, end = 16.dp)
    )
}
