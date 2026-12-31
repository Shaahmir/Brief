# Brief

Brief is an Android multimedia application built with Kotlin and Jetpack Compose. It brings news, audio, and video content together in a single application, allowing users to explore news articles, listen to audio content, and watch videos through dedicated screens and media players.

## About the App

Brief is an Android application focused on providing access to different forms of digital media through a unified interface. It integrates separate services for retrieving news, audio, and video content, with dedicated screens for browsing and consuming each type of media.

The application uses a multi-screen architecture with navigation between its main sections. It also includes dedicated audio and video playback experiences, allowing users to interact with media through playback controls and a mini player for audio.

## Features

* Dedicated news section for exploring news content
* Audio section for browsing and listening to audio content
* Video section for browsing and watching video content
* Dedicated audio player with playback controls
* Mini player for accessing audio playback
* Dedicated video player with playback controls
* Video playback with fullscreen support
* Navigation between multiple application screens
* API integration for retrieving news, audio, and video content
* ViewModel-based state management
* Separate API services and data models
* Modern interface built with Jetpack Compose

## Built With

* Kotlin – Primary programming language
* Jetpack Compose – Modern declarative UI toolkit
* Android Studio – Android development environment
* ViewModel – UI state and application logic management
* Navigation Compose – Navigation between application screens
* Retrofit – HTTP client for API integration
* ExoPlayer (Media3) – Audio and video playback
* Coil – Image loading
* Gradle – Build automation

## App Architecture

Brief follows a structured Android application architecture with separate packages for API services, data models, navigation, and UI screens.

The application introduces:

* Separate API services for news, audio, and video
* Dedicated data models for handling API responses
* Multiple screens with dedicated responsibilities
* Navigation between application screens
* ViewModels for managing UI state and application logic
* Separation of UI components, data models, and API communication
* Dedicated audio and video playback screens
* Reusable UI components, including the audio mini player

## API Configuration

Brief uses external APIs to retrieve news, audio, and video content. API keys are required for accessing these services.

For security reasons, API keys are not included in the repository. Developers must configure their own API keys before running the application.

### Setup

1. Clone the repository:

   ```bash
   git clone https://github.com/Shaahmir/Brief.git
   cd Brief
   ```

2. Create your local configuration file by copying the example:

   Windows (PowerShell):

   ```powershell
   Copy-Item local.properties.example local.properties
   ```

   macOS / Linux:

   ```bash
   cp local.properties.example local.properties
   ```

3. Open `local.properties` and configure the required values:

   ```properties
   sdk.dir=YOUR_ANDROID_SDK_PATH

   NEWS_API_KEY=YOUR_NEWS_API_KEY
   VIDEO_API_KEY=YOUR_VIDEO_API_KEY
   AUDIO_API_KEY=YOUR_AUDIO_API_KEY
   ```

4. Replace the placeholder values with your Android SDK path and respective API keys.

5. Open the project in Android Studio and allow Gradle to sync.

Important:

* Never commit your `local.properties` file or expose your API keys publicly.
* `local.properties` is intended to remain local to your development environment.
* Make sure the required API services are accessible and your API keys are valid.

## Running the Project

Clone the repository:

```bash
git clone https://github.com/Shaahmir/Brief.git
cd Brief
```

Follow the API Configuration instructions before building the application.

Open the project in Android Studio and allow Gradle to sync.

The project can also be built from the command line.

### Windows

```powershell
.\gradlew.bat assembleDebug
```

### macOS / Linux

```bash
./gradlew assembleDebug
```

The generated debug APK will be available inside:

```text
app/build/outputs/apk/debug/
```

## Development Scope

The project covers the following Android development concepts and technologies:

* Kotlin for Android development
* Jetpack Compose UI development
* Compose state management
* ViewModel and UI state architecture
* Multi-screen application development
* Navigation between screens
* REST API integration using Retrofit
* Working with API responses and data models
* API key and local configuration management
* Audio playback using Android Media3
* Video playback using ExoPlayer
* Media playback controls and fullscreen functionality
* Mini player implementation
* Image loading using Coil
* Separation of application components and responsibilities
* Android project structure and Gradle
* Git and GitHub version control

The application continues to evolve with improvements to its functionality, media playback experience, and application architecture.

## License

This application is licensed under the terms of the LICENSE file included in this repository.
