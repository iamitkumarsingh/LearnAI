# PLANTSOUL

A small, cute Android plant-pot companion prototype for the Xiaomi Redmi Note 10.

## First prototype scope
- Animated expressive face (idle, blink, listening, thinking, talking, happy, curious and sleepy).
- Text chat and tap-to-talk voice input.
- Spoken responses using Android text-to-speech.
- Configurable AI chat endpoint and model.
- Local conversation history and simple explicit memory.
- Phone sensor reactions: accelerometer and gyroscope for movement/tilt; camera-based presence experiments can be added behind explicit permission.
- Keep the microphone inactive until the user taps to talk in this prototype.

## Build
The GitHub Actions workflow builds a debug APK and uploads it as the `plantsoul-debug-apk` artifact. Open **Actions → Build PLANTSOUL Android APK → Run workflow** (or push a commit to main), then download the artifact from the completed run.

## Privacy and safety
Camera and microphone access must be permission-gated and clearly user-initiated. No continuous recording. Keep the phone intact; do not modify or seal its battery. This is a prototype, not a production-ready always-on assistant.

## AI service
The app needs an internet connection and a user-configured compatible AI endpoint/API key. No paid or free AI quota is bundled with the app.
