#!/data/data/com.termux/files/usr/bin/bash
# ساخت APK بومی «همراه من» بدون Gradle — زنجیره آزمونشده AI Factory
# aapt2 → javac(android.jar 35) → d8 → بستهبندی → zipalign-mini → apksigner
set -eu
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/build"
SDK_JAR="$HOME/android-sdk-termux/platforms/android-35/android.jar"
KS="$HOME/.af-keys/products/hamrahman.mylife.jks"
KENV="$HOME/.af-keys/products/hamrahman.mylife.env"
MIN_SDK=24
TGT_SDK=35
VNAME="${VNAME:-2.6.0}"
VCODE="${VCODE:-10}"

[ -f "$SDK_JAR" ] || { echo "android.jar یافت نشد"; exit 1; }
[ -f "$KS" ] || { echo "keystore محصول یافت نشد: $KS"; exit 1; }
[ -f "$KENV" ] || { echo "فایل رمز محصول یافت نشد"; exit 1; }
. "$KENV"

rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/res-flat" "$OUT/dex" "$OUT/classes"

echo "== 1) aapt2 compile =="
aapt2 compile --dir "$ROOT/res" -o "$OUT/res-flat"

echo "== 2) aapt2 link =="
FLATS=()
for f in "$OUT"/res-flat/*.flat; do FLATS+=("$f"); done
aapt2 link -I "$SDK_JAR" \
  --manifest "$ROOT/AndroidManifest.xml" \
  -A "$ROOT/assets" \
  "${FLATS[@]}" \
  --java "$OUT/gen" \
  --min-sdk-version $MIN_SDK --target-sdk-version $TGT_SDK \
  --version-code $VCODE --version-name "$VNAME" \
  -o "$OUT/unsigned-base.apk"

echo "== 3) javac =="
find "$OUT/gen" "$ROOT/java" -name '*.java' | sed 's/.*/"&"/' > "$OUT/sources.txt"
javac --release 11 -encoding UTF-8 -cp "$SDK_JAR" -d "$OUT/classes" @"$OUT/sources.txt"

echo "== 4) d8 =="
CLASSES=()
while IFS= read -r f; do CLASSES+=("$f"); done < <(find "$OUT/classes" -name '*.class')
d8 --min-api $MIN_SDK --output "$OUT/dex" "${CLASSES[@]}"

echo "== 5) بستهبندی dex =="
cp "$OUT/unsigned-base.apk" "$OUT/unsigned-nodex.apk"
(cd "$OUT/dex" && zip -q -j "$OUT/unsigned-nodex.apk" classes.dex)

echo "== 6) zipalign-mini =="
python3 "$ROOT/scripts/zipalign_mini.py" "$OUT/unsigned-nodex.apk" "$OUT/aligned.apk"

echo "== 7) امضا =="
apksigner sign --ks "$KS" --ks-key-alias "$KEY_ALIAS" \
  --ks-pass "pass:$KS_PASS" --key-pass "pass:$KEY_PASS" \
  --out "$OUT/app-release.apk" "$OUT/aligned.apk"

echo "== 8) تأیید امضا =="
apksigner verify --print-certs "$OUT/app-release.apk" | head -12
echo "== 9) مشخصات بسته =="
aapt2 dump badging "$OUT/app-release.apk" | grep -E "^package|sdkVersion|targetSdkVersion|application-label" | head -6
mkdir -p "$ROOT/artifacts"
cp "$OUT/app-release.apk" "$ROOT/artifacts/hamrahman-mylife-$VNAME.apk"
echo "APK: $ROOT/artifacts/hamrahman-mylife-$VNAME.apk"
