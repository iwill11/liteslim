# 轻刻 LiteSlim

面向荣耀 500 Pro 的安卓减肥 APP · 原生 Kotlin + Jetpack Compose + Room。

> 第五步交付：拍照识餐模型**已内置**（EfficientNet-Lite0 INT8，SHA 校验通过）+ 推理链路修复，开箱即可实测；核心四页全部可用。
> 本机无 Android SDK，APK 由 GitHub Actions 云端构建。

## 一、已实现功能

- **拍照识餐** ⭐：调系统相机拍照 → TFLite 端侧识别 → 展示 Top-3 候选 → 热量自动估算、可手动修正 → 确认写入 Room。照片不上传云端。
  - **模型已内置**：EfficientNet-Lite0 INT8（5.4MB，SHA 校验通过）+ 1000 类标签，开箱即用，能识别披萨/汉堡/香蕉等约 40 类食物。
  - 通用模型**不识别中餐**；中餐需自建（见 `tools/README.md` 第三节）。实测步骤与排障见 `tools/README.md`。
- **今日页**：热量环形进度、三大营养素条、拍照入口、步数/体重/饮水指标——数据来自 Room，实时刷新。
- **记录页**：
  - 饮食：拍照识餐 或 手动添加（名称/餐次/热量/碳水/蛋白/脂肪）、删除，列表展示
  - 运动：添加（类型/时长/消耗）、删除
  - 体重：添加体重记录，趋势联动
  - 饮水：加一杯 / 减一杯
- **趋势页**：体重曲线（真实记录绘制，≥2 条才显示）、累计变化、距目标距离。
- **计步** ⭐：优先用系统计步传感器（`TYPE_STEP_COUNTER`，准确且极省电），无权限/无硬件时降级为加速度峰值检测；自动处理跨天归零与手机重启。只在 App 前台工作，不常驻后台。首次进入会申请活动识别权限。
- **我的页**：编辑昵称/性别/年龄/身高/目标体重/活动量/减重节奏/步数目标；按 **Mifflin-St Jeor** 公式实时计算 BMR → TDEE → 建议热量（TDEE − 缺口，下限 1200 kcal），首页目标热量随之变化；支持一键清空记录。
- **持久化**：Room 本地数据库 `liteslim.db`（v2），数据存在 App 私有目录，卸载才会清除；v1→v2 有迁移，升级不丢记录。

## 二、项目结构

```
liteslim/
├── app/src/main/java/com/example/liteslim/
│   ├── MainActivity.kt              # 入口 + 四 Tab + ViewModel 状态采集
│   ├── data/
│   │   ├── Entities.kt              # Room 四张表：饮食/运动/体重/饮水
│   │   ├── Dao.kt                   # 查询与增删改 + Flow
│   │   ├── Database.kt              # RoomDatabase 单例 + v1→v2 迁移
│   │   ├── UserProfile.kt           # 用户档案实体 + BMR 公式
│   │   ├── Repository.kt            # 聚合 HomeViewState（热量/营养素/BMR/TDEE）
│   │   ├── MainViewModel.kt         # 状态流 + 增删改 + 步数注入 + 档案保存
│   │   └── DateUtil.kt              # 日期工具
│   ├── ml/
│   │   ├── FoodClassifier.kt        # TFLite 推理引擎（模型缺失时降级）
│   │   └── FoodCalorieMap.kt        # 识别标签 → 热量/营养素映射
│   ├── sensor/
│   │   ├── StepTracker.kt           # 计步器（硬件计步优先 + 加速度降级）
│   │   └── StepStore.kt             # 步数持久化（跨天/重启归零）
│   └── ui/
│       ├── HomeScreen.kt            # 今日页（拍照入口 + 实时步数）
│       ├── RecordScreen.kt          # 记录页（含添加对话框 + 拍照入口）
│       ├── PhotoMealDialog.kt       # 拍照识餐对话框
│       ├── TrendScreen.kt           # 趋势页
│       ├── ProfileScreen.kt         # 我的页（档案 + 热量目标 + 数据管理）
│       └── theme/Theme.kt           # Teal 主题 + 深浅色
├── app/src/main/assets/             # 已内置 food_model.tflite + food_labels.txt（模型开箱即用）
├── tools/                           # 模型下载脚本 + 中餐模型训练指引
├── .github/workflows/ci.yml         # 云端自动构建 Debug APK
└── build.gradle / settings.gradle / gradle.properties
```

