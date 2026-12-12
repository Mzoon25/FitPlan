# FitPlan AI Use and Disclosure

## Milestone 3
Codex drafted initial Compose components and Navigation Compose routes and suggested test scenarios. The team followed routes and checked plan generation, activity completion, progress, past records, weekly totals and reminder-time selection in Android Studio.

## Final submission candidate
Codex assisted with Room entities, DAO queries and transactions, DataStore preferences, the ViewModel, notification scheduling, and delivery drafts. It also helped separate Compose Route and Screen functions, move user-facing text to strings.xml, and add accessibility semantics for controls and displayed values.

| Area | Files | Review evidence |
| --- | --- | --- |
| On-device data | FitPlanDatabase.kt, FitPlanRepository.kt | Stop and Run preserved the completed walk and progress of 68/400 kcal. |
| UI state and navigation | FitPlanViewModel.kt, AppNavHost.kt, Routes.kt, PlanScreen.kt, MainActivity.kt | The team generated a plan, paused and resumed the timer, and finished an activity. |
| Notifications | Reminders.kt, AndroidManifest.xml | The team received activity and goal-reached notifications during emulator testing and confirmed an audible activity reminder on the updated build. |
| Accessibility | ScreenComponents.kt, GoalInputScreen.kt, HomeScreen.kt, TimerScreen.kt, ProgressDetailsScreen.kt | TalkBack read key goal, progress and timer information. The goal and details screens remained readable with enlarged text. |

On 12 December 2026, the team ran the updated review ZIP from a fresh extraction outside OneDrive on Medium Phone (API 37.1). A second completed walk increased progress from 68/400 to 136/400 kcal. Verification of the final ZIP associated with the v1.0-final GitHub release is pending.

## Final-stage team disclosure

Each member reported using Gemini to troubleshoot coding errors and suggest manual test scenarios. The table records each member's assigned area. The team ran selected scenarios in the Android Studio emulator and compared the observed results with expected behavior. Project Documentation, Section 6 and Appendix B, record the outcomes, including saved progress, reminder delivery, TalkBack and enlarged text.

| Member | Assigned area | Reported use |
| --- | --- | --- |
| Layan Alshehri | Home Dashboard and Progress Details | Troubleshooting coding errors and generating manual test scenarios. |
| Jouri Alshurie | Goal & Input | Troubleshooting coding errors and generating manual test scenarios. |
| Lina Alshehri | Reminder Settings and navigation | Troubleshooting coding errors and generating manual test scenarios. |
| Buthaynah Fareed | History and data model | Troubleshooting coding errors and generating manual test scenarios. |
| Bayan Alqahtani | Daily Plan | Troubleshooting coding errors and generating manual test scenarios. |
| Mzoon Alqhtani | Activity Timer | Troubleshooting coding errors and generating manual test scenarios. |
| Kadi Alqahtani | Weekly Statistics | Troubleshooting coding errors and generating manual test scenarios. |
