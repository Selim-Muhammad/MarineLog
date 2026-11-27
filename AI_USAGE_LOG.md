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

## Entry 5 — Creating Missing Vector Assets
**Date:** 24/11/2026

**Prompt / Request:**

How can I add a Settings icon when the required icon does not appear in Android Studio's Vector Asset Studio?

**AI Response:**

Suggested creating a drawable resource file manually using XML vector path data as an alternative to Vector Asset Studio.

Also helped resolve an XML processing instruction error that occurred during compilation.

**Why It Worked:**

Creating the vector drawable manually allowed me to use the required Settings icon without relying on the available icons in Vector Asset Studio.

Vector drawables maintain their quality at different screen sizes and support the application's Material 3 colour scheme.

**How I Verified It:**

Created the Settings drawable resource and checked its appearance in Android Studio.

Successfully compiled the application after resolving the XML error.

Verified that the Settings icon displayed correctly in the bottom navigation bar on the Android emulator.

Committed and pushed the vector assets to GitHub.

---

## Entry 6 — Screen Organisation and Type-Safe Navigation
**Date:** 24/11/2026

**Prompt / Request:**

How should I organise the six screens from my design presentation into separate Kotlin packages and pass information between them using Navigation Compose?

**AI Response:**

Provided an implementation using separate screen files, reusable components, serializable navigation routes and a shared bottom navigation bar.

Reviewed the implementation and explained how to integrate the individual files into my existing project.

**Why It Worked:**

Separating the screens into individual packages improved code organisation and maintainability.

Type-safe navigation allowed information such as sighting IDs, species identifiers and species names to be passed between screens.

Moving the interface code into separate files reduced the responsibilities of MainActivity.kt.

**How I Verified It:**

Created the required packages and integrated the Kotlin files individually.

Compiled the application after adding each file to identify errors early.

Launched the application on the Android emulator and confirmed that all six screens were accessible.

Committed and pushed the implementation to GitHub.

---

## Entry 7 — Resolving Conflicting Overloads
**Date:** 24/11/2026

**Prompt / Request:**

Why am I receiving conflicting overload errors for MarineLogNavHost() and navigateToTopLevel() when compiling my application?

**AI Response:**

Identified that the errors indicated duplicate function definitions in MarineLogApp.kt and MarineLogNavHost.kt.

Suggested replacing the incorrect contents of MarineLogApp.kt while leaving MarineLogNavHost.kt unchanged.

**Why It Worked:**

Removing the duplicate function definitions resolved the conflicting overload errors.

Keeping the application shell and navigation graph in separate files maintained the intended application architecture.

**How I Verified It:**

Corrected the contents of MarineLogApp.kt.

Ran `.\gradlew.bat :app:assembleDebug` and received BUILD SUCCESSFUL.

Launched the application on the Android emulator and confirmed that the navigation system worked correctly.

---

## Entry 8 — Navigation Testing and Verification
**Date:** 24/11/2026

**Prompt / Request:**

How can I verify that navigation between my screens works correctly and that route arguments are preserved?

**AI Response:**

Suggested a series of tests covering screen transitions, route arguments, bottom navigation visibility, back navigation, screen rotation and dark mode.

**Why It Worked:**

Testing each navigation route individually helped verify that screens were connected correctly.

Testing screen rotation ensured that navigation state and route arguments were preserved when the device orientation changed.

Testing both light and dark modes helped verify that the Material 3 theme was applied consistently.

**How I Verified It:**

Performed all 12 navigation and interface tests on the Android emulator.

Confirmed that sighting IDs, species identifiers and species names were passed correctly between screens.

Verified back navigation, screen rotation and bottom navigation visibility.

Tested the application in both light and dark modes.

Captured screenshots during testing and confirmed that all tests passed.

---

## Entry 9 — Room Search and Filtering
**Date:** 26/11/2026

**Prompt / Request:**

How can I construct a Room DAO query that searches both species names and notes, supports filtering by observation date and location availability, and returns sightings in descending date order?

**AI Response:**

Suggested using a parameterised SQL query with LIKE conditions, an observation timestamp threshold and nullable coordinate checks. Recommended returning a Kotlin Flow to observe database changes.

**Why It Worked:**

The query combines multiple filtering conditions without requiring separate queries for each filter. Flow allows the Journal to update automatically when stored sightings change.

**How I Verified It:**

Created three sightings with different observation dates and successfully tested species searches, notes searches, chronological ordering and both Journal filters.

