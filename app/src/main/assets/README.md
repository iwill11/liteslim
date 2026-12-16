# 模型文件目录

本目录的两个文件**已内置**，无需下载，随 APK 一起打包：

- `food_model.tflite` —— EfficientNet-Lite0 INT8 模型（5.4MB，MediaPipe 官方标准版，SHA 校验一致）
- `food_labels.txt` —— ImageNet-1K 1000 类标签，每行一个，顺序 = 模型输出索引

## 说明

- 模型为通用 ImageNet 分类模型，能识别披萨、汉堡、香蕉、西兰花等约 40 类食物，**不识别中餐菜品**。
- 换中餐模型 / 实测步骤 / 排障：见工程根目录 `tools/README.md`。
- `.tflite` 已在 build.gradle 用 `aaptOptions { noCompress 'tflite' }` 排除压缩，保证推理直接读取。
- 没有这两个文件时 App 仍可构建安装，识餐功能降级为手动录入。
- 若把模型换成自建中餐模型，注意新模型的输入归一化参数可能与当前不同，需同步调整 `FoodClassifier.kt` 的 `NORM_MEAN/NORM_STD`。
