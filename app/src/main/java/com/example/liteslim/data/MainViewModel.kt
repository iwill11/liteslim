package com.example.liteslim.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = LiteSlimRepository(LiteSlimDatabase.get(app))
    private val today = DateUtil.today()

    private val _steps = MutableStateFlow(0)

    val homeState: StateFlow<HomeViewState> = combine(
        repository.homeState(today),
        _steps
    ) { state, steps -> state.copy(stepsToday = steps) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeViewState())

    /** 由计步器回调更新今日步数。 */
    fun updateSteps(count: Int) { _steps.value = count }

    fun addFood(name: String, meal: String, calories: Int, carbs: Int, protein: Int, fat: Int) {
        viewModelScope.launch {
            repository.addFood(
                FoodEntry(
                    date = today, mealType = meal, name = name,
                    calories = calories, carbs = carbs, protein = protein, fat = fat
                )
            )
        }
    }

    fun deleteFood(entry: FoodEntry) = viewModelScope.launch { repository.deleteFood(entry) }

    fun addExercise(type: String, durationMin: Int, calories: Int) {
        viewModelScope.launch {
            repository.addExercise(
                ExerciseEntry(date = today, type = type, durationMin = durationMin, calories = calories)
            )
        }
    }

    fun deleteExercise(entry: ExerciseEntry) = viewModelScope.launch { repository.deleteExercise(entry) }

    fun addWeight(kg: Double) {
        viewModelScope.launch { repository.addWeight(WeightEntry(date = today, weightKg = kg)) }
    }

    fun addWater() = viewModelScope.launch { repository.addWater(today) }
    fun removeWater() = viewModelScope.launch { repository.removeWater(today) }

    fun saveProfile(profile: UserProfile) = viewModelScope.launch { repository.saveProfile(profile) }

    fun resetAll() = viewModelScope.launch { repository.resetAll() }
}
