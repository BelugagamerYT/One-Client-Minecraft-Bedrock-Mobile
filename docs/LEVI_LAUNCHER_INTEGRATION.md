# ONE CLIENT — LeviLauncher runtime integration

## Decision

Use [LiteLDev/LeviLauncher-Android](https://github.com/LiteLDev/LeviLauncher-Android) as the Android Minecraft runtime and native-mod host. Use [LiteLDev/preloader-android](https://github.com/LiteLDev/preloader-android) for native ARM64 mod loading. Preserve the Polyfrost OneLauncher UI work from this repository as the design/source reference and port its screens into the LeviLauncher host application.

## Required architecture

1. ONE CLIENT becomes a maintained LeviLauncher Android fork, not an app that starts the separately installed Minecraft package with an Android intent.
2. LeviLauncher imports and manages the licensed Google Play Minecraft APK and runs the selected instance inside its own runtime.
3. The ONE CLIENT native mod is built against Preloader Android and loaded into the managed Bedrock game process.
4. The in-game client menu uses game-side rendering and input APIs. Do not use Android `SYSTEM_ALERT_WINDOW` as the client menu.
5. Launcher and game instance data remain under the ONE CLIENT application's managed storage/runtime.
6. Native compatibility is checked against the exact Bedrock version before a mod build is enabled or distributed.

## Source projects and licensing

- Host runtime: LiteLDev/LeviLauncher-Android (Apache-2.0; retain upstream notices).
- Android native mod SDK: LiteLDev/preloader-android (retain its license and notices).
- UI reference: Polyfrost/OneLauncher (retain its license and third-party asset notices already present in this repository).

Do not copy upstream source files without their license/notice files. Prefer a documented fork/port and preserve upstream attribution.

## Migration sequence

- [x] Select LeviLauncher Android as the runtime foundation.
- [x] Add a separate Preloader-based ARM64 native-mod bootstrap target.
- [ ] Fork/merge the complete LeviLauncher Android host app into this repository and reconcile Gradle, manifest, app IDs, and resources.
- [ ] Port the existing OneLauncher Compose screens into the LeviLauncher host without changing their visual design.
- [ ] Replace the current external-intent launch flow with LeviLauncher's imported-instance launch flow.
- [ ] Remove unused floating-overlay and accessibility-key services and their permissions.
- [ ] Expand the native module into the OneConfig-style game-rendered menu, with persistent settings and input handling.
- [ ] Verify the native module on the exact Minecraft Bedrock version `26.71.01` on ARM64 hardware.
- [ ] Publish only after host launch, native loading, menu rendering, settings persistence, and game stability pass tests.

## Important constraints

The current Compose modal and current `liboneconfig.so` are launcher-side code, not injected Bedrock UI. The Preloader mod is a separate artifact and must be loaded by LeviLauncher's runtime. Never publish the old companion/overlay preview as an injected mod.
