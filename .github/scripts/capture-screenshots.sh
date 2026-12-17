#!/usr/bin/env bash
# Installs the debug + instrumentation APKs on a running emulator, runs ScreenshotTest
# and pulls the PNG files it wrote.
#
# usage: capture-screenshots.sh <apk-dir> <out-dir>    (PACKAGE_NAME env: application id)
set -euo pipefail

APK_DIR="${1:-test-apks}"
OUT_DIR="${2:-screenshots}"
PKG="${PACKAGE_NAME:-org3.sport.timemarker.v1}"

adb wait-for-device
adb install -r -g "$APK_DIR/app-debug.apk"
adb install -r -g "$APK_DIR/app-debug-androidTest.apk"

# Clean status bar for store screenshots.
adb shell settings put global sysui_demo_allowed 1
demo() { adb shell am broadcast -a com.android.systemui.demo -e command "$@" > /dev/null; }
demo enter
demo battery -e level 100 -e plugged false
demo network -e wifi show -e level 4
demo network -e mobile show -e datatype none -e level 4
demo notifications -e visible false

adb shell am instrument -w -r \
  -e class org3.sport.timemarker.v1.ScreenshotTest \
  "$PKG.test/androidx.test.runner.AndroidJUnitRunner" | tee instrument.log

demo exit

if ! grep -q "OK (1 test)" instrument.log; then
  echo "::error::ScreenshotTest failed"
  exit 1
fi

mkdir -p "$OUT_DIR"
adb pull "/sdcard/Android/data/$PKG/files/screenshots/." "$OUT_DIR/"
ls -l "$OUT_DIR"
