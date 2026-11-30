package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        PatientProfileEntity::class,
        DoctorEntity::class,
        AppointmentEntity::class,
        MedicalRecordEntity::class,
        MedicationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HealthConnectDatabase : RoomDatabase() {
    abstract fun dao(): HealthConnectDao

    companion object {
        @Volatile
        private var INSTANCE: HealthConnectDatabase? = null

        fun getInstance(context: Context): HealthConnectDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(appContext: Context): HealthConnectDatabase {
            return Room.databaseBuilder(
                appContext,
                HealthConnectDatabase::class.java,
                "healthconnect.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            populateSeedData(getInstance(appContext).dao())
                        }
                    }
                })
                .build()
        }

        suspend fun populateSeedData(dao: HealthConnectDao) {
            dao.upsertProfile(SeedData.defaultProfile)
            dao.insertDoctors(SeedData.doctors)
            dao.insertAppointments(SeedData.appointments)
            dao.insertMedicalRecords(SeedData.medicalRecords)
            dao.insertMedications(SeedData.medications)
        }
    }
}
