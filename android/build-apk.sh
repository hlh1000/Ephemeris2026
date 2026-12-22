#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-/opt/android-sdk}}"
BUILD_TOOLS_VERSION="${BUILD_TOOLS_VERSION:-35.0.0}"
PLATFORM_VERSION="${PLATFORM_VERSION:-android-35}"

BUILD_TOOLS="$ANDROID_SDK_ROOT/build-tools/$BUILD_TOOLS_VERSION"
ANDROID_JAR="$ANDROID_SDK_ROOT/platforms/$PLATFORM_VERSION/android.jar"

for tool in "$BUILD_TOOLS/aapt2" "$BUILD_TOOLS/d8" "$BUILD_TOOLS/zipalign" "$BUILD_TOOLS/apksigner" "$ANDROID_JAR"; do
  if [[ ! -e "$tool" ]]; then
    echo "Error: missing required Android SDK tool: $tool" >&2
    exit 1
  fi
done

BUILD_DIR="$SCRIPT_DIR/build"
GEN_DIR="$BUILD_DIR/gen"
OBJ_DIR="$BUILD_DIR/obj"
DEX_DIR="$BUILD_DIR/dex"
ASSETS_DIR="$BUILD_DIR/assets"
WWW_DIR="$ASSETS_DIR/www"
DIST_DIR="$REPO_ROOT/dist"
OUT_APK="$DIST_DIR/ephemeris-v1.6.10.1.apk"

KEYSTORE="${ANDROID_KEYSTORE:-$BUILD_DIR/debug.keystore}"
KEY_ALIAS="${ANDROID_KEY_ALIAS:-androiddebugkey}"
KEY_PASS="${ANDROID_KEY_PASS:-android}"

rm -rf "$BUILD_DIR"
mkdir -p "$GEN_DIR" "$OBJ_DIR" "$DEX_DIR" "$WWW_DIR" "$DIST_DIR"

echo "[1/6] Staging offline web assets..."
cp "$REPO_ROOT/index.html" "$WWW_DIR/"
node "$SCRIPT_DIR/inject-widget-sync.mjs" "$WWW_DIR/index.html"
cp "$REPO_ROOT/manifest.json" "$WWW_DIR/"
cp "$REPO_ROOT/icon.svg" "$WWW_DIR/"
cp "$REPO_ROOT/icon-192.png" "$WWW_DIR/"
cp "$REPO_ROOT/icon-512.png" "$WWW_DIR/"
mkdir -p "$WWW_DIR/vendor"
cp -r "$REPO_ROOT/vendor/swisseph" "$WWW_DIR/vendor/"

echo "[2/6] Compiling and linking Android resources..."
"$BUILD_TOOLS/aapt2" compile --dir "$SCRIPT_DIR/res" -o "$BUILD_DIR/res.zip"
"$BUILD_TOOLS/aapt2" link \
  -o "$BUILD_DIR/app-unsigned-unaligned.apk" \
  -I "$ANDROID_JAR" \
  --manifest "$SCRIPT_DIR/AndroidManifest.xml" \
  --java "$GEN_DIR" \
  -A "$ASSETS_DIR" \
  "$BUILD_DIR/res.zip"

echo "[3/6] Compiling Java sources..."
mapfile -t JAVA_FILES < <(find "$SCRIPT_DIR/src" "$GEN_DIR" -name '*.java')
javac --release 11 -classpath "$ANDROID_JAR" -d "$OBJ_DIR" "${JAVA_FILES[@]}"

echo "[4/6] Converting bytecode to DEX..."
mapfile -t CLASS_FILES < <(find "$OBJ_DIR" -name '*.class')
"$BUILD_TOOLS/d8" --lib "$ANDROID_JAR" --min-api 24 --output "$DEX_DIR" "${CLASS_FILES[@]}"

echo "[5/6] Packaging and aligning APK..."
(
  cd "$DEX_DIR"
  zip -q -u "$BUILD_DIR/app-unsigned-unaligned.apk" classes.dex
)
"$BUILD_TOOLS/zipalign" -f -p 4 "$BUILD_DIR/app-unsigned-unaligned.apk" "$BUILD_DIR/app-unsigned-aligned.apk"

echo "[6/6] Signing and verifying APK..."
if [[ ! -f "$KEYSTORE" ]]; then
  keytool -genkeypair \
    -keystore "$KEYSTORE" \
    -storepass "$KEY_PASS" \
    -alias "$KEY_ALIAS" \
    -keypass "$KEY_PASS" \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -dname "CN=Ephemeris Debug,O=Ephemeris,C=US" >/dev/null 2>&1
fi

"$BUILD_TOOLS/apksigner" sign \
  --ks "$KEYSTORE" \
  --ks-pass "pass:$KEY_PASS" \
  --ks-key-alias "$KEY_ALIAS" \
  --key-pass "pass:$KEY_PASS" \
  --out "$OUT_APK" \
  "$BUILD_DIR/app-unsigned-aligned.apk"

"$BUILD_TOOLS/apksigner" verify --verbose "$OUT_APK" | head -n 10
ls -lh "$OUT_APK"
echo "Done: $OUT_APK"