---

## Entry 10 — Validation Boundary Testing
**Date:** 26/11/2026

**Prompt / Request:**

What boundary conditions should I test for species names restricted to 2–80 characters, notes restricted to 500 characters, observation timestamps and optional geographic coordinates?

**AI Response:**

Suggested testing blank names, minimum and maximum character limits, future timestamps, incomplete coordinates and coordinates outside valid geographic ranges.

Provided eight automated unit tests covering these validation rules.

**Why It Worked:**

Boundary testing verifies that values immediately inside and outside permitted limits are handled correctly.

Separating validation from Compose allows these conditions to be tested independently.

**How I Verified It:**

Executed all eight automated unit tests successfully.

Manually confirmed that empty names, single-character names and future observation times were rejected.

---

## Entry 11 — Preventing Incorrect Undo Operations
**Date:** 26/11/2026

**Prompt / Request:**

Could storing the most recently deleted sighting in a single variable cause problems if multiple sightings are deleted while Snackbar notifications are queued? How can the Undo action reference the correct record?

**AI Response:**

Identified that a shared last-deleted variable could be overwritten by subsequent deletions.

Suggested including the deleted Sighting object directly in each deletion event and passing that object to the Undo function.

**Why It Worked:**

Each Snackbar action is associated with its corresponding deleted record rather than depending on mutable shared state.

The repository can restore the original entity instead of constructing an unrelated sighting.

**How I Verified It:**

Deleted a sighting through the Journal and selected Undo.

Confirmed that the deleted sighting reappeared with its displayed information intact.

---

## Entry 12 — Navigation After Database Operations
**Date:** 26/11/2026

**Prompt / Request:**

How can I display a successful save notification after navigating away from the Add/Edit Sighting screen without losing the Snackbar when the screen leaves composition?

**AI Response:**

Suggested placing a SnackbarHostState in the application-level Scaffold and passing a message callback through the navigation host.

Recommended checking that the originating screen remains the current navigation destination before popping the back stack.

**Why It Worked:**

The application-level Snackbar remains available after the Add/Edit screen closes.

Checking the current destination helps prevent unintended navigation when processing database operation results.

**How I Verified It:**

Created and edited sightings on the Android emulator and confirmed that the application returned to the Journal after saving.

Verified that the updated records appeared automatically.

---

## Entry 13 — Android Emulator Deployment Issue
**Date:** 26/11/2026

**Prompt / Request:**

My Gradle build succeeds, but Android Studio reports that Pixel 8 is already running while Logcat shows no connected devices. After restarting the emulator, MarineLog still displays the previous placeholder interface. How can I install the latest compiled APK?

**AI Response:**

Suggested terminating the stuck emulator process, performing a cold boot and executing `.\gradlew.bat :app:installDebug` to install the latest APK directly.

**Why It Worked:**

The assembleDebug task compiles the application but does not install it.

The installDebug task deploys the compiled APK to the connected emulator.

**How I Verified It:**

Received `BUILD SUCCESSFUL` and confirmation that the APK was installed on one device.

Opened MarineLog and confirmed that the functional sighting form replaced the previous placeholder interface.

---

## Entry 14 — WoRMS API Integration
Date: 26/11/2026

**Prompt / Request:**

How can I integrate the WoRMS REST API using Retrofit and Kotlin
serialization, while handling nullable JSON fields, nested taxonomy
data and network failures?

**AI Response:**

The AI response was to create a Retrofit interface, serializable
DTOs, domain models and a species repository with a 10-second
network timeout and structured error handling.

**Why It Worked:**

Separating the network layer from the UI allows API responses
to be processed independently and prevents network failures
from affecting the local sightings database.

**How I Verified It:**

I checked the three API endpoints in a browser, ran automated
JSON parsing and repository tests, and successfully retrieved
live species data through the Android emulator.

---

## Entry 15 — Marine Species Filtering
Date: 26/11/2026

**Prompt / Request:**

How can I filter WoRMS results to retain marine organisms,
exclude extinct species, resolve synonyms and categorise
results using their taxonomic class and phylum?

**AI Response:**

The AI response was to implement mapping functions that filter
marine records, exclude confirmed extinct organisms, resolve
accepted scientific names where available and remove duplicate
AphiaIDs. A SpeciesGroup enum categorises the results.

**Why It Worked:**

The mapping functions separate raw API responses from the
application's domain models and provide consistent categories
for local filtering without additional network requests.

