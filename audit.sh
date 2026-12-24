#!/bin/sh
# Run with the phone connected and USB debugging on: sh audit.sh > audit.txt
for p in ro.product.model ro.product.device ro.build.version.release ro.build.version.sdk \
  ro.build.fingerprint ro.product.cpu.abi ro.hardware ro.csc.sales_code \
  ro.boot.verifiedbootstate ro.boot.flash.locked ro.opengles.version; do
  echo "$p=$(adb shell getprop $p)"
done
adb shell dumpsys SurfaceFlinger | grep -m1 GLES
adb shell pm list features | grep -E 'camera|sensor|opengles|vulkan'
adb shell pm path com.google.ar.core || echo "ARCore service not installed"
adb shell dumpsys package com.google.ar.core | grep versionName
adb shell dumpsys sensorservice | grep -iE 'accel|gyro|depth|tof'
adb shell dumpsys media.camera | grep -A3 -E 'hardwareLevel|availableCapabilities|afAvailableModes'
