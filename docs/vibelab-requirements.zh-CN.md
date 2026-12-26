# PICO VibeLab 提交要求对照说明（中国大陆）

本说明依据官方两篇文档逐项整理并对照本仓库现状核对：
- 《Android Spatial 与 Unity 应用的提交要求（中国大陆）》：<https://developer-cn.picoxr.com/document/distribute/pico-vibelab-requirements/>
- 《PICO Vibe Lab 平台作品发布指南》：<https://developer-cn.picoxr.com/document/distribute/upload-to-vibelab/>

---

## 一、仓库与提交要求对照

| 官方要求 | 本仓库现状 | 状态 |
| :--- | :--- | :--- |
| 提交 GitHub 仓库地址与完整 40 位 Commit ID | `https://github.com/Sggg5/DroidDeck-3D-PICO-CN`（`main` 分支） | ✅ 已满足 |
| 一个仓库只放一个应用，工程根目录即仓库根目录 | 仓库根目录含 `settings.gradle`、`gradlew`、`gradlew.bat`、`gradle/` | ✅ 已满足 |
| 不得提交 `local.properties` | 已写入 `.gitignore`，未进入 Git | ✅ 已满足 |
| 不得提交私钥、token、部署私钥 | 未包含任何凭据 | ✅ 已满足 |
| 单文件不得超过 100 MB | 仓库内无超限大文件 | ✅ 已满足 |
| 不得在 `gradle.properties` 指定 `org.gradle.java.home` | 未指定 | ✅ 已满足 |
| 依赖均来自公开 Maven 仓库，不使用 `mavenLocal()` | 仅使用 `google()`、`mavenCentral()`、`gradlePluginPortal()`、`jitpack.io`、`https://artifact.bytedance.com/repository/Volcengine` | ✅ 已满足 |
| Gradle Wrapper `8.13` | `gradle-8.13-bin.zip` | ✅ 已满足 |
| AGP `8.13.x` | `com.android.tools.build:gradle:8.13.0` | ✅ 已满足 |
| `compileSdk` / `targetSdk` 为 `35` 或 `36` | `compileSdk = 36`，`pico` 风味 `targetSdk = 36` | ✅ 已满足 |
| `minSdk` 不高于 `35` | `pico` 风味 `minSdk = 34`（`picostereo` 为 `35`） | ✅ 已满足 |
| Java/Kotlin 目标版本和 toolchain 不高于 JDK `17` | 均为 `17`（`picostereo` 为 `11`） | ✅ 已满足 |
| Release 签名：不强制依赖签名文件 | `app/build.gradle` 中 `release` 签名已改为仅在 `keystore/testkey.p12` 存在时启用 | ✅ 已调整 |
| 只有一个 Application module，执行 `./gradlew assembleRelease` 产出唯一 APK | 本项目继承上游 DroidDeck，含 `:app` 与 `:shortcuts` 两个 Application module，且含 `standard` / `pico` 两个风味；底层原生运行时需通过 `tools/pico/unpack_release.py` 从官方 `DroidDeck-0.8.0085.apk` 解包 `.pico-release/` | ⚠️ **说明见下文** |

> **重要说明（云端自动打包兼容性）**：  
> VibeLab 仅对标准单模块 **Android Spatial** 与 **Unity** 工程启用自动云端打包。本项目基于上游开源 **DroidDeck 0.8.0085** 改编，依赖官方 APK 解包出的 `.pico-release/` 预编译原生库（`.so` 与资产），因此**建议**：
> - 若在 VibeLab 选择 **Android Spatial** 自动打包失败，可在平台查看「拒绝原因」日志；
> - 如需稳定上架展示，可同时在 GitHub Releases 提供本地编译好的 `app-pico-debug.apk` 下载与安装说明，或选择「其他」分类走人工审核通道。

---

## 二、应用图标与视觉物料（同步生成）

