#!/bin/bash
# Test script for SportCam Live

# Try to find Java from Android Studio
if [ -z "$JAVA_HOME" ]; then
    if [ -d "$HOME/Library/Android/sdk/jbr" ]; then
        export JAVA_HOME="$HOME/Library/Android/sdk/jbr"
    elif [ -d "/Applications/Android Studio.app/Contents/jbr" ]; then
        export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr"
    fi
fi

if [ -z "$JAVA_HOME" ]; then
    echo "ERROR: Java not found. Set JAVA_HOME or install Java JDK 17"
    exit 1
fi

# Run tests
./gradlew test --stacktrace "$@"



