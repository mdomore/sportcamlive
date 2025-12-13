# Building from CLI (Cursor)

## Quick Start

### 1. Set up Java (if not already set)

Android Studio includes Java. Set it up:

```bash
# Add to your ~/.zshrc or ~/.bash_profile
export JAVA_HOME="$HOME/Library/Android/sdk/jbr"
# Or if that doesn't exist:
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr"
```

Then reload:
```bash
source ~/.zshrc  # or source ~/.bash_profile
```

### 2. Build Commands

```bash
# Build the project
./build.sh

# Or use gradlew directly (after setting JAVA_HOME)
./gradlew build

# Build debug APK
./gradlew assembleDebug

# Clean build
./gradlew clean build

# Check for errors only (faster)
./gradlew compileDebugKotlin --stacktrace
```

### 3. View Build Output

```bash
# Build with full stacktrace
./gradlew build --stacktrace 2>&1 | tee build.log

# Then check errors
grep -i error build.log
```

### 4. Common Issues

**Java not found:**
```bash
# Check if Android Studio Java exists
ls -la ~/Library/Android/sdk/jbr
ls -la /Applications/Android\ Studio.app/Contents/jbr

# Set JAVA_HOME to one of the above paths
export JAVA_HOME="$HOME/Library/Android/sdk/jbr"
```

**Gradle sync issues:**
```bash
# Clean and rebuild
./gradlew clean
./gradlew build --refresh-dependencies
```

**Dependency errors:**
```bash
# Check dependency tree
./gradlew app:dependencies > deps.txt
```

## Testing on Device

After building, install APK:

```bash
# Build and install to connected device
./gradlew installDebug

# Or manually:
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Useful Commands

```bash
# List all tasks
./gradlew tasks

# Check Kotlin compilation
./gradlew compileDebugKotlin

# Check resource compilation  
./gradlew processDebugResources

# Lint check
./gradlew lintDebug
```



