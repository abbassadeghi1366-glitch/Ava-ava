# AVA Android: four-module architecture

This branch keeps the existing Compose screen and SceneView GLB renderer while introducing explicit module boundaries.

## Modules

- `avatar/`: avatar expression and motion state, plus the state controller used by the Compose screen.
- `voice/`: speech input/output contracts and a small voice coordinator. Android speech recognition and TextToSpeech remain platform adapters.
- `brain/`: provider-neutral request/reply contracts, the BrainManager, the Render backend adapter, and bounded in-memory session history.
- `tools/`: tool contracts. Tool proposals require explicit user approval before execution.
- `core/`: AvaCoordinator orchestrates thinking, answer generation, speech playback, and avatar state.

## Current runtime flow

1. Compose chat submits text to `AvaCoordinator`.
2. `BrainManager` records the user turn in in-memory session history and calls `BackendAiGateway`.
3. `BackendAiGateway` calls the existing `POST /api/assistant` endpoint using `BuildConfig.BASE_URL`.
4. The coordinator changes avatar state and sends the reply to Android TextToSpeech.
5. The TextToSpeech completion callback returns the avatar to its neutral state.

## Safety and scope

- AI provider credentials remain on the backend; the Android app must not contain provider API keys.
- Tool execution is not automatically enabled. Each tool action must be approved by the user.
- Conversation memory is currently in-memory only and is lost when the process ends.
- Existing GLB asset path is retained: `app/src/main/assets/models/woman-base-character.glb`.
- This modularization does not claim that Telegram or Instagram are connected to the Android UI yet.

## Build and verification

The workflow is `.github/workflows/android.yml`. It builds a debug APK with the Render backend URL. A successful workflow run and an on-device test are still required before merging this branch.
