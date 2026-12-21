# DroidDeck 3D for PICO Space Pro

An unofficial personal build of [DroidDeck](https://github.com/Droid-Deck/DroidDeck) 0.8.0085 for the PICO Space Pro
(PICO OS 6). Other PICO headsets are not supported. It adds one thing: the session's window gives each eye its own
picture. The game is drawn once; nothing is captured from the display.

It is not made or supported by the DroidDeck project or by PICO. Problems with this build belong here, not upstream.

## What it adds

- A product flavour `pico` (`com.droiddeck.launcher.pico`, version `0.8.0085-pico.3`) beside the unchanged
  `standard` one. It installs next to the official app and keeps its own data.
- A **3D screen** button in the session. The session's window becomes the picture, in the picture's shape, which it
  keeps when pulled larger or smaller. There is one window for the session, not one beside it:
  - **2D**: flat.
  - **2D to 3D**: the headset's own converter makes both eyes' pictures from the flat one, up to 60 frames a second,
    with three depths.
  - **Side by side** and **Top and bottom**: for a game that draws both eyes itself.
- No menu under the picture. Hold a pinch on the picture for about a second and a short bar comes up: Back, 3D,
  Steam, Quick access, Keyboard, Right click, Menu. A pinch on the picture is the game's click.
- **3D** opens a panel on the right of the picture. It has one height, whatever is in it, and looks as it does in
  DepthFlix and Lumelight for PICO Space Pro.
- On the Linux desktop, the headset's keyboard types: text that a key can type goes as key presses.
- Joy-Con face buttons can follow their printed letters.

## What to know

- The 2D-to-3D converter is not part of the PICO Spatial SDK. This build looks up the converter inside PICO's own
  video player on the headset and calls it by name. PICO has not published that interface: a system update can break
  it, and then the build falls back to the flat picture.
- The APK on the [Releases](https://github.com/nautymac/DroidDeck-3D-for-PICO/releases) page is an unofficial debug build. It contains libraries of the PICO Spatial SDK,
  which come from PICO's public Maven repository and are under PICO's terms, not GPL; everything else is GPL-3.0
  and its source is this branch. If you would rather not use such a build, build it yourself as described below.
- Hands and the headset's keyboard work. SteamVR is out of scope for this build.
- Not checked: long sessions, latency while playing, real Joy-Con.

## Installing

On the headset turn on developer mode and USB debugging first. You need a PC with `adb`.

**The short way: the released APK**

Download `DroidDeck-3D-<version>.apk` from the [Releases](https://github.com/nautymac/DroidDeck-3D-for-PICO/releases) page and put it on the headset:

```
adb install -r DroidDeck-3D-0.8.0085-pico.3.apk
```

Then go on with "First start" below.

**Building it yourself**

It takes about half an hour the first time. You need:

- JDK 17, the Android SDK (platform 36) and Python 3.
- This repository, branch `pico-stereo`.
- The official release APK the branch starts from:
  [DroidDeck-0.8.0085.apk](https://github.com/Droid-Deck/DroidDeck/releases/tag/0.8.0085) (about 110 MB). Other
  versions are refused: the script checks the file.

**1. Build**

The branch changes Kotlin only. The parts of the full build that need Docker, the NDK and Rust are taken from the
official APK, which is only read:

```
python -I tools/pico/unpack_release.py DroidDeck-0.8.0085.apk
./gradlew :app:assemblePicoDebug
```

The APK is `app/build/outputs/apk/pico/debug/app-pico-debug.apk`.

**2. Put it on the headset**

```
adb install -r app/build/outputs/apk/pico/debug/app-pico-debug.apk
```

**3. First start**

It appears as **DroidDeck 3D**. It installs beside the official DroidDeck and shares nothing with it.

1. Open the app and wait for the Linux runtime. It downloads about 1 GB (runtime, Proton, the Steam client) and
   takes about 3 GB installed.
2. Press Play and sign in to Steam yourself. Nothing is carried over from the official app.
3. Lift Android's limit on child processes; see below. The app asks for it on a page called "One Android setting
   to change".
4. When Steam or a game is up, pinch **3D screen** at the top right.

**The child-process limit**

Android stops an app's background processes once there are more than 32 of them, and Steam with a game is about
45. With the limit on, a game closes without an error, or Steam itself does. This is DroidDeck's own requirement,
not something this build adds; the app checks the setting and shows whether it is on or off.

The surest way on a headset is from the PC that installed the app:

```
adb shell settings put global settings_enable_monitor_phantom_procs false
```

Then go back to the app and let it check again. The app offers two more ways on its page:

- **Open Developer options** and turn on "Disable child process restrictions", if the headset's Developer options
  have that switch. Leave Developer options on, or the switch turns off again.
- **Fix it for me**, which makes the same change over Wireless debugging on the headset itself, with a pairing code.

It is a setting of the whole headset, not of this app: Android stops watching the child processes of every app. To
put it back:

```
adb shell settings put global settings_enable_monitor_phantom_procs true
```

Resolution is set in DroidDeck's own settings. It starts at 720p; 1080p looks better on the large window.

**Tests of the added code**

```
./gradlew :app:testPicoDebugUnitTest --tests 'com.droiddeck.launcher.stereo.*'
```

## Where the code is

- `picostereo/`: the picture (PICO Spatial SDK, Compose), the converter and its controls. `PicoHost` puts the
  session's own activity into a window of the SDK's, which is what lets it keep its shape and hold the picture.
- `app/src/pico/`: the session's side of it.
- `app/src/main/java/com/droiddeck/launcher/stereo/`: what both flavours share.

## Licence

GPL-3.0, as DroidDeck. See [LICENSE](../LICENSE).