**How I Verified It:**

I ran automated mapper and species-group tests. I also searched
for octopus in the emulator and verified that the Molluscs,
Jellyfish and corals, and All filters updated the displayed
results correctly.

---

## Entry 16 — API Error Handling and Retry
Date: 26/11/2026

**Prompt / Request:**

How should the Species Explorer handle empty responses,
HTTP errors, connection failures, timeouts and malformed
JSON without crashing the application?

**AI Response:**

The AI response was to implement structured API results,
separate loading, empty, success and error UI states,
and a retry function that repeats the previous search.

**Why It Worked:**

Explicit UI states allow the application to display appropriate
feedback for each outcome while keeping the local sightings
journal independent of the network connection.

**How I Verified It:**

I ran automated repository tests covering different API
responses and failures. I also tested an unsuccessful search,
disabled internet connectivity, restored the connection and
verified that Retry retrieved results successfully.

---

## Entry 17 — Species Details and Sighting Prefill
Date: 26/11/2026

**Prompt / Request:**

How can I pass an AphiaID through type-safe navigation,
retrieve species details and classification, and prefill
the existing sighting form with the selected species name?

**AI Response:**

The AI response was to retrieve the AphiaID through the
ViewModel's SavedStateHandle, request the species record
and classification concurrently, and pass the scientific
name into the AddEditSightingRoute.

**Why It Worked:**

This reuses the existing navigation and Room CRUD architecture
without duplicating the sighting form or database logic.

**How I Verified It:**

I opened Abdopus horridus from the search results, verified
its classification and habitat information, expanded the
full classification and opened the prefilled sighting form.
I saved the sighting and confirmed it appeared in the journal.

---

## Entry 18 — Missing Accessibility String Resource
Date: 26/11/2026

**Prompt / Request:**

Why does SpeciesExplorerScreen.kt fail to compile with
an unresolved reference to R.string.cd_search?

**AI Response:**

The AI response was to add the missing cd_search string
resource to strings.xml.

**Why It Worked:**

The search button referenced an accessibility description
that had not been defined in the application's resources.

**How I Verified It:**

I rebuilt the application and ran the automated unit tests.
Both completed successfully. I then installed the updated
APK and completed all 13 manual functional tests.

---

## Entry 19 — GPS Location Acquisition

**Date:** 26/11/2026

**Prompt / Request:**

How can FusedLocationProviderClient be integrated into the existing repository architecture to capture a single location without continuous background tracking?

**AI Response:**

The AI provided a location repository interface and a fused location implementation using a single location request, coroutine cancellation and a 10-second timeout.

**Why It Worked:**

Separating location acquisition from the UI maintained the existing application architecture and allowed location failures to be handled independently.

**How I Verified It:**

I injected simulated coordinates into the Android emulator using ADB and confirmed that the application displayed the expected latitude, longitude and reported accuracy.

---

## Entry 20 — Runtime Location Permissions

**Date:** 26/11/2026

**Prompt / Request:**

How should Android runtime location permissions be handled so that denying permission does not prevent users from recording sightings?

**AI Response:**

The AI implemented fine and coarse location permission checks using the Activity Result API, alongside permission error messages and shortcuts to Android settings.

**Why It Worked:**

Location remained optional, allowing users to record sightings without granting access to their position.

**How I Verified It:**

I denied location permission through Android settings and confirmed that the application displayed an appropriate error while still allowing sightings to be saved. Approximate location acquisition was attempted but timed out on the emulator.

---

## Entry 21 — GPS Coordinate Persistence

**Date:** 26/11/2026

**Prompt / Request:**

How can captured coordinates be integrated into the existing sighting form and Room database without changing the database schema?

**AI Response:**

The AI updated the sighting ViewModel and form to store captured coordinates using the existing nullable latitude and longitude fields. It also implemented location removal and prevented saving while location acquisition was in progress.

**Why It Worked:**

The existing database schema already supported optional coordinates, so no database migration was necessary.

**How I Verified It:**

I saved a sighting containing coordinates, verified its appearance under the With location filter, reopened it for editing and removed its coordinates. I confirmed that the updated sighting no longer appeared under the location filter.

---

## Entry 22 — Location Error Handling and Testing

**Date:** 26/11/2026

**Prompt / Request:**

How can location permission failures, disabled location services and acquisition timeouts be handled and tested without interrupting the sighting workflow?

**AI Response:**

