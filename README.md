# FitPlan – Daily Activity Planner

CSC 402 Mobile Application Programming – **Group 4 (Team04)** | Instructor: Noura Alqahtani

FitPlan turns a daily calorie goal into a clear daily activity plan. The user enters a calorie goal, the available time and a fitness level (Beginner / Intermediate / Advanced). The app generates a plan (walking, cardio, running, stairs), runs a timer for each activity and tracks progress. All data is stored on the device. Built with Kotlin and Jetpack Compose.

## Features
| # | Feature | Priority |
|---|---------|----------|
| F1 | Goal & User Input | Must |
| F2 | Daily Plan Generation & Activity List | Must |
| F3 | Activity Timer | Must |
| F4 | Completion & Progress Tracking | Must |
| F5 | Local History | Must |
| F6 | Reminder Notifications | Should |
| F7 | Weekly Statistics | Could |

## Team
Layan Alshehri, Jouri Alshurie, Lina Alshehri, Buthaynah Fareed, Bayan Alqahtani, Mzoon Alqhtani, Kadi Alqahtani

## Architecture
MainActivity hosts a Compose NavHost. Screen events reach FitPlanViewModel through callbacks, and the ViewModel reads and writes local data through FitPlanRepository. Room stores daily records and plan items. Preferences DataStore stores goal defaults and reminder preferences. WorkManager schedules daily activity reminders.

## Navigation

The four bottom tabs are Home, Plan, History and Settings. Goal Input, Activity Timer, Progress Details and Weekly Statistics are separate destinations. Plan and Progress Details accept a date; Activity Timer accepts a Room plan item ID.

## Final submission candidate

Open the repository root in Android Studio. Use Android SDK 35 and Gradle JDK 17 or 21. Select the app configuration and run on Android 7.0 or newer. No account or API keys are needed. Enter a goal to generate the first plan. Plans and completions are stored locally in Room, and reminder preferences are in DataStore. Allow notifications on Android 13 or newer to try reminders. Daily reminder delivery is approximate.

See [the acceptance test plan](docs/final/Acceptance_Test_Plan.md) and [the AI disclosure log](docs/final/AI_Use_Disclosure.md). The candidate should be tested from a clean extract before the final release is published.
