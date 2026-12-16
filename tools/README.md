# 拍照识餐：模型与实测指引

## 一、模型已内置，开箱即用

`app/src/main/assets/` 下已经放好了经过校验的模型与标签，**无需再下载，push 代码即可用**：

| 文件 | 内容 | 校验 |
|---|---|---|
| `food_model.tflite` | EfficientNet-Lite0 **INT8** 量化版（MediaPipe 官方标准模型） | SHA-256 = `bc2ffe19...a34b16`，与官方一致 |
| `food_labels.txt` | ImageNet-1K 1000 类标签（每行一个，顺序 = 模型输出索引） | 1000 行 |

模型规格（决定 `FoodClassifier.kt` 的预处理）：
- 输入 `images` `[1,224,224,3]` UINT8，归一化 `mean=127 / std=128`
- 输出 `Softmax` `[1,1000]` UINT8（scale 0.00390625），索引直接对应标签行，**无 background 偏移**

> 这是通用 ImageNet 模型：能认出披萨、汉堡、香蕉、橙子、西兰花、冰淇淋等约 40 类食物，**认不出宫保鸡丁等中餐**（会识别成相近类或非食物）。中餐需要按第三节自建模型。

## 二、实测步骤（跑通链路）

1. 推送代码 → GitHub Actions 构建新 APK → 装到荣耀 500 Pro。Debug 包会带上 assets 里的模型（约 5MB）。
2. 打开 App → 「今日」页点「拍照记一餐」（或「记录」页饮食区的拍照按钮）。
3. 首次会请求相机权限，允许。
4. 拍一张**单一食物、居中、光线充足**的照片（如一个苹果、一块披萨）。
5. 观察：
   - 对话框顶部**不再显示**"模型未配置"红字 → 说明模型加载成功。
   - 照片下方出现「识别结果」候选，如 `披萨 87%`、`橙子 5%`…，热量/碳水/蛋白/脂肪自动填好。
   - 点选候选可切换；数值都能手动改。
6. 点「保存」→ 回「今日」页，热量环与营养素条随之变化 → **链路跑通**。

### 排障

| 现象 | 原因 / 处理 |
|---|---|
| 仍显示"模型未配置" | 模型没打进 APK：确认 assets 两文件在仓库里；CI 用的是最新代码。 |
| 识别结果是猫/车/杯子的名字，热量空着 | 拍的不是 ImageNet 食物类，或食物不居中。已知食物会自动填热量；非食物会提示手动填写——这是预期行为，不是 bug。 |
| 识别很慢（>1 秒） | 检查手机省电模式；int8 模型在骁龙上正常约 10-50ms。 |
| 候选置信度都很低（<10%） | 光线不足/多物体/食物太小。靠近、单一主体、光线充足重拍。 |
| 想验证模型是否真的加载 | 拍一张香蕉或橙子，应稳定识别为 `banana` / `orange`。 |

## 三、换成中餐模型（达到"识别宫保鸡丁"）

通用 ImageNet 模型不可能认出中餐。要真正识别中餐，需自建模型，路径如下：

1. **数据**：每类 200-500 张图，按类别分文件夹（如 `dataset/宫保鸡丁/`、`dataset/红烧肉/`）。可用公开中餐数据集或自行采集。
2. **训练**（有 Python + TensorFlow 的机器）：
   ```python
   from tflite_model_maker import image_classifier
   from tflite_model_maker.image_classifier import DataLoader
   data = DataLoader.from_folder('dataset/')
   model = image_classifier.create(data, model_spec_name='efficientnet_lite0')
   model.export(export_dir='export/')   # 产出 model.tflite + labels.txt
   ```
3. **替换**：把 `export/model.tflite`、`export/labels.txt` 覆盖 assets 里两个文件（保持文件名）。
   - 注意：Model Maker 导出的模型输入归一化通常是 `mean=127.5/std=127.5` 或 `[0,1]`，可能与当前 int8 模型不同。若识别结果乱，按导出文档调整 `FoodClassifier.kt` 里的 `NORM_MEAN`/`NORM_STD` 或 `writeChannel`。
4. **热量映射**：在 `FoodCalorieMap.kt` 补类别 → 热量（已预置宫保鸡丁、红烧肉等 10 余种中文类）。
5. **量化**：用 INT8 量化压缩到约 1/4 体积，骁龙 8 至尊版 NPU 加速明显。

## 四、可选：下载脚本

需要换模型时可用脚本（本机已验证 hf-mirror.com 可访问，Google 存储直连受限）：

```bash
# 下载标准 int8 模型（当前内置的就是它）
curl -L -o app/src/main/assets/food_model.tflite \
  "https://hf-mirror.com/litert-community/MediaPipe-ImageClassifier-EfficientNet-Lite0/resolve/main/efficientnet_lite0_int8.tflite"

# 或参数化脚本
python tools/download_model.py --model-url '<模型直链>' --labels-url '<标签直链>'
```

## 五、机制说明（代码侧）

- `FoodClassifier.kt` 用 Interpreter API + 手动量化：自动读输入 shape/量化参数，严格按 metadata 预处理；标签数与输出类数不符时降级，不崩溃。
- 模型缺失时 `available=false`，识餐界面提示"模型未配置"，手动记录照常可用——**没有模型也能构建安装 APK**。
- 端侧推理，照片不上传云端。
- 未来可用 LiteRT 2.4.1 CompiledModel API（`com.google.ai.edge.litert:litert:2.4.1`）迁移到骁龙 NPU，模型文件可复用。
