# Progress

- Retrieved the approved pet specification and all 178 preset names from the design discussion, including all 16 downloads/progress entries from the approved gallery. No missing preset names.
- Kept the original `main` and `codex/android-foundation` histories as separate baselines.
- Created native character rendering, configuration UI, floating window, basic gestures, activity panels, and the orientation/persistence layer. Reused real battery, clock, torch and Android control code. Shader shading and Android system blur are intentionally separate.
- Device-test verdict remains pending for Nothing Phone (2). The release cannot be called complete until hardware and permission tests pass.
- Next gates: first device-test round, then notification foundation with preservation of originals, live event adapter architecture and supported reply path. See [DEVELOPMENT_PLAN.md](DEVELOPMENT_PLAN.md) for the remaining release work.

## Alpha01 automated checks

- :app:assembleDebug, :app:testDebugUnitTest (15 passed) and :app:lintDebug passed.
- Verified the APK signature, Android 16 target, and 16 KB ZIP alignment.
- This debug-signed device artifact is size-optimized and not debuggable. A physical install and test remain pending.

## Alpha02 wake recovery

Aditya reproduced the missing pet after screen-off and wake on Nothing Phone (2). Changed wake handling to keep the window safely suspended during lock, watch the display and recheck while unlock settles. Added recovery after Android restarts the enabled service, plus a separate optional setting to restore after a full phone restart.

Assemble, lint and 20 unit tests passed, including five new recovery tests. Verified the APK, 16 KB ZIP alignment, package/version and the matching alpha01 signer for an in-place update. Physical confirmation of lock/unlock and optional reboot restore is pending. Notification mirroring is still not implemented in this build.
