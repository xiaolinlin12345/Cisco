# Cisco — Android AI Companion

Cisco is being built first for the user's Android phone as a voice-first AI companion with an original anime-style character. The target is an interactive phone experience, including a floating companion where Android permissions and device compatibility allow.

## Product goals
- Original cute anime-style assistant character; visual inspiration only, never copy the reference image.
- One-tap voice conversation, spoken replies, conversation interruption where supported.
- Strong hosted AI model through a replaceable provider layer; model/API availability and usage costs must be verified before integration.
- Web search and webpage reading, coding/debugging, file assistance, and permissioned tools.
- Image, video, audio, and writing creation through supported services.
- Conversation history and user-controlled long-term memory.
- Emotionally intelligent communication, including relationship, interpersonal, and psychology knowledge.
- Clear permissions, privacy controls, and confirmation before consequential actions.

## Current implementation status
The repository currently contains an early Kotlin/Jetpack Compose Android scaffold and a GitHub Actions workflow intended to build a debug APK. The chat response is still a local placeholder. Voice conversation, floating overlay, real AI/API connection, web tools, memory, and media generation are not implemented yet. Do not treat an APK as install-ready until the build succeeds and the artifact is verified.

## Build and progress
- [Live development progress](PROGRESS.md)
- [GitHub Actions build status](https://github.com/xiaolinlin12345/Cisco/actions)
- [Repository commits](https://github.com/xiaolinlin12345/Cisco/commits/main)

## Planned milestones
1. Android project scaffold and original character preview.
2. Chat UI and Android interaction polish.
3. Real AI provider integration with streaming responses.
4. Voice input/output and conversational controls.
5. Floating character/overlay with Android permission handling.
6. Web search, coding tools, and safe permissioned actions.
7. Memory, media creation integrations, packaging, and real-device testing.

## Important
The user currently has an Android phone and no computer, so prioritize phone-accessible builds and clear installation steps. Never claim a feature is implemented or tested until the code exists and the relevant build/device test has passed. Keep API keys out of source control; API use may incur separate charges and requires user approval.
