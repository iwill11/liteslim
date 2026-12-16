package com.example.liteslim.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtil {
    private val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun today(): String = fmt.format(Date())

    /** 把 yyyy-MM-dd 转成中文短标签，如 12-16。 */
    fun shortLabel(date: String): String = date.substring(5)
}
