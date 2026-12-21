# DroidDeck 3D for PICO Space Pro

[DroidDeck](https://github.com/Droid-Deck/DroidDeck) 0.8.0085를 PICO Space Pro(PICO OS 6)용으로 고친 비공식 개인 빌드입니다.
다른 PICO 헤드셋은 지원하지 않습니다. 더한 것은 하나입니다. 세션 창이 양쪽 눈에 각각 다른 그림을 보여 줍니다.
게임은 한 번만 그리고, 화면을 캡처하지 않습니다.

DroidDeck 프로젝트나 PICO가 만들거나 지원하는 것이 아닙니다. 이 빌드의 문제는 원본 저장소가 아니라 여기에 알려 주세요.

## 더한 것

- `standard`는 그대로 두고 `pico` 플레이버(`com.droiddeck.launcher.pico`, 버전 `0.8.0085-pico.3`)를 더했습니다.
  공식 앱과 나란히 설치되고 데이터는 따로입니다.
- 세션 화면의 **3D 화면** 단추. 세션 창이 그림 모양의 창이 되고, 크기를 바꿔도 그 비율을 지킵니다.
  세션 창 옆에 창이 하나 더 생기지 않고 창 하나입니다.
  - **2D**: 평면.
  - **2D→3D**: 헤드셋의 변환 엔진이 평면 그림 한 장으로 양쪽 눈 그림을 만듭니다. 초당 60장까지, 깊이 3단계.
  - **좌우**, **위아래**: 게임이 스스로 양쪽 눈을 그릴 때.
- 그림 아래에 메뉴가 없습니다. 그림을 1초쯤 꼬집고 있으면 짧은 메뉴가 나옵니다: 뒤로, 3D, Steam, 빠른 메뉴,
  키보드, 우클릭, 메뉴. 그림을 짧게 꼬집으면 게임의 클릭입니다.
- **3D**를 누르면 그림 오른쪽에 설정 패널이 나옵니다. 내용이 달라져도 높이가 같고, DepthFlix·Lumelight for PICO Space Pro의
  패널과 같은 모양입니다.
- 리눅스 데스크톱에서 헤드셋 키보드로 입력됩니다. 키로 칠 수 있는 글자는 키 누름으로 보냅니다.
- Joy-Con의 A, B, X, Y를 적힌 글자대로 쓸 수 있습니다.

## 알아 둘 것

- 2D→3D 변환 엔진은 PICO Spatial SDK에 없습니다. 이 빌드는 헤드셋에 있는 PICO 영상 플레이어 안의 변환 엔진을 찾아
  이름으로 불러 씁니다. PICO가 공개한 인터페이스가 아니어서 시스템 업데이트로 깨질 수 있고, 그러면 평면 그림으로
  돌아갑니다.
- [Releases](https://github.com/nautymac/DroidDeck-3D-for-PICO/releases) 페이지의 APK는 비공식 디버그 빌드입니다. 안에 PICO Spatial SDK의 라이브러리가 들어 있습니다.
  그것은 PICO의 공개 Maven 저장소에서 받은 것이고 GPL이 아니라 PICO의 조건을 따릅니다. 나머지는 모두 GPL-3.0이고
  소스는 이 브랜치입니다. 그런 빌드를 쓰고 싶지 않으면 아래 방법으로 직접 빌드하세요.
- 손 조작과 헤드셋 키보드는 됩니다. SteamVR은 이 빌드의 범위가 아닙니다.
- 확인하지 못한 것: 긴 사용, 게임 중 지연, 실제 Joy-Con.

## 설치

먼저 헤드셋에서 개발자 모드와 USB 디버깅을 켭니다. `adb`가 있는 PC가 필요합니다.

**간단한 방법: 릴리스의 APK**

[Releases](https://github.com/nautymac/DroidDeck-3D-for-PICO/releases) 페이지에서 `DroidDeck-3D-<버전>.apk`를 받아 헤드셋에 넣습니다.

```
adb install -r DroidDeck-3D-0.8.0085-pico.3.apk
```

그다음 아래 "처음 켤 때"로 넘어갑니다.

**직접 빌드하기**

처음에는 30분쯤 걸립니다. 필요한 것:

- JDK 17, Android SDK(플랫폼 36), Python 3.
- 이 저장소의 `pico-stereo` 브랜치.
- 이 브랜치의 출발점인 공식 릴리스 APK:
  [DroidDeck-0.8.0085.apk](https://github.com/Droid-Deck/DroidDeck/releases/tag/0.8.0085)(약 110MB). 다른 버전은
  스크립트가 파일을 확인하고 거절합니다.

**1. 빌드**

이 브랜치는 Kotlin만 바꿉니다. 전체 빌드에서 Docker, NDK, Rust가 필요한 부분은 공식 APK에서 가져옵니다. APK는
읽기만 합니다.

```
python -I tools/pico/unpack_release.py DroidDeck-0.8.0085.apk
./gradlew :app:assemblePicoDebug
```

APK는 `app/build/outputs/apk/pico/debug/app-pico-debug.apk`에 나옵니다.

**2. 헤드셋에 넣기**

```
adb install -r app/build/outputs/apk/pico/debug/app-pico-debug.apk
```

**3. 처음 켤 때**

**DroidDeck 3D**라는 이름으로 나옵니다. 공식 DroidDeck과 나란히 설치되고 아무것도 함께 쓰지 않습니다.

1. 앱을 열고 Linux 런타임이 설치될 때까지 기다립니다. 받는 양은 약 1GB(런타임, Proton, Steam 클라이언트)이고
   설치하면 3GB쯤 씁니다.
2. Play를 누르고 Steam에 직접 로그인합니다. 공식 앱에서 넘어오는 것은 없습니다.
3. 안드로이드의 자식 프로세스 제한을 풉니다. 아래를 보세요. 앱에서는 "One Android setting to change"라는
   화면으로 요구합니다.
4. Steam이나 게임 화면이 나오면 오른쪽 위의 **3D 화면**을 꼬집습니다.

**자식 프로세스 제한 풀기**

안드로이드는 앱의 백그라운드 프로세스가 32개를 넘으면 강제로 끝냅니다. Steam은 게임을 켜면 45개쯤 됩니다. 제한이
켜져 있으면 게임이나 Steam이 오류 없이 꺼집니다. 이 빌드가 더한 조건이 아니라 DroidDeck 자체의 요구 사항이고,
앱이 설정을 확인해 켜짐/꺼짐을 보여 줍니다.

헤드셋에서는 앱을 설치한 PC에서 하는 것이 가장 확실합니다.

```
adb shell settings put global settings_enable_monitor_phantom_procs false
```

그다음 앱으로 돌아가 다시 확인하게 합니다. 앱 화면에는 방법이 둘 더 있습니다.

- **Open Developer options**: 헤드셋의 개발자 옵션에 "Disable child process restrictions" 스위치가 있으면 켭니다.
  개발자 옵션은 켜 둔 채로 두어야 합니다. 끄면 이 스위치도 꺼집니다.
- **Fix it for me**: 헤드셋 안에서 무선 디버깅과 페어링 코드로 같은 설정을 바꿉니다.

이 앱만의 설정이 아니라 헤드셋 전체의 설정입니다. 안드로이드가 모든 앱의 자식 프로세스를 감시하지 않게 됩니다.
되돌리려면:

```
adb shell settings put global settings_enable_monitor_phantom_procs true
```

해상도는 DroidDeck의 설정에서 정합니다. 기본이 720p인데, 큰 창에서는 1080p가 낫습니다.

**더한 코드의 시험**

```
./gradlew :app:testPicoDebugUnitTest --tests 'com.droiddeck.launcher.stereo.*'
```

## 코드 위치

- `picostereo/`: 그림(PICO Spatial SDK, Compose), 변환 엔진과 조작부. `PicoHost`가 세션 화면을 SDK가 관리하는 창에
  넣습니다. 그래서 창이 비율을 지키고 그 안에 그림을 담을 수 있습니다.
- `app/src/pico/`: 세션 쪽 연결.
- `app/src/main/java/com/droiddeck/launcher/stereo/`: 두 플레이버가 함께 쓰는 부분.

## 라이선스

DroidDeck과 같은 GPL-3.0입니다. [LICENSE](../LICENSE)를 보세요.
