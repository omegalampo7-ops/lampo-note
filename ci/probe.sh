#!/bin/bash
# Accessibility probe: can an app-declared AccessibilityService be enabled from adb on the CI
# emulator, does takeScreenshot return a bitmap, and is that bitmap the foreground activity.
# Evidence lands in /tmp/shots and is pushed to the a11y-probe-out branch.
set +e
PKG=com.lampo.note
SVC=$PKG/com.example.probe.ScreenProbeService
ACT=$PKG/com.example.probe.ProbeActivity
OUT=/tmp/shots; mkdir -p $OUT
exec > $OUT/script.log 2>&1

publish() {
  cd "$GITHUB_WORKSPACE" || return 0
  git config user.name "ci"; git config user.email "ci@example.com"
  echo "STEP publish" >> $OUT/script.log
  BRANCH=a11y-probe-out
  : > /tmp/entries.txt
  for f in $OUT/*; do
    [ -f "$f" ] || continue
    H=$(git hash-object -w "$f") || continue
    printf '100644 blob %s\t%s\n' "$H" "$(basename "$f")" >> /tmp/entries.txt
  done
  TREE=$(git mktree < /tmp/entries.txt) || return 0
  COMMIT=$(git commit-tree "$TREE" -m "accessibility probe evidence") || return 0
  git update-ref refs/heads/$BRANCH "$COMMIT"
  git push -f origin "$BRANCH" > $OUT/push.log 2>&1
}
trap publish EXIT

echo "STEP start $(date -u)"
sudo apt-get install -y libpulse0 libnss3 libxkbfile1 libgl1 >/dev/null 2>&1
echo 'KERNEL=="kvm", GROUP="kvm", MODE="0666", OPTIONS+="static_node=kvm"' | sudo tee /etc/udev/rules.d/99-kvm4all.rules >/dev/null
sudo udevadm control --reload-rules; sudo udevadm trigger --name-match=kvm
export ANDROID_SDK_ROOT=$ANDROID_HOME
export ANDROID_AVD_HOME=$HOME/.android/avd; mkdir -p $ANDROID_AVD_HOME
SDKM=$ANDROID_HOME/cmdline-tools/latest/bin
yes | $SDKM/sdkmanager --licenses >/dev/null 2>&1
timeout 600 $SDKM/sdkmanager "emulator" "platform-tools" "system-images;android-34;google_apis;x86_64" 2>&1 | tail -2
echo no | $SDKM/avdmanager create avd -n t -k "system-images;android-34;google_apis;x86_64" -d pixel_6 --force
nohup $ANDROID_HOME/emulator/emulator -avd t -no-window -no-audio -gpu swiftshader_indirect -no-snapshot -no-boot-anim > $OUT/emu.log 2>&1 &
ADB=$ANDROID_HOME/platform-tools/adb
timeout 180 $ADB wait-for-device
for i in $(seq 1 60); do [ "$($ADB shell getprop sys.boot_completed | tr -d '\r')" = "1" ] && break; sleep 4; done
sleep 8
ADB_SERIAL=$($ADB devices | awk '/emulator-/{print $1; exit}')
if [ -n "$ADB_SERIAL" ]; then ADB="$ADB -s $ADB_SERIAL"; fi
echo "PROBE adb=${ADB_SERIAL:-none} sdk=$($ADB shell getprop ro.build.version.sdk | tr -d '\r')"

echo "STEP install"
$ADB install -r app/build/outputs/apk/play/debug/*.apk

echo "STEP foreground activity"
$ADB shell am start -W -n $ACT | tail -3
sleep 4
$ADB shell uiautomator dump /sdcard/probe-ui.xml >/dev/null 2>&1
$ADB pull /sdcard/probe-ui.xml $OUT/probe-ui.xml >/dev/null 2>&1
if grep -q 'PROBE-ALPHA-7391' $OUT/probe-ui.xml 2>/dev/null; then
  echo "PROBE ui=word_present"
else
  echo "PROBE ui=word_missing"
fi
$ADB exec-out screencap -p > $OUT/probe-adb-screencap.png

echo "STEP enable service"
$ADB logcat -c
$ADB shell settings put secure enabled_accessibility_services $SVC
$ADB shell settings put secure accessibility_enabled 1
echo "PROBE setting=$($ADB shell settings get secure enabled_accessibility_services | tr -d '\r')"
echo "PROBE accessibility_enabled=$($ADB shell settings get secure accessibility_enabled | tr -d '\r')"

echo "STEP wait for the service"
for i in $(seq 1 40); do
  $ADB logcat -d -s ScreenProbeService:* > $OUT/probe-logcat.txt 2>/dev/null
  grep -q 'PROBE result=' $OUT/probe-logcat.txt && break
  sleep 3
done
$ADB logcat -d -s ScreenProbeService:* > $OUT/probe-logcat.txt 2>/dev/null
cat $OUT/probe-logcat.txt

echo "STEP collect"
$ADB pull /sdcard/Android/data/$PKG/files/probe-shot.png $OUT/probe-shot.png >/dev/null 2>&1
ls -la $OUT/probe-shot.png 2>&1

echo "STEP verdict"
for key in "step1 connected=true" "step2 result=OK" "step3 foreground_match=true"; do
  if grep -q "PROBE $key" $OUT/probe-logcat.txt 2>/dev/null; then
    echo "VERDICT PASS $key"
  else
    echo "VERDICT FAIL $key"
  fi
done
grep 'PROBE ' $OUT/probe-logcat.txt >> $OUT/verdict.txt 2>/dev/null
echo "STEP done $(date -u)"
