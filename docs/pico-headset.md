# DroidDeck 3D for PICO

An unofficial personal build of [DroidDeck](https://github.com/Droid-Deck/DroidDeck) 0.8.0085 for PICO headsets
running PICO OS 6 (tried on a PICO Space Pro). It adds one thing: the session's picture on a screen window of the
headset that gives each eye its own picture. The game is drawn once; nothing is captured from the display.

It is not made or supported by the DroidDeck project or by PICO. Problems with this build belong here, not upstream.

## What it adds

- A product flavour `pico` (`com.droiddeck.launcher.pico`, version `0.8.0085-pico.1`) beside the unchanged
  `standard` one. It installs next to the official app and keeps its own data.
- A **3D screen** button in the session. The picture moves to a large window of the headset:
  - **2D**: flat.
  - **2D to 3D**: the headset's own converter makes both eyes' pictures from the flat one, up to 60 frames a second,
    with three depths.
  - **Side by side** and **Top and bottom**: for a game that draws both eyes itself.
- No menu under the picture. Hold a pinch on the picture for about a second and a short bar comes up: Back, 3D,
  Steam, Quick access, Keyboard, Right click, Menu. A pinch on the picture is the game's click.
- On the Linux desktop, the headset's keyboard types: text that a key can type goes as key presses.
- Joy-Con face buttons can follow their printed letters.

## What to know

- The 2D-to-3D converter is not part of the PICO Spatial SDK. This build looks up the converter inside PICO's own
  video player on the headset and calls it by name. PICO has not published that interface: a system update can break
  it, and then the build falls back to the flat picture.
- The PICO Spatial SDK comes from PICO's public Maven repository at build time. Its licence is PICO's, not GPL, so
  **no APK is published here**. Build it yourself for your own headset.
- Hands and the headset's keyboard work. SteamVR is out of scope for this build.
- Not checked: long sessions, latency while playing, real Joy-Con.

## Building

The branch changes Kotlin only. On a machine without the Docker, NDK and Rust parts of the full build, the native
parts are taken from the official 0.8.0085 release APK, which is only read:

```
python -I tools/pico/unpack_release.py DroidDeck-0.8.0085.apk
./gradlew :app:assemblePicoDebug
```

The APK is `app/build/outputs/apk/pico/debug/app-pico-debug.apk`. Tests of the added code:

```
./gradlew :app:testPicoDebugUnitTest --tests 'com.droiddeck.launcher.stereo.*'
```

## Where the code is

- `picostereo/`: the screen window (PICO Spatial SDK, Compose), the converter and its controls.
- `app/src/pico/`: the session's side of it.
- `app/src/main/java/com/droiddeck/launcher/stereo/`: what both flavours share.

## Licence

GPL-3.0, as DroidDeck. See [LICENSE](../LICENSE).
