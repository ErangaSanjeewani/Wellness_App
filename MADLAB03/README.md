# WellnessTracker

A personal wellness Android application built with Kotlin that helps users track their habits and mood.

## Features

- **Habit Tracker**: Track daily habits and build positive routines
- **Mood Journal**: Record daily mood and emotions
- **Settings**: Customize your wellness experience

## Architecture

This project follows the **MVVM (Model-View-ViewModel)** architecture pattern with:

- **Single Activity Architecture**: Uses `MainActivity` as the host
- **Navigation Component**: Fragment navigation with `androidx.navigation`
- **Bottom Navigation**: Easy switching between main features
- **ViewModels**: Separate ViewModel for each fragment to manage UI-related data
- **StateFlow**: Reactive state management for UI updates

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Android Views with ViewBinding
- **Architecture**: MVVM (Model-View-ViewModel)
- **Navigation**: AndroidX Navigation Component
- **Design**: Material Design 3 (MD3) with light/dark theme support
- **Lifecycle**: AndroidX Lifecycle components
- **Coroutines**: Kotlin Coroutines for asynchronous operations

## Project Structure

```
com.wellness.tracker/
├── MainActivity.kt                    # Main activity hosting fragments
├── ui/
│   ├── habittracker/
│   │   ├── HabitTrackerFragment.kt   # Habit tracking UI
│   │   └── HabitTrackerViewModel.kt  # Habit tracking logic
│   ├── moodjournal/
│   │   ├── MoodJournalFragment.kt    # Mood journal UI
│   │   └── MoodJournalViewModel.kt   # Mood journal logic
│   └── settings/
│       ├── SettingsFragment.kt       # Settings UI
│       └── SettingsViewModel.kt      # Settings logic
```

## Dependencies

- AndroidX Core KTX: 1.12.0
- AppCompat: 1.6.1
- Material Design 3: 1.11.0
- ConstraintLayout: 2.1.4
- Navigation Component: 2.7.6
- Lifecycle Components: 2.7.0
- Fragment KTX: 1.6.2
- Activity KTX: 1.8.2

## Getting Started

1. Clone the repository
2. Open the project in Android Studio
3. Sync Gradle files
4. Run the app on an emulator or physical device

## Minimum Requirements

- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Compile SDK**: 34

## Theme

The app uses Material Design 3 with automatic light/dark theme support based on system settings.

## License

This project is created for personal wellness tracking purposes.
