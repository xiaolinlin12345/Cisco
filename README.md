# Cisco — AI Desktop Assistant

## Product direction
Build a powerful, original AI desktop companion with an anime-style character. This is a desktop assistant project, not an Android-only app. The user's reference image is style inspiration only; create a distinct original character and do not copy its exact design.

## Experience
- A small always-on-top floating character on the desktop, draggable and able to show expressive states.
- Clicking the character opens a full chat/workspace window.
- Natural voice input and spoken responses, with optional wake/quick-access behavior.
- Conversation history and user-controlled long-term memory.

## Intelligence and capabilities
- Connect to a strong hosted AI model through a provider abstraction; model choice is configurable.
- Do not claim that a ChatGPT subscription model can be downloaded or embedded directly. API access, model availability, and usage costs depend on the provider.
- Web search and webpage reading through explicit tools.
- Coding, debugging, file assistance, and permissioned computer/task execution.
- Image, video, audio, and writing creation through supported services.
- Extensible tools/plugins and GitHub integration.

## Implementation direction
- Desktop-first application (Windows initially; keep architecture portable where practical).
- Desktop shell with a transparent, frameless, always-on-top companion window and a separate chat/workspace view.
- Character rendering layer with original art, animation, and expression states.
- Secure backend/service layer for model calls and tools; keep provider API keys out of source control.
- Memory and settings stored locally with clear user controls; optional encrypted sync later.
- Permission prompts and confirmation before consequential actions; visible status when tools are working.
- Automated builds and release artifacts through GitHub Actions where practical.

## User constraints
- The user currently has an Android phone and has said they do not have a computer. Therefore, prioritize a repository-based workflow and phone-accessible previews/build delivery where possible. A Windows desktop app still needs a Windows device or a suitable remote build/test environment for final validation.
- Repository: xiaolinlin12345/Cisco.
- Do not claim any feature is implemented or tested until the code exists and the relevant build/device test has passed.

## Milestones
1. Project scaffold and original companion visual.
2. Floating desktop character, drag interaction, and chat window.
3. Strong AI provider integration with streaming responses.
4. Web search, coding tools, and permissioned task execution.
5. Memory, voice, and media-generation integrations.
6. Packaging, automated builds, security review, and real-device testing.

This file records the agreed product requirements. It does not imply that the milestones are already implemented.
