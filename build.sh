set -e
B=$ANDROID_HOME/build-tools/$(ls $ANDROID_HOME/build-tools | sort -V | tail -1)
J=$ANDROID_HOME/platforms/android-34/android.jar
mkdir -p out/cls assets && cp index.html assets/
$B/aapt2 link -o out/a.apk -I $J --manifest AndroidManifest.xml -A assets --min-sdk-version 24 --target-sdk-version 34 --version-code $GITHUB_RUN_NUMBER --version-name 1.$GITHUB_RUN_NUMBER
javac --release 8 -classpath $J -d out/cls MainActivity.java
$B/d8 --lib $J --output out out/cls/app/ekhtebarati/*.class
(cd out && zip -q a.apk classes.dex)
$B/zipalign -f -p 4 out/a.apk out/al.apk
keytool -genkeypair -keystore out/k.jks -storepass 123456 -keypass 123456 -alias k -keyalg RSA -validity 9999 -dname CN=ek
$B/apksigner sign --ks out/k.jks --ks-pass pass:123456 --out ekhtebarati.apk out/al.apk
