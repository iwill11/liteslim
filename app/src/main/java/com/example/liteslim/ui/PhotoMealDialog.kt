package com.example.liteslim.ui

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.liteslim.data.MainViewModel
import com.example.liteslim.ml.FoodCalorieMap
import com.example.liteslim.ml.FoodClassifier

/**
 * 拍照识餐对话框：拍照 → 端侧识别 → 展示候选 → 修正 → 写入 Room。
 */
@Composable
fun PhotoMealDialog(vm: MainViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val classifier = remember { FoodClassifier(context) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var results by remember { mutableStateOf<List<com.example.liteslim.ml.Classification>>(emptyList()) }
    var recognizing by remember { mutableStateOf(false) }
    var selectedLabel by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var cal by remember { mutableStateOf("") }
    var carb by remember { mutableStateOf("") }
    var pro by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var meal by remember { mutableStateOf("午餐") }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { taken ->
        if (taken != null) {
            bitmap = taken
            recognizing = true
            results = classifier.classify(taken)
            recognizing = false
            val best = results.firstOrNull()
            if (best != null && FoodCalorieMap.isKnownFood(best.label)) {
                selectedLabel = best.label
                val est = FoodCalorieMap.lookup(best.label)
                name = est.displayName
                cal = est.calories.toString()
                carb = est.carbs.toString()
                pro = est.protein.toString()
                fat = est.fat.toString()
            } else {
                // 识别结果不是已知食物（通用 ImageNet 模型认得猫/车/餐具等）：
                // 保留候选标签供参考，但热量留空强制用户手填，避免存 0
                selectedLabel = best?.label ?: ""
                name = ""
                cal = ""; carb = ""; pro = ""; fat = ""
                if (best != null) {
                    Toast.makeText(context, "识别到「${best.label}」但非食物，请手动填写", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "未识别到食物或模型未配置，请手动填写", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = { classifier.close(); onDismiss() },
        title = { Text("拍照识餐") },
        text = {
            Column {
                if (!classifier.available) {
                    Text("注意：模型未配置，将使用手动录入", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                }
                bitmap?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "食物照片",
                        modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Button(onClick = { cameraLauncher.launch(null) }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (bitmap == null) "拍照" else "重拍")
                }
                Spacer(Modifier.height(8.dp))
                if (recognizing) {
                    Text("识别中...", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                }
                if (results.isNotEmpty()) {
                    Text("识别结果（点选采用）：", fontSize = 12.sp)
                    results.forEach { r ->
                        TextButton(onClick = {
                            selectedLabel = r.label
                            if (FoodCalorieMap.isKnownFood(r.label)) {
                                val est = FoodCalorieMap.lookup(r.label)
                                name = est.displayName
                                cal = est.calories.toString()
                                carb = est.carbs.toString()
                                pro = est.protein.toString()
                                fat = est.fat.toString()
                            } else {
                                name = r.label.replace('_', ' ')
                                cal = ""; carb = ""; pro = ""; fat = ""
                            }
                        }) {
                            Text("${FoodCalorieMap.lookup(r.label).displayName}  ${(r.confidence * 100).toInt()}%")
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("食物名称") }, singleLine = true)
                Row {
                    listOf("早餐", "午餐", "晚餐", "加餐").forEach { m ->
                        TextButton(onClick = { meal = m }) {
                            Text(m, color = if (meal == m) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(0.6f))
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    NumField("热量", cal, Modifier.weight(1f)) { cal = it }
                    Spacer(Modifier.width(6.dp))
                    NumField("碳水", carb, Modifier.weight(1f)) { carb = it }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    NumField("蛋白", pro, Modifier.weight(1f)) { pro = it }
                    Spacer(Modifier.width(6.dp))
                    NumField("脂肪", fat, Modifier.weight(1f)) { fat = it }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    vm.addFood(
                        name.trim(), meal,
                        cal.toIntOrNull() ?: 0, carb.toIntOrNull() ?: 0,
                        pro.toIntOrNull() ?: 0, fat.toIntOrNull() ?: 0
                    )
                    classifier.close()
                    onDismiss()
                } else {
                    Toast.makeText(context, "请填写食物名称", Toast.LENGTH_SHORT).show()
                }
            }) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = { classifier.close(); onDismiss() }) { Text("取消") }
        }
    )
}

@Composable
private fun NumField(label: String, value: String, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) },
        singleLine = true, modifier = modifier,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}
