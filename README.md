# Alpha Go

Interactive AI Learning Android app built with Kotlin and Jetpack Compose, featuring:

- **Gemini Live & Streaming Chat** via Firebase AI Logic and Gemini models
- **Interactive 3D Character** powered by SceneView (`.glb` models with synchronized lip-sync and animations)
- **Cloud & Bundled Curriculum RAG Library** with Firestore persistence and Google Sign-In
- **Book-Grounded Quizzes & Video Lessons** with bilingual Arabic/English support

## Run Locally

**Prerequisites:** [Android Studio](https://developer.android.com/studio)

1. Open Android Studio and select **Open** on the repository root directory.
2. Allow Android Studio to sync Gradle dependencies.
3. Optional: copy `.env.example` to `.env` if providing a custom `GEMINI_API_KEY` for direct REST fallback.
4. Remove `signingConfig = signingConfigs.getByName("debugConfig")` in `app/build.gradle.kts` if building locally without the AI Studio debug keystore.
5. Run the app on an emulator or physical device.
