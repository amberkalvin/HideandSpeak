\# Project Overview: Hide and Speak - Scripture Memorization Android App



\## 1. App Description

Create a native Android application designed to help users memorize scripture through multi-modal learning. The app will allow users to save, recall, practice, and delete Bible verses. It should feel native, fluid, and heavily utilize modern Android design principles. App will be called Hide and Speak. 



\## 2. Tech Stack \& Architecture

\* \*\*UI Framework:\*\* Jetpack Compose.

\* \*\*Design System:\*\* Material Design 3 (Material You / 2026 Google Pixel aesthetic with dynamic color theming, high border radius, and clean typography).

\* \*\*Local Storage:\*\* Room Database (for saving verses, translations, and user progress).

\* \*\*APIs:\*\* Native Android `TextToSpeech` (TTS) and `SpeechRecognizer` (STT).

\* \*\*Architecture:\*\* MVVM (Model-View-ViewModel) using Kotlin.



\## 3. Core Features



\### A. Verse Management

\* \*\*Add/Edit/Delete:\*\* Users can manually add verses, edit the text, or delete them when no longer needed.

\* \*\*Bible Versions:\*\* Support saving verses with a tag for the top 4 prevalent versions: NIV, ESV, KJV, and NLT. (Include a dropdown/selector when adding a verse).

\* \*\*Library View:\*\* A clean, searchable list or grid of all saved verses.



\### B. Paginated Memorization Modes

When a user selects a verse, open a paginated view (e.g., using Compose `HorizontalPager`) with the following practice modes:

1\.  \*\*Read \& Listen (TTS):\*\* Displays the full text. Includes a prominent "Play" button using Android's native TTS to read the verse. Add an option to loop/repeat the audio continuously.

2\.  \*\*Fill in the Blank:\*\* The app randomly removes key words from the verse, replacing them with blank text fields or interactive chips for the user to fill in.

3\.  \*\*Recite (STT):\*\* Uses Android's Speech-to-Text. The user presses a microphone button and recites the verse. The app transcribes the speech, compares it to the saved verse text, and highlights missed or incorrect words in red, and correct words in green.



\## 4. UI/UX Guidelines

\* \*\*Style:\*\* Think 2026 Pixel device. Use edge-to-edge displays, translucent navigation bars, and large, friendly typography (Google Sans if available).

\* \*\*Dark Mode:\*\* Full support for system-wide dark mode.

\* \*\*Animations:\*\* Smooth page transitions between the memorization modes and subtle haptic feedback for correct/incorrect STT recitals.



\## 5. Agent Instructions

\* \*\*Agent Task 1:\*\* Initialize the Android project with Jetpack Compose and set up the Room Database schema (Entities for `Verse` with fields for id, text, reference, translation, and date added).

\* \*\*Agent Task 2:\*\* Build the Main Library Screen and the "Add Verse" bottom sheet/dialog.

\* \*\*Agent Task 3:\*\* Implement the `HorizontalPager` UI for the memorization modes.

\* \*\*Agent Task 4:\*\* Integrate `TextToSpeech` for the listening tab and `SpeechRecognizer` with the string-comparison logic for the Recite tab.

