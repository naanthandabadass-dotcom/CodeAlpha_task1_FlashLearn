# FlashLearn

A native Android flashcard application built with Kotlin, Jetpack Compose and Room.

## Features
- Question and answer flashcards
- Show/Hide Answer
- Previous and Next navigation
- Add, edit and delete cards
- Persistent offline Room database
- Light and dark themes
- Sample cards on first installation

## Open in Android Studio
1. Extract this ZIP.
2. Open the extracted `FlashLearn` folder in Android Studio.
3. Allow Gradle sync to finish.
4. Use Build > Make Project.
5. Connect an Android phone and press Run.

## Build an APK
In Android Studio select Build > Build Bundle(s) / APK(s) > Build APK(s).
The debug APK is normally created at:
`app/build/outputs/apk/debug/app-debug.apk`

For a distributable release, use Build > Generate Signed Bundle / APK and create a private signing key. Keep the keystore and passwords private and backed up.

## Requirements
- Android Studio with JDK 17 support
- Android SDK Platform 35
- Internet connection for the first Gradle dependency download
- Minimum Android version: Android 8.0 (API 26)

## Git
Commit source files to GitHub. Do not commit local SDK paths, signing keys, passwords, or generated build outputs.