The AI implemented separate location result states, user-facing error messages and eight automated tests covering permission decisions, error mapping and coordinate validation.

**Why It Worked:**

Explicit result states allowed the application to respond appropriately to different location failures while preserving the user's ability to save sightings.

**How I Verified It:**

The Gradle build and automated test task completed successfully. I manually verified permission denial, disabled location services, timeout handling and offline saving. Manual cancellation remains to be tested.

---

## Entry 23 — Coroutine Cancellation API Warning

**Date:** 26/11/2026

**Prompt / Request:**

How can the ExperimentalCoroutinesApi warning produced by the location request's await function be resolved?

**AI Response:**

The AI recommended explicitly opting into ExperimentalCoroutinesApi using the Kotlin OptIn annotation on the location acquisition function.

**Why It Worked:**

The annotation explicitly acknowledges the experimental coroutine API used to connect location requests with cancellation tokens.

**How I Verified It:**

I added the annotation, installed the updated application and successfully captured simulated GPS coordinates on the Android emulator.

---

## Entry 24 — Reactive Dashboard Statistics

**Date:** 27/11/2026

**Prompt / Request:**
How can I use Room COUNT queries and Kotlin Flow to calculate total sightings and distinct species without introducing another database table?

**AI Response:**
The AI response was to extend the existing DAO and repository with reactive aggregate queries and combine their results in a Dashboard ViewModel.

**Why It Worked:**
Room automatically updates the query results when sightings are inserted, edited or deleted, avoiding manually maintained counters.

**How I Verified It:**
I added three sightings representing two distinct species and confirmed that the Dashboard displayed three sightings and two species. I also tested deletion and Undo.

---

## Entry 25 — Monthly Statistics and Date Boundaries

**Date:** 27/11/2026

**Prompt / Request:**
How can I group stored observation timestamps into the last six calendar months while handling empty months, year boundaries and device time zones correctly?

**AI Response:**
The AI response was to use YearMonth and ZoneId to calculate calendar boundaries, group observation timestamps and populate months with no sightings with zero values.

**Why It Worked:**
Calendar-based grouping avoids incorrect assumptions about month lengths and ensures observations are assigned according to the device's time zone.

**How I Verified It:**
Nine unit tests were added for monthly calculations and boundary conditions. I also confirmed that the Dashboard displayed one October sighting and two November sightings.

---

## Entry 26 — Animated Dashboard Components

**Date:** 27/11/2026

**Prompt / Request:**
How can I animate numerical statistics and monthly chart bars in Jetpack Compose while keeping them connected to reactive database results?

**AI Response:**
The AI response was to implement separate statistic and chart composables using animateIntAsState and animateFloatAsState, with animation beginning after the database results become available.

**Why It Worked:**
The animations respond to state changes without modifying the underlying database values. The current month is highlighted using the coral accent colour.

**How I Verified It:**
I tested the Dashboard on the emulator, confirmed the animations and checked the chart against known observation dates.

---

## Entry 27 — Recent Sightings and Navigation

**Date:** 27/11/2026

**Prompt / Request:**
How can I display only the three most recent sightings and reuse the existing Edit Sighting navigation route when a record is selected?

**AI Response:**
The AI response was to introduce a limited Room query ordered by observation date and pass the selected sighting ID through the existing type-safe navigation route.

**Why It Worked:**
This reused the existing editing workflow without duplicating form logic or database operations.

**How I Verified It:**
I checked the ordering of recent sightings, opened a record for editing from the Dashboard and verified that the See all button opened the Journal.

---

## Entry 28 — Dashboard Database Testing

**Date:** 27/11/2026

**Prompt / Request:**
How can I test the Dashboard's Room aggregate queries without modifying or deleting the application's existing database records?

**AI Response:**
The AI response was to create instrumented tests using an in-memory Room database to verify empty results, distinct species counts, recent sighting ordering, date boundaries and deletion followed by restoration.

**Why It Worked:**
The temporary database isolates the test records from the application's persistent database.

**How I Verified It:**
I ran the instrumented test suite on the emulator and confirmed successful execution. I also manually tested the empty Dashboard, populated statistics and offline functionality.

---

## Entry 29 — Android Per-App Language Switching

**Date:** 27/11/2026

**Prompt / Request:**

Implement persistent English and Arabic language switching using an approach compatible with the existing ComponentActivity architecture and minimum SDK of 33, without introducing unnecessary dependencies.

**AI Response:**

