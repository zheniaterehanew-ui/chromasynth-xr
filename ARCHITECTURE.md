# ChromaSynth XR — Volumetric Audio & Spatial Architecture

## Real-Time PCM Synthesis & Spatial Pacing (PICO Spatial SDK 6.3.4)
- **Offloaded Audio Thread:** Pure-Kotlin 16-bit PCM synthesizer (`AudioTrack`) runs on `Dispatchers.Default` so PICO OS 6 compositor rendering never stalls on the Main Thread.
- **Volumetric 16-Tower Beat Grid:** 16 procedural spatial towers animate in sync with the 4-track step sequencer using paced `90 ms` spatial transform updates (`LaunchedEffect`).
- **Safe Startup Defaults:** Launches with `audioEnabled = false` so headless emulator verification and headset entry remain clean and instant until the user toggles playback.
