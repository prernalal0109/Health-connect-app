package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patient_profile")
data class PatientProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String,
    val mobileNumber: String,
    val dob: String,
    val gender: String,
    val bloodGroup: String,
    val emergencyContactPhone: String,
    val emergencyContactRelation: String,
    val abhaLinked: Boolean,
    val abhaNumber: String,
    val ageYears: Int,
    val carePassTier: String,
    val policyNumber: String,
    val bmi: String,
    val lastBp: String,
    val restingPulse: Int,
    val adherencePercent: Int,
    val locationName: String,
    val locationPin: String,
    val avatarUrl: String,
    val portraitUrl: String
)

@Entity(tableName = "doctors")
data class DoctorEntity(
    @PrimaryKey val id: String,
    val name: String,
    val title: String,
    val qualifications: String,
    val experienceYears: Int,
    val hospitalName: String,
    val hospitalAddress: String,
    val distanceKm: Double,
    val rating: Double,
    val reviewCountLabel: String,
    val inClinicFee: Int,
    val teleFee: Int,
    val specialty: String,
    val availableToday: Boolean,
    val availabilityBadgeText: String,
    val photoUrl: String,
    val isBookmarked: Boolean = false,
    val isFeatured: Boolean = false
)

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val doctorId: String,
    val doctorName: String,
    val doctorRole: String,
    val hospitalName: String,
    val dateLabel: String,
    val monthLabel: String,
    val dayNumber: String,
    val weekdayLabel: String,
    val timeSlot: String,
    val consultationMode: String,
    val fee: Int,
    val patientName: String,
    val reason: String,
    val status: String,
    val tokenNumber: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "medical_records")
data class MedicalRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // "Lab Reports", "Prescriptions", "Discharge"
    val typeBadge: String, // "LAB REPORT", "DIGITAL PRESCRIPTION", "DISCHARGE SUMMARY"
    val title: String,
    val providerAndDate: String,
    val statusLabel: String,
    val statusType: String, // "NORMAL", "BORDERLINE", "RX"
    val metric1Label: String? = null,
    val metric1Value: String? = null,
    val metric2Label: String? = null,
    val metric2Value: String? = null,
    val metric3Label: String? = null,
    val metric3Value: String? = null,
    val doctorNoteAuthor: String? = null,
    val doctorNoteText: String? = null,
    val doctorPhotoUrl: String? = null,
    val rxItemsCsv: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "medications")
data class MedicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val dosageInstructions: String,
    val categoryTag: String,
    val timeOfDay: String, // "Morning", "Afternoon", "Night"
    val scheduleTimeLabel: String,
    val isTaken: Boolean,
    val takenTimeLabel: String? = null,
    val reminderEnabled: Boolean = true,
    val isPrescribedVerified: Boolean = false,
    val isRefillLow: Boolean = false,
    val refillDaysLeft: Int = 0,
    val tabletsRemaining: Int = 0
)

data class HealthcareCenter(
    val id: String,
    val name: String,
    val category: String, // "hospitals" or "labs"
    val badgeText: String,
    val isHighlightBadge: Boolean,
    val rating: String,
    val reviewCount: String,
    val subtitle: String,
    val distanceAndLocation: String,
    val accreditationText: String,
    val actionLabel: String,
    val isSecondaryAction: Boolean,
    val phoneNumber: String?,
    val photoUrl: String
)

data class SpecialtySummary(
    val name: String,
    val shortName: String,
    val doctorCountLabel: String
)