The AI response was to use Android's native LocaleManager API, declare the supported languages in locales_config.xml and implement an AppLanguage helper to manage language selection.

**Why It Worked:**

Android provides native per-app language management from API 33. This allows the application to change its language and layout direction without modifying the existing activity architecture or introducing AppCompat dependencies.

**How I Verified It:**

I switched between English and Arabic, closed and reopened the application, and verified that the selected language persisted. I also created a sighting and confirmed that its species name and notes remained unchanged after switching languages.

---

## Entry 30 — Arabic String Resources and RTL Layout

**Date:** 27/11/2026

**Prompt / Request:**

Translate the application interface into Arabic using Android string resources while preserving formatting placeholders, scientific names and user-entered content. Ensure that navigation and interface components support right-to-left layouts.

**AI Response:**

The AI response was to create a values-ar resource directory containing Arabic translations, enable RTL support and use bidirectional isolation characters where dynamic text could contain mixed writing directions.

**Why It Worked:**

Android automatically selects the appropriate string resources and layout direction according to the application's configured locale. This avoids maintaining separate implementations of each screen.

**How I Verified It:**

I tested all six application screens in Arabic and confirmed that translated labels, navigation, validation messages and layout direction worked correctly. Screenshots were captured as evidence.

---

## Entry 31 — Settings Screen Implementation

**Date:** 27/11/2026

**Prompt / Request:**

Replace the placeholder Settings screen with a functional Material 3 interface containing accessible language selection, privacy information and application version details.

**AI Response:**

The AI response was to implement selectable language rows, radio buttons, reusable information cards and scrollable sections for language, privacy and application information. The privacy wording was refined to avoid unsupported claims about data storage and backups.

**Why It Worked:**

The Settings screen integrates with the native language management API while maintaining the existing Material 3 theme. Reusable components and selection semantics provide a consistent and accessible interface.

**How I Verified It:**

I opened Settings in both languages, verified the selected radio button, checked the RTL arrangement and confirmed that switching languages updated the application successfully.

---

## Entry 32 — Localised Dates and Taxonomy

**Date:** 27/11/2026

**Prompt / Request:**

Localise sighting dates, monthly chart labels, taxonomic ranks and species statuses according to the selected application language without translating scientific names or modifying API data.

**AI Response:**

The AI response was to introduce locale-aware date formatters and a TaxonomyLabels helper that maps known API rank and status values to translated string resources. Unrecognised values retain their original API representation.

**Why It Worked:**

Separating presentation labels from the underlying API data allows the interface to display translated information without changing species identifiers or scientific classifications.

**How I Verified It:**

I inspected the Dashboard, Journal, Add/Edit Sighting and Species Details screens in Arabic. Month names, date formatting, taxonomy labels and species statuses were displayed correctly, while scientific names remained unchanged.

---

## Entry 33 — Automated Localisation Testing

**Date:** 27/11/2026

**Prompt / Request:**

Create unit tests covering language selection, unsupported locale handling, taxonomy resource mapping and locale-aware date formatting.

**AI Response:**

The AI response was to implement 16 unit tests across AppLanguageTest, TaxonomyLabelsTest and DateTimeFormatTest.

**Why It Worked:**

Testing the localisation helpers independently allows language mapping, resource selection and date formatting behaviour to be checked without requiring an emulator.

**How I Verified It:**

I executed `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest` and received BUILD SUCCESSFUL. I also completed 15 manual localisation checks and four language-switching checks successfully.

---

## Entry 34 — Dashboard Component Refactoring

**Date:** 27/11/2026

**Prompt / Request:**

Refactor the Dashboard screen into smaller Jetpack Compose components for the header, statistics cards, monthly chart and recent sightings. Improve floating action button behaviour and prevent it from obstructing content while preserving existing animations and reactive database statistics.

**AI Response:**

The AI response was to extract the Dashboard components into a dedicated components package, introduce shared layout dimensions, implement a collapsible floating action button and improve accessibility semantics.

**Why It Worked:**

Separating presentation components from screen-level state management improved maintainability without changing the underlying database queries or ViewModel logic.

**How I Verified It:**

I successfully built and installed the application, checked the statistics and chart, tested recent sighting navigation, verified FAB behaviour and checked the Arabic layout.

---

## Entry 35 — Sighting Form Component Refactoring

**Date:** 27/11/2026

**Prompt / Request:**

