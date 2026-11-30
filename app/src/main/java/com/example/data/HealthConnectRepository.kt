package com.example.data

import com.example.data.local.AppointmentEntity
import com.example.data.local.DoctorEntity
import com.example.data.local.HealthConnectDao
import com.example.data.local.MedicalRecordEntity
import com.example.data.local.MedicationEntity
import com.example.data.local.PatientProfileEntity
import com.example.data.local.SeedData
import com.example.data.local.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow

class HealthConnectRepository(
    private val dao: HealthConnectDao,
    private val prefs: UserPreferencesRepository
) {
    val isLoggedIn: Flow<Boolean> = prefs.isLoggedIn
    val biometricLockEnabled: Flow<Boolean> = prefs.biometricLockEnabled

    fun observeProfile(): Flow<PatientProfileEntity?> = dao.observeProfile()
    fun observeDoctors(): Flow<List<DoctorEntity>> = dao.observeDoctors()
    fun observeDoctorById(doctorId: String): Flow<DoctorEntity?> = dao.observeDoctorById(doctorId)
    fun observeAppointments(): Flow<List<AppointmentEntity>> = dao.observeAppointments()
    fun observeMedicalRecords(): Flow<List<MedicalRecordEntity>> = dao.observeMedicalRecords()
    fun observeMedications(): Flow<List<MedicationEntity>> = dao.observeMedications()

    suspend fun signIn() {
        prefs.setLoggedIn(true)
    }

    suspend fun signOut() {
        prefs.setLoggedIn(false)
    }

    suspend fun setBiometricLock(enabled: Boolean) {
        prefs.setBiometricLockEnabled(enabled)
    }

    suspend fun saveRegisteredPatient(
        fullName: String,
        mobileNumber: String,
        dob: String,
        gender: String,
        bloodGroup: String,
        emergencyPhone: String,
        emergencyRelation: String,
        abhaLinked: Boolean,
        abhaNumber: String
    ) {
        val current = SeedData.defaultProfile
        dao.upsertProfile(
            current.copy(
                fullName = fullName.ifBlank { current.fullName },
                mobileNumber = mobileNumber.ifBlank { current.mobileNumber },
                dob = dob.ifBlank { current.dob },
                gender = gender.ifBlank { current.gender },
                bloodGroup = bloodGroup.ifBlank { current.bloodGroup },
                emergencyContactPhone = emergencyPhone.ifBlank { current.emergencyContactPhone },
                emergencyContactRelation = emergencyRelation.ifBlank { current.emergencyContactRelation },
                abhaLinked = abhaLinked,
                abhaNumber = if (abhaLinked && abhaNumber.isNotBlank()) abhaNumber else current.abhaNumber
            )
        )
        prefs.setLoggedIn(true)
    }

    suspend fun updateProfileDetails(
        fullName: String,
        bloodGroup: String,
        emergencyPhone: String,
        emergencyRelation: String
    ) {
        dao.updateProfileDetails(fullName, bloodGroup, emergencyPhone, emergencyRelation)
    }

    suspend fun updateLocation(locationName: String, locationPin: String) {
        dao.updateLocation(locationName, locationPin)
    }

    suspend fun logVitals(bp: String, pulse: Int) {
        dao.updateVitals(bp, pulse)
    }

    suspend fun toggleDoctorBookmark(doctorId: String, currentBookmarked: Boolean) {
        dao.setDoctorBookmarked(doctorId, !currentBookmarked)
    }

    suspend fun bookAppointment(
        doctor: DoctorEntity,
        dateLabel: String,
        monthLabel: String,
        dayNumber: String,
        weekdayLabel: String,
        timeSlot: String,
        consultationMode: String,
        fee: Int,
        patientName: String,
        reason: String
    ): AppointmentEntity {
        val token = "HC-${(420..899).random()}"
        val entity = AppointmentEntity(
            doctorId = doctor.id,
            doctorName = doctor.name,
            doctorRole = doctor.title,
            hospitalName = doctor.hospitalName + ", Bengaluru",
            dateLabel = dateLabel,
            monthLabel = monthLabel,
            dayNumber = dayNumber,
            weekdayLabel = weekdayLabel,
            timeSlot = timeSlot,
            consultationMode = consultationMode,
            fee = fee,
            patientName = patientName,
            reason = reason.ifBlank { "Routine checkup" },
            status = "Confirmed",
            tokenNumber = token
        )
        val newId = dao.insertAppointment(entity).toInt()
        return entity.copy(id = newId)
    }

    suspend fun rescheduleAppointment(
        appointmentId: Int,
        dateLabel: String,
        monthLabel: String,
        dayNumber: String,
        weekdayLabel: String,
        timeSlot: String
    ) {
        dao.rescheduleAppointment(appointmentId, dateLabel, monthLabel, dayNumber, weekdayLabel, timeSlot)
    }

    suspend fun addMedicalRecord(
        category: String,
        title: String,
        providerAndDate: String,
        statusLabel: String
    ) {
        val typeBadge = when (category) {
            "Prescriptions" -> "DIGITAL PRESCRIPTION"
            "Discharge" -> "DISCHARGE SUMMARY"
            else -> "LAB REPORT"
        }
        val statusType = when {
            category == "Prescriptions" -> "RX"
            statusLabel.contains("Borderline", ignoreCase = true) -> "BORDERLINE"
            else -> "NORMAL"
        }
        dao.insertMedicalRecord(
            MedicalRecordEntity(
                category = category,
                typeBadge = typeBadge,
                title = title,
                providerAndDate = providerAndDate,
                statusLabel = statusLabel,
                statusType = statusType
            )
        )
    }

    suspend fun markMedicationTaken(medicationId: Int, timeLabel: String) {
        dao.markMedicationTaken(medicationId, isTaken = true, takenTimeLabel = timeLabel)
    }

    suspend fun toggleMedicationReminder(medicationId: Int, currentlyEnabled: Boolean) {
        dao.toggleMedicationReminder(medicationId, !currentlyEnabled)
    }

    suspend fun fulfillMedicationRefill(medicationId: Int) {
        dao.fulfillMedicationRefill(medicationId)
    }

    suspend fun addMedication(
        name: String,
        dosageInstructions: String,
        categoryTag: String,
        timeOfDay: String,
        scheduleTimeLabel: String
    ) {
        dao.insertMedication(
            MedicationEntity(
                name = name,
                dosageInstructions = dosageInstructions,
                categoryTag = categoryTag,
                timeOfDay = timeOfDay,
                scheduleTimeLabel = scheduleTimeLabel,
                isTaken = false,
                takenTimeLabel = null,
                reminderEnabled = true,
                isPrescribedVerified = true
            )
        )
    }
}
