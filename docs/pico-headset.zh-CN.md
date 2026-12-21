# DroidDeck 3D for PICO Space Pro（简体中文说明）

本分支是基于 [DroidDeck](https://github.com/Droid-Deck/DroidDeck) 0.8.0085 的非官方个人构建版本，专为 **PICO Space Pro（PICO OS 6）** 适配（不支持其他 PICO 头显）。它增加了一项核心功能：在会话窗口中为左右眼分别输出画面。游戏只渲染一次，无需从屏幕截屏捕获。

本版本并非 DroidDeck 官方项目或 PICO 官方制作或支持。有关此构建的问题请在本仓库反馈，不要提交到上游仓库。

## 新增功能

- 新增 `pico` 产品风味（`com.droiddeck.launcher.pico`，版本 `0.8.0085-pico.3`），与未修改的 `standard` 版本并存，可与官方应用同时安装且数据相互独立。
- 会话右上角新增 **3D 画面** 按钮。会话窗口会变为画面本身并保持原始宽高比，缩放时仍维持比例。整个会话仅使用一个窗口：
  - **平面（2D）**：普通平面画面。
  - **2D 转 3D**：调用头显自带的转换器从单幅画面实时生成双眼立体画面，最高 60 帧/秒，提供三档景深（轻微 / 适中 / 强烈）。
  - **左右格式（SBS）** 与 **上下格式（TB）**：适用于原生输出双眼画面的游戏或视频。
- 画面下方不再常驻菜单栏。在画面上 **长按捏合约 1 秒** 即可弹出快捷栏：返回、3D、Steam、快捷菜单、键盘、右键、菜单。普通短按捏合直接作为游戏内点击。
- 点击 **3D** 会在画面右侧打开固定高度的设置面板。
- 在 Linux 桌面模式下支持头显屏幕键盘直接输入文字（会转换为按键事件发送）。
- 支持将 Joy-Con 的 A、B、X、Y 按键帽印刷字符映射。

## 注意事项

- 2D 转 3D 转换器不属于 PICO Spatial SDK 公开接口，本构建是通过名称查找并调用 PICO 自带视频播放器中的转换器实现。PICO 尚未公开此接口，系统更新可能会导致其失效，失效时会自动回退到平面画面。
- 本分支已补充 `picostereo` 与 `app/src/pico` 的简体中文资源，并补全了启动引导、设置、商店账户等常用界面的中文翻译；在 PICO 系统语言为简体中文时会自动显示中文。
- 手势捏合与头显键盘可用；SteamVR 不在本构建的支持范围内。

## 安装方式

请先在头显中开启“开发者模式”和“USB 调试”，并在电脑上准备好 `adb`。

### 自行构建

首次构建大约需要半小时，需要以下环境：

- JDK 17、Android SDK（包含 `platform 36`）以及 Python 3。
- 本仓库的 `pico-stereo` 分支。
- 对应的官方发布版 APK：[DroidDeck-0.8.0085.apk](https://github.com/Droid-Deck/DroidDeck/releases/tag/0.8.0085)（约 110 MB，脚本会校验 SHA-256，其他版本会被拒绝）。

1. **解包并构建**：

```bash
python -I tools/pico/unpack_release.py DroidDeck-0.8.0085.apk
./gradlew :app:assemblePicoDebug
```

生成的 APK 位于 `app/build/outputs/apk/pico/debug/app-pico-debug.apk`。

2. **安装到头显**：

```bash
adb install -r app/build/outputs/apk/pico/debug/app-pico-debug.apk
```

3. **首次启动**：

应用图标显示为 **DroidDeck 3D**，与官方 DroidDeck 独立共存。

1. 打开应用并等待下载 Linux 运行时（约 1 GB，安装后占用约 3 GB）。
2. 点击开始游玩并自行登录 Steam（不会从官方应用继承数据）。
3. 解除 Android 的子进程数量限制（见下文）。
4. 进入 Steam 或游戏后，捏合右上角的 **3D 画面** 按钮即可开启立体显示。

## 解除 Android 子进程限制

Android 默认会在应用后台子进程超过 32 个时强制终止，而 Steam 加游戏通常会达到约 45 个子进程。如果不解除限制，游戏或 Steam 可能会无报错闪退。

最稳妥的方式是通过电脑执行 `adb` 命令：

```bash
adb shell settings put global settings_enable_monitor_phantom_procs false
```

完成后返回应用重新检测即可。也可以在头显的 **开发者选项** 中开启“停用子进程限制”，或使用应用内的 **帮我修复** 通过无线调试配对码自动修改。

如需恢复系统默认设置：

```bash
adb shell settings put global settings_enable_monitor_phantom_procs true
```

## 单元测试

```bash
./gradlew :app:testPicoDebugUnitTest --tests 'com.droiddeck.launcher.stereo.*'
```

## 许可证

与 DroidDeck 一致，采用 GPL-3.0 许可证，详见 [LICENSE](../LICENSE)。
