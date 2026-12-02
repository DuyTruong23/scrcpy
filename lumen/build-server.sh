#!/usr/bin/env bash
# Build scrcpy-server on Windows (Git Bash) without Gradle, from server/build_without_gradle.sh.
# Output: $BUILD_DIR/scrcpy-server (default F:/Project/lumen-app/keys/scrcpy-build).
set -euo pipefail

VERSION=5.0.1
SDK="${ANDROID_HOME:-$LOCALAPPDATA/Android/Sdk}"
PLATFORM_DIR="$SDK/platforms/android-${ANDROID_PLATFORM:-37.0}"
BT="$SDK/build-tools/${ANDROID_BUILD_TOOLS:-36.0.0}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SERVER="$ROOT/server"
BUILD_DIR="${BUILD_DIR:-F:/Project/lumen-app/keys/scrcpy-build}"
CLASSES="$BUILD_DIR/classes"
GEN="$BUILD_DIR/gen"

[ -d "F:/" ] || { echo "F: is not mounted" >&2; exit 2; }
rm -rf "$CLASSES" "$GEN" "$BUILD_DIR/scrcpy-server"
mkdir -p "$CLASSES" "$GEN/com/genymobile/scrcpy"

cat > "$GEN/com/genymobile/scrcpy/BuildConfig.java" <<EOF
package com.genymobile.scrcpy;

public final class BuildConfig {
  public static final boolean DEBUG = false;
  public static final String VERSION_NAME = "$VERSION";
}
EOF

AIDL_DIR="$(cygpath -w "$SERVER/src/main/aidl")"
"$BT/aidl.exe" -o"$(cygpath -w "$GEN")" -I"$AIDL_DIR" "$AIDL_DIR\android\content\IOnPrimaryClipChangedListener.aidl"
"$BT/aidl.exe" -o"$(cygpath -w "$GEN")" -I"$AIDL_DIR" -p "$(cygpath -w "$PLATFORM_DIR/framework.aidl")"     "$AIDL_DIR\android\view\IDisplayWindowListener.aidl"

cd "$SERVER/src/main/java"
SRC=$(ls android/content/*.java com/genymobile/scrcpy/*.java com/genymobile/scrcpy/*/*.java)
GEN_SRC=$(cd "$GEN" && find . -name '*.java' | sed "s#^\./#$GEN/#")
javac -nowarn -encoding UTF-8 -source 8 -target 8 -Xlint:-options \
    -bootclasspath "$PLATFORM_DIR/android.jar" \
    -cp "$BT/core-lambda-stubs.jar;$GEN" \
    -d "$CLASSES" $SRC $GEN_SRC

jar cf "$BUILD_DIR/classes.jar" -C "$CLASSES" .
cmd //c "$(cygpath -w "$BT/d8.bat")" --min-api 21 --classpath "$(cygpath -w "$PLATFORM_DIR/android.jar")" \
    --output "$(cygpath -w "$BUILD_DIR/classes.zip")" "$(cygpath -w "$BUILD_DIR/classes.jar")"
mv "$BUILD_DIR/classes.zip" "$BUILD_DIR/scrcpy-server"
rm -rf "$GEN" "$CLASSES" "$BUILD_DIR/classes.jar"
echo "Server generated in $BUILD_DIR/scrcpy-server"
