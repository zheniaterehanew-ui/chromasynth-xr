# ChromaSynth XR — Build & QA Verification

## Reproducible Build Commands
```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
- **Automated Tests:** 4/4 JVM JUnit tests verify pentatonic frequency synthesis, beat step wrap-around, and PCM amplitude clamping.
- **Release APK:** `ChromaSynthXR-v1.0.apk` (`32.9 MB`), visually verified at 1080p in PICO OS 6.3.1 `--spatial` emulator mode.
