package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.HealthConnectRepository
import com.example.data.local.AppointmentEntity
import com.example.data.local.DoctorEntity
import com.example.data.local.MedicalRecordEntity
import com.example.data.local.MedicationEntity
import com.example.data.local.PatientProfileEntity
import com.example.data.local.SeedData
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HealthConnectViewModel(
    private val repository: HealthConnectRepository
) : ViewModel() {

    val isLoggedIn: StateFlow<Boolean?> = repository.isLoggedIn
        .map<Boolean, Boolean?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val biometricLockEnabled: StateFlow<Boolean> = repository.biometricLockEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val profile: StateFlow<PatientProfileEntity> = repository.observeProfile()
        .map { it ?: SeedData.defaultProfile }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SeedData.defaultProfile)

    val doctors: StateFlow<List<DoctorEntity>> = repository.observeDoctors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SeedData.doctors)

    val appointments: StateFlow<List<AppointmentEntity>> = repository.observeAppointments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SeedData.appointments)

    val records: StateFlow<List<MedicalRecordEntity>> = repository.observeMedicalRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SeedData.medicalRecords)

    val medications: StateFlow<List<MedicationEntity>> = repository.observeMedications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SeedData.medications)

    private val _selectedSpecialty = MutableStateFlow("Cardiology")
    val selectedSpecialty: StateFlow<String> = _selectedSpecialty.asStateFlow()

    private val _doctorSearchQuery = MutableStateFlow("Cardiologist")
    val doctorSearchQuery: StateFlow<String> = _doctorSearchQuery.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun showToast(message: String) {
        viewModelScope.launch {
            _toastMessage.value = message
            delay(2600)
            if (_toastMessage.value == message) {
                _toastMessage.value = null
            }
        }
    }

    fun dismissToast() {
        _toastMessage.value = null
    }

    fun signIn() {
        viewModelScope.launch {
            repository.signIn()
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
        }
    }

    fun setBiometricLock(enabled: Boolean) {
        viewModelScope.launch {
            repository.setBiometricLock(enabled)
            showToast(if (enabled) "Biometric lock enabled" else "Biometric lock disabled")
        }
    }

    fun registerPatient(
        fullName: String,
        mobileNumber: String,
        dob: String,
        gender: String,
        bloodGroup: String,
        emergencyPhone: String,
        emergencyRelation: String,
        abhaLinked: Boolean,
        abhaNumber: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            repository.saveRegisteredPatient(
                fullName = fullName,
                mobileNumber = mobileNumber,
                dob = dob,
                gender = gender,
                bloodGroup = bloodGroup,
                emergencyPhone = emergencyPhone,
                emergencyRelation = emergencyRelation,
                abhaLinked = abhaLinked,
                abhaNumber = abhaNumber
            )
            showToast("Profile created & verified!")
            onComplete()
        }
    }

    fun updateProfileDetails(
        fullName: String,
        bloodGroup: String,
        emergencyPhone: String,
        emergencyRelation: String
    ) {
        viewModelScope.launch {
            repository.updateProfileDetails(fullName, bloodGroup, emergencyPhone, emergencyRelation)
            showToast("Profile updated")
        }
    }

    fun updateLocation(locationName: String, locationPin: String) {
        viewModelScope.launch {
            repository.updateLocation(locationName, locationPin)
            showToast("Location updated to $locationName")
        }
    }

    fun logVitals(bp: String, pulse: Int) {
        viewModelScope.launch {
            repository.logVitals(bp, pulse)
            showToast("Vitals synced: BP $bp • $pulse bpm")
        }
    }

    fun selectSpecialtyForSearch(specialty: String) {
        _selectedSpecialty.value = specialty
        _doctorSearchQuery.value = if (specialty == "All") "" else specialty
    }

    fun updateDoctorSearchQuery(query: String) {
        _doctorSearchQuery.value = query
    }

    fun toggleDoctorBookmark(doctor: DoctorEntity) {
        viewModelScope.launch {
            repository.toggleDoctorBookmark(doctor.id, doctor.isBookmarked)
            showToast(
                if (!doctor.isBookmarked) "${doctor.name} bookmarked"
                else "Removed ${doctor.name} from bookmarks"
            )
        }
    }

    fun bookAppointment(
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
    ) {
        viewModelScope.launch {
            val created = repository.bookAppointment(
                doctor = doctor,
                dateLabel = dateLabel,
                monthLabel = monthLabel,
                dayNumber = dayNumber,
                weekdayLabel = weekdayLabel,
                timeSlot = timeSlot,
                consultationMode = consultationMode,
                fee = fee,
                patientName = patientName,
                reason = reason
            )
            onBooked(created)
        }
    }

    fun rescheduleAppointment(
        appointmentId: Int,
        dateLabel: String,
        monthLabel: String,
        dayNumber: String,
        weekdayLabel: String,
        timeSlot: String
    ) {
        viewModelScope.launch {
            repository.rescheduleAppointment(
                appointmentId, dateLabel, monthLabel, dayNumber, weekdayLabel, timeSlot
            )
            showToast("Appointment rescheduled to $dateLabel, $timeSlot")
        }
    }

    fun addMedicalRecord(
        category: String,
        title: String,
        providerAndDate: String,
        statusLabel: String
    ) {
        viewModelScope.launch {
            repository.addMedicalRecord(category, title, providerAndDate, statusLabel)
            showToast("Record added to ABHA Health Locker")
        }
    }

    fun markMedicationTaken(medication: MedicationEntity) {
        viewModelScope.launch {
            repository.markMedicationTaken(medication.id, "Just Now")
            showToast("${medication.name} logged. Keep shining!")
        }
    }

    fun toggleMedicationReminder(medication: MedicationEntity) {
        viewModelScope.launch {
            repository.toggleMedicationReminder(medication.id, medication.reminderEnabled)
            showToast(
                if (!medication.reminderEnabled) "Alarm active for ${medication.name}"
                else "${medication.name} alarm paused"
            )
        }
    }

    fun orderMedicationRefill(medication: MedicationEntity) {
        viewModelScope.launch {
            repository.fulfillMedicationRefill(medication.id)
            showToast("Refill ordered from Apollo Care Pharmacy")
        }
    }

    fun addMedication(
        name: String,
        dosageInstructions: String,
        categoryTag: String,
        timeOfDay: String,
        scheduleTimeLabel: String
    ) {
        viewModelScope.launch {
            repository.addMedication(name, dosageInstructions, categoryTag, timeOfDay, scheduleTimeLabel)
            showToast("$name added to schedule")
        }
    }

    companion object {
        fun provideFactory(repository: HealthConnectRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HealthConnectViewModel(repository) as T
                }
            }
    }
}
