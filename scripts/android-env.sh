#!/usr/bin/env bash
# Source this file before Gradle/Android CLI work:  source scripts/android-env.sh
# Requires: brew install openjdk@17 android-commandlinetools
export JAVA_HOME="/opt/homebrew/opt/openjdk@17"
export PATH="$JAVA_HOME/bin:$PATH"
export ANDROID_HOME="/opt/homebrew/share/android-commandlinetools"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
