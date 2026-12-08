#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="."
LIBS_DIR="$PROJECT_DIR/app/libs"
ASSETS_PIPER_DIR="$PROJECT_DIR/app/src/main/assets/piper_en_us"
TMP_DIR="/tmp/write_and_learn_piper_dl"

mkdir -p "$LIBS_DIR" "$ASSETS_PIPER_DIR" "$TMP_DIR"

echo "1/3 查询 k2-fsa/sherpa-onnx 最新官方 Android AAR..."
AAR_URL=$(curl -fsSL -H "User-Agent: WriteAndLearn-Setup" "https://api.github.com/repos/k2-fsa/sherpa-onnx/releases/latest" | python3 -c '
import json, re, sys
data = json.load(sys.stdin)
for asset in data.get("assets", []):
    name = asset.get("name", "")
    if re.fullmatch(r"sherpa-onnx-\d+\.\d+\.\d+\.aar", name):
        print(asset["browser_download_url"])
        break
')

if [ -z "$AAR_URL" ]; then
  echo "ERROR: 未在 latest release 中找到 sherpa-onnx-*.aar"
  exit 1
fi

AAR_NAME=$(basename "$AAR_URL")
echo "下载 AAR: $AAR_NAME"
curl -fL --retry 3 "$AAR_URL" -o "$LIBS_DIR/$AAR_NAME"

echo "2/3 下载官方 Piper 美式英文模型 (vits-piper-en_US-lessac-medium)..."
MODEL_TAR="$TMP_DIR/vits-piper-en_US-lessac-medium.tar.bz2"
curl -fL --retry 3 \
  "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/vits-piper-en_US-lessac-medium.tar.bz2" \
  -o "$MODEL_TAR"

echo "3/3 解压模型到 app/src/main/assets/piper_en_us/ ..."
tar -xjf "$MODEL_TAR" -C "$TMP_DIR"
MODEL_SRC="$TMP_DIR/vits-piper-en_US-lessac-medium"
cp -R "$MODEL_SRC"/* "$ASSETS_PIPER_DIR"/

echo "DONE:"
ls -lh "$LIBS_DIR"
ls -lh "$ASSETS_PIPER_DIR"
