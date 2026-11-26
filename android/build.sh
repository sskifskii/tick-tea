#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
sdk_root=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
: "${sdk_root:?Set ANDROID_HOME to an Android SDK with Platform 35 and Build Tools 35.0.0}"
tools="$sdk_root/build-tools/35.0.0"
platform="$sdk_root/platforms/android-35/android.jar"
build=android/build
work="$build/work"
classes="$work/classes"
keystore="$build/debug.keystore"

if [[ ! -f "$platform" || ! -x "$tools/aapt2" ]]; then
  echo "Install Android SDK packages platforms;android-35 and build-tools;35.0.0." >&2
  exit 1
fi

mkdir -p "$build"
rm -rf "$work"
mkdir -p "$classes" "$work/dex" "$work/assets/www" "$work/res/drawable-nodpi" "$work/res/values"

npx tsc -b
npx vite build --mode android --outDir "$work/assets/www"
cp android/res/values/styles.xml "$work/res/values/styles.xml"
cp public/icons/icon-512.png "$work/res/drawable-nodpi/icon.png"

"$tools/aapt2" compile --dir "$work/res" -o "$work/resources.zip"
"$tools/aapt2" link -I "$platform" --manifest android/AndroidManifest.xml \
  -A "$work/assets" -o "$work/unsigned.apk" "$work/resources.zip"
javac -source 8 -target 8 -bootclasspath "$platform" -d "$classes" \
  android/src/com/sskifskii/ticktea/MainActivity.java
"$tools/d8" --lib "$platform" --min-api 26 --output "$work/dex" \
  "$classes"/com/sskifskii/ticktea/*.class
zip -qj "$work/unsigned.apk" "$work/dex/classes.dex"
"$tools/zipalign" -f 4 "$work/unsigned.apk" "$work/aligned.apk"

if [[ ! -f "$keystore" ]]; then
  keytool -genkeypair -keystore "$keystore" -storepass android -keypass android \
    -alias androiddebugkey -dname "CN=Android Debug,O=Android,C=US" \
    -keyalg RSA -keysize 2048 -validity 10000
fi
"$tools/apksigner" sign --ks "$keystore" --ks-pass pass:android --out "$build/tick-tea.apk" \
  "$work/aligned.apk"
"$tools/apksigner" verify "$build/tick-tea.apk"
printf '%s\n' "$build/tick-tea.apk"
