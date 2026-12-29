# Release Guide

## Download APK

### Debug APK
Actions → Build → latest run → Artifacts → `burpdroid-debug`

### Release APK
Actions → Release → Run workflow → Artifacts → `burpdroid-release`

## Version bumping
In `app/build.gradle.kts`:
```kotlin
versionCode = 1
versionName = "1.0.0"
