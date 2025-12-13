#!/bin/bash
# Find Java installation

echo "Searching for Java installations..."

# Check Android Studio locations
if [ -d "$HOME/Library/Android/sdk/jbr" ]; then
    echo "✓ Found: $HOME/Library/Android/sdk/jbr"
    echo "  Set: export JAVA_HOME=\"$HOME/Library/Android/sdk/jbr\""
fi

if [ -d "/Applications/Android Studio.app/Contents/jbr" ]; then
    echo "✓ Found: /Applications/Android Studio.app/Contents/jbr"
    echo "  Set: export JAVA_HOME=\"/Applications/Android Studio.app/Contents/jbr\""
fi

if [ -d "/Applications/Android Studio.app/Contents/jre" ]; then
    echo "✓ Found: /Applications/Android Studio.app/Contents/jre"
    echo "  Set: export JAVA_HOME=\"/Applications/Android Studio.app/Contents/jre\""
fi

# Check system Java
if command -v java >/dev/null 2>&1; then
    JAVA_PATH=$(which java)
    echo "✓ Found system Java: $JAVA_PATH"
    JAVA_HOME=$(dirname $(dirname $(readlink -f "$JAVA_PATH" 2>/dev/null || echo "$JAVA_PATH")))
    echo "  Set: export JAVA_HOME=\"$JAVA_HOME\""
fi

# Check /usr/libexec/java_home
if [ -x /usr/libexec/java_home ]; then
    JAVA_HOME=$(/usr/libexec/java_home 2>/dev/null)
    if [ -n "$JAVA_HOME" ]; then
        echo "✓ Found via java_home: $JAVA_HOME"
        echo "  Set: export JAVA_HOME=\"$JAVA_HOME\""
    fi
fi

echo ""
echo "To use one of these, add to ~/.zshrc:"
echo "export JAVA_HOME=\"/path/to/java\""



