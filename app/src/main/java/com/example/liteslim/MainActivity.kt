package com.example.liteslim

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.liteslim.data.MainViewModel
import com.example.liteslim.sensor.StepTracker
import com.example.liteslim.ui.HomeScreen
import com.example.liteslim.ui.PhotoMealDialog
import com.example.liteslim.ui.ProfileScreen
import com.example.liteslim.ui.RecordScreen
import com.example.liteslim.ui.TrendScreen
import com.example.liteslim.ui.theme.LiteSlimTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LiteSlimTheme {
                LiteSlimApp()
            }
        }
    }
}

@Composable
private fun LiteSlimApp() {
    val context = LocalContext.current
    val vm: MainViewModel = viewModel()
    val homeState by vm.homeState.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showPhotoDialog by remember { mutableStateOf(false) }
    val openPhoto = { showPhotoDialog = true }
    val items = listOf(
        "今日" to Icons.Filled.Home,
        "记录" to Icons.Filled.PhotoCamera,
        "趋势" to Icons.Filled.DateRange,
        "我的" to Icons.Filled.Person
    )

    // 计步器：申请权限 + 跟随页面生命周期启停，只在前台工作
    var stepPermissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val requestStepPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> stepPermissionGranted = granted }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !stepPermissionGranted) {
            requestStepPermission.launch(Manifest.permission.ACTIVITY_RECOGNITION)
        }
    }

    val stepTracker = remember(context, vm) { StepTracker(context) { count -> vm.updateSteps(count) } }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, stepPermissionGranted) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> stepTracker.start()
                Lifecycle.Event.ON_STOP -> stepTracker.stop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        // 权限刚授予时重新选择传感器（从加速度降级切回硬件计步）
        if (stepPermissionGranted) stepTracker.start()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stepTracker.stop()
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                items.forEachIndexed { index, (label, icon) ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (tab) {
                0 -> HomeScreen(homeState, onPhotoClick = openPhoto)
                1 -> RecordScreen(homeState, vm, onPhotoClick = openPhoto)
                2 -> TrendScreen(homeState)
                3 -> ProfileScreen(homeState, vm)
            }
        }
    }

    if (showPhotoDialog) {
        PhotoMealDialog(vm = vm, onDismiss = { showPhotoDialog = false })
    }
}
