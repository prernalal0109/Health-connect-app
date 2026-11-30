package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.HealthConnectRepository
import com.example.data.local.AppointmentEntity
import com.example.data.local.HealthConnectDatabase
import com.example.data.local.SeedData
import com.example.data.local.UserPreferencesRepository
import com.example.ui.HealthConnectViewModel
import com.example.ui.components.BottomTab
import com.example.ui.components.FloatingToastPill
import com.example.ui.components.HealthConnectBottomNavBar
import com.example.ui.components.HealthConnectMainTopBar
import com.example.ui.components.HealthConnectNavRail
import com.example.ui.screens.AppointmentBookingScreen
import com.example.ui.screens.DoctorSearchScreen
import com.example.ui.screens.MedicalRecordsScreen
import com.example.ui.screens.MedicationReminderScreen
import com.example.ui.screens.PatientHomeDashboardScreen
import com.example.ui.screens.PatientProfileScreen
import com.example.ui.screens.PatientRegistrationScreen
import com.example.ui.screens.WelcomeLoginScreen
import com.example.ui.theme.HealthConnectTheme
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.Primary
import com.example.ui.theme.Secondary
import com.example.ui.theme.Surface
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest

private object Routes {
    const val WELCOME = "welcome"
    const val REGISTER = "register"
    const val MAIN = "main"
    const val BOOKING = "booking/{doctorId}"
    fun booking(doctorId: String) = "booking/$doctorId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = HealthConnectDatabase.getInstance(applicationContext)
        val prefs = UserPreferencesRepository(applicationContext)
        val repository = HealthConnectRepository(database.dao(), prefs)

        setContent {
            HealthConnectTheme {
                val viewModel: HealthConnectViewModel = viewModel(
                    factory = HealthConnectViewModel.provideFactory(repository)
                )
                HealthConnectApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun HealthConnectApp(viewModel: HealthConnectViewModel) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
    ) {
        when (isLoggedIn) {
            null -> {
                Box(modifier = Modifier.fillMaxSize().background(Surface))
            }
            false -> {
                AuthNavFlow(viewModel = viewModel)
            }
            true -> {
                AuthenticatedNavFlow(viewModel = viewModel)
            }
        }

        FloatingToastPill(
            message = toastMessage,
            onDismiss = { viewModel.dismissToast() },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 72.dp)
        )
    }
}

