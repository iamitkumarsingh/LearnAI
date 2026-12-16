# PLANTSOUL

A native Android prototype for a cute, expressive plant-pot desk companion, initially targeted at the Xiaomi Redmi Note 10.

## Included in v0.1.0
- Custom-drawn animated planter character with blinking and happy/listening/thinking/talking/sleepy/curious/surprised expressions.
- Type-to-chat with a tiny built-in offline demo conversation brain.
- Optional configurable chat-completions endpoint for richer AI conversations.
- Android speech recognition (tap-to-talk) and Android text-to-speech.
- Accelerometer and gyroscope reactions.
- No third-party Android runtime libraries. UI, drawing, sensors, speech APIs, networking and storage use Android platform APIs and Java standard APIs.
- No camera access in this first APK; it is intentionally deferred rather than requesting an unused camera permission.

## Build APK
The Actions workflow uses a hosted GitHub runner and Android Gradle Plugin/Gradle to compile the app. Open **Actions → Build PLANTSOUL Android APK** and download `plantsoul-debug-apk` after a successful run.

## Important boundaries
- A truly zero-dependency Android app is not possible: it runs on Android and must be built with Android tooling. This project avoids third-party runtime libraries and copied open-source application code.
- Speech recognition and spoken output call Android system APIs. Actual recognition/voice availability depends on a speech-recognition and TTS service installed on the phone; those services may be supplied by the device vendor or another provider.
- The offline demo brain is local and does not send messages anywhere. For open-ended generative AI, configure an AI-compatible endpoint; messages then leave the phone and are processed by that endpoint. No provider is bundled or required for the demo.
- Camera presence sensing, background wake-word listening, waterproof enclosure integration and long-term companion memory are not included in this initial prototype.
- Keep the phone intact, ventilated and completely isolated from water, soil and heat.

## Source licence
The project source is offered under MIT. This does not grant rights to Android, device firmware, installed speech engines, build tools or any separately configured AI service.
