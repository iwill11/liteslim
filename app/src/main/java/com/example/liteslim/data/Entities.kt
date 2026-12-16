package com.example.liteslim.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** 饮食记录：一天可多条（早/午/晚/加餐）。date 格式 yyyy-MM-dd。 */
@Entity(tableName = "food_entries")
data class FoodEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val mealType: String,
    val name: String,
    val calories: Int,
    val carbs: Int,
    val protein: Int,
    val fat: Int
)

/** 运动记录。 */
@Entity(tableName = "exercise_entries")
data class ExerciseEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val type: String,
    val durationMin: Int,
    val calories: Int
)

/** 体重记录：每天可记一次，趋势页按日期排序展示。 */
@Entity(tableName = "weight_entries")
data class WeightEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val weightKg: Double
)

/** 饮水记录：一天可多条，每条代表一杯。 */
@Entity(tableName = "water_entries")
data class WaterEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String
)
