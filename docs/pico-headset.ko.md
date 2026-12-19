# DroidDeck 3D for PICO

[DroidDeck](https://github.com/Droid-Deck/DroidDeck) 0.8.0085를 PICO OS 6 헤드셋용으로 고친 비공식 개인 빌드입니다
(PICO Space Pro에서 써 봤습니다). 더한 것은 하나입니다. 세션 화면을 헤드셋의 화면 창에 띄워 양쪽 눈에 각각 다른
그림을 보여 줍니다. 게임은 한 번만 그리고, 화면을 캡처하지 않습니다.

DroidDeck 프로젝트나 PICO가 만들거나 지원하는 것이 아닙니다. 이 빌드의 문제는 원본 저장소가 아니라 여기에 알려 주세요.

## 더한 것

- `standard`는 그대로 두고 `pico` 플레이버(`com.droiddeck.launcher.pico`, 버전 `0.8.0085-pico.1`)를 더했습니다.
  공식 앱과 나란히 설치되고 데이터는 따로입니다.
- 세션 화면의 **3D 화면** 단추. 그림이 헤드셋의 큰 창으로 옮겨 갑니다.
  - **2D**: 평면.
  - **2D→3D**: 헤드셋의 변환 엔진이 평면 그림 한 장으로 양쪽 눈 그림을 만듭니다. 초당 60장까지, 깊이 3단계.
  - **좌우**, **위아래**: 게임이 스스로 양쪽 눈을 그릴 때.
- 그림 아래에 메뉴가 없습니다. 그림을 1초쯤 꼬집고 있으면 짧은 메뉴가 나옵니다: 뒤로, 3D, Steam, 빠른 메뉴,
  키보드, 우클릭, 메뉴. 그림을 짧게 꼬집으면 게임의 클릭입니다.
- 리눅스 데스크톱에서 헤드셋 키보드로 입력됩니다. 키로 칠 수 있는 글자는 키 누름으로 보냅니다.
- Joy-Con의 A, B, X, Y를 적힌 글자대로 쓸 수 있습니다.

## 알아 둘 것

- 2D→3D 변환 엔진은 PICO Spatial SDK에 없습니다. 이 빌드는 헤드셋에 있는 PICO 영상 플레이어 안의 변환 엔진을 찾아
  이름으로 불러 씁니다. PICO가 공개한 인터페이스가 아니어서 시스템 업데이트로 깨질 수 있고, 그러면 평면 그림으로
  돌아갑니다.
- PICO Spatial SDK는 빌드할 때 PICO의 공개 Maven 저장소에서 받습니다. 그 라이선스는 GPL이 아니라 PICO의 것이므로
  **여기에 APK를 올리지 않습니다.** 자기 헤드셋에서 쓸 것을 직접 빌드하세요.
- 손 조작과 헤드셋 키보드는 됩니다. SteamVR은 이 빌드의 범위가 아닙니다.
- 확인하지 못한 것: 긴 사용, 게임 중 지연, 실제 Joy-Con.

## 빌드

이 브랜치는 Kotlin만 바꿉니다. 전체 빌드의 Docker, NDK, Rust 부분이 없는 PC에서는 그 부분을 공식 0.8.0085
릴리스 APK에서 가져옵니다. APK는 읽기만 합니다.

```
python -I tools/pico/unpack_release.py DroidDeck-0.8.0085.apk
./gradlew :app:assemblePicoDebug
```

APK는 `app/build/outputs/apk/pico/debug/app-pico-debug.apk`에 나옵니다. 더한 코드의 시험:

```
./gradlew :app:testPicoDebugUnitTest --tests 'com.droiddeck.launcher.stereo.*'
```

## 코드 위치

- `picostereo/`: 화면 창(PICO Spatial SDK, Compose), 변환 엔진과 조작부.
- `app/src/pico/`: 세션 쪽 연결.
- `app/src/main/java/com/droiddeck/launcher/stereo/`: 두 플레이버가 함께 쓰는 부분.

## 라이선스

DroidDeck과 같은 GPL-3.0입니다. [LICENSE](../LICENSE)를 보세요.
