# SIT IDEA BANK

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Platform: Android" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Language: Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack_Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="UI: Jetpack Compose" />
  <img src="https://img.shields.io/badge/Min_SDK-26-orange?style=flat-square" alt="Min SDK: 26" />
</p>

## 📖 Overview

**SIT IDEA BANK** (formerly known as FazilPay) is a modern, responsive, and robust Android application built natively for the Android ecosystem. It leverages cutting-edge UI frameworks and reactive programming paradigms to deliver a seamless user experience. 

Designed with scalability and maintainability in mind, the architecture promotes clean code separation and state-of-the-art Android development practices.

## ✨ Key Features

- **Modern Declarative UI**: Completely built using Jetpack Compose for highly reactive, fluid animations, and stateless components.
- **Material Design 3**: Fully compliant with Material 3 (You) design guidelines, providing a premium aesthetic and adaptive components.
- **Robust Navigation**: Utilizes Jetpack Navigation Compose (`navigation-compose`) for safe and dynamic routing between screens.
- **Data Persistence**: Employs Google's `GSON` library for structured JSON parsing and lightweight data persistence.
- **Asynchronous Execution**: Powered by Kotlin Coroutines for offloading heavy tasks from the main thread, ensuring a stutter-free 60FPS UI.

## 🛠 Tech Stack & Architecture

- **Language**: [Kotlin](https://kotlinlang.org/) (JVM Target 17)
- **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (BOM 2024.02.02)
- **Architecture Pattern**: MVVM (Model-View-ViewModel) utilizing `lifecycle-viewmodel-compose`
- **Build System**: Gradle Kotlin DSL (`build.gradle.kts`)
- **Testing**: JUnit4 for Unit Testing, Espresso & UI Test Manifest for Compose testing

## ⚙️ Prerequisites

To run and build this project locally, you will need:
- **Android Studio** (Jellyfish or newer recommended)
- **JDK 17**
- **Android SDK** API level 34

## 🚀 Getting Started

1. **Clone the repository**:
   ```bash
   git clone https://github.com/your-username/SIT-IDEA-BANK.git
   ```
2. **Open the project**:
   - Open Android Studio.
   - Select **File > Open** and navigate to the cloned directory.
3. **Sync Project with Gradle Files**: Let Android Studio download the necessary dependencies.
4. **Run the App**: 
   - Connect a physical Android device or start an emulator.
   - Click the **Run** ▶️ button in Android Studio.

## 📦 Building for Release

To generate a production-ready APK/AAB:
1. Open the terminal within Android Studio.
2. Run the Gradle build task:
   ```bash
   ./gradlew assembleRelease
   ```
3. Find your generated APK at: `app/build/outputs/apk/release/`

## 🤝 Contributing

Contributions, issues, and feature requests are highly welcome. 
- **Fork** the project
- **Create** your feature branch (`git checkout -b feature/AmazingFeature`)
- **Commit** your changes (`git commit -m 'Add some AmazingFeature'`)
- **Push** to the branch (`git push origin feature/AmazingFeature`)
- **Open a Pull Request**

---
*Built with ❤️ by the SIT-IDEA-BANK Team.*
