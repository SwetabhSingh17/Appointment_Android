# Changelog

All notable changes to the Medical Clinic Receptionist App will be documented in this file.

## [1.0.0] - Initial Development & Modernization

### Added
- **Clinic Branding**:
  - Renamed the application to **Healing Mind Neuro-Psychiatry Clinic**.
  - Implemented a professional clinic-branded palette (Clinic Navy).
  - Designed and added a custom medical-themed adaptive app icon.
- **Core Architecture**:
  - Initialized Android app with Kotlin, Jetpack Compose, and Material 3.
  - Configured MVVM architecture using **Hilt** for dependency injection.
  - Setup **Room Database** for offline persistence of `Appointment` records.
  - Setup **DataStore Preferences** (`DailyCountersDataStore`) for persisting daily counter metrics and theme preferences.
- **Screens / Navigation**:
  - Added Bottom Navigation Bar with 3 tabs: **Book**, **Schedule**, and **Visited**.
  - Added TopAppBar with an overarching application title ("Healing Mind Neuro-Psychiatry Clinic") and a **Theme Toggle** action button.
- **Book Page (`BookScreen`)**:
  - Implemented Patient Name, Gender, Appointment Type (Online/Offline), and target Day (Today/Tomorrow) selection.
  - Added an "Urgent Priority" switch available for both Online and Offline bookings.
  - Auto-generation of dynamic tokens and times via intelligent booking algorithms based on the day's counters.
  - Pop-up confirmation dialog displaying token number and scheduled time.
- **Schedule Page (`ScheduleScreen`)**:
  - Tabbed interface to switch between "Today" and "Tomorrow" pending appointments.
  - Elevated counter cards at the top displaying current metrics (Offline, Online, Urgent).
  - List of pending appointments with smooth `animateItem()` transitions.
  - Replaced toggle switch with a **Green Checkmark** button to mark patients as "Visited" and move them to the next screen.
  - Added **Long-Press to Delete** gesture with haptic feedback support.
- **Visited Page (`VisitedScreen`)**:
  - List of completed/visited appointments.
  - Added a **Red Cross Mark** button on visited items to move them back to the Pending/Schedule list.
  - Red "Clear Data" button to permanently delete all records with a protective confirmation dialog requiring the user to type "DELETE".
- **Main Page (`MainScreen`)**:
  - Added a placeholder `MainScreen` and `MainScreenViewModel` to satisfy UI and Unit tests.
- **Theme Support**:
  - Implemented **Glass Contrast Theme** with semi-transparent elements that adapt to Light/Dark modes.
  - Centralized theme detection using `CompositionLocalProvider` to fix device-specific issues (OnePlus 11).
  - Cycle between 3 states: System Default (Auto), Light Mode, and Dark Mode.
  - State is saved persistently using `DataStore`.

### Changed
- **UI Modernization (Material 3)**:
  - Upgraded older flat UI elements to `ElevatedCard`.
  - Migrated standard RadioButtons to modern `SingleChoiceSegmentedButtonRow` and `SegmentedButton` for Day, Gender, and Appointment Type selections.
  - Enhanced spacing, typography, and contrast to meet Android 17 design standards.

### Fixed
- **Build Environment**:
  - Addressed build failures by explicitly targeting JDK 17 in `gradle.properties`.
  - Disabled `android.newDsl` for full Hilt plugin compatibility.
  - Corrected `collectAsState` extension imports across UI screens.
  - Resolved `Unresolved reference 'DataRepository'` and `MainScreen` errors in tests by implementing missing `DataRepository`, `MainScreenViewModel`, and `MainScreen` components.
