#!/bin/bash
# Build script for SportCam Live

# Try to find Java from Android Studio
if [ -z "$JAVA_HOME" ]; then
    # Common Android Studio Java locations
    if [ -d "$HOME/Library/Android/sdk/jbr" ]; then
        export JAVA_HOME="$HOME/Library/Android/sdk/jbr"
    elif [ -d "/Applications/Android Studio.app/Contents/jbr" ]; then
        export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr"
    elif [ -d "/Applications/Android Studio.app/Contents/jre" ]; then
        export JAVA_HOME="/Applications/Android Studio.app/Contents/jre"
    fi
fi

# Try system Java
if [ -z "$JAVA_HOME" ] && command -v java >/dev/null 2>&1; then
    JAVA_HOME=$(dirname $(dirname $(readlink -f $(which java))))
    export JAVA_HOME
fi

if [ -z "$JAVA_HOME" ]; then
    echo "ERROR: Java not found. Please:"
    echo "1. Install Java JDK 17 or set JAVA_HOME"
    echo "2. Or use Android Studio's Java by setting:"
    echo "   export JAVA_HOME=\$HOME/Library/Android/sdk/jbr"
    exit 1
fi

echo "Using Java: $JAVA_HOME"
echo "Java version:"
$JAVA_HOME/bin/java -version

# Build
./gradlew build --stacktrace "$@"



