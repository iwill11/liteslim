package com.example.liteslim.sensor

import android.content.Context
import com.example.liteslim.data.DateUtil

/**
 * 步数本地存储。
 *
 * 系统计步传感器返回的是「开机以来的累计步数」，不能直接当今日步数用，
 * 因此这里记录当日基线，用「当前累计 - 基线」得到今日步数；
 * 同时处理跨天归零与手机重启导致累计值变小的情况。
 */
class StepStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("liteslim_steps", Context.MODE_PRIVATE)

    private val today: String get() = DateUtil.today()

    /** 读取今日步数（跨天自动归零）。 */
    fun current(): Int =
        if (prefs.getString(KEY_DATE, "") == today) prefs.getInt(KEY_COUNT, 0) else 0

    /** 系统计步传感器上报开机累计值，转换为今日步数。 */
    fun onCounterRaw(raw: Int): Int {
        val storedDate = prefs.getString(KEY_DATE, "")
        val baseline = prefs.getInt(KEY_BASELINE, -1)
        val lastRaw = prefs.getInt(KEY_LAST_RAW, -1)

        val count = when {
            storedDate != today -> {
                // 新的一天：以当前累计值为基线，今日从 0 开始
                prefs.edit()
                    .putString(KEY_DATE, today)
                    .putInt(KEY_BASELINE, raw)
                    .putInt(KEY_LAST_RAW, raw)
                    .putInt(KEY_COUNT, 0)
                    .apply()
                0
            }
            lastRaw >= 0 && raw < lastRaw -> {
                // 手机重启，传感器累计值归零：重新设基线
                prefs.edit()
                    .putInt(KEY_BASELINE, raw)
                    .putInt(KEY_LAST_RAW, raw)
                    .putInt(KEY_COUNT, 0)
                    .apply()
                0
            }
            else -> {
                val value = if (baseline >= 0) (raw - baseline).coerceAtLeast(0) else 0
                prefs.edit()
                    .putInt(KEY_LAST_RAW, raw)
                    .putInt(KEY_COUNT, value)
                    .apply()
                value
            }
        }
        return count
    }

    /** 加速度降级方案：检测到一个波峰就加一步。 */
    fun addFallbackStep(): Int {
        val storedDate = prefs.getString(KEY_DATE, "")
        val count = if (storedDate == today) prefs.getInt(KEY_COUNT, 0) + 1 else 1
        prefs.edit()
            .putString(KEY_DATE, today)
            .putInt(KEY_COUNT, count)
            .apply()
        return count
    }

    private companion object {
        const val KEY_DATE = "step_date"
        const val KEY_BASELINE = "step_baseline"
        const val KEY_LAST_RAW = "step_last_raw"
        const val KEY_COUNT = "step_count"
    }
}
