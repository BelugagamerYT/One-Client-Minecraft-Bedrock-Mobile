# Third-party source attribution and porting notes

This Android project references and ports UI structure/assets from the following upstream projects:

- PolyPlus: https://github.com/Polyfrost/PolyPlus
- OneLauncher: https://github.com/Polyfrost/OneLauncher
- OneConfig: https://github.com/Polyfrost/OneConfig
- PolyCompose: https://github.com/Polyfrost/PolyCompose

PolyPlus and OneLauncher source repositories are licensed under GNU GPL-3.0. Their license texts are included under third_party/. Preserve copyright notices and comply with GPL-3.0 when redistributing derivative code.

## What is included in this Android port
- PolyPlus main-menu navigation structure and Android Compose adaptation in PolyPlusBedrockScreen.kt.
- Official OneLauncher theme JSON and logo/icon SVG assets under app/src/main/assets/polyfrost/onelauncher/.
- Official PolyPlus logo assets under app/src/main/assets/polyfrost/polyplus/.

## Important implementation boundary
OneLauncher is a desktop launcher codebase and PolyPlus is a Minecraft Java Edition mod. Their desktop runtime and Minecraft Java screen hooks are not Android Bedrock components. This project ports/adapts UI and must implement game-specific operations against supported Android/Bedrock interfaces. Assets and source references do not imply that the complete upstream applications have been embedded or that every feature is operational.

Upstream source remains the authoritative reference for matching layouts, spacing, animation, components, and behaviour. This repository's Android adaptation should not claim to be the original Polyfrost launcher.
