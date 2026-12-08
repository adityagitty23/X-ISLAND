# Nothing Phone (2) test checklist

1. Launch before granting overlay permission; verify a clear Settings link and no island if denied.
2. Grant permission and start. Go to the launcher and another app. Check alignment, normal status-bar touches and unrelated screen touches. Adjust vertical offset where the OEM reserves the status bar.
   - While the island is on, adjust **Camera fit → Pill height** from 24 dp to 48 dp and back. The compact pill should resize live and stay centered on the cutout. The expanded controls should still fit their content.
3. Long-press the idle island. Confirm each system tile opens the matching Android UI. Pull back; ensure unrelated app controls still work.
4. Start the 1-minute timer, switch apps, pause, resume and clear. Check completion across app switches with notifications permitted. For this alpha, do not rely on it as an alarm during deep sleep or process termination.
5. Start stopwatch. Change appearance and calibration. Stop/restart the island and verify preferences persist.
6. Plug and unplug charging. Lock/unlock, rotate to landscape and back. Verify the overlay does not cover the lock screen and comes back in portrait.
7. Use Stop island in the app; then test permission revocation while running. Verify the overlay disappears.
8. Android may hide overlays on protected windows. Do not treat that as a failure or work around it.

Report Android/Nothing OS versions, whether the punch-hole aligns, and where any touch was blocked. Physical tests are not marked passed until observed.
