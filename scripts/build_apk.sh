#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TOOLCHAIN="$HOME/.local/android-toolchain"

export JAVA_HOME="${JAVA_HOME:-$TOOLCHAIN/jdk}"
export ANDROID_HOME="${ANDROID_HOME:-$TOOLCHAIN/sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/build-tools/34.0.0:$TOOLCHAIN/gradle/gradle-8.5/bin:$PATH"

cd "$PROJECT_DIR"

read_local_prop() {
    local key="$1"
    if [[ -f "$PROJECT_DIR/local.properties" ]]; then
        grep -E "^${key}=" "$PROJECT_DIR/local.properties" | tail -n 1 | cut -d'=' -f2- || true
    fi
}

VERSION_NAME="$(grep -E '^\s*versionName\s*=' app/build.gradle.kts | head -n 1 | sed -E 's/.*"([^"]+)".*/\1/')"
if [[ -z "$VERSION_NAME" ]]; then
    VERSION_NAME="1.0.0"
fi

STORE_PASS="${HYPERMILE_KEYSTORE_PASSWORD:-$(read_local_prop signing.storePassword)}"
KEY_ALIAS="${HYPERMILE_KEY_ALIAS:-$(read_local_prop signing.keyAlias)}"
KEY_ALIAS="${KEY_ALIAS:-hypermile}"
KEY_PASS="${HYPERMILE_KEY_PASSWORD:-$(read_local_prop signing.keyPassword)}"

# Generate a clean release keystore once if missing and credentials are configured
KS_FILE="$PROJECT_DIR/app/hypermile-release.jks"
if [[ ! -f "$KS_FILE" ]]; then
    if [[ -z "$STORE_PASS" || -z "$KEY_PASS" ]]; then
        echo "Note: signing.storePassword / signing.keyPassword not configured in local.properties or env."
        echo "      Release APK will fall back to debug signing."
    else
        keytool -genkeypair \
            -v \
            -keystore "$KS_FILE" \
            -keyalg RSA \
            -keysize 2048 \
            -validity 10000 \
            -alias "$KEY_ALIAS" \
            -storepass "$STORE_PASS" \
            -keypass "$KEY_PASS" \
            -dname "CN=HyperMile"
    fi
fi

echo "=== Running unit tests ==="
gradle testReleaseUnitTest

echo "=== Building Release APK (v${VERSION_NAME}) ==="
gradle assembleRelease

mkdir -p "$PROJECT_DIR/dist"
APK_SRC="$PROJECT_DIR/app/build/outputs/apk/release/app-release.apk"
APK_OUT="$PROJECT_DIR/dist/HyperMile-v${VERSION_NAME}.apk"
cp -f "$APK_SRC" "$APK_OUT"
cp -f "$APK_SRC" "$PROJECT_DIR/dist/HyperMile-latest.apk"

echo "=== Verifying APK Signature ==="
apksigner verify --print-certs "$APK_OUT"

ls -lh "$APK_OUT" "$PROJECT_DIR/dist/HyperMile-latest.apk"
echo "=== DONE: $APK_OUT ==="
