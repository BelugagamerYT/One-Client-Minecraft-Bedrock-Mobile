# ONE CLIENT native Bedrock module

This is the first native-mod integration target for LeviLauncher Android. It is built against the public Preloader Android SDK and packaged as a `.levipack`.

## Current scope

- ARM64 Android native library target (`arm64-v8a`).
- Preloader lifecycle registration.
- A minimal ONE CLIENT entry in LeviLauncher's in-game Mod Menu.
- No Android system floating window or `SYSTEM_ALERT_WINDOW` dependency.

This bootstrap is deliberately not advertised as a finished OneConfig port. It does not yet draw the complete Polyfrost OneConfig interface, implement gameplay features, or establish compatibility with Minecraft `26.71.01`. Those require game-version-specific testing and the native game rendering/input integration.

## Build

Use Android NDK r28 or the version required by the pinned Preloader SDK:

```sh
cmake -S native-mod -B build/native-mod \
  -DCMAKE_TOOLCHAIN_FILE="$ANDROID_NDK_HOME/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a \
  -DANDROID_PLATFORM=android-28 \
  -DCMAKE_BUILD_TYPE=Release
cmake --build build/native-mod --config Release
```

Package the resulting `liboneclient_native.so` beside this directory's `manifest.json` and import the directory or generated `.levipack` into LeviLauncher.

## Runtime foundation

- Host runtime: [LeviLauncher Android](https://github.com/LiteLDev/LeviLauncher-Android)
- Native SDK: [Preloader Android](https://github.com/LiteLDev/preloader-android)
- SDK version: `0.2.2`

The Android host must be based on LeviLauncher Android (or a maintained fork of it). Adding this mod library to the existing standalone launcher APK does not inject it into the separately installed Minecraft app.
