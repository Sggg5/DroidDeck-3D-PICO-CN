# PICO VibeLab 提交与规范说明

本仓库已按 [PICO VibeLab 规范要求](https://developer-cn.picoxr.com/document/distribute/pico-vibelab-requirements/) 整理并补充了必要说明与分层图标资源。

## 仓库信息
- **GitHub 仓库地址**：`https://github.com/Sggg5/DroidDeck-3D-PICO-CN`
- **默认分支**：当前推送分支（可在 GitHub Commit 列表中复制完整 **Commit ID** 填写到 VibeLab 表单）
- **应用包名 / 风味**：`com.droiddeck.launcher.pico`（Gradle flavor：`pico`）
- **目标设备与系统**：PICO Space Pro（PICO OS 6，API 35+，`compileSdk = 36`）

## 已准备的分层图标物料（符合 PICO OS 6 空间图标规范）
- 源图层（`1024 × 1024` PNG，RGBA 透明通道已通过 `check_icon_quality.py` 校验）：
  - `artwork/pico-icon/icon_bg.png`（背景层：深空蓝渐变 + 径向微光）
  - `artwork/pico-icon/icon_mid_d.png`（中景层：悬浮磨砂白裂纹 D 标志）
  - `artwork/pico-icon/icon_fg_orb.png`（前景层：立体 3D 天蓝光球 + 微弱立体棱镜边缘）
  - `artwork/pico-icon/icon_preview.png`（1024×1024 合成预览）
  - `artwork/pico-icon/icon_512.png`（512×512 商店/VibeLab 平面图标）
- 集成到 `app/src/pico/` 的官方空间图标与 SDF 资源（通过 `pico-cli project icon create` 本地生成）：
  - `app/src/pico/res/drawable/icon_3d_layer_{0,1,2}.png`
  - `app/src/pico/res/drawable/icon_3d_sdf_{0,1,2}.png`
  - `app/src/pico/res/values/drawables_3d.xml`（`icon_3d_list` / `icon_sdf_list`）
  - `app/src/pico/res/mipmap-xxxhdpi/ic_spatial_launcher.png`
  - `app/src/pico/AndroidManifest.xml`（已声明 `icon.3d.list`、`icon.sdf.list` 与 `android:icon`/`android:roundIcon`）

## 简体中文与 PICO OS 6 体验适配
- `picostereo/src/main/res/values-zh-rCN/strings.xml`：25/25 项（100% 完成）
- `app/src/pico/res/values-zh-rCN/stereo.xml`：33/33 项（100% 完成）
- `app/src/main/res/values-zh-rCN/`：全部 XML 文件 100% 汉化完成（含 `strings.xml` 4759 项）
- 新增默认 **PICO 空间** 主题（`Themes.PICO_OS`）并升级 `PicoOpenButton`、设置分组卡片、开关与分段标签栏为 PICO OS 6 空间风格。

## 在 VibeLab 平台提交检查清单
1. 登录 [PICO VibeLab 创作者平台](https://developer-cn.picoxr.com/vibelab/myapp)。
2. 填写 GitHub 仓库地址：`https://github.com/Sggg5/DroidDeck-3D-PICO-CN`。
3. 填写本仓库最新提交的 **完整 Commit ID**（提交推送后可从 `git rev-parse HEAD` 或 GitHub 页面复制）。
4. 如仓库设置为**私有**，请将 VibeLab 表单提供的 **Deploy Key** 添加到 GitHub 仓库的 `Settings -> Deploy keys -> Add deploy key`。
5. 上传商店图标时可使用 `artwork/pico-icon/icon_512.png`（与包体内置 `ic_spatial_launcher.png` 一致）。
6. 说明构建环境依赖：JDK 17、Android SDK（`platform 36`）、Python 3，并按 `docs/pico-headset.zh-CN.md` 执行 `tools/pico/unpack_release.py` 解包官方 `DroidDeck-0.8.0085.apk` 后运行 `./gradlew :app:assemblePicoDebug`。
7. **许可证**：遵循上游 DroidDeck 的 GPL-3.0 协议（见 `LICENSE`）。
