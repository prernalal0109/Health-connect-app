package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AppointmentEntity
import com.example.data.local.DoctorEntity
import com.example.data.local.PatientProfileEntity
import com.example.ui.components.HealthConnectStackTopBar
import com.example.ui.theme.OnPrimary
import com.example.ui.theme.OnSecondaryContainer
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.Primary
import com.example.ui.theme.Secondary
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryFixed
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.SuccessGreenText
import com.example.ui.theme.Surface as SurfaceColor
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest

private data class BookingDateOption(
    val topLabel: String,
    val dayNumber: String,
    val monthLabel: String,
    val fullDateLabel: String,
    val weekdayLabel: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppointmentBookingScreen(
    doctor: DoctorEntity,
    profile: PatientProfileEntity,
    onBackClick: () -> Unit,
    onConfirmBooking: (
        doctor: DoctorEntity,
        dateLabel: String,
        monthLabel: String,
        dayNumber: String,
        weekdayLabel: String,
        timeSlot: String,
        consultationMode: String,
        fee: Int,
        patientName: String,
        reason: String,
        onBooked: (AppointmentEntity) -> Unit
    ) -> Unit,
    onShowToast: (String) -> Unit
) {
    val dateOptions = remember {
        listOf(
            BookingDateOption("TODAY", "24", "Oct", "Thu, 24 Oct", "Thu"),
            BookingDateOption("TOMORROW", "25", "Oct", "Fri, 25 Oct", "Fri"),
            BookingDateOption("SAT", "26", "Oct", "Sat, 26 Oct", "Sat"),
            BookingDateOption("MON", "28", "Oct", "Mon, 28 Oct", "Mon")
        )
    }
    val morningSlots = remember { listOf("09:30 AM", "10:30 AM", "11:15 AM") }
    val eveningSlots = remember { listOf("04:30 PM", "05:15 PM", "06:00 PM") }
    val familyMembers = remember(profile.fullName) {
        listOf(
            "${profile.fullName} (Self)",
            "Aarav Sharma (Son, 6y)",
            "Sunita Sharma (Mother, 64y)",
            "Rajesh Sharma (Spouse)"
        )
    }
    val quickReasons = remember { listOf("Routine checkup", "Chest tightness", "Follow-up") }

    var consultationMode by remember { mutableStateOf("In-Clinic Visit") }
    var selectedDate by remember { mutableStateOf(dateOptions[1]) }
    var selectedTime by remember { mutableStateOf("10:30 AM") }
    var selectedPatient by remember(profile.fullName) { mutableStateOf("${profile.fullName} (Self)") }
    var reason by remember { mutableStateOf("Routine checkup") }
    var showSwitchPatientDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var confirmedAppointment by remember { mutableStateOf<AppointmentEntity?>(null) }

    val activeFee = if (consultationMode == "In-Clinic Visit") doctor.inClinicFee else doctor.teleFee
    val patientInitials = remember(selectedPatient) {
        selectedPatient.split(" ")
            .filter { it.isNotBlank() && !it.startsWith("(") }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "PS" }
    }

    Scaffold(
        containerColor = SurfaceColor,
        topBar = {
            HealthConnectStackTopBar(
                title = "Appointment Booking & Confirmation",
                subtitle = "HealthConnect",
                onBackClick = onBackClick,
                trailingAction = {
                    IconButton(
                        onClick = { showHelpDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("booking_help_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                            contentDescription = "Booking Help & Policy",
                            tint = OnSurfaceVariant
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 10.dp, spotColor = Primary.copy(alpha = 0.12f)),
                color = SurfaceColor.copy(alpha = 0.96f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "CONSULTATION FEE",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant
                        )
                        Text(
                            text = "₹$activeFee",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            onConfirmBooking(
                                doctor,
                                selectedDate.fullDateLabel,
                                selectedDate.monthLabel.uppercase(),
                                selectedDate.dayNumber,
                                selectedDate.weekdayLabel,
                                selectedTime,
                                consultationMode,
                                activeFee,
                                selectedPatient,
                                reason.ifBlank { "Routine checkup" }
                            ) { created ->
                                confirmedAppointment = created
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = OnPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("confirm_pay_button")
                    ) {
                        Text(
                            text = "Continue to Pay",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Guaranteed Slot Banner
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Secondary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "100% Guaranteed Slot Confirmation",
                                style = MaterialTheme.typography.labelMedium,
                                color = Primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Zero wait-time priority triage at hospital counter",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Doctor Summary + Mode Toggle Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLowest,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box {
                                AsyncImage(
                                    model = doctor.photoUrl,
                                    contentDescription = doctor.name,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(SurfaceContainer),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(SurfaceContainerLowest)
                                        .padding(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Verified",
                                        tint = Secondary,
                                        modifier = Modifier.size(15.dp)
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
                                        text = doctor.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Primary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = SurfaceContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = Secondary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "${doctor.rating}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${doctor.title} • ${doctor.experienceYears} yrs exp",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalHospital,
                                        contentDescription = null,
                                        tint = Secondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = doctor.hospitalName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Secondary,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Segmented Consultation Mode Switcher
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceContainer)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ConsultModeButton(
                                selected = consultationMode == "In-Clinic Visit",
                                icon = Icons.Filled.Apartment,
                                title = "In-Clinic Visit",
                                feeText = "₹${doctor.inClinicFee}",
                                onClick = {
                                    consultationMode = "In-Clinic Visit"
                                    onShowToast("Switched to In-Clinic Hospital Visit")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_in_clinic")
                            )
                            ConsultModeButton(
                                selected = consultationMode == "Tele-Consult",
                                icon = Icons.Filled.Videocam,
                                title = "Tele-Consult",
                                feeText = "₹${doctor.teleFee}",
                                onClick = {
                                    consultationMode = "Tele-Consult"
                                    onShowToast("Switched to Tele-Consult Video Session")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_tele_consult")
                            )
                        }
                    }
                }

                // Date Selection
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CalendarToday,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Select Date",
                                style = MaterialTheme.typography.titleMedium,
                                color = Primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "OCTOBER 2024",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        dateOptions.forEach { option ->
                            val isSelected = option == selectedDate
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) Primary else SurfaceContainerLowest,
                                shadowElevation = if (isSelected) 3.dp else 1.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        selectedDate = option
                                        onShowToast("Date set to ${option.fullDateLabel}")
                                    }
                                    .testTag("date_chip_${option.dayNumber}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = option.topLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) OnPrimary.copy(alpha = 0.85f) else OnSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = option.dayNumber,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) OnPrimary else Primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = option.monthLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) OnPrimary.copy(alpha = 0.9f) else OnSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Time Slot Picker
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Select Time Slot",
                                style = MaterialTheme.typography.titleMedium,
                                color = Primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SecondaryContainer
                        ) {
                            Text(
                                text = "$selectedTime Selected",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSecondaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    SlotPeriodGrid(
                        icon = Icons.Filled.WbSunny,
                        periodLabel = "MORNING (3 AVAILABLE)",
                        slots = morningSlots,
                        selectedTime = selectedTime,
                        onSelectTime = {
                            selectedTime = it
                            onShowToast("Selected time: $it")
                        }
                    )

                    SlotPeriodGrid(
                        icon = Icons.Filled.NightsStay,
                        periodLabel = "EVENING (3 AVAILABLE)",
                        slots = eveningSlots,
                        selectedTime = selectedTime,
                        onSelectTime = {
                            selectedTime = it
                            onShowToast("Selected time: $it")
                        }
                    )
                }

                // Patient Details Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLowest,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(SecondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = patientInitials,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = OnSecondaryContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "VISITING FOR",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnSurfaceVariant
                                    )
                                    Text(
                                        text = selectedPatient,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Primary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceContainer,
                                modifier = Modifier
                                    .clickable { showSwitchPatientDialog = true }
                                    .testTag("switch_patient_button")
                            ) {
                                Text(
                                    text = "Switch",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Secondary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Reason for Consultation",
                                style = MaterialTheme.typography.labelMedium,
                                color = Primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            OutlinedTextField(
                                value = reason,
                                onValueChange = { reason = it },
                                placeholder = { Text("E.g., Mild chest discomfort or routine evaluation") },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.EditNote,
                                        contentDescription = null,
                                        tint = OnSurfaceVariant
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SurfaceContainerLowest,
                                    unfocusedContainerColor = SurfaceContainerLow,
                                    focusedBorderColor = Secondary,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("visit_reason_input")
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                quickReasons.forEach { tag ->
                                    val active = reason.equals(tag, ignoreCase = true)
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (active) Primary else SurfaceContainer,
                                        modifier = Modifier.clickable { reason = tag }
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (active) OnPrimary else OnSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Facility Location Preview
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLowest,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.PinDrop,
                                    contentDescription = null,
                                    tint = Secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Facility Location",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${doctor.distanceKm} km away",
                                style = MaterialTheme.typography.labelSmall,
                                color = Secondary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_clinic_map_preview),
                                contentDescription = "Map location of ${doctor.hospitalName}",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Primary.copy(alpha = 0.25f))
                                        )
                                    )
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SurfaceContainerLowest.copy(alpha = 0.94f),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.NearMe,
                                        contentDescription = null,
                                        tint = Secondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Tower B, ${doctor.specialty} Outpatient Wing • ${doctor.hospitalName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Primary,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Payment Summary Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLowest,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Payment Summary",
                                style = MaterialTheme.typography.titleMedium,
                                color = Primary,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SurfaceContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Savings,
                                        contentDescription = null,
                                        tint = Secondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Saving ₹50 today",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Secondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Consultation Fee", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant)
                            Text("₹$activeFee", style = MaterialTheme.typography.labelLarge, color = Primary)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Service & Tech Fee", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariant)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = OnSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text("₹50", style = MaterialTheme.typography.labelLarge, color = Primary)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Stars,
                                    contentDescription = null,
                                    tint = Secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("CarePass Member Discount", style = MaterialTheme.typography.bodyMedium, color = Secondary)
                            }
                            Text("-₹50", style = MaterialTheme.typography.labelLarge, color = Secondary, fontWeight = FontWeight.Bold)
                        }

                        HorizontalDivider(color = SurfaceContainerHigh)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Payable",
                                style = MaterialTheme.typography.titleMedium,
                                color = Primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "₹$activeFee",
                                style = MaterialTheme.typography.titleMedium,
                                color = Primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Policy,
                                    contentDescription = null,
                                    tint = Secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Free cancellation and 100% refund up to 2 hours before scheduled slot.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showSwitchPatientDialog) {
        AlertDialog(
            onDismissRequest = { showSwitchPatientDialog = false },
            title = { Text("Select Patient", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    familyMembers.forEach { member ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    selectedPatient = member
                                    showSwitchPatientDialog = false
                                    onShowToast("Booking for $member")
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedPatient == member,
                                onClick = {
                                    selectedPatient = member
                                    showSwitchPatientDialog = false
                                    onShowToast("Booking for $member")
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(member, style = MaterialTheme.typography.bodyMedium, color = OnSurface)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSwitchPatientDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Priority Triage & Refund Policy") },
            text = {
                Text(
                    "Your HealthConnect digital token grants priority hospital check-in 15 minutes prior to your slot. Free rescheduling or 100% instant refund is available up to 2 hours before consultation.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(onClick = { showHelpDialog = false }) {
                    Text("Got it")
                }
            }
        )
    }

    confirmedAppointment?.let { appt ->
        AlertDialog(
            onDismissRequest = {
                confirmedAppointment = null
                onBackClick()
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = SuccessGreenText,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Booking Confirmed!", color = Primary, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SuccessGreenBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "DIGITAL QUEUE TOKEN",
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessGreenText
                            )
                            Text(
                                text = appt.tokenNumber,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text("${appt.doctorName} (${appt.consultationMode})", fontWeight = FontWeight.Bold, color = Primary)
                    Text("${appt.dateLabel} • ${appt.timeSlot}", style = MaterialTheme.typography.bodyMedium)
                    Text("Patient: ${appt.patientName}", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                    Text("Paid: ₹${appt.fee} (CarePass ₹50 saved)", style = MaterialTheme.typography.bodySmall, color = Secondary, fontWeight = FontWeight.SemiBold)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmedAppointment = null
                        onShowToast("Appointment saved to dashboard")
                        onBackClick()
                    },
                    modifier = Modifier.testTag("booking_done_button")
                ) {
                    Text("View on Dashboard")
                }
            }
        )
    }
}

@Composable
private fun ConsultModeButton(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    feeText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) SurfaceContainerLowest else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) Primary else OnSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) Primary else OnSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = feeText,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Secondary else OnSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun SlotPeriodGrid(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    periodLabel: String,
    slots: List<String>,
    selectedTime: String,
    onSelectTime: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = OnSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = periodLabel,
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceVariant
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            slots.forEach { slot ->
                val isSelected = slot == selectedTime
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) Primary else SurfaceContainerLowest,
                    shadowElevation = if (isSelected) 3.dp else 1.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { onSelectTime(slot) }
                        .testTag("slot_${slot.replace(" ", "_")}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = slot,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) OnPrimary else Primary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
