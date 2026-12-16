# PLANTSOUL Source and Compatibility Audit

Date: 2026-12-16
Target: Xiaomi Redmi Note 10 (4G)
Repository under change: iamitkumarsingh/LearnAI
Working branch: integration/plantsoul-conversational-ai

## Decision after source inspection

Use the architecture of `alwin123098/jarvis-android` as the primary local-engine reference, not PocketCompanion as a code transplant.

Why:
- Jarvis is an Android app with a verified MIT app-source licence.
- It separates local LLM, speech recognition, text-to-speech, model downloads and conversation storage into understandable modules.
- It documents Android API 26+ and both arm64-v8a and armeabi-v7a.
- Its model catalogue includes Qwen2.5 0.5B and multilingual Whisper Tiny.
- The README describes a small-phone configuration, but those performance claims have not been independently verified on the PLANTSOUL target phone.

PocketCompanion remains a useful product/interaction reference only. Its own app source is MIT, but the bundled Duix SDK and avatars are under a separate Community License. That licence requires visible "Powered by Duix.com" attribution and contains a threshold requiring a separate licence above 1,000 monthly active users. It also documents an 8 GB minimum / 12 GB recommended RAM device and an approximately 5 GB first-run model download. PLANTSOUL will not import Duix SDK, Duix avatars, or Duix assets.

## Jarvis files inspected

Repository: https://github.com/alwin123098/jarvis-android

- `LICENSE`: MIT for Jarvis application source. The file explicitly says downloaded model weights have their own licences.
- `app/build.gradle.kts`: Android minSdk 26, compileSdk 35, Java 17, arm64-v8a and armeabi-v7a. Native engine build is opt-in through `-Pjarvis.buildNative=true`.
- `LlmEngine.kt`: serialises inference with a Mutex, loads/unloads a native llama.cpp model, streams generated tokens.
- `WhisperEngine.kt`: wraps whisper.cpp for offline transcription.
- `TtsEngine.kt`: Android TextToSpeech default; neural TTS is an extension point.
- `ModelCatalog.kt`: Qwen2.5 0.5B Q4_K_M (~400 MB), 1.5B (~1 GB), English Whisper Tiny, multilingual Whisper Tiny (~75 MB), and Piper Lessac English voice.
- `AndroidManifest.xml`: requests internet for model downloads, microphone and notifications; declares Android assistant/voice command intents.

## Compatibility findings and cautions

1. LearnAI currently uses Java and minSdk 23. Jarvis uses Kotlin and minSdk 26. A direct copy is not a drop-in integration. We should port the narrow interfaces or add a small Kotlin module only if needed, while preserving the Java app and its application ID.
2. The current PLANTSOUL `ChatBrain.reply(...)` callback is the natural seam for replacing canned replies with an asynchronous provider interface.
3. The current PLANTSOUL foreground activity already owns SpeechRecognizer, Android TTS, CameraX/ML Kit, and sensor listeners. Replacing all of that with Jarvis would duplicate and risk breaking working features. Reuse the current speech lifecycle initially; move to offline Whisper only after its microphone capture path is integrated and tested.
4. Jarvis uses a multilingual Whisper Tiny model option, but recognition quality for Hindi/Hinglish must be measured; model catalogue descriptions are not a substitute for target-device tests.
5. Android TextToSpeech can use Hindi only if a suitable voice is installed on the device. The app must check language availability and provide a clear fallback.
6. The Qwen model weights are not licensed by the Jarvis MIT app licence. Verify the exact Hugging Face model card, licence and redistribution terms before downloading, bundling or redistributing weights. Download-on-demand is preferred.
7. The native llama.cpp and whisper.cpp components have their own licences and notices. Preserve upstream notices if incorporating or distributing their source/binaries. Re-audit the exact pinned versions and transitive components before shipping.
8. A 0.5B model is a practical starting point, not ChatGPT-equivalent intelligence. Larger models may be too slow or memory-heavy on the target device. Benchmark before selecting a default.

## Current LearnAI baseline inspected

At the base commit:
- Java Android app, application ID `in.plantsoul.companion`, minSdk 23, target/compile SDK 35.
- Existing classes: `MainActivity.java`, `ChatBrain.java`, `PlantFaceView.java`.
- Existing camera integration: CameraX and ML Kit face detection.
- Existing speech input: Android SpeechRecognizer.
- Existing speech output: Android TextToSpeech.
- Existing sensors: accelerometer, gyroscope, light, proximity, rotation and related motion sensors.
- `ChatBrain` is a small bilingual keyword/phrase response bank; it is not an LLM.

## Integration design

Create a provider boundary instead of hard-coding a specific model into the Activity:

```
MainActivity
  ├─ Speech input (current Android recognizer initially)
  ├─ ConversationController
  │    ├─ Conversation history (bounded context)
  │    ├─ PLANTSOUL system/persona prompt
  │    └─ ChatProvider
  │         ├─ LocalLlamaProvider (default target)
  │         └─ OpenAICompatibleProvider (optional; user supplies endpoint/key)
  ├─ Speech output (Android TTS initially)
  ├─ PlantFaceView (emotion/state callbacks)
  └─ Existing CameraX + sensors (preserved)
```

A real OpenAI GPT model is not free local inference: it needs internet access, an API key and paid API usage. A ChatGPT subscription does not automatically provide API access. The local provider can be free of per-request API charges, but its intelligence is limited by the downloaded open model and phone hardware.

## Next implementation steps

1. Add a small provider-neutral Java interface and conversation controller; keep the old ChatBrain as a temporary fallback.
2. Add a local-model adapter only after pinning and reviewing the llama.cpp version, JNI surface and native build workflow.
3. Add a model manager with explicit download size, checksum, storage/RAM checks and model licence display.
4. Add conversation history with bounded context and clear/reset controls.
5. Add streaming token callbacks so PlantFaceView can show thinking/speaking states and TTS can speak complete sentences as they arrive.
6. Test Hindi/English TTS language availability and recognition accuracy.
7. Build and run unit/build checks in CI; then install and benchmark on the physical Redmi Note 10.

## Explicit status

This is a source audit and design decision only. No Jarvis code, PocketCompanion code, Duix code, models or assets have been copied into LearnAI. No new AI provider is implemented yet. No APK has been built from this branch and no physical device test has been performed.
