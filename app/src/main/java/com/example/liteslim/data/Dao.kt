package com.example.liteslim.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LiteSlimDao {

    @Query("SELECT * FROM food_entries WHERE date = :date ORDER BY id ASC")
    fun foodsOn(date: String): Flow<List<FoodEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(entry: FoodEntry)

    @Delete
    suspend fun deleteFood(entry: FoodEntry)

    @Query("SELECT * FROM exercise_entries WHERE date = :date ORDER BY id ASC")
    fun exercisesOn(date: String): Flow<List<ExerciseEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(entry: ExerciseEntry)

    @Delete
    suspend fun deleteExercise(entry: ExerciseEntry)

    @Query("SELECT * FROM weight_entries ORDER BY date ASC")
    fun allWeights(): Flow<List<WeightEntry>>

    @Query("SELECT * FROM weight_entries WHERE date = :date ORDER BY id DESC LIMIT 1")
    suspend fun weightOn(date: String): WeightEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeight(entry: WeightEntry)

    @Query("SELECT COUNT(*) FROM water_entries WHERE date = :date")
    fun waterCountOn(date: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWater(entry: WaterEntry)

    @Query("DELETE FROM water_entries WHERE date = :date AND id IN (SELECT id FROM water_entries WHERE date = :date ORDER BY id DESC LIMIT 1)")
    suspend fun removeLastWater(date: String)

    @Query("DELETE FROM food_entries")
    suspend fun clearFoods()

    @Query("DELETE FROM exercise_entries")
    suspend fun clearExercises()

    @Query("DELETE FROM weight_entries")
    suspend fun clearWeights()

    @Query("DELETE FROM water_entries")
    suspend fun clearWaters()

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun profile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: UserProfile)
}
