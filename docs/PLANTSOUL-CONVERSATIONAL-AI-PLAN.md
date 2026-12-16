# PLANTSOUL Conversational AI Integration Plan

Status: provider-neutral conversation foundation implemented; local LLM runtime not yet integrated.
Target repository: iamitkumarsingh/LearnAI
Target branch: integration/plantsoul-conversational-ai
Base: main (a00debd8170fdb7514e998057e2bc9a0a723e762)

## Non-negotiable scope
- Work only in LearnAI.
- Do not modify DenBrain, DotFlow, or any other repository.
- Do not replace the existing Android app shell, plant face, CameraX/ML Kit integration, or sensor reactions.
- Do not merge this branch into main until builds and device tests pass.
- Do not describe a GitHub Actions build as a physical-device test.
- Do not include code or assets from repositories without a verified licence.
- Do not use PocketCompanion's Duix SDK, avatar assets, or stock voices/models: its SDK is under a separate Duix Community License with attribution and commercial conditions.

## Product goal
Turn PLANTSOUL from a rule-based voice toy into a conversational AI companion with:
- Open-ended ChatGPT-style conversations and multi-turn context.
- Hindi and English input/output, with language detection and user-selectable preference.
- Streaming text generation and sentence/chunk-based speech playback.
- A warm, consistent PLANTSOUL persona.
- Conversation history and explicit user-controlled memory.
- Optional vision questions using the existing camera/photo path, only after privacy and battery review.
- Plant expressions driven by interaction state (listening, thinking, speaking, happy, confused, sleepy).
- Local-first operation with no mandatory paid API.

## Repository research and decisions

### Reference: SolvAI/PocketCompanion
URL: https://github.com/SolvAI/PocketCompanion
- App source LICENSE is MIT.
- Architecture demonstrates local LLM + streaming ASR + TTS + companion expression/lip-sync.
- Do not copy the Duix SDK or assets. THIRD_PARTY_NOTICES.md identifies Duix-Mobile SDK under the Duix Community License. That licence requires attribution and contains a >1,000 monthly active user commercial licensing threshold.
- README reports a 12 GB RAM test device and recommends 8 GB minimum, 12 GB recommended, and roughly 5 GB first-run model downloads. Its demonstrated setup is too heavy to assume suitable for Redmi Note 10.
- Use as a product/architecture reference only, not as the codebase to transplant.

### Reference candidate: alwin123098/jarvis-android
URL: https://github.com/alwin123098/jarvis-android
- MIT application licence verified; model weights remain separately licensed.
- Android 8/API 26+ and ARM64/armeabi-v7a support stated in README.
- Uses llama.cpp for local GGUF chat, whisper.cpp for local speech recognition, and Android TTS for speech output.
- README describes small model options including Qwen2.5 0.5B and 1.5B, plus multilingual Whisper Tiny.
- Better low-resource architectural reference than PocketCompanion, but its claimed performance still needs testing on the target handset.
- Hindi ASR requires the multilingual Whisper model; Android TTS Hindi voice availability/quality depends on the installed TTS engine.
- Inspect current source, dependency licences, build scripts and model terms before copying or adapting any implementation.

### Other reference: Blorple
URL: https://github.com/blorpleapp/blorple
- MIT app licence verified.
- Strong reference for chat history, local memory, model switching, local GGUF, OpenAI-compatible server connections and Hindi UI.
- Flutter app; do not transplant its entire app architecture into this Java Android project. Study concepts and protocols only unless a separate integration review approves specific code.

## Chosen technical direction
1. Keep the existing Java Android application and PlantFaceView.
2. Add a provider-neutral conversation interface (for example, ChatProvider) so the app can switch between:
   - Local provider: llama.cpp-compatible native runtime + a small quantised GGUF model.
   - Optional remote provider: an OpenAI-compatible endpoint selected and configured by the user. A real OpenAI GPT model requires an API key and usage billing; a ChatGPT subscription does not automatically include API access.
3. Add a dedicated speech pipeline:
   - Multilingual offline ASR based on a verified Whisper implementation/model, or Android SpeechRecognizer as a low-footprint fallback.
   - Android TextToSpeech initially; add neural Hindi/English TTS only after model licences and RAM use are checked.
   - Do not claim continuous wake-word operation until a battery-efficient, licence-cleared implementation is tested.
4. Maintain short conversation context locally; add persistent memory only with clear controls and deletion behaviour.
5. Send state events from the AI/speech pipeline to PlantFaceView. Keep animation rendering independent from model code.
6. Add explicit model download, storage estimate, RAM suitability check, model licence display and safe unload on memory pressure.
7. Keep camera/sensor features foreground-only and independent from network inference.

## Device and performance gates
The target handset is a Xiaomi Redmi Note 10 (4G). Before choosing a model size or shipping a local voice pipeline, verify the exact RAM variant and available storage on the handset. Start with the smallest suitable quantised model; do not assume 1.5B/2B models or simultaneous ASR+LLM+TTS will be smooth.
Acceptance tests on the physical phone:
- cold start and model load time;
- free RAM before/after model load;
- time to first token and tokens/second;
- Hindi and English recognition accuracy;
- Hindi and English speech voice availability;
- audio latency, interruptions and barge-in behaviour;
- heat, battery drain and background lifecycle;
- camera/sensor coexistence and permission-denied behaviour;
- offline operation after model download.

## Licensing policy
MIT/Apache/BSD code is not permission-free in the literal sense; retain required notices and follow licence conditions. Verify every transitive library, native binary, model weight, tokenizer, voice and sample asset independently. Public repositories with no licence file are excluded. No Duix materials are planned for PLANTSOUL.

## Implementation milestones
- M0 (this commit): create isolated branch and record architecture/licensing/device gates.
- M1: inspect Jarvis source and its native build/dependency tree; produce a component-level licence inventory. No code transplant before this passes.
- M2: implement a provider-neutral ChatProvider and local model lifecycle behind the current ChatBrain call site.
- M3: implement streaming responses and short conversation context.
- M4: implement multilingual speech pipeline and expressive TTS state callbacks.
- M5: add model selection/download, memory controls and graceful low-RAM fallback.
- M6: build debug APK in CI, inspect APK/permissions/dependencies, then test on Redmi Note 10.
- M7: merge to main only after acceptance tests and user review.

## Current state
- Added `ChatMessage`, `ChatProvider`, `ConversationController`, and `RuleBasedFallbackProvider` on the integration branch.
- Routed voice turns in `MainActivity` through the controller while preserving the existing speech, TTS, camera, face detection and sensor paths.
- The controller keeps a bounded, in-memory message window (system persona + recent turns); it is not persistent memory.
- The active provider is still the built-in rule-based fallback. This is an architectural foundation, not yet ChatGPT-style AI.
- The Android CI workflow now also runs on pushes to this integration branch.
- No local LLM/JNI runtime, model downloader, streaming token UI, or offline Whisper pipeline has been integrated yet.
- GitHub Actions run `49868779535` completed successfully for commit `c41dab4927ea36b7e54b8ff1b839a406e1c6bdda`.
- The workflow produced `plantsoul-debug-apk` (APK extracted and confirmed as an Android package; approximately 41 MB). This is a debug build, not a release-signed APK.
- APK has not been installed or physically tested on the Redmi Note 10; device runtime, performance and voice behaviour remain unverified.
- `main` remains untouched; DenBrain and DotFlow remain untouched.
