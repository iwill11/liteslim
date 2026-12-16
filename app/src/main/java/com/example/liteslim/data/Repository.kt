package com.example.liteslim.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/** 首页聚合视图：由当日饮食/运动/饮水 + 体重历史 + 用户档案实时计算得到。 */
data class HomeViewState(
    val foods: List<FoodEntry> = emptyList(),
    val exercises: List<ExerciseEntry> = emptyList(),
    val waterCups: Int = 0,
    val weights: List<WeightEntry> = emptyList(),
    val profile: UserProfile = UserProfile(),
    val stepsToday: Int = 0,
    val streakDays: Int = 12
) {
    val intakeCalories: Int get() = foods.sumOf { it.calories }
    val burnedCalories: Int get() = exercises.sumOf { it.calories }
    val goalCalories: Int get() = recommendedCalories
    val remainingCalories: Int get() = goalCalories + burnedCalories - intakeCalories
    val carbsGrams: Int get() = foods.sumOf { it.carbs }
    val proteinGrams: Int get() = foods.sumOf { it.protein }
    val fatGrams: Int get() = foods.sumOf { it.fat }
    val currentWeightKg: Double get() = weights.lastOrNull()?.weightKg ?: 62.4

    /** 基础代谢率：用最新体重计算。 */
    val bmr: Int get() = calcBmr(profile, currentWeightKg)
    /** 每日总消耗：BMR × 活动系数。 */
    val tdee: Int get() = (bmr * profile.activityFactor).toInt()
    /** 建议摄入：TDEE − 热量缺口，且不低于 1200 kcal 安全下限。 */
    val recommendedCalories: Int get() = (tdee - profile.deficit).coerceAtLeast(1200)
}

class LiteSlimRepository(private val dao: LiteSlimDao) {

    fun homeState(date: String): Flow<HomeViewState> = combine(
        dao.foodsOn(date),
        dao.exercisesOn(date),
        dao.waterCountOn(date),
        dao.allWeights(),
        dao.profile().map { it ?: UserProfile() }
    ) { foods, exercises, water, weights, profile ->
        HomeViewState(
            foods = foods,
            exercises = exercises,
            waterCups = water,
            weights = weights,
            profile = profile
        )
    }

    suspend fun addFood(entry: FoodEntry) = dao.insertFood(entry)
    suspend fun deleteFood(entry: FoodEntry) = dao.deleteFood(entry)

    suspend fun addExercise(entry: ExerciseEntry) = dao.insertExercise(entry)
    suspend fun deleteExercise(entry: ExerciseEntry) = dao.deleteExercise(entry)

    suspend fun addWeight(entry: WeightEntry) = dao.insertWeight(entry)

    suspend fun addWater(date: String) = dao.insertWater(WaterEntry(date = date))
    suspend fun removeWater(date: String) = dao.removeLastWater(date)

    suspend fun saveProfile(profile: UserProfile) = dao.saveProfile(profile)

    suspend fun resetAll() {
        dao.clearFoods()
        dao.clearExercises()
        dao.clearWeights()
        dao.clearWaters()
    }
}
