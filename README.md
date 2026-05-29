# Clinic Appointment Management App

A modern, offline-first Android application designed specifically for clinic receptionists to streamline patient bookings, schedule coordination, and visit logs. It features a premium, interactive **Glass Contrast** user interface using Material 3 and Jetpack Compose.

---

## ⚠️ Clinic Branding & Customization Disclaimer

The app is pre-configured with the branding **Healing Mind Neuro-Psychiatry Clinic** as a reference implementation. If you need to rename the clinic or change the app branding for a different client/location, please follow these steps:

1. **Change the App Launcher Name**:
   Open [strings.xml](file:///Users/swetabhsingh/Developer/Appointment_Android/app/src/main/res/values/strings.xml) and edit the `app_name` string resource:
   ```xml
   <string name="app_name">Your Clinic Name</string>
   ```

2. **Change the App Header Title**:
   Open [AppNavigation.kt](file:///Users/swetabhsingh/Developer/Appointment_Android/app/src/main/java/com/example/appointment/ui/AppNavigation.kt) and replace the title string inside the `TopAppBar`:
   ```kotlin
   title = { Text("Your Clinic Name", color = if (isDark) Color.White else Color.Black) }
   ```

3. **Update the Changelog & Documentation**:
   Ensure any reference in [Changelog.md](file:///Users/swetabhsingh/Developer/Appointment_Android/Changelog.md) or system documentation is updated accordingly.

---

## 📱 Features

- **Bookings (`BookScreen`)**:
  - Form to log new appointments using patient details (Name, Gender).
  - Modern `SegmentedButton` rows for Day Selection (Today/Tomorrow), Gender, and Appointment Type.
  - "Urgent Priority" switch available for both online and offline bookings.
  - Automated scheduling algorithms that generate token numbers and appointment times dynamically based on daily slots.
  - Popup confirmation dialog displaying the patient's token and assigned time.

- **Schedule (`ScheduleScreen`)**:
  - Double-tabbed interface to switch between "Today" and "Tomorrow" pending appointments.
  - Top metric cards displaying running counters for Offline, Online, and Urgent categories.
  - Smooth item list transitions using Compose `animateItem()`.
  - Green Checkmark action button to mark patients as Visited, moving them to the next stage.
  - Long-press gesture with haptic feedback to delete appointments.

- **Visited History (`VisitedScreen`)**:
  - List of completed/visited appointments.
  - Red Cross Mark action button to revert a patient back to the pending list if marked visited by mistake.
  - Protective "Clear Data" operation: permanently deletes all database records and counters after confirming by typing "DELETE".

- **Theme Support**:
  - Cycling between System Default (Auto), Light Mode, and Dark Mode.
  - Persistent theme settings saved via DataStore.

---

## 🛠️ Technology Stack

- **Language**: Kotlin (100%)
- **UI Framework**: Jetpack Compose with Material 3 UI design and dynamic animations
- **Architecture**: MVVM (Model-View-ViewModel) pattern
- **Dependency Injection**: Dagger Hilt
- **Local Persistence**:
  - **Room Database**: Offline-first local storage for patient and appointment records.
  - **DataStore Preferences**: Fast local storage for daily counter metrics and theme configurations.

---

## 📦 Builds & Installation

The build process generates both signed and unsigned package artifacts. The latest pre-built installation packages are available under the **GitHub Releases** section:
- **`Appointment_Android.apk`**: Pre-signed debug package ready for direct installation on Android devices for manual testing.
