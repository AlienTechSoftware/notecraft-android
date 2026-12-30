<p align="center">
  <a href="README.md">English</a> · <a href="README.es.md">Español</a> · <b>中文</b> · <a href="README.ru.md">Русский</a> · <a href="README.ja.md">日本語</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.ar.md">العربية</a> · <a href="README.hi.md">हिन्दी</a> · <a href="README.ko.md">한국어</a> · <a href="README.tr.md">Türkçe</a> · <a href="README.fa.md">فارسی</a> · <a href="README.he.md">עברית</a> · <a href="README.ur.md">اردو</a>
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/brand/notecraft-social-dark.png">
    <img alt="NoteCraft for Android：NoteCraft 的官方 Android 版本。以净室方式重新实现的 OneNote，使用本地文件，按你的方式同步。" src="assets/brand/notecraft-social-light.png" width="100%">
  </picture>
</p>

<h1 align="center">NoteCraft for Android</h1>

<p align="center">
  <b><a href="https://github.com/AlienTechSoftware/notecraft">NoteCraft</a> 的官方 Android 版本。</b><br>
  以净室方式重新实现的 OneNote，使用本地文件，按你的方式同步，现已登陆手机和平板。
</p>

<p align="center">
  <img alt="Rust engine" src="https://img.shields.io/badge/engine-Rust-b7410e?style=flat-square">
  <img alt="Kotlin and Jetpack Compose UI" src="https://img.shields.io/badge/UI-Kotlin%20%2B%20Compose-7f52ff?style=flat-square">
  <img alt="Licensed MIT or Apache-2.0, at your option" src="https://img.shields.io/badge/licence-MIT%20OR%20Apache--2.0-3b5bdb?style=flat-square">
  <img alt="Status: alpha" src="https://img.shields.io/badge/status-alpha-orange?style=flat-square">
</p>

<p align="center">
  <sub>欢迎加入 <a href="https://discord.gg/63P7scMPyt">NoteCraft Discord</a> 社区。NoteCraft 是一个独立的第三方开源项目，与 Microsoft、ArtCraft、<a href="https://getartcraft.com/">getartcraft.com</a> 或 ArtCraft Discord 均无关联，也未获得其认可或赞助。</sub>
</p>

---

> 这是 [README.md](README.md) 的翻译。如两者不一致，以英文版为准。

## 这是什么

NoteCraft 是一款笔记本应用：笔记本、章节、页面、图片和附件都是你设备上的普通文件夹和文件。没有 NoteCraft 服务器，也不需要帐户。如何同步由你决定。

本仓库是官方 Android 应用。它首先为触控设计，平板与手机同样适用：在宽屏上，笔记本、章节和页面并排显示；在手机上，它们一次占据一个屏幕。原生手势、大尺寸点按目标、无障碍和 Android 平台集成优先。它不是把桌面界面搬到手机上。

## 语言

应用支持英语、阿拉伯语、简体中文、法语、德语、希伯来语、印地语、日语、韩语、波斯语、俄语、西班牙语、土耳其语和乌尔都语，跟随手机语言或 Android 13 的应用语言设置。这些翻译由机器完成，等待母语人士审校；如想帮忙，请参阅 [docs/LOCALIZATION.md](docs/LOCALIZATION.md)。

## 状态

Alpha 阶段。Kotlin 应用及其 Rust 桥接在 CI 中构建为 APK（`.github/workflows/android.yml`）；应用尚未在真机上测试。已知的早期问题记录在未关闭的 issue 中。

## 架构

- **界面：** Kotlin 和 Jetpack Compose，位于 `apps/notecraft-android/`。
- **引擎：** 模型、存储、格式、搜索、墨迹、OCR、数学和图表的 Rust crate 位于 `crates/`。它们复制自桌面版仓库 [notecraft](https://github.com/AlienTechSoftware/notecraft) 的提交 `1919f68b`；来源记录在 [NOTICE](NOTICE) 中。构建时不会从桌面版仓库获取任何内容。Android 应用可以与桌面版分开发展；两者都需要的修复会手动移植。
- **资源：** 字体、演示笔记本和欢迎笔记本来自 [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets)，按提交固定，并随应用包一起发布。应用可离线使用。

相关决策和里程碑见 [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)。

## 构建

要求：

- JDK 21。
- 带有平台 37.0 和 NDK `29.0.14206865` 的 Android SDK。
- `cargo-ndk`（`cargo install cargo-ndk --locked`）。
- `rust-toolchain.toml` 中指定的 Rust 工具链，以及 Android 目标：`rustup target add aarch64-linux-android x86_64-linux-android`。

在固定的提交处克隆一次资源：

```sh
git clone https://github.com/AlienTechSoftware/notecraft-assets .notecraft-assets
git -C .notecraft-assets checkout 2edf421d624ea6cc01ac81756a3316b40565ac60
```

这样它们就位于构建查找的位置，即仓库根目录下的 `.notecraft-assets/`。如要放在其他位置，请将 `NOTECRAFT_ASSETS` 设为该文件夹。

然后在仓库根目录下运行：

```sh
cargo test --workspace --locked        # Rust 引擎和桥接的测试
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

Gradle 会自行构建原生库：它的 `cargoBuild` 任务运行 `cargo ndk`，并把 `libnotecraft_bridge.so` 复制到应用中。无需手动复制任何 `.so`。`jniLibs/` 文件夹是生成的，并被 Git 忽略。

APK 位于 `app/build/outputs/apk/release/`。没有 `ANDROID_KEYSTORE` 时，它使用调试密钥签名。

部分引擎测试会读取仅存在于桌面版仓库的文件（演示笔记本、OCR 模型、示例图片）。它们标有 `#[ignore]` 并注明原因，在桌面版仓库中运行。

## 桌面版和其他平台

桌面版 NoteCraft（Windows、macOS、Linux、FreeBSD）位于 [AlienTechSoftware/notecraft](https://github.com/AlienTechSoftware/notecraft)。两个应用读写相同的笔记本文件。

## 相关仓库

- [notecraft](https://github.com/AlienTechSoftware/notecraft): 桌面应用和共享的 Rust 引擎。
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): 共享的静态资源。

## 许可证

NoteCraft for Android 采用 [MIT](LICENSE-MIT) 或 [Apache-2.0](LICENSE-APACHE) 双许可证，任你选择。参见 [NOTICE](NOTICE)。
