#!/usr/bin/env bash
# Android Studio / SDK'siz APK yig'ish (aapt2 + javac + dx + uber-apk-signer).
# Kerak: java 17+, python3, curl, internet. Natija: apk/MimiGoals.apk
# Odatda esa loyihani Android Studio'da oching va Build > Build APK ni bosing.
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/.." && pwd); W=$ROOT/.work; T=${TOOLS:-$W/tools}; SRC=$ROOT/app/src/main
mkdir -p "$T" "$W" "$ROOT/apk"
get(){ [ -f "$T/$1" ] || curl -fsSL -o "$T/$1" "$2"; }
get apktool.jar     https://github.com/iBotPeaches/Apktool/releases/download/v2.10.0/apktool_2.10.0.jar
get dx.jar          https://repo1.maven.org/maven2/com/google/android/tools/dx/1.7/dx-1.7.jar
get signer.jar      https://github.com/patrickfav/uber-apk-signer/releases/download/v1.3.0/uber-apk-signer-1.3.0.jar
get android-all.jar https://repo1.maven.org/maven2/org/robolectric/android-all/14-robolectric-10818077/android-all-14-robolectric-10818077.jar
[ -x "$T/aapt2" ] || { unzip -p "$T/apktool.jar" prebuilt/linux/aapt2_64 > "$T/aapt2"; chmod +x "$T/aapt2"; }
FW=$T/android-all.jar

rm -rf "$W/res.zip" "$W/gen" "$W/cls" "$W/base.apk" "$W/dex"; mkdir -p "$W/gen" "$W/cls" "$W/dex"
"$T/aapt2" compile --dir "$SRC/res" -o "$W/res.zip"
"$T/aapt2" link -I "$FW" --manifest "$SRC/AndroidManifest.xml" --min-sdk-version 21 --target-sdk-version 34 \
  --version-code 1 --version-name 1.0 --java "$W/gen" -o "$W/base.apk" "$W/res.zip"
javac -source 8 -target 8 -nowarn -cp "$FW" -d "$W/cls" $(find "$SRC/java" "$W/gen" -name '*.java') 2>&1 | grep -v '^Note\|warning' || true
# dx 1.7 eng. yuqori class versiyasi 50 ni o'qiydi (kodda lambda/invokedynamic yo'q)
python3 - "$W/cls" <<'P'
import glob,sys
for f in glob.glob(sys.argv[1]+'/**/*.class',recursive=True):
    b=bytearray(open(f,'rb').read()); b[6:8]=(50).to_bytes(2,'big'); open(f,'wb').write(b)
P
java -cp "$T/dx.jar" com.android.dx.command.Main --dex --output="$W/dex/classes.dex" "$W/cls"
python3 - "$W/base.apk" "$W/dex/classes.dex" <<'P'
import sys,zipfile
z=zipfile.ZipFile(sys.argv[1],'a'); z.write(sys.argv[2],'classes.dex'); z.close()
P
[ -f "$W/demo.keystore" ] || keytool -genkeypair -keystore "$W/demo.keystore" -storepass android -keypass android -alias key -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=MimiGoals" >/dev/null 2>&1
java -jar "$T/signer.jar" -a "$W/base.apk" --ks "$W/demo.keystore" --ksAlias key --ksPass android --ksKeyPass android -o "$W/out" >/dev/null
cp "$W/out/base-aligned-signed.apk" "$ROOT/apk/MimiGoals.apk"
echo "OK -> $ROOT/apk/MimiGoals.apk"
