#!/usr/bin/env python3
"""
下载 TFLite 模型与标签到 app/src/main/assets/。

用法：
  python tools/download_model.py --model-url <.tflite直链> --labels-url <labels.txt直链>

若不传参数，则打印获取模型的指引（不自动猜测 URL，避免下载到错误模型）。

说明：
- 本脚本只依赖 Python 标准库（urllib）。
- 下载后文件落盘到 assets/food_model.tflite 与 assets/food_labels.txt，
  文件名必须与此一致（FoodClassifier.kt 中写死）。
- 模型输入约定：RGB、尺寸方形（224 或 300 均可，代码自动读取输入 shape）、
  输出为一维分数数组，索引与 labels.txt 行号一致。
"""
import argparse
import os
import sys
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "app", "src", "main", "assets")
MODEL_OUT = os.path.join(ASSETS, "food_model.tflite")
LABELS_OUT = os.path.join(ASSETS, "food_labels.txt")


def download(url: str, dest: str):
    print(f"下载 {url} -> {dest}")
    req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(req, timeout=120) as resp, open(dest, "wb") as f:
        total = 0
        while True:
            chunk = resp.read(1 << 20)
            if not chunk:
                break
            f.write(chunk)
            total += len(chunk)
    print(f"完成，大小 {total / 1024 / 1024:.2f} MB")


def main():
    parser = argparse.ArgumentParser(description="下载 TFLite 食物识别模型到 assets")
    parser.add_argument("--model-url", help=".tflite 模型直链")
    parser.add_argument("--labels-url", help="labels.txt 直链（可选，部分模型自带 metadata 可省略）")
    args = parser.parse_args()

    os.makedirs(ASSETS, exist_ok=True)

    if not args.model_url:
        print("未指定 --model-url。请先获取模型直链，例如：")
        print("  1) TensorFlow 官方入门模型（ImageNet 1000 类，含食物，适合跑通链路）")
        print("     打开 https://www.tensorflow.org/lite/examples/image_classification/overview")
        print("     在「Download starter model」处复制链接")
        print("  2) Kaggle Models 搜索 'food classification tflite' 获取食物专用模型")
        print("  3) 自建中餐模型见 tools/README.md")
        print()
        print("拿到直链后执行：")
        print("  python tools/download_model.py --model-url '<直链>' --labels-url '<标签直链>'")
        sys.exit(0)

    download(args.model_url, MODEL_OUT)
    if args.labels_url:
        download(args.labels_url, LABELS_OUT)
    else:
        print("未提供标签直链。若模型带 metadata，可用 Task Library；")
        print("本工程使用 Interpreter API，需手动提供 food_labels.txt（每行一个类别名）。")


if __name__ == "__main__":
    main()
