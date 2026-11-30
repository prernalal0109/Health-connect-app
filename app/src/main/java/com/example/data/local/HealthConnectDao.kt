package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthConnectDao {

    // Patient Profile
    @Query("SELECT * FROM patient_profile WHERE id = 1")
    fun observeProfile(): Flow<PatientProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PatientProfileEntity)

    @Query("UPDATE patient_profile SET locationName = :locationName, locationPin = :locationPin WHERE id = 1")
    suspend fun updateLocation(locationName: String, locationPin: String)

    @Query("UPDATE patient_profile SET lastBp = :bp, restingPulse = :pulse WHERE id = 1")
    suspend fun updateVitals(bp: String, pulse: Int)

    @Query("UPDATE patient_profile SET fullName = :fullName, bloodGroup = :bloodGroup, emergencyContactPhone = :emergencyPhone, emergencyContactRelation = :emergencyRelation WHERE id = 1")
    suspend fun updateProfileDetails(
        fullName: String,
        bloodGroup: String,
        emergencyPhone: String,
        emergencyRelation: String
    )

    // Doctors
    @Query("SELECT * FROM doctors")
    fun observeDoctors(): Flow<List<DoctorEntity>>

    @Query("SELECT * FROM doctors WHERE id = :doctorId LIMIT 1")
    fun observeDoctorById(doctorId: String): Flow<DoctorEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoctors(doctors: List<DoctorEntity>)

    @Query("UPDATE doctors SET isBookmarked = :bookmarked WHERE id = :doctorId")
    suspend fun setDoctorBookmarked(doctorId: String, bookmarked: Boolean)

    // Appointments
    @Query("SELECT * FROM appointments ORDER BY createdAtMillis DESC")
    fun observeAppointments(): Flow<List<AppointmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: AppointmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointments(appointments: List<AppointmentEntity>)

    @Query("UPDATE appointments SET dateLabel = :dateLabel, monthLabel = :monthLabel, dayNumber = :dayNumber, weekdayLabel = :weekdayLabel, timeSlot = :timeSlot WHERE id = :appointmentId")
    suspend fun rescheduleAppointment(
        appointmentId: Int,
        dateLabel: String,
        monthLabel: String,
        dayNumber: String,
        weekdayLabel: String,
        timeSlot: String
    )

    @Query("UPDATE appointments SET status = :status WHERE id = :appointmentId")
    suspend fun updateAppointmentStatus(appointmentId: Int, status: String)

    // Medical Records
    @Query("SELECT * FROM medical_records ORDER BY createdAtMillis DESC")
    fun observeMedicalRecords(): Flow<List<MedicalRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicalRecord(record: MedicalRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicalRecords(records: List<MedicalRecordEntity>)

    // Medications
    @Query("SELECT * FROM medications ORDER BY id ASC")
    fun observeMedications(): Flow<List<MedicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(medication: MedicationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedications(medications: List<MedicationEntity>)

    @Query("UPDATE medications SET isTaken = :isTaken, takenTimeLabel = :takenTimeLabel WHERE id = :medicationId")
    suspend fun markMedicationTaken(medicationId: Int, isTaken: Boolean, takenTimeLabel: String?)

    @Query("UPDATE medications SET reminderEnabled = :enabled WHERE id = :medicationId")
    suspend fun toggleMedicationReminder(medicationId: Int, enabled: Boolean)

    @Query("UPDATE medications SET isRefillLow = 0, tabletsRemaining = 30, refillDaysLeft = 30 WHERE id = :medicationId")
    suspend fun fulfillMedicationRefill(medicationId: Int)
}
