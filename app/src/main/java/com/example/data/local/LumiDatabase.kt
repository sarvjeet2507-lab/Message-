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
        ScheduledSmsEntity::class,
        DeletedMessageTombstoneEntity::class
    ],
    version = 4,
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

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `deleted_message_tombstones` (`dedupKey` TEXT NOT NULL, `deletedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`dedupKey`))"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE conversation_meta ADD COLUMN isArchived INTEGER NOT NULL DEFAULT 0"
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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
