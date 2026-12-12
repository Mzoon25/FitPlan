# FitPlan final candidate acceptance tests

Run from a clean project extract with Android SDK 35, JDK 17 or 21 and a test emulator. Record device, Android version, commit, outcome and evidence.

1. Start on a clean install. Enter 400 kcal, 30 minutes and Beginner. Generate a plan and open the timer for the first activity.
2. Finish the activity after pausing and resuming. Verify the completed item, elapsed time excluding rest, calories, and count.
3. Force-stop and relaunch. Verify the plan, completion and summary survive.
4. Regenerate the plan. Verify that completed items retain their identity, completion time and elapsed time.
5. Set a reminder. Relaunch and confirm that the preference persists. Grant notifications on Android 13 or higher. Check delivery near the chosen time, then turn reminders off and verify that future work is cancelled. WorkManager delivery is approximate.
6. On a fresh install, verify history is empty. For a real past-day record, open details and verify date and values, then verify that the latest seven-day chart includes the same result. Clear history and verify today's plan survives.
7. Open the final ZIP in a separate directory. Run it fresh, then compare every included file with the exact published release tag.
