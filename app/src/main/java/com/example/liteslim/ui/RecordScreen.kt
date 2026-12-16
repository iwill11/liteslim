package com.example.liteslim.ui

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.liteslim.data.ExerciseEntry
import com.example.liteslim.data.FoodEntry
import com.example.liteslim.data.HomeViewState
import com.example.liteslim.data.MainViewModel

/**
 * 记录页：饮食/运动/体重/饮水四区，全部读写 Room，实时反映到首页与趋势。
 */
@Composable
fun RecordScreen(state: HomeViewState, vm: MainViewModel, onPhotoClick: () -> Unit = {}) {
    var showFoodDialog by remember { mutableStateOf(false) }
    var showExerciseDialog by remember { mutableStateOf(false) }
    var showWeightDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text("记录", fontSize = 20.sp, fontWeight = FontWeight.Medium)
        Text("每一次记录，都是向目标前进", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
        Spacer(Modifier.height(16.dp))

        // 饮食
        SectionHeader("饮食", "${state.foods.size} 条") { showFoodDialog = true }
        Button(onClick = onPhotoClick, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.PhotoCamera, contentDescription = "拍照识餐", modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("拍照识餐（自动识别热量）")
        }
        Spacer(Modifier.height(8.dp))
        if (state.foods.isEmpty()) {
            EmptyHint("还没有饮食记录，点右上角添加")
        } else {
            state.foods.forEach { entry ->
                RecordRow(
                    title = "${entry.mealType} · ${entry.name}",
                    subtitle = "碳水 ${entry.carbs}g · 蛋白 ${entry.protein}g · 脂肪 ${entry.fat}g",
                    value = "${entry.calories} kcal",
                    onDelete = { vm.deleteFood(entry) }
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        // 运动
        SectionHeader("运动", "${state.exercises.size} 条") { showExerciseDialog = true }
        if (state.exercises.isEmpty()) {
            EmptyHint("还没有运动记录，点右上角添加")
        } else {
            state.exercises.forEach { entry ->
                RecordRow(
                    title = entry.type,
                    subtitle = "${entry.durationMin} 分钟",
                    value = "${entry.calories} kcal",
                    onDelete = { vm.deleteExercise(entry) }
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        // 体重
        SectionHeader("体重", "当前 ${state.currentWeightKg} kg") { showWeightDialog = true }
        if (state.weights.isEmpty()) {
            EmptyHint("还没有体重记录，点右上角添加")
        } else {
            state.weights.takeLast(3).reversed().forEach { entry ->
                RecordRow(
                    title = entry.date,
                    subtitle = "体重记录",
                    value = "${entry.weightKg} kg",
                    onDelete = null
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        // 饮水
        SectionHeader("饮水", "${state.waterCups} 杯", null)
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("今日已喝 ${state.waterCups} 杯水", fontSize = 14.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.removeWater() }, enabled = state.waterCups > 0) {
                        Icon(Icons.Filled.Remove, contentDescription = "减一杯")
                    }
                    IconButton(onClick = { vm.addWater() }) {
                        Icon(Icons.Filled.Add, contentDescription = "加一杯")
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showFoodDialog) {
        FoodDialog(onDismiss = { showFoodDialog = false }, onConfirm = { name, meal, cal, carb, pro, fat ->
            vm.addFood(name, meal, cal, carb, pro, fat); showFoodDialog = false
        })
    }
    if (showExerciseDialog) {
        ExerciseDialog(onDismiss = { showExerciseDialog = false }, onConfirm = { type, dur, cal ->
            vm.addExercise(type, dur, cal); showExerciseDialog = false
        })
    }
    if (showWeightDialog) {
        WeightDialog(onDismiss = { showWeightDialog = false }, onConfirm = { kg ->
            vm.addWeight(kg); showWeightDialog = false
        })
    }
}

@Composable
private fun SectionHeader(title: String, meta: String, onAdd: (() -> Unit)?) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.width(8.dp))
        Text(meta, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
        Spacer(Modifier.weight(1f))
        if (onAdd != null) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(0.12f))
            ) {
                IconButton(onClick = onAdd) {
                    Icon(Icons.Filled.Add, contentDescription = "添加$title", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun EmptyHint(text: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Text(text, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.5f), modifier = Modifier.padding(14.dp))
    }
}

@Composable
private fun RecordRow(title: String, subtitle: String, value: String, onDelete: (() -> Unit)?) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
            }
            Text(value, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "删除", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun FoodDialog(onDismiss: () -> Unit, onConfirm: (String, String, Int, Int, Int, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var meal by remember { mutableStateOf("午餐") }
    var cal by remember { mutableStateOf("") }
    var carb by remember { mutableStateOf("") }
    var pro by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加饮食") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("食物名称") }, singleLine = true)
                Spacer(Modifier.height(6.dp))
                Row {
                    listOf("早餐", "午餐", "晚餐", "加餐").forEach { m ->
                        TextButton(onClick = { meal = m }) {
                            Text(m, color = if (meal == m) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(0.6f))
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                NumberField("热量 kcal", cal) { cal = it }
                Spacer(Modifier.height(6.dp))
                NumberField("碳水 g", carb) { carb = it }
                Spacer(Modifier.height(6.dp))
                NumberField("蛋白 g", pro) { pro = it }
                Spacer(Modifier.height(6.dp))
                NumberField("脂肪 g", fat) { fat = it }
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(
                    name.ifBlank { "未命名" }, meal,
                    cal.toIntOrNull() ?: 0, carb.toIntOrNull() ?: 0,
                    pro.toIntOrNull() ?: 0, fat.toIntOrNull() ?: 0
                )
            }) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun ExerciseDialog(onDismiss: () -> Unit, onConfirm: (String, Int, Int) -> Unit) {
    var type by remember { mutableStateOf("跑步") }
    var dur by remember { mutableStateOf("") }
    var cal by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加运动") },
        text = {
            Column {
                Row {
                    listOf("跑步", "健走", "力量", "其他").forEach { t ->
                        TextButton(onClick = { type = t }) {
                            Text(t, color = if (type == t) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(0.6f))
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                NumberField("时长 分钟", dur) { dur = it }
                Spacer(Modifier.height(6.dp))
                NumberField("消耗 kcal", cal) { cal = it }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(type, dur.toIntOrNull() ?: 0, cal.toIntOrNull() ?: 0) }) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun WeightDialog(onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var kg by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("记录体重") },
        text = { NumberField("体重 kg", kg) { kg = it } },
        confirmButton = {
            Button(onClick = { onConfirm(kg.toDoubleOrNull() ?: 0.0) }) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun NumberField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}
