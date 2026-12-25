#!/bin/bash
# Saves pictures of all screens in all looks. The debug app and its device tests have to be installed on the emulator.
#   config/look-pictures.sh <folder with photos of people> <folder for pictures> [LINE,MANGA] [01,02] [light,dark]
# The first folder has to contain folders "flat" and "anime" with files like tomek0.jpg, see LookPictures.kt.
set -e
adb="${ANDROID_HOME:-$HOME/Library/Android/sdk}/platform-tools/adb"
pictures=/sdcard/Android/data/com.pinder.app/cache/looks
"$adb" shell rm -rf /data/local/tmp/people "$pictures"
"$adb" push "$1" /data/local/tmp/people > /dev/null
"$adb" shell chmod -R a+rX /data/local/tmp/people
"$adb" shell am instrument -w -e people /data/local/tmp/people ${3:+-e looks "$3"} ${4:+-e screens "$4"} ${5:+-e themes "$5"} \
    -e class com.pinder.app.LookPictures com.pinder.app.test/androidx.test.runner.AndroidJUnitRunner | grep -vE "^[[:space:]]+at "
mkdir -p "$2"
"$adb" pull "$pictures/." "$2" | tail -1
