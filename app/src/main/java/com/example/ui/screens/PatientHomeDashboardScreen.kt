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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.AppointmentEntity
import com.example.data.local.HealthcareCenter
import com.example.data.local.PatientProfileEntity
import com.example.data.local.SeedData
import com.example.ui.components.dialPhoneNumber
import com.example.ui.theme.AmberWarmBg
import com.example.ui.theme.AmberWarmText
import com.example.ui.theme.Error
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.InverseOnSurface
import com.example.ui.theme.OnError
import com.example.ui.theme.OnPrimary
import com.example.ui.theme.OnSecondary
import com.example.ui.theme.OnSecondaryContainer
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.OnTertiaryFixedVariant
import com.example.ui.theme.Outline
import com.example.ui.theme.Primary
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryFixed
import com.example.ui.theme.Secondary
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryFixed
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.SuccessGreenText
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.TertiaryFixed

@Composable
fun PatientHomeDashboardScreen(
    profile: PatientProfileEntity,
    appointments: List<AppointmentEntity>,
    onNavigateToDoctors: (specialty: String) -> Unit,
    onNavigateToBooking: (doctorId: String) -> Unit,
    onNavigateToRecords: () -> Unit,
    onUpdateLocation: (String, String) -> Unit,
    onLogVitals: (String, Int) -> Unit,
    onRescheduleAppointment: (AppointmentEntity) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var centerCategory by remember { mutableStateOf("all") }
    var showLocationDialog by remember { mutableStateOf(false) }
    var showVitalsDialog by remember { mutableStateOf(false) }
    var selectedAppointmentForToken by remember { mutableStateOf<AppointmentEntity?>(null) }
    var showAllAppointmentsDialog by remember { mutableStateOf(false) }

    val firstName = profile.fullName.substringBefore(" ").ifBlank { "Prerna" }
    val upcomingAppointment = appointments.firstOrNull()
    val filteredCenters = remember(centerCategory) {
        if (centerCategory == "all") SeedData.healthcareCenters
        else SeedData.healthcareCenters.filter { it.category == centerCategory }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. GREETING & CONTEXT HEADER
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SecondaryContainer.copy(alpha = 0.45f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Secondary)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ABHA • ACTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSecondaryContainer
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SurfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = Secondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = profile.carePassTier,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Good Morning, $firstName!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "How are you feeling today? ✨",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant
                    )
                }
            }

            // 2. LOCATION & SEARCH SECTION
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showLocationDialog = true }
                            .testTag("home_location_bar"),
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = "Current Location",
                                    tint = Secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${profile.locationName} • ${profile.locationPin}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OnSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Change",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Secondary
                                )
                                Icon(
                                    imageVector = Icons.Filled.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Search Bar Trigger
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onNavigateToDoctors("All") }
                            .testTag("home_search_bar"),
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceContainerLowest,
                        shadowElevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 16.dp, end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search",
                                tint = Outline,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Search doctors, hospitals, lab tests...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Outline,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onNavigateToDoctors("All") },
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Tune,
                                        contentDescription = "Filter search criteria",
                                        tint = Primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. QUICK ACTIONS 4-COLUMN GRID
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Find a\nDoctor",
                        icon = Icons.Filled.MedicalServices,
                        iconBg = SecondaryContainer.copy(alpha = 0.45f),
                        iconTint = Primary,
                        onClick = { onNavigateToDoctors("All") },
                        modifier = Modifier.weight(1f).testTag("qa_find_doctor")
                    )
                    QuickActionTile(
                        title = "Book\nSlot",
                        icon = Icons.Filled.EventAvailable,
                        iconBg = PrimaryFixed,
                        iconTint = PrimaryContainer,
                        onClick = { onNavigateToBooking("dr_ananya") },
                        modifier = Modifier.weight(1f).testTag("qa_book_slot")
                    )
                    QuickActionTile(
                        title = "Lab\nTests",
                        icon = Icons.Filled.Biotech,
                        iconBg = SuccessGreenBg,
                        iconTint = SuccessGreenText,
                        onClick = onNavigateToRecords,
                        modifier = Modifier.weight(1f).testTag("qa_lab_tests")
                    )
                    QuickActionTile(
                        title = "Health\nRecords",
                        icon = Icons.Filled.HealthAndSafety,
                        iconBg = AmberWarmBg,
                        iconTint = AmberWarmText,
                        onClick = onNavigateToRecords,
                        modifier = Modifier.weight(1f).testTag("qa_health_records")
                    )
                }
            }

            // 4. UPCOMING APPOINTMENT HIGHLIGHT
            if (upcomingAppointment != null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Upcoming Appointment",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = OnSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Secondary)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showAllAppointmentsDialog = true }
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "See All (${appointments.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Secondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceContainerLowest,
                            shadowElevation = 3.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    // Date Badge
                                    Surface(
                                        modifier = Modifier.size(64.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        color = SurfaceContainerLow,
                                        shadowElevation = 1.dp
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = upcomingAppointment.monthLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Secondary
                                            )
                                            Text(
                                                text = upcomingAppointment.dayNumber,
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = Primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = upcomingAppointment.weekdayLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OnSurfaceVariant,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = SuccessGreenBg
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(SuccessGreenText)
                                                    )
                                                    Spacer(modifier = Modifier.width(5.dp))
                                                    Text(
                                                        text = upcomingAppointment.status,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = SuccessGreenText
                                                    )
                                                }
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Filled.Schedule,
                                                    contentDescription = null,
                                                    tint = Secondary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = upcomingAppointment.timeSlot,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = OnSurfaceVariant
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = upcomingAppointment.doctorName,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Primary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = upcomingAppointment.doctorRole,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = OnSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.Apartment,
                                                contentDescription = null,
                                                tint = Outline,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = upcomingAppointment.hospitalName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = { selectedAppointmentForToken = upcomingAppointment },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("view_details_token_btn"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Primary)
                                    ) {
                                        Text(
                                            text = "View Details & Token",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onRescheduleAppointment(upcomingAppointment) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = SurfaceContainer
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.EditCalendar,
                                                contentDescription = "Reschedule appointment",
                                                tint = Primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { dialPhoneNumber(context, "08025024444") },
                                        shape = RoundedCornerShape(12.dp),
                                        color = SurfaceContainer
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.Call,
                                                contentDescription = "Call clinic directly",
                                                tint = Primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. MEDICAL SPECIALTIES CAROUSEL
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Medical Specialties",
                                style = MaterialTheme.typography.headlineSmall,
                                color = OnSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Expert care across 35+ departments",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onNavigateToDoctors("All") }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "View All",
                                style = MaterialTheme.typography.labelMedium,
                                color = Secondary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(SeedData.specialties) { spec ->
                            SpecialtyCard(
                                shortName = spec.shortName,
                                docCount = spec.doctorCountLabel,
                                onClick = {
                                    val filter = if (spec.name in listOf("Cardiology", "Neurology", "Dermatology", "Pediatrics")) spec.name else "All"
                                    onNavigateToDoctors(filter)
                                }
                            )
                        }
                    }
                }
            }

            // 6. HEALTH TRACKER GLANCE GRADIENT CARD
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(PrimaryContainer, Primary)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "VITALS SYNC • JUST NOW",
                                style = MaterialTheme.typography.labelSmall,
                                color = SecondaryFixed
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Blood Pressure: ${profile.lastBp}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = OnPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = null,
                                    tint = SecondaryFixed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Optimal zone • Resting pulse ${profile.restingPulse} bpm",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InverseOnSurface.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showVitalsDialog = true }
                                .testTag("log_daily_vitals_btn"),
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceContainerLowest
                        ) {
                            Text(
                                text = "Log Daily",
                                style = MaterialTheme.typography.labelMedium,
                                color = Primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // 7. NEARBY HEALTHCARE CENTERS
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Nearby Healthcare Centers",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OnSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Verified clinics & emergency care near you",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "all" to "All Centers",
                            "hospitals" to "Hospitals",
                            "labs" to "Diagnostic Labs"
                        ).forEach { (key, label) ->
                            val active = centerCategory == key
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { centerCategory = key },
                                shape = RoundedCornerShape(999.dp),
                                color = if (active) Primary else SurfaceContainer
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) OnPrimary else OnSurfaceVariant,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            items(filteredCenters, key = { it.id }) { center ->
                HealthcareCenterCard(
                    center = center,
                    onCallClick = { dialPhoneNumber(context, center.phoneNumber ?: "108") },
                    onActionClick = {
                        if (center.category == "labs") {
                            onShowToast("Home sample pickup request initiated for ${center.name}")
                        } else {
                            onNavigateToBooking("dr_ananya")
                        }
                    }
                )
            }

            // 8. QUICK CARE HELPLINE BANNER
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ErrorContainer.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = ErrorContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Emergency,
                                        contentDescription = null,
                                        tint = Error,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Need Immediate Triage?",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OnSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Speak to a registered emergency paramedic",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { dialPhoneNumber(context, "108") }
                                .testTag("emergency_108_button"),
                            shape = RoundedCornerShape(12.dp),
                            color = Error
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhoneInTalk,
                                    contentDescription = "Call 108",
                                    tint = OnError,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "108",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OnError,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLocationDialog) {
        val presets = listOf(
            "Indiranagar, Bengaluru" to "560038",
            "Koramangala, Bengaluru" to "560034",
            "Whitefield, Bengaluru" to "560066",
            "Jayanagar, Bengaluru" to "560041"
        )
        AlertDialog(
            onDismissRequest = { showLocationDialog = false },
            containerColor = SurfaceContainerLowest,
            title = { Text("Select Care Location", style = MaterialTheme.typography.headlineSmall, color = Primary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { (loc, pin) ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onUpdateLocation(loc, pin)
                                    showLocationDialog = false
                                },
                            color = if (profile.locationName == loc) SecondaryContainer.copy(alpha = 0.4f) else SurfaceContainerLow,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(loc, style = MaterialTheme.typography.bodyMedium, color = Primary)
                                Text(pin, style = MaterialTheme.typography.labelSmall, color = Secondary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLocationDialog = false }) { Text("Close") }
            }
        )
    }

    if (showVitalsDialog) {
        var bpInput by remember { mutableStateOf(profile.lastBp) }
        var pulseInput by remember { mutableStateOf(profile.restingPulse.toString()) }
        AlertDialog(
            onDismissRequest = { showVitalsDialog = false },
            containerColor = SurfaceContainerLowest,
            title = { Text("Log Daily Vitals", style = MaterialTheme.typography.headlineSmall, color = Primary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = bpInput,
                        onValueChange = { bpInput = it },
                        label = { Text("Blood Pressure (e.g. 118/76)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = pulseInput,
                        onValueChange = { pulseInput = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Resting Pulse (bpm)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onLogVitals(bpInput.ifBlank { "118/76" }, pulseInput.toIntOrNull() ?: 72)
                        showVitalsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) {
                    Text("Save Vitals")
                }
            },
            dismissButton = {
                TextButton(onClick = { showVitalsDialog = false }) { Text("Cancel") }
            }
        )
    }

    selectedAppointmentForToken?.let { appt ->
        AlertDialog(
            onDismissRequest = { selectedAppointmentForToken = null },
            containerColor = SurfaceContainerLowest,
            title = { Text("Appointment Token • ${appt.tokenNumber}", style = MaterialTheme.typography.headlineSmall, color = Primary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${appt.doctorName} (${appt.doctorRole})", fontWeight = FontWeight.Bold, color = Primary)
                    Text(appt.hospitalName, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = SurfaceContainer)
                    Text("Date & Time: ${appt.dateLabel} at ${appt.timeSlot}", style = MaterialTheme.typography.bodyMedium)
                    Text("Mode: ${appt.consultationMode}", style = MaterialTheme.typography.bodyMedium)
                    Text("Patient: ${appt.patientName}", style = MaterialTheme.typography.bodyMedium)
                    Text("Reason: ${appt.reason}", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedAppointmentForToken = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) { Text("Done") }
            }
        )
    }

    if (showAllAppointmentsDialog) {
        AlertDialog(
            onDismissRequest = { showAllAppointmentsDialog = false },
            containerColor = SurfaceContainerLowest,
            title = { Text("Scheduled Appointments", style = MaterialTheme.typography.headlineSmall, color = Primary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    appointments.forEach { appt ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceContainerLow
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(appt.doctorName, fontWeight = FontWeight.Bold, color = Primary)
                                    Text(appt.tokenNumber, style = MaterialTheme.typography.labelSmall, color = Secondary)
                                }
                                Text("${appt.dateLabel} • ${appt.timeSlot} (${appt.consultationMode})", style = MaterialTheme.typography.bodySmall)
                                Text(appt.hospitalName, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAllAppointmentsDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(96.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainerLowest,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = iconBg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = OnSurface,
                textAlign = TextAlign.Center,
                lineHeight = MaterialTheme.typography.labelSmall.lineHeight
            )
        }
    }
}

@Composable
private fun SpecialtyCard(
    shortName: String,
    docCount: String,
    onClick: () -> Unit
) {
    val (icon, bg, tint) = when (shortName) {
        "Cardiology" -> Triple(Icons.Filled.Favorite, ErrorContainer.copy(alpha = 0.45f), Error)
        "Neurology" -> Triple(Icons.Filled.Psychology, SecondaryContainer.copy(alpha = 0.55f), Secondary)
        "Dermatology" -> Triple(Icons.Filled.Spa, TertiaryFixed, OnTertiaryFixedVariant)
        "Oncology" -> Triple(Icons.Filled.MonitorHeart, PrimaryFixed, Primary)
        "Gen Medicine" -> Triple(Icons.Filled.MedicalInformation, SurfaceContainer, Primary)
        else -> Triple(Icons.Filled.ChildCare, AmberWarmBg, AmberWarmText)
    }

    Surface(
        modifier = Modifier
            .width(100.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainerLowest,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = bg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = shortName,
                        tint = tint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = shortName,
                style = MaterialTheme.typography.labelMedium,
                color = OnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = docCount,
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceVariant
            )
        }
    }
}

@Composable
private fun HealthcareCenterCard(
    center: HealthcareCenter,
    onCallClick: () -> Unit,
    onActionClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainerLowest,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                AsyncImage(
                    model = center.photoUrl,
                    contentDescription = center.name,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceContainer),
                    contentScale = ContentScale.Crop
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when {
                                center.isHighlightBadge -> SuccessGreenBg
                                center.category == "labs" -> SecondaryContainer.copy(alpha = 0.5f)
                                else -> SurfaceContainer
                            }
                        ) {
                            Text(
                                text = center.badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    center.isHighlightBadge -> SuccessGreenText
                                    center.category == "labs" -> OnSecondaryContainer
                                    else -> OnSurface
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = AmberWarmText,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = center.rating,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = center.reviewCount,
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = center.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Primary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = center.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.NearMe,
                            contentDescription = null,
                            tint = Secondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = center.distanceAndLocation,
                            style = MaterialTheme.typography.bodySmall,
                            color = Secondary,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(color = SurfaceContainer)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = when {
                            center.category == "labs" -> Icons.Filled.Verified
                            center.id == "fortis" -> Icons.Filled.DirectionsCar
                            else -> Icons.Filled.LocalHospital
                        },
                        contentDescription = null,
                        tint = Secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = center.accreditationText,
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (center.phoneNumber != null) {
                        Surface(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onCallClick),
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = "Call",
                                    tint = Primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Call",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onActionClick),
                        shape = RoundedCornerShape(12.dp),
                        color = if (center.isSecondaryAction) Secondary else Primary
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = center.actionLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (center.isSecondaryAction) OnSecondary else OnPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
