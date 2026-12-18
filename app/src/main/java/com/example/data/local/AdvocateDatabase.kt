package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.CaseDao
import com.example.data.local.dao.ChamberDao
import com.example.data.local.dao.ClientDao
import com.example.data.local.dao.DocumentDao
import com.example.data.local.dao.HearingDao
import com.example.data.local.dao.NoteDao
import com.example.data.local.dao.TaskAndReminderDao
import com.example.data.local.entity.AuditLogEntity
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.CasePartyEntity
import com.example.data.local.entity.ChamberEntity
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.DocumentEntity
import com.example.data.local.entity.DocumentVersionEntity
import com.example.data.local.entity.HearingEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.OrderEntity
import com.example.data.local.entity.ReminderEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.UserEntity

@Database(
    entities = [
        ChamberEntity::class,
        UserEntity::class,
        ClientEntity::class,
        CaseEntity::class,
        CasePartyEntity::class,
        HearingEntity::class,
        OrderEntity::class,
        DocumentEntity::class,
        DocumentVersionEntity::class,
        NoteEntity::class,
        TaskEntity::class,
        ReminderEntity::class,
        AuditLogEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AdvocateDatabase : RoomDatabase() {
    abstract fun chamberDao(): ChamberDao
    abstract fun clientDao(): ClientDao
    abstract fun caseDao(): CaseDao
    abstract fun hearingDao(): HearingDao
    abstract fun documentDao(): DocumentDao
    abstract fun noteDao(): NoteDao
    abstract fun taskAndReminderDao(): TaskAndReminderDao

    companion object {
        @Volatile
        private var INSTANCE: AdvocateDatabase? = null

        fun getInstance(context: Context): AdvocateDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AdvocateDatabase::class.java,
                    "advocate_desk_v1.db",
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
