# MARINELOG — AI PROMPT LOG

**Module:** CMPU3026 — Mobile Software Development  
**Project:** MarineLog

---

## Entry 1 — Application Architecture and Planning
**Date:** 15/11/2026

**Prompt / Request:**

I have decided to develop MarineLog, an Android application for recording marine wildlife sightings and discovering information about different species. Help me plan the application's architecture, including screen organisation, local data storage, and additional features.

**AI Response:**

Suggested organising the application into six screens: Dashboard, Sightings Journal, Add/Edit Sighting, Species Explorer, Species Details, and Settings.

Recommended Kotlin and Jetpack Compose for the interface, Room for local storage, the WoRMS REST API for species information, and GPS for recording sighting locations.

**Why It Worked:**

The proposed architecture helped me organise my application idea into manageable components and understand how the interface, database, and external services would interact.

**How I Verified It:**

Reviewed the architecture against the coursework requirements and incorporated the relevant components into my application design presentation.

---

## Entry 2  Gradle Compatibility Fix
**Date:** 15/11/2026

**Prompt / Request:**

My Android Studio project is failing to build because some AndroidX dependencies require a newer compile SDK. Help me resolve the errors and provide the complete Gradle file.

**AI Response:**

Recommended changing `compileSdk` to 37 while keeping `minSdk` at 33 and `targetSdk` at 36.

**Why It Worked:**

The newer compile SDK satisfied the requirements of the AndroidX Core and Lifecycle dependencies without changing the minimum Android version supported by the application.

**How I Verified It:**

Synchronised Gradle, rebuilt the project, and successfully launched the application on the Android emulator. The screen displayed "Hello Android".

**File Modified:** `app/build.gradle.kts`

---

## Entry 3  Git and GitHub Setup
**Date:** 15/11/2026

**Prompt / Request:**

Help me set up Git and connect my MarineLog project to GitHub so I can track my development progress through incremental commits.

**AI Response:**

Provided instructions for initialising Git, configuring `.gitignore`, reviewing tracked files, creating commits, and connecting the local project to GitHub.

**Why It Worked:**

Git allows me to track changes throughout development and maintain a record of how the application progresses from the initial project to the completed implementation.

**How I Verified It:**

Executed the commands in the Android Studio terminal, checked the staged files, and successfully created the initial commit.


---

## Entry 4 — Gradle Dependencies and Material 3 Theme
**Date:** 23/11/2026

**Prompt / Request:**

Help me implement the next stage of MarineLog using the architecture established in my design presentation. Let's make the required Android dependencies.

**AI Response:**

suggested Gradle dependencies for Room, Navigation Compose, Retrofit, Kotlin Serialization, and Google Play Location Services, along with an initial Material 3 theme and starter interface.

reviewed the proposed implementation, adapted the Gradle configuration to my existing project, and provided instructions for integrating the dependencies and theme files.


**Why It Worked:**

The dependency configuration prepared MarineLog for local database storage, navigation, API integration, and GPS functionality.

Material Theme Builder allowed me to create a consistent ocean-themed interface using teal (`#00838F`) and coral (`#FF7A59`) as the main colours.

The resulting theme provides consistent styling for the application's interface and supports both light and dark modes.

**How I Verified It:**

Successfully synchronised Gradle and ran `.\gradlew.bat :app:assembleDebug`, receiving `BUILD SUCCESSFUL`.

Exported the colour palette from Material Theme Builder and integrated it into the project.

Rebuilt the application after updating the theme files and confirmed that compilation succeeded.

Launched MarineLog on the Android emulator and visually confirmed that the ocean gradient, typography, Material 3 card, buttons, and floating action button displayed correctly.

Committed and pushed the changes to GitHub.

---

