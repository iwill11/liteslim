package com.example.liteslim.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.liteslim.data.HomeViewState

/**
 * 今日首页：数据全部来自 Room 聚合状态，记录后实时刷新。
 */
@Composable
fun HomeScreen(data: HomeViewState, onPhotoClick: () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("你好，${data.profile.nickname}", fontSize = 20.sp, fontWeight = FontWeight.Medium)
                Text("今天也要向目标靠近一点", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
            }
            StreakBadge(data.streakDays)
        }

        Spacer(Modifier.height(16.dp))
        CalorieCard(data)
        Spacer(Modifier.height(12.dp))
        NutrientCard(data)
        Spacer(Modifier.height(12.dp))
        PhotoEntry(onClick = onPhotoClick)
        Spacer(Modifier.height(12.dp))
        MetricRow(data)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun StreakBadge(days: Int) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(0.12f))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text("连续 $days 天", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun CalorieCard(data: HomeViewState) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(96.dp)) {
                    val stroke = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = androidx.compose.ui.graphics.Color.LightGray.copy(0.28f),
                        startAngle = 0f, sweepAngle = 360f, useCenter = false, style = stroke
                    )
                    val progress = (data.intakeCalories.toFloat() / data.goalCalories).coerceIn(0f, 1f)
                    drawArc(
                        color = androidx.compose.ui.graphics.Color(0xFF0FA98A),
                        startAngle = -90f, sweepAngle = 360f * progress, useCenter = false, style = stroke
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${data.remainingCalories}", fontSize = 20.sp, fontWeight = FontWeight.Medium)
                    Text("剩余 kcal", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                }
            }
            Spacer(Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("今日热量", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                InfoLine("已摄入", "${data.intakeCalories}")
                InfoLine("已消耗", "${data.burnedCalories}")
                InfoLine("目标", "${data.goalCalories}")
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
        Text(value, fontSize = 12.sp)
    }
}

@Composable
private fun NutrientCard(data: HomeViewState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("三大营养素", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
            Spacer(Modifier.height(12.dp))
            NutrientBar("碳水", data.carbsGrams, 200, MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(10.dp))
            NutrientBar("蛋白", data.proteinGrams, 110, MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(10.dp))
            NutrientBar("脂肪", data.fatGrams, 60, com.example.liteslim.ui.theme.Amber80)
        }
    }
}

@Composable
private fun NutrientBar(label: String, value: Int, target: Int, color: androidx.compose.ui.graphics.Color) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
            Text("${value}g", fontSize = 11.sp)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (value.toFloat() / target).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.onSurface.copy(0.08f)
        )
    }
}

@Composable
private fun PhotoEntry(onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(0.10f))
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.PhotoCamera, contentDescription = "拍照记餐", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("拍照记一餐", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text("对准食物，识别热量并记录", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
            }
            Text("›", fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.5f))
        }
    }
}

@Composable
private fun MetricRow(data: HomeViewState) {
    Row(modifier = Modifier.fillMaxWidth()) {
        MetricCard("${data.stepsToday}", "今日步数", Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        MetricCard(String.format("%.1f", data.currentWeightKg), "当前体重 kg", Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        MetricCard("${data.waterCups}", "饮水 杯", Modifier.weight(1f))
    }
}

@Composable
private fun MetricCard(value: String, label: String, modifier: Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(2.dp))
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f), textAlign = TextAlign.Center)
        }
    }
}
