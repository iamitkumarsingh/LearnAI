# PLANTSOUL Boddi + Plant UI Integration Review

Status: architecture and licence review only. No third-party runtime code has been copied and no APK build is claimed.

Target repository: `iamitkumarsingh/LearnAI`
Working branch: `integration/boddi-plant-ui-review`
Protected repositories: DenBrain and DotFlow are out of scope and must not be accessed or modified.

## User-approved product direction

- Keep the existing PLANTSOUL Android application ID and native Android shell.
- Replace the limited intent/rule response engine with a locally hosted conversational AI service.
- Selected backend candidate: `Rktim/Boddi`.
- Visual direction: cute 2D animated plant in a pot, large expressive eyes, subtle desk environment effects.
- Preserve camera, sensor and Android lifecycle handling in the existing app; connect them to companion events without claiming background microphone availability.

## Source and licence audit

### 1. Rktim/Boddi — backend candidate

Repository: https://github.com/Rktim/Boddi

Observed default-branch files: `README.md`, `main.py`, `stt.py`, `voice.py`, `pyproject.toml`, `requirements.txt`, `uv.lock`, and a `MeloTTS` entry.

Licence status: GitHub repository metadata reports `license: null`; no LICENSE file was present in the repository root listing. Do not copy, vendor, redistribute, or modify Boddi source until the maintainer supplies an explicit licence or written permission. Public visibility is not a reuse licence.

Implementation maturity findings from inspected source:
- `main.py` currently only prints a greeting; it does not start the full runtime described in the README.
- `stt.py` starts a blocking microphone stream and transcribes fixed five-second chunks with Faster-Whisper.
- `voice.py` is a blocking desktop microphone / transcription / Ollama / MeloTTS loop; it does not expose an HTTP or WebSocket API for Android.
- The inspected `voice.py` TTS setup uses MeloTTS language `EN` and the `EN-US` speaker ID. Hindi voice support is not demonstrated by this source.
- The README describes Silero VAD and wake-word stages, but the inspected runtime source instead uses WebRTC VAD and does not show a wake-word implementation in the active loop.
- `pyproject.toml` does not declare all imports used by `voice.py`; `requirements.txt` contains a non-portable local `file:///home/sai/DEV/Projects/BMO/MeloTTS` dependency and a very large machine-specific dependency lock.
- No supported Android client API, streaming event contract, or deployable service entry point was found in the inspected files.

Decision: Boddi is the chosen design/backend reference, but it is not yet legally or technically ready to install as a backend. Obtain a clear licence and authorise a service/API adaptation first. Until then, use a clean, independently implemented local service with compatible interfaces only if the user approves that substitution; do not label that implementation as Boddi.

### 2. PrabhavaLabs/Mochi — visual animation reference

Repository: https://github.com/prabhavalabs/mochi

Licence: MIT, confirmed from the repository LICENSE. Preserve the copyright and permission notice when reusing substantial source portions.

Inspected reusable browser files:
- `web/mochi.js`: deterministic pose sampling, smooth interpolation, blink timing, eye gaze, mouth motion, and ten mood states.
- `web/style.css`: responsive companion stage, canvas sizing, muted sage palette, accessible focus styles, and reduced-motion-friendly controls.
- `web/index.html`: browser playground structure.

The repository's character art is not the PLANTSOUL plant character. Use its licensed animation mechanics and interaction patterns as a starting point, then create an original seedling/pot drawing and visual identity. Do not copy the original Mochi mascot/brand assets as PLANTSOUL branding.

### 3. gilly7/office-culture-css-art — desk-scene reference

Repository: https://github.com/gilly7/office-culture-css-art

The inspected repository listing did not contain a LICENSE file, and no licence was declared in the GitHub metadata. Therefore do not copy its HTML/CSS source. Its general concept (desk, lamp, plant, ambient light, subtle leaf sway) may inform an independently authored scene, but implementation must be clean-room original unless a licence is added by its maintainer.

## Proposed integration architecture

### Android app (existing PLANTSOUL)
- Retain package `in.plantsoul.companion`, CameraX, ML Kit face presence/smile signals, and available Android sensors.
- Replace the current full-screen eyes-only view with a responsive plant-pot character scene.
- Preferred rendering path: Android WebView hosting local bundled HTML/CSS/JS assets, using the MIT Mochi animation mechanics with an original plant character renderer and a custom CSS desk environment. Keep the native Java layer responsible for camera, microphone permission, sensors, lifecycle, and secure local networking.
- Bridge only structured events between native Android and the renderer: `idle`, `listening`, `thinking`, `speaking`, `happy`, `curious`, `sleepy`, `surprised`, `sad`, `error`, speech amplitude, gaze target, and presence signals.
- Respect Android lifecycle and permission state. Microphone/camera are foreground-only unless a separately designed and user-visible Android foreground service is implemented.

### Local AI service (PC/server on the user's LAN)
- A separate Python service should expose a documented WebSocket or HTTP API to Android.
- Required events: `session.started`, `user.partial_transcript`, `user.final_transcript`, `assistant.state`, `assistant.text.delta`, `assistant.audio.chunk`, `assistant.interrupted`, and `session.error`.
- The service should own local model inference, conversation memory, STT/VAD/TTS, and cancellation. Android should own the UI, camera and device sensors.
- Boddi cannot currently provide this API as-is; a service adapter/runtime must be built after licence clearance and source maturity review.
- Keep the model runtime configurable (e.g. local Ollama endpoint) and avoid embedding model weights in the APK.

## Next engineering gates

1. Obtain Boddi's explicit licence/permission and confirm which source revision is intended for reuse.
2. Confirm the host computer OS, RAM, GPU/CPU capability, and whether it will stay on the same Wi-Fi as the phone.
3. Implement a service API and interruption-safe streaming pipeline; add Hindi STT/TTS as a separately tested capability rather than assuming it from the current English TTS setup.
4. Port the MIT Mochi pose/state animation mechanics to an original plant-pot character renderer; recreate desk effects without copying unlicensed CSS.
5. Connect Android native events to the renderer and service; add reconnect, timeouts, and offline status handling.
6. Run Gradle build, service tests, WebView interaction tests, and install/runtime checks on the Redmi Note 10 before calling the integration complete.

## Safety boundary

Only this LearnAI repository and the named feature branch are in scope. Do not open, change, deploy, or otherwise touch DenBrain or DotFlow.
