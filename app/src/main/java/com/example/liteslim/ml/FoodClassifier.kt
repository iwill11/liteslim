package com.example.liteslim.ml

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.roundToInt

/** 单次识别结果：标签 + 置信度。 */
data class Classification(val label: String, val confidence: Float)

/**
 * 端侧食物分类器（EfficientNet-Lite0 INT8，ImageNet 1000 类）。
 *
 * 模型规格（来自 MediaPipe metadata，SHA 校验一致）：
 *  - 输入 images  [1,224,224,3] UINT8，量化 scale=0.012566 / zeroPoint=131
 *  - 归一化 mean=127, std=128（把像素映射到约 [-1,1]，再量化回 UINT8）
 *  - 输出 Softmax [1,1000] UINT8，量化 scale=0.00390625 / zeroPoint=0
 *  - food_labels.txt 为 1000 类，索引与输出一一对应
 *
 * 用手动量化而非 Support 库的隐式 Normalize，避免量化模型预处理错位。
 * 模型/标签缺失或损坏时 [available] = false，调用方优雅降级。
 */
class FoodClassifier(context: Context) {

    private var interpreter: Interpreter? = null
    private var labels: List<String> = emptyList()

    private var inputW = 224
    private var inputH = 224
    private var inputType: DataType = DataType.UINT8
    private var inputScale = 1f
    private var inputZero = 0
    private var outputType: DataType = DataType.UINT8
    private var outputScale = 1f
    private var outputZero = 0
    private var outputSize = 1000

    private var inputBuf: ByteBuffer? = null
    private var outputBuf: ByteBuffer? = null

    val available: Boolean get() = interpreter != null && labels.isNotEmpty()

    init {
        try {
            val model = FileUtil.loadMappedFile(context, MODEL_NAME)
            val options = Interpreter.Options().apply { setNumThreads(4) }
            val engine = Interpreter(model, options)

            val inTensor = engine.getInputTensor(0)
            inputType = inTensor.dataType()
            val inShape = inTensor.shape()          // [1, H, W, 3]
            inputH = if (inShape.size > 1) inShape[1] else 224
            inputW = if (inShape.size > 2) inShape[2] else 224
            val inQ = inTensor.quantizationParams()
            inputScale = inQ.scale
            inputZero = inQ.zeroPoint

            val outTensor = engine.getOutputTensor(0)
            outputType = outTensor.dataType()
            val outShape = outTensor.shape()        // [1, 1000]
            outputSize = if (outShape.isNotEmpty()) outShape[outShape.size - 1] else 1000
            val outQ = outTensor.quantizationParams()
            outputScale = outQ.scale
            outputZero = outQ.zeroPoint

            val loadedLabels = FileUtil.loadLabels(context, LABELS_NAME)
            // 标签数与输出类别数必须一致，否则索引错位，宁可降级
            if (loadedLabels.size < outputSize) {
                engine.close()
                interpreter = null
                labels = emptyList()
            } else {
                labels = loadedLabels
                interpreter = engine
                inputBuf = ByteBuffer.allocateDirect(inputH * inputW * 3 * dataTypeBytes(inputType))
                    .order(ByteOrder.nativeOrder())
                outputBuf = ByteBuffer.allocateDirect(outputSize * dataTypeBytes(outputType))
                    .order(ByteOrder.nativeOrder())
            }
        } catch (e: Exception) {
            // 模型缺失/格式错误：降级，不崩溃
            interpreter = null
            labels = emptyList()
        }
    }

    /**
     * 识别图片，返回置信度最高的 [topK] 个结果。
     * 模型不可用时返回空列表。
     */
    fun classify(bitmap: Bitmap, topK: Int = 3): List<Classification> {
        val engine = interpreter ?: return emptyList()
        val inBuf = inputBuf ?: return emptyList()
        val outBuf = outputBuf ?: return emptyList()
        try {
            inBuf.rewind()
            outBuf.rewind()
            fillInput(bitmap, inBuf)
            engine.run(inBuf, outBuf)

            outBuf.rewind()
            val scores = FloatArray(outputSize) { i -> readScore(outBuf, i) }

            return scores.indices
                .sortedByDescending { scores[it] }
                .take(topK.coerceAtMost(scores.size))
                .filter { scores[it] >= MIN_CONFIDENCE && it < labels.size }
                .map { Classification(labels[it], scores[it]) }
        } catch (e: Exception) {
            return emptyList()
        }
    }

    /** 缩放图片并按模型量化参数写入输入缓冲。 */
    private fun fillInput(bitmap: Bitmap, buf: ByteBuffer) {
        val scaled = Bitmap.createScaledBitmap(bitmap, inputW, inputH, true)
        val pixels = IntArray(inputW * inputH)
        scaled.getPixels(pixels, 0, inputW, 0, 0, inputW, inputH)
        for (argb in pixels) {
            writeChannel(buf, (argb shr 16) and 0xFF)  // R
            writeChannel(buf, (argb shr 8) and 0xFF)   // G
            writeChannel(buf, argb and 0xFF)           // B
        }
        if (scaled !== bitmap) scaled.recycle()
    }

    /** 每通道：normalize=(v-127)/128，再按输入量化参数编码。 */
    private fun writeChannel(buf: ByteBuffer, pixel: Int) {
        val normalized = (pixel - NORM_MEAN) / NORM_STD
        when (inputType) {
            DataType.UINT8 -> {
                val q = (normalized / inputScale).roundToInt() + inputZero
                buf.put(q.coerceIn(0, 255).toByte())
            }
            else -> buf.putFloat(normalized)
        }
    }

    /** 读取输出分数：UINT8 量化值反量化，FLOAT32 直接读。 */
    private fun readScore(buf: ByteBuffer, index: Int): Float = when (outputType) {
        DataType.UINT8 -> ((buf.get(index).toInt() and 0xFF) - outputZero) * outputScale
        else -> buf.getFloat(index * 4)
    }

    private fun dataTypeBytes(t: DataType) = if (t == DataType.FLOAT32) 4 else 1

    fun close() {
        interpreter?.close()
        interpreter = null
    }

    companion object {
        const val MODEL_NAME = "food_model.tflite"
        const val LABELS_NAME = "food_labels.txt"
        private const val NORM_MEAN = 127f
        private const val NORM_STD = 128f
        // ImageNet 通用模型对"食物"置信度普遍偏低，阈值不宜过高
        private const val MIN_CONFIDENCE = 0.02f
    }
}
