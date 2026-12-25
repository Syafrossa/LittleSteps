package com.example.a211797_drnorizal_lab1.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [LearningActivityEntity::class],
    version = 2,
    exportSchema = false
)
abstract class LittleStepsDatabase : RoomDatabase() {

    abstract fun learningActivityDao(): LearningActivityDao

    companion object {

        @Volatile
        private var INSTANCE: LittleStepsDatabase? = null

        // PROJECT 2 - DATABASE MIGRATION
        private val MIGRATION_1_2 =
            object : Migration(1, 2) {

                override fun migrate(
                    db: SupportSQLiteDatabase
                ) {

                    db.execSQL(
                        "ALTER TABLE learning_activities " +
                                "ADD COLUMN photo BLOB"
                    )
                }
            }

        fun getDatabase(
            context: Context
        ): LittleStepsDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LittleStepsDatabase::class.java,
                    "littlesteps_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}