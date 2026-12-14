# Building the Android APK

This guide walks you through compiling **tapedot** into an installable `.apk` file using either **Android Studio** or the **Gradle Command Line**.

---

## Prerequisites

* **JDK 17** or newer (bundled with modern Android Studio)
* **Android Studio Ladybug (2024.2.1)** or newer
* **Android SDK 35** (Compile SDK `35`, Minimum SDK `26` / Android 8.0)

---

## Step 1: Add the `Ndot82` Dot-Matrix Font

1. Obtain the `Ndot82` (or `Ndot-55` / `Ndot-82`) TrueType font file (`.ttf`).
2. Rename the file to lowercase with underscores:
   ```text
   app/src/main/res/font/ndot_82.ttf
   ```
3. Ensure the `res/font` directory exists inside `app/src/main/res/`.

---

## Step 2: Build via Android Studio (Recommended)

1. Open **Android Studio** and select **File > Open...**, then choose the cloned `tapedot` project root folder.
2. Wait for **Gradle Sync** to download dependencies (`Jetpack Compose BOM`, `AndroidX Media3`, `DataStore`).
3. To build an installable debug APK:
   * Navigate to **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
   * Once finished, click **locate** in the notification popup to open `app/build/outputs/apk/debug/app-debug.apk`.
4. To build a signed release APK:
   * Navigate to **Build > Generate Signed Bundle / APK...**.
   * Select **APK**, create or select your `.jks` keystore, choose the **release** build variant, and click **Create**.

---

## Step 3: Build via Command Line (CLI)

From the root directory of the repository:

### Linux / macOS
```bash
chmod +x gradlew
./gradlew assembleDebug
```

### Windows (PowerShell / CMD)
```bat
gradlew.bat assembleDebug
```

Output path:
```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## Step 4: Install on Your Android Device

1. Enable **Developer Options** and **USB Debugging** on your Android phone (or transfer the `.apk` file directly to your phone's storage).
2. Install via ADB:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
3. Launch **tapedot** and grant the **Music and audio** (`READ_MEDIA_AUDIO`) permission when prompted.
