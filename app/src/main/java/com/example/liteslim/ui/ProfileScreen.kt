package com.example.liteslim.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.liteslim.data.HomeViewState
import com.example.liteslim.data.MainViewModel
import com.example.liteslim.data.UserProfile

private enum class EditField { NICKNAME, GENDER, AGE, HEIGHT, TARGET_WEIGHT, ACTIVITY, PACE, STEP_GOAL }

/**
 * 我的页：个人档案编辑 + 目标热量计算展示 + 数据管理。
 */
@Composable
fun ProfileScreen(state: HomeViewState, vm: MainViewModel) {
    val profile = state.profile
    var editing by remember { mutableStateOf<EditField?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // 头部
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    profile.nickname.take(1),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.size(14.dp))
            Column {
                Text(profile.nickname, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                Text("已坚持 ${state.streakDays} 天", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
            }
        }
        Spacer(Modifier.height(16.dp))

        // 目标热量概览
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("每日热量目标", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                Spacer(Modifier.height(6.dp))
                Text("${state.recommendedCalories} kcal", fontSize = 26.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(10.dp))
                MetricLine("基础代谢 BMR", "${state.bmr} kcal")
                MetricLine("每日消耗 TDEE", "${state.tdee} kcal")
                MetricLine("热量缺口", "${profile.deficit} kcal")
                MetricLine("当前 / 目标体重", String.format("%.1f", state.currentWeightKg) + " / " + String.format("%.1f", profile.targetWeightKg) + " kg")
            }
        }
        Spacer(Modifier.height(12.dp))

        // 个人档案
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("个人档案", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                SettingRow("昵称", profile.nickname) { editing = EditField.NICKNAME }
                SettingRow("性别", profile.gender) { editing = EditField.GENDER }
                SettingRow("年龄", "${profile.age} 岁") { editing = EditField.AGE }
                SettingRow("身高", "${profile.heightCm} cm") { editing = EditField.HEIGHT }
                SettingRow("目标体重", String.format("%.1f", profile.targetWeightKg) + " kg") { editing = EditField.TARGET_WEIGHT }
            }
        }
        Spacer(Modifier.height(12.dp))

        // 计划设置
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("减重计划", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                SettingRow("活动量", profile.activityLevel) { editing = EditField.ACTIVITY }
                SettingRow("减重节奏", profile.pace) { editing = EditField.PACE }
                SettingRow("每日步数目标", "${profile.stepGoal} 步") { editing = EditField.STEP_GOAL }
                Spacer(Modifier.height(8.dp))
                Text(
                    "今日已走 ${state.stepsToday} / ${profile.stepGoal} 步",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(0.6f)
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = { showResetConfirm = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Text("清空全部记录")
        }
        Spacer(Modifier.height(24.dp))
    }

    editing?.let { field ->
        ProfileEditDialog(
            field = field,
            profile = profile,
            onDismiss = { editing = null },
            onSave = { updated ->
                vm.saveProfile(updated)
                editing = null
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("清空全部记录？") },
            text = { Text("饮食、运动、体重、饮水记录都会被删除，个人档案保留。此操作不可撤销。") },
            confirmButton = {
                TextButton(onClick = { vm.resetAll(); showResetConfirm = false }) {
                    Text("确认清空", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("取消") } }
        )
    }
}

@Composable
private fun MetricLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
        Text(value, fontSize = 12.sp)
    }
}

@Composable
private fun SettingRow(label: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.7f))
        Spacer(Modifier.weight(1f))
        Text(value, fontSize = 13.sp)
        Spacer(Modifier.size(4.dp))
        Icon(
            Icons.Filled.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(0.4f)
        )
    }
}

@Composable
private fun ProfileEditDialog(
    field: EditField,
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    val title = when (field) {
        EditField.NICKNAME -> "修改昵称"
        EditField.GENDER -> "选择性别"
        EditField.AGE -> "修改年龄"
        EditField.HEIGHT -> "修改身高"
        EditField.TARGET_WEIGHT -> "修改目标体重"
        EditField.ACTIVITY -> "选择活动量"
        EditField.PACE -> "选择减重节奏"
        EditField.STEP_GOAL -> "修改步数目标"
    }
    val options: List<String>? = when (field) {
        EditField.GENDER -> listOf("女", "男")
        EditField.ACTIVITY -> listOf("久坐", "轻体力", "中体力", "重体力")
        EditField.PACE -> listOf("温和", "标准", "激进")
        else -> null
    }

    if (options != null) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(title) },
            text = {
                Column {
                    options.forEach { option ->
                        Text(
                            option,
                            fontSize = 15.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val updated = when (field) {
                                        EditField.GENDER -> profile.copy(gender = option)
                                        EditField.ACTIVITY -> profile.copy(activityLevel = option)
                                        EditField.PACE -> profile.copy(pace = option)
                                        else -> profile
                                    }
                                    onSave(updated)
                                }
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } }
        )
        return
    }

    val initial = when (field) {
        EditField.NICKNAME -> profile.nickname
        EditField.AGE -> profile.age.toString()
        EditField.HEIGHT -> profile.heightCm.toString()
        EditField.TARGET_WEIGHT -> String.format("%.1f", profile.targetWeightKg)
        EditField.STEP_GOAL -> profile.stepGoal.toString()
        else -> ""
    }
    var text by remember(field) { mutableStateOf(initial) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            androidx.compose.material3.OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val updated = when (field) {
                    EditField.NICKNAME -> if (text.isNotBlank()) profile.copy(nickname = text.trim()) else profile
                    EditField.AGE -> text.toIntOrNull()?.let { profile.copy(age = it.coerceIn(10, 100)) } ?: profile
                    EditField.HEIGHT -> text.toIntOrNull()?.let { profile.copy(heightCm = it.coerceIn(120, 220)) } ?: profile
                    EditField.TARGET_WEIGHT -> text.toDoubleOrNull()?.let { profile.copy(targetWeightKg = it.coerceIn(30.0, 200.0)) } ?: profile
                    EditField.STEP_GOAL -> text.toIntOrNull()?.let { profile.copy(stepGoal = it.coerceIn(1000, 50000)) } ?: profile
                    else -> profile
                }
                onSave(updated)
            }) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
