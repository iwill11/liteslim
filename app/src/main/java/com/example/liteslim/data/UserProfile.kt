package com.example.liteslim.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 用户档案（单行表，id 固定为 1）。
 * 用于计算 BMR / TDEE / 每日热量目标与步数目标。
 */
@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val nickname: String = "小林",
    val gender: String = "女",            // 女 / 男
    val age: Int = 28,
    val heightCm: Int = 165,
    val targetWeightKg: Double = 55.0,
    val activityLevel: String = "轻体力",  // 久坐 / 轻体力 / 中体力 / 重体力
    val pace: String = "标准",             // 温和 / 标准 / 激进
    val stepGoal: Int = 8000
) {
    /** 活动系数：用于由 BMR 推 TDEE。 */
    val activityFactor: Double get() = when (activityLevel) {
        "久坐" -> 1.2
        "中体力" -> 1.55
        "重体力" -> 1.725
        else -> 1.375 // 轻体力
    }

    /** 每日热量缺口：温和 300 / 标准 500 / 激进 700 kcal。 */
    val deficit: Int get() = when (pace) {
        "温和" -> 300
        "激进" -> 700
        else -> 500
    }
}

/** Mifflin-St Jeor 基础代谢率（kcal/天）。 */
fun calcBmr(profile: UserProfile, weightKg: Double): Int {
    val base = 10 * weightKg + 6.25 * profile.heightCm - 5 * profile.age
    return (base + if (profile.gender == "男") 5 else -161).toInt()
}
