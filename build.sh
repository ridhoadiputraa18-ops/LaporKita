#!/data/data/com.termux/files/usr/bin/bash
# Build LaporKita di Termux (tanpa Android Studio). Hasil: LaporKita.apk
set -e
pkg install -y openjdk-17 aapt2 d8 apksigner zip curl
cd "$(dirname "$0")"
[ -f android.jar ] || { curl -fL -o android.tmp https://github.com/Sable/android-platforms/raw/master/android-30/android.jar && mv android.tmp android.jar; }
# Foto opsional untuk layar pembuka/beranda: taruh sebagai res/drawable-nodpi/foto1.jpg
rm -rf build; mkdir -p build/cls
aapt2 compile --dir res -o build/res.zip
aapt2 link -o build/base.apk build/res.zip --manifest AndroidManifest.xml -I android.jar
javac --release 8 -encoding utf-8 -classpath android.jar -d build/cls src/id/ridho/laporkita/*.java
d8 --min-api 29 --lib android.jar --output build $(find build/cls -name '*.class')
(cd build && zip -qj base.apk classes.dex)
[ -f debug.jks ] || keytool -genkeypair -keystore debug.jks -storepass android -keypass android -alias k -keyalg RSA -validity 10000 -dname CN=LaporKita
apksigner sign --ks debug.jks --ks-pass pass:android --out LaporKita.apk build/base.apk
echo "Selesai: LaporKita.apk"
