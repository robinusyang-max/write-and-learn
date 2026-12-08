#!/usr/bin/env bash
set -euo pipefail

FONTS_DIR="./app/src/main/assets/fonts"
mkdir -p "$FONTS_DIR"

echo "正在从 Google Fonts 官方仓库（SIL OFL 开源协议）下载 6 款英文字体..."

curl -fL --retry 3 "https://github.com/google/fonts/raw/main/ofl/andika/Andika-Regular.ttf" \
  -o "$FONTS_DIR/Andika-Regular.ttf"

curl -fL --retry 3 "https://github.com/google/fonts/raw/main/ofl/patrickhand/PatrickHand-Regular.ttf" \
  -o "$FONTS_DIR/PatrickHand-Regular.ttf"

curl -fL --retry 3 "https://github.com/google/fonts/raw/main/ofl/kalam/Kalam-Regular.ttf" \
  -o "$FONTS_DIR/Kalam-Regular.ttf"

curl -fL --retry 3 "https://github.com/google/fonts/raw/main/ofl/caveat/Caveat%5Bwght%5D.ttf" \
  -o "$FONTS_DIR/Caveat-Regular.ttf"

curl -fL --retry 3 "https://github.com/google/fonts/raw/main/ofl/dancingscript/DancingScript%5Bwght%5D.ttf" \
  -o "$FONTS_DIR/DancingScript-Regular.ttf"

curl -fL --retry 3 "https://github.com/google/fonts/raw/main/ofl/indieflower/IndieFlower-Regular.ttf" \
  -o "$FONTS_DIR/IndieFlower-Regular.ttf"

ls -lh "$FONTS_DIR"