版本链：JDK 17 / Gradle 8.6 / AGP 8.4.0 / Kotlin 1.9.23 / Compose BOM 2024.06.00 / Room 2.6.1（DB v2）/ TFLite 2.17.0。模型：EfficientNet-Lite0 INT8（内置，5.4MB）。

## 三、云端编译出 APK（无需本地装 Android Studio）

本地 git 已初始化并完成首次提交（`41b08e6`），工作区干净，模型已入库。你只需建仓库并推送：

1. 在 GitHub 新建一个**空仓库**（不要勾选 README / .gitignore / license，保持完全空），名字如 `liteslim`。
2. 在工程目录执行（把 `<你的用户名>` 换成你的 GitHub 用户名）：
   ```bash
   cd liteslim
   git remote add origin https://github.com/<你的用户名>/liteslim.git
   git push -u origin main
   ```
   > 若提示登录，用 GitHub 账号的 Personal Access Token 作为密码（需要 `repo` 权限）。
3. 打开仓库 → **Actions** 标签，等 `build-debug-apk` 这个 workflow 跑完（约 3-6 分钟，全是绿勾）。
4. 进入该次运行页面，拉到最下方 **Artifacts** → 下载 `liteslim-debug-apk`（zip）→ 解压得 `app-debug.apk`。
5. 把 `app-debug.apk` 传到荣耀 500 Pro，在手机上点开安装（首次需允许「安装未知来源应用」）。

> 每次改代码后 `git add . && git commit -m "..." && git push` 会自动重新构建 APK。
> 若 Actions 出现红叉，点进去把报错日志复制给我，我来定位修复。

## 四、验收清单（装到手机上试）

1. 打开「今日」页，点「拍照记一餐」→ 弹出识餐对话框，**顶部不显示"模型未配置"**（模型已内置）。
2. 拍一张香蕉/橙子/披萨（单一、居中、光线足）→ 显示 Top-3 候选与置信度，如 `banana 92%`。
3. 已知食物自动填入热量/营养素 → 点选候选可切换 → 保存。非食物（如杯子）会提示手动填写。
4. 切到「今日」页，已摄入随保存的饮食变化；切到「趋势」页看体重曲线。
5. 饮水点「+」「-」验证杯数联动；杀掉 App 重开数据仍在。
6. 首次进入「今日」页会弹「活动识别」权限：授权后走路几分钟，步数随之增加；拒绝则自动用加速度计。
7. 切到「我的」页改身高/体重/活动量/节奏 → 返回看「今日」页目标热量随之变化。
8. 在「我的」页点「清空全部记录」→ 确认后各页数据归零，档案保留。

## 五、已知边界 / 下一步

- **中餐识别需自建模型**：内置模型是通用 ImageNet 类，认不出宫保鸡丁等中餐；自建路径与实测排障见 `tools/README.md`。
- **计步仅前台**：App 退到后台不记步（不申请后台常驻权限以省电护隐私）；跨天会自动从 0 重新计。荣耀 500 Pro 有硬件计步传感器，正常授权下走步即计数。
- 热量为**估算值**（按常见份量），可在识餐对话框手动修正；BMR 用 Mifflin-St Jeor 公式，仅供参考，不替代医学建议。
- 用系统相机拍照，用 `TakePicturePreview` 契约（缩略图，约几百 KB），推理在端侧；照片不上传。
- 未来可用 LiteRT 2.4.1 CompiledModel API 迁移到骁龙 NPU 加速（模型文件可复用）。
- 本机无 Android SDK/编译器，未执行真实编译；以 GitHub Actions 构建结果为准。
