<div align="center">

  <img src="docs/assets/hero-banner.svg" alt="SIT IDEA BANK — Native Kotlin Jetpack Compose Banking App" width="100%" />

  <br />
  <br />

  <img src="https://img.shields.io/badge/Status-Active-success?style=for-the-badge" alt="Status" />
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Platform: Android" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Language: Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="UI: Jetpack Compose" />
  
  <br />
  
  # 🏦 SIT IDEA BANK 
  **(Formerly FazilPay)**

  **A modern, robust, and highly scalable native Android banking & finance application.** <br/>
  Built using industry-standard architectures, fluid reactive UI, and the latest Jetpack libraries.

  [Explore The Features](#-key-features) • [View Tech Stack](#%EF%B8%8F-tech-stack--architecture) • [Getting Started](#-getting-started)
  
</div>

---

## 📖 Overview

**SIT IDEA BANK** is a conceptual next-generation mobile banking application tailored for the Android ecosystem. By combining sleek **Material Design 3 (Material You)** aesthetics with a highly performant **MVVM architecture**, it delivers a seamless user experience that is both beautiful and highly maintainable. 

This repository serves as a showcase of modern Android development practices, demonstrating clean code separation, state-of-the-art state management, and declarative UI composition.

---

## ✨ Key Features

| Feature | Description |
| :--- | :--- |
| 🎨 **Declarative UI** | Built entirely with **Jetpack Compose**, moving away from legacy XML layouts to provide highly responsive and fluid interactions. |
| 💎 **Material You** | Adopts **Material Design 3** guidelines, offering dynamic theming, smooth transitions, and premium aesthetic components. |
| 🧭 **Safe Navigation** | Uses **Jetpack Navigation Compose** for robust, type-safe, and dynamic routing between various screens. |
| 💾 **Data Persistence** | Implements efficient JSON serialization and deserialization via Google's **GSON** for lightweight on-device storage. |
| ⚡ **Asynchronous Core** | Heavily utilizes **Kotlin Coroutines** and **Flows** for offloading heavy computations from the UI thread, ensuring a locked 60 FPS experience. |
| 🏗️ **MVVM Architecture** | Strictly adheres to the **Model-View-ViewModel** design pattern, ensuring complete separation of business logic and UI presentation. |

---

## 🛠️ Tech Stack & Architecture

This project is built on the shoulders of modern giants in the Android ecosystem.

### 🧩 Core Technologies
- **Language**: [Kotlin](https://kotlinlang.org/) (JVM Target 17) - Concise, safe, and interoperable.
- **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose) - Native UI toolkit.
- **Build System**: Gradle with Kotlin DSL (`build.gradle.kts`).

### 📦 Jetpack Libraries
- `lifecycle-viewmodel-compose` - State management and ViewModel bindings.
- `navigation-compose` - Declarative navigation.
- `activity-compose` - Integration of Compose into core Android Activities.

### 🏗️ Architecture Diagram
```mermaid
graph TD
    UI[Jetpack Compose UI] -->|User Intent| VM[ViewModel]
    VM -->|State Updates| UI
    VM -->|Data Request| Repository
    Repository -->|JSON Data| GSON[GSON Parser]
    Repository -->|Local State| Model[Data Models]
```

---

## 📂 Project Structure

```text
SIT-IDEA-BANK/
├── app/
│   ├── src/main/java/com/fazilpay/app/
│   │   ├── data/             # Data models, persistence, and business logic
│   │   ├── navigation/       # Compose Navigation graphs and routes
│   │   ├── ui/               # Jetpack Compose UI components
│   │   │   ├── components/   # Reusable stateless UI widgets
│   │   │   ├── screens/      # Full-screen Compose layouts
│   │   │   └── theme/        # Colors, typography, and shape definitions
│   │   ├── viewmodel/        # UI state holders and business logic managers
│   │   └── MainActivity.kt   # Single-Activity entry point
│   └── build.gradle.kts      # App-level dependencies
└── build.gradle.kts          # Project-level build configurations
```

---

## ⚙️ Prerequisites

To run and build this project locally on your machine, you must have the following installed:
- 📱 **Android Studio** (Jellyfish or newer recommended)
- ☕ **Java Development Kit (JDK) 17**
- 🤖 **Android SDK** API level 34 (Upside Down Cake)

---

## 🚀 Getting Started

Follow these steps to get the app running in your local development environment.

**1. Clone the repository**:
```bash
git clone https://github.com/your-username/SIT-IDEA-BANK.git
```

**2. Open the project**:
- Launch **Android Studio**.
- Select **File > Open** and navigate to your cloned `SIT-IDEA-BANK` directory.

**3. Sync Gradle**: 
- Allow Android Studio to download the necessary dependencies. This may take a few minutes depending on your internet connection.

**4. Build & Run**: 
- Connect a physical Android device via USB/Wi-Fi or start an Android Virtual Device (Emulator).
- Click the **Run** ▶️ button in the top toolbar.

---

## 📦 Building for Release (Production)

To generate a production-ready, optimized APK:

1. Open the terminal within Android Studio.
2. Execute the release build task:
   ```bash
   ./gradlew assembleRelease
   ```
3. Locate your generated APK in the output directory: 
   `app/build/outputs/apk/release/`

---

## 🤝 Contributing

Contributions, bug reports, and feature requests are highly welcome! We love the open-source community.

1. **Fork** the repository
2. **Create** your feature branch: `git checkout -b feature/AmazingFeature`
3. **Commit** your changes: `git commit -m 'Add some AmazingFeature'`
4. **Push** to the branch: `git push origin feature/AmazingFeature`
5. **Open a Pull Request** 🚀

---

<div align="center">
  <sub>Built with ❤️ and Kotlin by the SIT-IDEA-BANK Team.</sub>
</div>
