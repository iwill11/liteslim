package com.example.liteslim.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FoodEntry::class, ExerciseEntry::class, WeightEntry::class, WaterEntry::class, UserProfile::class],
    version = 2,
    exportSchema = false
)
abstract class LiteSlimDatabase : RoomDatabase() {
    abstract fun dao(): LiteSlimDao

    companion object {
        /** 从 v1 升级到 v2：新增用户档案表，保留原有记录。 */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `user_profile` (" +
                        "`id` INTEGER NOT NULL, " +
                        "`nickname` TEXT NOT NULL, " +
                        "`gender` TEXT NOT NULL, " +
                        "`age` INTEGER NOT NULL, " +
                        "`heightCm` INTEGER NOT NULL, " +
                        "`targetWeightKg` REAL NOT NULL, " +
                        "`activityLevel` TEXT NOT NULL, " +
                        "`pace` TEXT NOT NULL, " +
                        "`stepGoal` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
            }
        }

        @Volatile
        private var INSTANCE: LiteSlimDatabase? = null

        fun get(context: Context): LiteSlimDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                LiteSlimDatabase::class.java,
                "liteslim.db"
            )
                .addMigrations(MIGRATION_1_2)
                .build().also { INSTANCE = it }
        }
    }
}
