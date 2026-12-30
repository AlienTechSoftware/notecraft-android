<p align="center">
  <a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.zh.md">中文</a> · <a href="README.ru.md">Русский</a> · <b>日本語</b> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.ar.md">العربية</a> · <a href="README.hi.md">हिन्दी</a> · <a href="README.ko.md">한국어</a> · <a href="README.tr.md">Türkçe</a> · <a href="README.fa.md">فارسی</a> · <a href="README.he.md">עברית</a> · <a href="README.ur.md">اردو</a>
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/brand/notecraft-social-dark.png">
    <img alt="NoteCraft for Android: NoteCraft の公式 Android 版。ローカルファイルと思いどおりの同期のための、クリーンルームで作られた OneNote の再現。" src="assets/brand/notecraft-social-light.png" width="100%">
  </picture>
</p>

<h1 align="center">NoteCraft for Android</h1>

<p align="center">
  <b><a href="https://github.com/AlienTechSoftware/notecraft">NoteCraft</a> の公式 Android 版です。</b><br>
  ローカルファイルと思いどおりの同期のための、クリーンルームで作られた OneNote の再現が、スマートフォンとタブレットでも使えます。
</p>

<p align="center">
  <img alt="Rust engine" src="https://img.shields.io/badge/engine-Rust-b7410e?style=flat-square">
  <img alt="Kotlin and Jetpack Compose UI" src="https://img.shields.io/badge/UI-Kotlin%20%2B%20Compose-7f52ff?style=flat-square">
  <img alt="Licensed MIT or Apache-2.0, at your option" src="https://img.shields.io/badge/licence-MIT%20OR%20Apache--2.0-3b5bdb?style=flat-square">
  <img alt="Status: alpha" src="https://img.shields.io/badge/status-alpha-orange?style=flat-square">
</p>

<p align="center">
  <sub><a href="https://discord.gg/63P7scMPyt">NoteCraft の Discord</a> コミュニティにご参加ください。NoteCraft は独立したサードパーティのオープンソースプロジェクトです。Microsoft、ArtCraft、<a href="https://getartcraft.com/">getartcraft.com</a>、ArtCraft の Discord とは提携しておらず、それらによる承認や後援も受けていません。</sub>
</p>

---

> これは [README.md](README.md) の翻訳です。内容が異なる場合は英語版が最新です。

## 概要

NoteCraft はノートブックアプリです。ノートブック、セクション、ページ、画像、添付ファイルは、デバイス上の普通のフォルダとファイルです。NoteCraft のサーバーもアカウントもありません。同期の方法はあなたが選びます。

このリポジトリは公式の Android アプリです。タッチ操作を第一に、スマートフォンと同じくタブレットにも向けて設計されています。広い画面ではノートブック、セクション、ページが横に並び、スマートフォンでは 1 画面ずつ表示されます。ネイティブのジェスチャー、大きなタップ領域、アクセシビリティ、Android との統合を優先しています。デスクトップの画面をそのままスマートフォンに載せたものではありません。

## 言語

アプリは英語、アラビア語、中国語 (簡体字)、フランス語、ドイツ語、ヘブライ語、ヒンディー語、日本語、韓国語、ペルシャ語、ロシア語、スペイン語、トルコ語、ウルドゥー語に対応し、スマートフォンの言語または Android 13 のアプリごとの言語設定に従います。翻訳は機械翻訳で、ネイティブスピーカーによる確認を待っています。協力方法は [docs/LOCALIZATION.md](docs/LOCALIZATION.md) をご覧ください。

## 状況

アルファ版です。Kotlin アプリと Rust のブリッジは CI で APK としてビルドされます (`.github/workflows/android.yml`)。アプリはまだ実機でテストされていません。既知の初期の不具合は未解決の issue で管理しています。

## アーキテクチャ

- **UI:** Kotlin と Jetpack Compose。`apps/notecraft-android/` にあります。
- **エンジン:** モデル、保存、形式、検索、インク、OCR、数式、図の Rust クレートは `crates/` にあります。デスクトップ版のリポジトリ [notecraft](https://github.com/AlienTechSoftware/notecraft) のコミット `1919f68b` からコピーしたもので、出典は [NOTICE](NOTICE) に記録しています。ビルド時にデスクトップ版のリポジトリから取得するものはありません。Android アプリはデスクトップ版と異なっていてもよく、両方に必要な修正は手作業で移植します。
- **アセット:** フォント、デモ用ノートブック、ウェルカムノートブックは [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets) から取り込み、コミットで固定してアプリのパッケージに同梱しています。アプリはオフラインで動作します。

設計上の決定とマイルストーンは [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) を参照してください。

## ビルド

必要なもの:

- JDK 21。
- プラットフォーム 37.0 と NDK `29.0.14206865` を含む Android SDK。
- `cargo-ndk` (`cargo install cargo-ndk --locked`)。
- `rust-toolchain.toml` で指定された Rust ツールチェーンと Android ターゲット: `rustup target add aarch64-linux-android x86_64-linux-android`。

固定されたコミットでアセットを一度クローンします:

```sh
git clone https://github.com/AlienTechSoftware/notecraft-assets .notecraft-assets
git -C .notecraft-assets checkout 2edf421d624ea6cc01ac81756a3316b40565ac60
```

これでビルドが参照する場所、つまりリポジトリのルートの `.notecraft-assets/` に置かれます。別の場所に置く場合は、代わりに `NOTECRAFT_ASSETS` にそのフォルダを設定します。

次に、リポジトリのルートから:

```sh
cargo test --workspace --locked        # Rust エンジンとブリッジのテスト
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

ネイティブライブラリは Gradle が自分でビルドします。`cargoBuild` タスクが `cargo ndk` を実行し、`libnotecraft_bridge.so` をアプリにコピーします。`.so` を手作業でコピーする必要はありません。`jniLibs/` フォルダは自動生成され、Git では無視されます。

APK は `app/build/outputs/apk/release/` にあります。`ANDROID_KEYSTORE` がない場合はデバッグ鍵で署名されます。

一部のエンジンテストは、デスクトップ版のリポジトリにしかないファイル (デモ用ノートブック、OCR モデル、サンプル画像) を読みます。それらは理由付きで `#[ignore]` が付いており、デスクトップ版のリポジトリで実行されます。

## デスクトップ版とその他のプラットフォーム

デスクトップ版 NoteCraft (Windows、macOS、Linux、FreeBSD) は [AlienTechSoftware/notecraft](https://github.com/AlienTechSoftware/notecraft) にあります。どちらのアプリも同じノートブックファイルを読み書きします。

## 関連リポジトリ

- [notecraft](https://github.com/AlienTechSoftware/notecraft): デスクトップアプリと共有 Rust エンジン。
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): 共有の静的アセット。

## ライセンス

NoteCraft for Android は [MIT](LICENSE-MIT) または [Apache-2.0](LICENSE-APACHE) のデュアルライセンスで、どちらかを選べます。[NOTICE](NOTICE) を参照してください。
