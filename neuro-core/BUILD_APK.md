# How to Build NeuroCore APK

## Option 1: Using Android Studio GUI

1. **Open the project in Android Studio**
   - File → Open → Select `c:/Users/gadap/Downloads/AI/neuro-core`

2. **Wait for Gradle Sync to complete**
   - Look at the bottom status bar
   - Wait until it says "Gradle sync finished"

3. **Build the APK**
   - Click: **Build** → **Build Bundle(s) / APK(s)** → **Build APK(s)**
   - Wait for the build to complete (2-5 minutes)

4. **Locate the APK**
   - When done, click "locate" in the notification
   - Or find it at: `app/build/outputs/apk/debug/app-debug.apk`

5. **Transfer to your phone**
   - Copy `app-debug.apk` to your phone
   - Open it on your phone to install
   - Enable "Install from Unknown Sources" if prompted

## Option 2: Using Command Line (Faster)

Open PowerShell in the `neuro-core` folder and run:

```powershell
# Windows
cd c:\Users\gadap\Downloads\AI\neuro-core
.\gradlew assembleDebug
```

The APK will be created at:
`app\build\outputs\apk\debug\app-debug.apk`

## Option 3: Build Release APK (For Distribution)

For a production-ready, optimized APK:

1. **Generate a signing key** (first time only):
```powershell
cd c:\Users\gadap\Downloads\AI\neuro-core
keytool -genkey -v -keystore neurocore-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias neurocore
```

2. **Create keystore.properties** file in project root:
```properties
storePassword=YOUR_PASSWORD
keyPassword=YOUR_PASSWORD
keyAlias=neurocore
storeFile=neurocore-release-key.jks
```

3. **Build release APK**:
```powershell
.\gradlew assembleRelease
```

The signed APK will be at:
`app\build\outputs\apk\release\app-release.apk`

## APK Size & Requirements

- **Size**: ~5-10 MB
- **Min Android Version**: Android 8.0 (API 26)
- **Target Android Version**: Android 14 (API 34)

## Installation on Phone

1. Copy the APK to your phone (via USB, email, cloud, etc.)
2. Open the APK file on your phone
3. Tap "Install"
4. If blocked, go to Settings → Security → Enable "Install from Unknown Sources"
5. Complete installation
6. Open NeuroCore and grant all permissions

## Troubleshooting

**"Gradle sync failed"**
- Make sure you have Android Studio installed
- Install Android SDK Platform 34
- Install Build Tools 34.0.0

**"Build failed"**
- Check the "Build" tab at the bottom for errors
- Make sure you have JDK 17 or higher installed

**"APK not found"**
- The build might have failed silently
- Check: `app/build/outputs/apk/debug/` folder
- Try cleaning: Build → Clean Project, then rebuild
