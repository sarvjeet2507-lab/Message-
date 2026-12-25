package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ConversationMetaEntity::class,
        BlockedNumberEntity::class,
        CachedMessageEntity::class,
        ScheduledSmsEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class LumiDatabase : RoomDatabase() {
    abstract fun lumiDao(): LumiDao

    companion object {
        @Volatile
        private var INSTANCE: LumiDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE cached_messages ADD COLUMN deletedAtMillis INTEGER DEFAULT NULL"
                )
            }
        }

        fun getInstance(context: Context): LumiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LumiDatabase::class.java,
                    "lumi_messages.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