@Composable
private fun AuthNavFlow(viewModel: HealthConnectViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.WELCOME
    ) {
        composable(Routes.WELCOME) {
            WelcomeLoginScreen(
                onSignInSuccess = { viewModel.signIn() },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                onShowToast = { viewModel.showToast(it) }
            )
        }
        composable(Routes.REGISTER) {
            PatientRegistrationScreen(
                onNavigateBack = { navController.popBackStack() },
                onCompleteRegistration = { fullName, mobile, dob, gender, bloodGroup, emergencyPhone, emergencyRelation, abhaLinked, abhaNumber ->
                    viewModel.registerPatient(
                        fullName = fullName,
                        mobileNumber = mobile,
                        dob = dob,
                        gender = gender,
                        bloodGroup = bloodGroup,
                        emergencyPhone = emergencyPhone,
                        emergencyRelation = emergencyRelation,
                        abhaLinked = abhaLinked,
                        abhaNumber = abhaNumber,
                        onComplete = { /* isLoggedIn flips to true automatically */ }
                    )
                },
                onShowToast = { viewModel.showToast(it) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AuthenticatedNavFlow(viewModel: HealthConnectViewModel) {
    val navController = rememberNavController()
    var currentTab by rememberSaveable { mutableStateOf(BottomTab.HOME) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var appointmentToReschedule by remember { mutableStateOf<AppointmentEntity?>(null) }

    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val doctors by viewModel.doctors.collectAsStateWithLifecycle()
    val appointments by viewModel.appointments.collectAsStateWithLifecycle()
    val records by viewModel.records.collectAsStateWithLifecycle()
    val medications by viewModel.medications.collectAsStateWithLifecycle()
    val selectedSpecialty by viewModel.selectedSpecialty.collectAsStateWithLifecycle()
    val searchQuery by viewModel.doctorSearchQuery.collectAsStateWithLifecycle()
    val biometricEnabled by viewModel.biometricLockEnabled.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Routes.MAIN
    ) {
        composable(Routes.MAIN) {
            BackHandler(enabled = currentTab != BottomTab.HOME) {
                currentTab = BottomTab.HOME
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 600.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (isWideScreen) {
                        HealthConnectNavRail(
                            currentTab = currentTab,
                            onSelectTab = { currentTab = it },
                            modifier = Modifier.fillMaxHeight()
                        )
                    }

                    Scaffold(
                        containerColor = Surface,
                        topBar = {
                            HealthConnectMainTopBar(
                                subtitle = currentTab.subtitle,
                                avatarUrl = profile.avatarUrl,
                                onNotificationsClick = { showNotificationsSheet = true },
                                onProfileClick = { currentTab = BottomTab.PROFILE }
                            )
                        },
                        bottomBar = {
                            if (!isWideScreen) {
                                HealthConnectBottomNavBar(
                                    currentTab = currentTab,
                                    onSelectTab = { currentTab = it }
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (currentTab) {
                                BottomTab.HOME -> PatientHomeDashboardScreen(
                                    profile = profile,
                                    appointments = appointments,
                                    onNavigateToDoctors = { specialty ->
                                        viewModel.selectSpecialtyForSearch(specialty)
                                        currentTab = BottomTab.DOCTORS
                                    },
                                    onNavigateToBooking = { doctorId ->
                                        navController.navigate(Routes.booking(doctorId))
                                    },
                                    onNavigateToRecords = {
                                        currentTab = BottomTab.RECORDS
                                    },
                                    onUpdateLocation = { name, pin ->
                                        viewModel.updateLocation(name, pin)
                                    },
                                    onLogVitals = { bp, pulse ->
                                        viewModel.logVitals(bp, pulse)
                                    },
                                    onRescheduleAppointment = { appt ->
                                        appointmentToReschedule = appt
                                    },
                                    onShowToast = { viewModel.showToast(it) }
                                )

                                BottomTab.DOCTORS -> DoctorSearchScreen(
                                    doctors = doctors,
                                    selectedSpecialty = selectedSpecialty,
                                    searchQuery = searchQuery,
                                    onSelectSpecialty = { viewModel.selectSpecialtyForSearch(it) },
                                    onSearchQueryChange = { viewModel.updateDoctorSearchQuery(it) },
                                    onToggleBookmark = { viewModel.toggleDoctorBookmark(it) },
                                    onBookDoctor = { doctorId ->
                                        navController.navigate(Routes.booking(doctorId))
                                    }
                                )

                                BottomTab.REMINDERS -> MedicationReminderScreen(
                                    medications = medications,
                                    onMarkTaken = { viewModel.markMedicationTaken(it) },
                                    onToggleReminder = { viewModel.toggleMedicationReminder(it) },
                                    onOrderRefill = { viewModel.orderMedicationRefill(it) },
                                    onAddMedication = { name, dose, tag, slot, sched ->
                                        viewModel.addMedication(name, dose, tag, slot, sched)
                                    },
                                    onShowToast = { viewModel.showToast(it) }
                                )

                                BottomTab.RECORDS -> MedicalRecordsScreen(
                                    records = records,
                                    onAddRecord = { cat, title, provider, status ->
                                        viewModel.addMedicalRecord(cat, title, provider, status)
                                    },
                                    onNavigateToReminders = { currentTab = BottomTab.REMINDERS },
                                    onShowToast = { viewModel.showToast(it) }
                                )

                                BottomTab.PROFILE -> PatientProfileScreen(
                                    profile = profile,
                                    biometricLockEnabled = biometricEnabled,
                                    onToggleBiometricLock = { viewModel.setBiometricLock(it) },
                                    onUpdateProfileDetails = { name, blood, phone, rel ->
                                        viewModel.updateProfileDetails(name, blood, phone, rel)
                                    },
                                    onSignOut = {
                                        currentTab = BottomTab.HOME
                                        viewModel.signOut()
                                    },
                                    onShowToast = { viewModel.showToast(it) }
                                )
                            }
                        }
                    }
                }
            }
        }

        composable(
            route = Routes.BOOKING,
            arguments = listOf(navArgument("doctorId") { type = NavType.StringType })
        ) { backStackEntry ->
            val doctorId = backStackEntry.arguments?.getString("doctorId") ?: "dr_ananya"
            val doctor = doctors.firstOrNull { it.id == doctorId } ?: SeedData.doctors.first()

            AppointmentBookingScreen(
                doctor = doctor,
                profile = profile,
                onBackClick = { navController.popBackStack() },
                onConfirmBooking = { doc, dateLabel, monthLabel, dayNum, weekday, timeSlot, mode, fee, patientName, reason, onBooked ->
                    viewModel.bookAppointment(
                        doctor = doc,
                        dateLabel = dateLabel,
                        monthLabel = monthLabel,
                        dayNumber = dayNum,
                        weekdayLabel = weekday,
                        timeSlot = timeSlot,
                        consultationMode = mode,
                        fee = fee,
                        patientName = patientName,
                        reason = reason,
                        onBooked = onBooked
                    )
                },
                onShowToast = { viewModel.showToast(it) }
            )
        }
    }

    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Care Alerts & Updates", style = MaterialTheme.typography.headlineSmall, color = Primary)
                NotificationItem(
                    icon = Icons.Filled.EventAvailable,
                    title = "Appointment Confirmed",
                    subtitle = appointments.firstOrNull()?.let {
                        "${it.doctorName} • ${it.dateLabel} at ${it.timeSlot}"
                    } ?: "Check your upcoming consultations",
                    onClick = {
                        showNotificationsSheet = false
                        currentTab = BottomTab.HOME
                    }
                )
                NotificationItem(
                    icon = Icons.Filled.LocalPharmacy,
                    title = "Medication Reminder: Afternoon Dose",
                    subtitle = "Multivitamin B-Complex due after lunch at 1:30 PM",
                    onClick = {
                        showNotificationsSheet = false
                        currentTab = BottomTab.REMINDERS
                    }
                )
                NotificationItem(
                    icon = Icons.Filled.Verified,
                    title = "ABHA Health Locker Synced",
                    subtitle = "Lipid Profile reviewed by Dr. Ananya Sharma",
                    onClick = {
                        showNotificationsSheet = false
                        currentTab = BottomTab.RECORDS
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    appointmentToReschedule?.let { appt ->
        val dateChoices = remember {
            listOf(
                Triple("Fri, 25 Oct", "OCT", "25" to "Fri"),
                Triple("Sat, 26 Oct", "OCT", "26" to "Sat"),
                Triple("Mon, 28 Oct", "OCT", "28" to "Mon")
            )
        }
        val slotChoices = remember { listOf("09:30 AM", "11:15 AM", "04:30 PM", "06:00 PM") }
        var pickedDate by remember { mutableStateOf(dateChoices.first()) }
        var pickedSlot by remember { mutableStateOf(slotChoices.first()) }

        AlertDialog(
            onDismissRequest = { appointmentToReschedule = null },
            title = { Text("Reschedule ${appt.doctorName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Select a new date", style = MaterialTheme.typography.labelMedium, color = Primary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        dateChoices.forEach { choice ->
                            FilterChip(
                                selected = pickedDate == choice,
                                onClick = { pickedDate = choice },
                                label = { Text(choice.first) }
                            )
                        }
                    }
                    Text("Select a new time slot", style = MaterialTheme.typography.labelMedium, color = Primary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        slotChoices.forEach { slot ->
                            FilterChip(
                                selected = pickedSlot == slot,
                                onClick = { pickedSlot = slot },
                                label = { Text(slot) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.rescheduleAppointment(
                            appointmentId = appt.id,
                            dateLabel = pickedDate.first,
                            monthLabel = pickedDate.second,
                            dayNumber = pickedDate.third.first,
                            weekdayLabel = pickedDate.third.second,
                            timeSlot = pickedSlot
                        )
                        appointmentToReschedule = null
                    }
                ) {
                    Text("Confirm New Slot")
                }
            },
            dismissButton = {
                TextButton(onClick = { appointmentToReschedule = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun NotificationItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Secondary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, color = Primary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            }
        }
    }
}
