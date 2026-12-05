set -e
R=android/app/src/main/res
for d in resources-android/mipmap-*; do cp $d/*.png $R/$(basename $d)/; done
M=android/app/src/main/AndroidManifest.xml
sed -i 's#</manifest>#<uses-permission android:name="android.permission.POST_NOTIFICATIONS"/><uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM"/><uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED"/><uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="28"/></manifest>#' $M
sed -i 's#<activity#<activity android:screenOrientation="portrait"#' $M
echo '<?xml version="1.0" encoding="utf-8"?><resources><color name="ic_launcher_background">#121214</color></resources>' > $R/values/ic_launcher_background.xml
