# ChromaSynth XR — Volumetric 3D Spatial Beat Sequencer & Harmonic Studio for PICO OS 6

**Competition:** Build with AI — PICO Space Program (Devpost)  
**Tracks:** Best Android Track Submission (Native Spatial SDK, Kotlin) + Best Use of Agentic Workflow (`@picoxr/pico-cli` + Google Antigravity)  
**License:** MIT (`LICENSE`)

![ChromaSynth XR Volumetric 3D Spatial Beat Sequencer in PICO OS 6](demo/chromasynth_hero.png)

---

## Overview

**ChromaSynth XR** turns your physical living room into a glowing **3D Volumetric Polyphonic Music Studio** on PICO OS 6. Instead of staring at a flat 2D piano roll, producers and music lovers sculpt live 16-step beats around a **floating 3D circular harmonic amphitheater** — complete with 16 multi-track reactive equalizer towers, a pulsing obsidian-chrome resonant core, counter-rotating neon halos, an orbiting playhead beacon, and a **pure-Kotlin real-time PCM synthesizer (`AudioTrack`)** with zero external audio assets.

| Deep Orbit House Groove & Interactive Matrix | 6DoF Volumetric 3D Soundstage Parallax |
| :---: | :---: |
| ![Deep House Preset](demo/chromasynth_house.png) | ![6DoF 3D Soundstage Parallax](demo/chromasynth_parallax.png) |

---

## Key Spatial & Audio Features

- **16-Tower Volumetric 3D Equalizer Amphitheater (`HomeVolume.kt`):** 64 individually animated glossy PBR energy nodes (4 stacked tracks × 16 steps: Sub Kick, Crisp Snare, Acid Bass, Halo Lead) pulsing in sync with the live step clock and orbiting white-gold playhead beacon.
- **Pure-Kotlin Real-Time PCM Synthesizer (`SynthEngine.kt`):** Synthesizes punchy pitch-envelope sub kicks, filtered noise snares, sawtooth basslines, and detuned harmonic lead plucks directly via Android `AudioTrack` (`22,050 Hz` 16-bit PCM, gracefully fail-safe on muted emulators).
- **4 Genre Presets & 4 Musical Scales:** Switch instantaneously between **Cyberpunk Pulse (124 BPM Phrygian)**, **Lo-Fi Nebula (88 BPM Dorian)**, **Deep Orbit House (122 BPM Pentatonic)**, and **Ambient Cosmos (96 BPM Lydian)**, or hit **Mutate Groove** for instant generative patterns.
- **Interactive Curved 3-Panel Spatial Cockpit (`SynthPanels.kt`):** Glassmorphic PICO `Material.Regular` `AttachmentPanel`s (`header_panel`, `control_panel`, `matrix_panel`) with a clickable 64-pad live sequencer matrix and real-time acoustic telemetry.

---

## Testing Instructions for Judges
1. Download **`ChromaSynthXR-v1.0.apk`** from GitHub Releases (or build with `./gradlew testDebugUnitTest assembleDebug`).
2. Install & launch on PICO OS 6 headset or Emulator:
   ```bash
   pico-cli app install ChromaSynthXR-v1.0.apk --replace
   pico-cli app launch com.apexspatial.chromasynthxr
   ```
3. Switch presets on the left wing (`Cyberpunk Pulse`, `Deep Orbit House`, `Ambient Cosmos`), tap **Mutate Groove** or individual pads in the 16-step matrix on the right wing, and walk around the floating 3D harmonic sculpture in 6DoF!
