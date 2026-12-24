#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
gradle --no-daemon assembleDebug
mkdir -p output
cp app/build/outputs/apk/debug/app-debug.apk output/OK-debug.apk
echo "APK: $PWD/output/OK-debug.apk"