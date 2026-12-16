package com.example.liteslim.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.liteslim.data.DateUtil
import com.example.liteslim.data.HomeViewState
import com.example.liteslim.data.WeightEntry
import com.example.liteslim.ui.theme.Teal80

/**
 * 趋势页：体重曲线来自 Room 真实记录；空数据时展示引导。
 */
@Composable
fun TrendScreen(state: HomeViewState) {
    var selected by remember { mutableStateOf(1) }
    val weights = state.weights
    val weightValues = weights.map { it.weightKg }
    val current = weightValues.lastOrNull() ?: 0.0
    val first = weightValues.firstOrNull() ?: 0.0
    val totalLost = if (weightValues.size >= 2) first - current else 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text("趋势", fontSize = 20.sp, fontWeight = FontWeight.Medium)
        Text("坚持看得见，身体正在改变", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
        Spacer(Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("周", "月", "全部").forEachIndexed { index, label ->
                val active = selected == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) MaterialTheme.colorScheme.primary.copy(0.12f) else MaterialTheme.colorScheme.onSurface.copy(0.05f))
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, fontSize = 13.sp, color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(0.6f))
                }
                if (index < 2) Spacer(Modifier.width(6.dp))
            }
        }
        Spacer(Modifier.height(12.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Column {
                        Text("当前体重", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(if (weights.isEmpty()) "--" else String.format("%.1f", current), fontSize = 26.sp, fontWeight = FontWeight.Medium)
                            Text(" kg", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                        }
                    }
                    if (weights.size >= 2) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("▼ ${String.format("%.1f", totalLost)} kg", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                            Text("累计变化", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                if (weights.size >= 2) {
                    WeightChart(weights)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(DateUtil.shortLabel(weights.first().date), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                        Text(DateUtil.shortLabel(weights.last().date), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                    }
                } else {
                    Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                        Text("记录 2 次以上体重即可看到曲线", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.5f))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        if (weights.size >= 2) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary.copy(0.10f))
            ) {
                Row(Modifier.padding(14.dp)) {
                    Text("▲", fontSize = 14.sp, color = MaterialTheme.colorScheme.tertiary)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("趋势提示", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text(
                            if (totalLost > 0) "已累计下降 ${String.format("%.1f", totalLost)} kg，继续保持饮食与运动记录" else "近期体重略有上升，注意复查饮食结构",
                            fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f), lineHeight = 16.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            MiniStat("累计变化", "${String.format("%.1f", totalLost)} kg", Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            val remaining = (current - 55.0).coerceAtLeast(0.0)
            MiniStat("距目标(55kg)", if (weights.isEmpty()) "--" else "${String.format("%.1f", remaining)} kg", Modifier.weight(1f))
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun WeightChart(weights: List<WeightEntry>) {
    val lineColor = Teal80
    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
        val w = size.width
        val h = size.height
        val gridColor = androidx.compose.ui.graphics.Color.LightGray.copy(0.35f)
        for (i in 0..3) {
            val y = h * i / 3f
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
        }
        val values = weights.map { it.weightKg }
        val minV = values.minOrNull() ?: 60.0
        val maxV = values.maxOrNull() ?: 66.0
        val span = (maxV - minV).coerceAtLeast(0.1)
        val stepX = if (weights.size > 1) w / (weights.size - 1) else w
        val path = Path()
        weights.forEachIndexed { index, entry ->
            val x = stepX * index
            val y = h - ((entry.weightKg - minV) / span * h * 0.8f + h * 0.1f)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color = lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        val lastX = stepX * (weights.size - 1)
        val lastY = h - ((values.last() - minV) / span * h * 0.8f + h * 0.1f)
        drawCircle(lineColor, radius = 4.dp.toPx(), center = Offset(lastX, lastY))
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier) {
    Card(modifier = modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        }
    }
}
