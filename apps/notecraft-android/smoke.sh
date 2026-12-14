#!/usr/bin/env bash
# Smoke test on a running emulator or phone: install the APK, start NoteCraft, check that the
# Welcome notebook was added on first use, and keep a screenshot and the log in smoke/.
# Usage: smoke.sh path/to/notecraft.apk
set -euo pipefail

# The runner puts adb on PATH only for its own shell: find it from the SDK.
export PATH="${ANDROID_HOME:-$HOME/Android/Sdk}/platform-tools:$PATH"

apk="${1:?usage: smoke.sh <apk>}"
pkg=com.alientechsoftware.notecraft
out=smoke
mkdir -p "$out"
fail() { echo "SMOKE FAILED: $*" | tee -a "$out/report.txt"; adb logcat -d > "$out/logcat.txt" || true; exit 1; }

# adb reports "offline" while the emulator is still starting: wait for it to come online, then for boot.
for _ in $(seq 1 120); do
  state=$(adb get-state 2>/dev/null || true)
  [ "$state" = device ] && break
  sleep 2
done
for _ in $(seq 1 120); do
  booted=$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)
  [ "$booted" = 1 ] && break
  sleep 2
done

adb uninstall "$pkg" > /dev/null 2>&1 || true
adb install -r "$apk" | tee -a "$out/report.txt"
adb logcat -c
adb shell monkey -p "$pkg" -c android.intent.category.LAUNCHER 1 > /dev/null
sleep 20

pid=$(adb shell pidof "$pkg" | tr -d '\r' || true)
[ -n "$pid" ] || fail "NoteCraft is not running after launch"
echo "running, pid $pid" | tee -a "$out/report.txt"

# First use adds the Welcome notebook; its folder appears in the notebooks folder.
notebooks=/storage/emulated/0/Android/data/$pkg/files/NoteCraft
welcome=$(adb shell "ls $notebooks 2>/dev/null" | tr -d '\r' || true)
echo "notebooks: $welcome" | tee -a "$out/report.txt"
[ -n "$welcome" ] || fail "no notebook in $notebooks after first use"

adb exec-out screencap -p > "$out/first-launch.png"
adb logcat -d > "$out/logcat.txt"
if adb logcat -d -s AndroidRuntime:E | grep -q "FATAL EXCEPTION"; then fail "a fatal exception was logged"; fi
echo "SMOKE PASSED" | tee -a "$out/report.txt"
