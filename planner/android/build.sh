#!/bin/bash
# Monta o APK sem Gradle. Uso: SDK=<pasta com android-35 (platform) e android-15 (build-tools)> KS=<keystore> KP=<senha> OUT=<apk> ./build.sh
set -e
cd "$(dirname "$0")"; T=$(mktemp -d); BT=$SDK/android-15; J=$SDK/android-35/android.jar
$BT/aapt2 compile --dir res -o $T/res.zip
$BT/aapt2 link -I $J --manifest AndroidManifest.xml --java $T/gen -o $T/a.apk $T/res.zip
javac -nowarn --release 11 -cp $J -d $T/cls $(find src $T/gen -name '*.java')
$BT/d8 --release --min-api 26 --lib $J --output $T $(find $T/cls -name '*.class')
(cd $T && zip -q a.apk classes.dex)
$BT/zipalign -f 4 $T/a.apk $T/b.apk
$BT/apksigner sign --ks "$KS" --ks-pass "pass:$KP" --out "$OUT" $T/b.apk
$BT/apksigner verify --min-sdk-version 26 "$OUT" && echo "APK ok: $OUT"
