#!/bin/sh
# Starts Firebase on this computer for debug builds. Data is kept in .local-firebase; stop with Ctrl+C to save it.
cd "$(dirname "$0")/../.." || exit 1
PATH="$PATH:$HOME/.local/bin"
STUDIO_JDK="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
if [ -z "$JAVA_HOME" ] && [ -d "$STUDIO_JDK" ]; then JAVA_HOME="$STUDIO_JDK"; fi
if [ -n "$JAVA_HOME" ]; then export JAVA_HOME; PATH="$JAVA_HOME/bin:$PATH"; fi
export PATH
mkdir -p .local-firebase
exec firebase emulators:start --project demo-pinder --import .local-firebase --export-on-exit .local-firebase