### 1. 应用内置 3 层 PICO OS 6 空间图标（已集成到 `app/src/pico/`）
- 源图层（`1024×1024` PNG，RGBA 真透明通道，已通过 `check_icon_quality.py` 校验）：
  - `artwork/pico-icon/icon_bg.png`（背景层：深空蓝渐变 + 径向微光）
  - `artwork/pico-icon/icon_mid_d.png`（中景层：悬浮磨砂白裂纹 **D** 标志）
  - `artwork/pico-icon/icon_fg_orb.png`（前景层：立体 3D 天蓝光球 + 微弱立体棱镜边缘）
  - `artwork/pico-icon/icon_preview.png`（`1024×1024` 合成预览）
  - `artwork/pico-icon/icon_512.png`（`512×512` 预览）
- 官方空间图标与 SDF 资源（通过 `pico-cli project icon create` 本地生成）：
  - `app/src/pico/res/drawable/icon_3d_layer_{0,1,2}.png`
  - `app/src/pico/res/drawable/icon_3d_sdf_{0,1,2}.png`
  - `app/src/pico/res/values/drawables_3d.xml`（`icon_3d_list` / `icon_sdf_list`）
  - `app/src/pico/res/mipmap-xxxhdpi/ic_spatial_launcher.png`
  - `app/src/pico/AndroidManifest.xml`（已声明 `icon.3d.list`、`icon.sdf.list`、`android:icon` 与 `android:roundIcon`）

### 2. VibeLab 创作者平台表单上传物料（已按官方精确尺寸生成）
- **作品图标**（选填，`jpg/jpeg/png`，`≤ 4MB`，`1024×1024px`）：
  - `artwork/pico-vibelab/icon_1024.png`
- **宣传海报**（必填，`jpg/jpeg/png`，`≤ 5MB`，`16:9`，`2560×1440px`）：
  - `artwork/pico-vibelab/poster_2560x1440.png`
- **详情页截图**（必填，1–7 张，`jpg/jpeg/png`，`≤ 5MB`，`16:9`，`2560×1440px`）：
  - 请在 PICO Space Pro 真机运行应用后截取实机画面上传（建议包含：启动器首页、设置页、3D 画面按钮、3D 设置面板）。
- **详情页视频**（选填，最多 3 个，`mp4`，`≤ 500MB`，1080p/1440p）。

---

## 三、VibeLab 表单填报参考

- **创作者平台地址（中国大陆）**：<https://developer-cn.picoxr.com/vibelab/myapp>
- **作品名称**（≤ 50 字符）：`DroidDeck 3D 中文版`
- **一句话简介**（≤ 80 字符）：`适用于 PICO Space Pro 的 DroidDeck 3D 简体中文增强版，支持 2D 转 3D 与空间风格 UI。`
- **内容分类**：`应用`（或 `游戏`）
- **内容标签**：`实用工具`、`影音娱乐`
- **特性标签**：`手势追踪`、`支持手柄`
- **GitHub 仓库地址**：`https://github.com/Sggg5/DroidDeck-3D-PICO-CN`
- **仓库可见性**：公开（若为私有，请按平台提示添加标题为 `PICO Vibe Lab` 的 Deploy Key）
- **版本名称**：`0.8.0085-pico.3`
- **版本说明**：
  - 100% 简体中文汉化（`picostereo`、`app/src/pico`、`app/src/main` 全量 0 缺失、0 重复）
  - 新增默认「PICO 空间」主题（`Themes.PICO_OS`）并优化设置卡片、开关、胶囊标签栏与导航栏
  - 接入原生 `PicoOpenButton` 3D 画面入口按钮
  - 重绘并集成 3 层 PICO OS 6 空间启动图标与 SDF 视差资源
  - 修复 `pico` 风味 `targetSdk = 36` 及 Manifest 合并属性，移除上游遗留自动失败工作流

## 四、本地构建与真机验证

```bash
py -I tools/pico/unpack_release.py DroidDeck-0.8.0085.apk
./gradlew :app:assemblePicoDebug
adb install -r app/build/outputs/apk/pico/debug/app-pico-debug.apk
```

安装后请在头显上解除 Android 子进程限制（避免 Steam 或游戏被系统强杀）：

```bash
adb shell settings put global settings_enable_monitor_phantom_procs false
```

## 五、开源协议
遵循上游 [DroidDeck](https://github.com/Droid-Deck/DroidDeck) 的 GPL-3.0 协议，详见 [LICENSE](../LICENSE)。
