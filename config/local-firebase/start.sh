#!/bin/sh
# Starts Firebase on this computer for debug builds. Data is kept in .local-firebase; stop with Ctrl+C to save it.
cd "$(dirname "$0")/../.." || exit 1
PATH="$PATH:$HOME/.local/bin"
STUDIO_JDK="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
if [ -z "$JAVA_HOME" ] && [ -d "$STUDIO_JDK" ]; then JAVA_HOME="$STUDIO_JDK"; fi
if [ -n "$JAVA_HOME" ]; then export JAVA_HOME; PATH="$JAVA_HOME/bin:$PATH"; fi
export PATH
mkdir -p .local-firebase

# The database tells the app to reconnect to 127.0.0.1:9000, so forward that port from every connected device
ADB="${ANDROID_HOME:-$HOME/Library/Android/sdk}/platform-tools/adb"
[ -x "$ADB" ] || ADB=$(command -v adb) || { echo "adb not found: set ANDROID_HOME" >&2; exit 1; }
while :; do
  for device in $("$ADB" devices | awk '$2 == "device" { print $1 }'); do
    "$ADB" -s "$device" reverse tcp:9000 tcp:9000 >/dev/null 2>&1
  done
  sleep 5
done &
FORWARDER=$!
trap 'kill $FORWARDER 2>/dev/null' EXIT
trap : INT TERM

# Notifications need libraries: (cd functions && npm install). They are only written in the log, not sent
ONLY=auth,database,storage
[ -d functions/node_modules ] && ONLY=$ONLY,functions

firebase emulators:start --only "$ONLY" --project demo-pinder --import .local-firebase --export-on-exit .local-firebase
