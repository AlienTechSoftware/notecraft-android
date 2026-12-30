<p align="center">
  <a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.zh.md">中文</a> · <a href="README.ru.md">Русский</a> · <a href="README.ja.md">日本語</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.ar.md">العربية</a> · <a href="README.hi.md">हिन्दी</a> · <b>한국어</b> · <a href="README.tr.md">Türkçe</a> · <a href="README.fa.md">فارسی</a> · <a href="README.he.md">עברית</a> · <a href="README.ur.md">اردو</a>
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/brand/notecraft-social-dark.png">
    <img alt="NoteCraft for Android: NoteCraft의 공식 Android 버전. 로컬 파일과 원하는 방식의 동기화를 위한 클린룸 방식의 OneNote 재현." src="assets/brand/notecraft-social-light.png" width="100%">
  </picture>
</p>

<h1 align="center">NoteCraft for Android</h1>

<p align="center">
  <b><a href="https://github.com/AlienTechSoftware/notecraft">NoteCraft</a>의 공식 Android 버전입니다.</b><br>
  로컬 파일과 원하는 방식의 동기화를 위한 클린룸 방식의 OneNote 재현을 이제 휴대폰과 태블릿에서 사용하세요.
</p>

<p align="center">
  <img alt="Rust engine" src="https://img.shields.io/badge/engine-Rust-b7410e?style=flat-square">
  <img alt="Kotlin and Jetpack Compose UI" src="https://img.shields.io/badge/UI-Kotlin%20%2B%20Compose-7f52ff?style=flat-square">
  <img alt="Licensed MIT or Apache-2.0, at your option" src="https://img.shields.io/badge/licence-MIT%20OR%20Apache--2.0-3b5bdb?style=flat-square">
  <img alt="Status: alpha" src="https://img.shields.io/badge/status-alpha-orange?style=flat-square">
</p>

<p align="center">
  <sub><a href="https://discord.gg/63P7scMPyt">NoteCraft Discord</a> 커뮤니티에 참여하세요. NoteCraft는 독립적인 서드파티 오픈 소스 프로젝트입니다. Microsoft, ArtCraft, <a href="https://getartcraft.com/">getartcraft.com</a>, ArtCraft Discord와 제휴하지 않았으며 이들의 보증이나 후원을 받지 않습니다.</sub>
</p>

---

> 이 문서는 [README.md](README.md)의 번역입니다. 내용이 다르면 영어판이 최신입니다.

## 소개

NoteCraft는 노트북 앱입니다. 노트북, 섹션, 페이지, 그림, 첨부 파일은 기기에 있는 일반 폴더와 파일입니다. NoteCraft 서버도 계정도 없습니다. 동기화 방법은 사용자가 정합니다.

이 저장소는 공식 Android 앱입니다. 터치를 우선으로, 휴대폰뿐 아니라 태블릿도 염두에 두고 설계했습니다. 넓은 화면에서는 노트북, 섹션, 페이지가 나란히 놓이고, 휴대폰에서는 한 번에 한 화면씩 보입니다. 기본 제스처, 큰 터치 영역, 접근성, Android 플랫폼 통합을 우선합니다. 데스크톱 인터페이스를 휴대폰에 옮긴 것이 아닙니다.

## 언어

앱은 영어, 아랍어, 중국어(간체), 프랑스어, 독일어, 히브리어, 힌디어, 일본어, 한국어, 페르시아어, 러시아어, 스페인어, 터키어, 우르두어를 지원하며, 휴대폰 언어나 Android 13의 앱별 언어 설정을 따릅니다. 번역은 기계 번역이며 원어민의 검토를 기다리고 있습니다. 도움을 주시려면 [docs/LOCALIZATION.md](docs/LOCALIZATION.md)를 참고하세요.

## 상태

알파 단계입니다. Kotlin 앱과 Rust 브리지는 CI에서 APK로 빌드됩니다(`.github/workflows/android.yml`). 앱은 아직 실제 기기에서 테스트하지 않았습니다. 알려진 초기 버그는 열린 이슈에서 관리합니다.

## 아키텍처

- **UI:** Kotlin과 Jetpack Compose, `apps/notecraft-android/`에 있습니다.
- **엔진:** 모델, 저장, 형식, 검색, 잉크, OCR, 수식, 다이어그램을 위한 Rust 크레이트는 `crates/`에 있습니다. 데스크톱 저장소 [notecraft](https://github.com/AlienTechSoftware/notecraft)의 커밋 `1919f68b`에서 복사했으며, 출처는 [NOTICE](NOTICE)에 기록되어 있습니다. 빌드할 때 데스크톱 저장소에서 가져오는 것은 없습니다. Android 앱은 데스크톱과 달라질 수 있으며, 둘 다 필요한 수정은 직접 옮깁니다.
- **에셋:** 글꼴, 데모 노트북, 환영 노트북은 [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets)에서 가져오며, 커밋으로 고정해 앱 패키지에 포함합니다. 앱은 오프라인에서 작동합니다.

결정 사항과 마일스톤은 [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)를 참고하세요.

## 빌드

요구 사항:

- JDK 21.
- 플랫폼 37.0과 NDK `29.0.14206865`가 포함된 Android SDK.
- `cargo-ndk`(`cargo install cargo-ndk --locked`).
- `rust-toolchain.toml`에 지정된 Rust 툴체인과 Android 대상: `rustup target add aarch64-linux-android x86_64-linux-android`.

고정된 커밋에서 에셋을 한 번 클론합니다:

```sh
git clone https://github.com/AlienTechSoftware/notecraft-assets .notecraft-assets
git -C .notecraft-assets checkout 2edf421d624ea6cc01ac81756a3316b40565ac60
```

그러면 빌드가 찾는 위치, 즉 저장소 루트의 `.notecraft-assets/`에 놓입니다. 다른 곳에 두려면 대신 `NOTECRAFT_ASSETS`를 그 폴더로 설정하세요.

그런 다음 저장소 루트에서:

```sh
cargo test --workspace --locked        # Rust 엔진과 브리지 테스트
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

네이티브 라이브러리는 Gradle이 직접 빌드합니다. `cargoBuild` 작업이 `cargo ndk`를 실행하고 `libnotecraft_bridge.so`를 앱에 복사합니다. `.so`를 직접 복사할 필요는 없습니다. `jniLibs/` 폴더는 생성되며 Git에서 무시됩니다.

APK는 `app/build/outputs/apk/release/`에 있습니다. `ANDROID_KEYSTORE`가 없으면 디버그 키로 서명됩니다.

일부 엔진 테스트는 데스크톱 저장소에만 있는 파일(데모 노트북, OCR 모델, 샘플 이미지)을 읽습니다. 이 테스트들은 이유와 함께 `#[ignore]`로 표시되어 있으며 데스크톱 저장소에서 실행됩니다.

## 데스크톱과 다른 플랫폼

데스크톱용 NoteCraft(Windows, macOS, Linux, FreeBSD)는 [AlienTechSoftware/notecraft](https://github.com/AlienTechSoftware/notecraft)에 있습니다. 두 앱은 같은 노트북 파일을 읽고 씁니다.

## 관련 저장소

- [notecraft](https://github.com/AlienTechSoftware/notecraft): 데스크톱 앱과 공유 Rust 엔진.
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): 공유 정적 에셋.

## 라이선스

NoteCraft for Android는 [MIT](LICENSE-MIT) 또는 [Apache-2.0](LICENSE-APACHE) 중 원하는 라이선스를 선택할 수 있는 이중 라이선스입니다. [NOTICE](NOTICE)를 참고하세요.