Separate the Add/Edit Sighting screen into reusable form components, location controls, validation message mappings, date and time pickers, and confirmation dialogs. Preserve existing validation, GPS permission handling and unsaved changes protection.

**AI Response:**

The AI response was to extract five focused Kotlin component files and simplify the main Add/Edit Sighting screen. Accessibility live regions were included for location capture progress, results and errors.

**Why It Worked:**

The separation reduced the complexity of the main screen while retaining existing form state management, validation and location capture functionality.

**How I Verified It:**

I successfully built the application and tested form validation, sighting creation, editing, date and time selection, GPS controls, unsaved changes confirmation and Arabic localisation.

---

## Entry 36 — Species Explorer and Details Refactoring

**Date:** 27/11/2026

**Prompt / Request:**

Refactor the Species Explorer and Species Details screens into dedicated components for search, group filters, result cards, species information, taxonomy and habitat. Improve accessibility without modifying the WoRMS API integration.

**AI Response:**

The AI response was to create six focused components, introduce wrapping result chips, add accessibility announcements for result counts and merge related taxonomy and habitat information into logical accessibility elements.

**Why It Worked:**

The changes separated UI responsibilities while preserving the existing search, filtering, API state handling and navigation behaviour.

**How I Verified It:**

I successfully built and installed the application, searched for marine species, applied group filters, inspected taxonomy and habitat information, expanded the classification, tested sighting prefill and verified Arabic localisation.

---

## Entry 37 — Journal and Settings Component Refactoring

**Date:** 27/11/2026

**Prompt / Request:**

Extract the Journal search field, filters, sighting list and deletion confirmation dialog into separate components. Refactor Settings into reusable information cards and language selection controls while preserving Undo and persistent language switching.

**AI Response:**

The AI response was to create six component files across the Journal and Settings packages, introduce consistent FAB clearance, add accessible result count announcements and retain radio-button semantics for language selection.

**Why It Worked:**

The refactoring simplified both screens without changing database operations, deletion restoration or Android's per-app language management.

**How I Verified It:**

I successfully built the application, tested Journal search and filters, verified deletion and Undo, checked FAB clearance, inspected Settings information and confirmed that language selection persisted after restarting the application.

---

## Entry 38 — Final Automated Unit Testing

**Date:** 27/11/2026

**Prompt / Request:**

Execute the complete unit test suite and retrieve the exact number of tests, failures, errors and skipped tests from the Gradle XML test reports.

**AI Response:**

The AI response was to provide Gradle commands to rerun the unit tests and PowerShell commands to extract and aggregate the generated test results.

**Why It Worked:**

Reading the generated XML reports provided measurable evidence of the application's automated test results across its validation, networking, location, statistics and localisation functionality.

**How I Verified It:**

I executed the commands and confirmed that all 61 unit tests across 12 test classes passed, with zero failures, zero errors and zero skipped tests.

---

## Entry 39 — Database Integrity Verification

**Date:** 27/11/2026

**Prompt / Request:**

Verify that deleting and restoring a sighting preserves its original database identity and timestamps, and that editing an existing sighting preserves its creation timestamp while updating its modification timestamp.

**AI Response:**

The AI response was to use Android Studio's Database Inspector with live updates enabled and compare the stored records before and after performing deletion, restoration and editing operations through the application.

**Why It Worked:**

Inspecting the underlying Room database provided direct evidence that the application maintained record identity and correctly handled timestamp updates.

**How I Verified It:**

I inspected the sightings table using Database Inspector. The restored sighting retained its original ID and timestamps. Editing the sighting preserved its original ID and creation timestamp, updated its modification timestamp and stored the new notes without creating an additional record.

---

## Entry 40 — Final Application Regression Review

**Date:** 27/11/2026

**Prompt / Request:**

Review the application's functional testing results from the previous implementation milestones and identify outstanding verification requirements before submission.

**AI Response:**

The AI response was to organise the verification into automated testing, database integrity, functional regression, localisation and accessibility categories, using the existing milestone test results to avoid unnecessary repetition.

**Why It Worked:**

Reviewing previously completed tests alongside the final automated test results provided a consolidated overview of the application's verified functionality.

**How I Verified It:**

I reviewed the successful build results and previously completed manual tests covering sighting creation, editing, deletion, Undo, Journal filtering, species discovery, GPS controls, Dashboard statistics and persistent English and Arabic language switching. The final unit test suite passed successfully. Extended accessibility, rotation, approximate GPS acquisition and a fresh instrumented test run remain outstanding.

---