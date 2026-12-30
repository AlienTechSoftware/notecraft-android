<p align="center">
  <a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.zh.md">中文</a> · <a href="README.ru.md">Русский</a> · <a href="README.ja.md">日本語</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.ar.md">العربية</a> · <a href="README.hi.md">हिन्दी</a> · <a href="README.ko.md">한국어</a> · <b>Türkçe</b> · <a href="README.fa.md">فارسی</a> · <a href="README.he.md">עברית</a> · <a href="README.ur.md">اردو</a>
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/brand/notecraft-social-dark.png">
    <img alt="Android için NoteCraft: NoteCraft'ın resmi Android sürümü. Yerel dosyalar ve kendi kurallarınızla eşitleme için temiz oda yöntemiyle yeniden yapılmış bir OneNote." src="assets/brand/notecraft-social-light.png" width="100%">
  </picture>
</p>

<h1 align="center">NoteCraft for Android</h1>

<p align="center">
  <b><a href="https://github.com/AlienTechSoftware/notecraft">NoteCraft</a>'ın resmi Android sürümü.</b><br>
  Yerel dosyalar ve kendi kurallarınızla eşitleme için temiz oda yöntemiyle yeniden yapılmış bir OneNote, artık telefonlarda ve tabletlerde.
</p>

<p align="center">
  <img alt="Rust engine" src="https://img.shields.io/badge/engine-Rust-b7410e?style=flat-square">
  <img alt="Kotlin and Jetpack Compose UI" src="https://img.shields.io/badge/UI-Kotlin%20%2B%20Compose-7f52ff?style=flat-square">
  <img alt="Licensed MIT or Apache-2.0, at your option" src="https://img.shields.io/badge/licence-MIT%20OR%20Apache--2.0-3b5bdb?style=flat-square">
  <img alt="Status: alpha" src="https://img.shields.io/badge/status-alpha-orange?style=flat-square">
</p>

<p align="center">
  <sub><a href="https://discord.gg/63P7scMPyt">NoteCraft Discord</a> topluluğumuza katılın. NoteCraft bağımsız, üçüncü taraf bir açık kaynak projesidir. Microsoft, ArtCraft, <a href="https://getartcraft.com/">getartcraft.com</a> veya ArtCraft Discord ile bağlantılı değildir; onlar tarafından onaylanmamış ya da desteklenmemiştir.</sub>
</p>

---

> Bu, [README.md](README.md) dosyasının çevirisidir. Farklılık varsa İngilizce sürüm geçerlidir.

## Bu nedir

NoteCraft bir not defteri uygulamasıdır: not defterleri, bölümler, sayfalar, resimler ve ekler cihazınızdaki sıradan klasörler ve dosyalardır. NoteCraft sunucusu veya hesabı yoktur. Eşitlemeyi siz seçersiniz.

Bu depo resmi Android uygulamasıdır. Önce dokunmatik kullanım için, telefonlar kadar tabletler için de tasarlanmıştır: geniş ekranda not defterleri, bölümler ve sayfalar yan yana durur; telefonda her biri sırayla bir ekranı kaplar. Yerel hareketler, büyük dokunma alanları, erişilebilirlik ve Android entegrasyonu önceliklidir. Masaüstü arayüzünün telefona taşınmış hali değildir.

## Diller

Uygulama İngilizce, Arapça, Çince (Basitleştirilmiş), Fransızca, Almanca, İbranice, Hintçe, Japonca, Korece, Farsça, Rusça, İspanyolca, Türkçe ve Urduca konuşur; telefonun dilini veya Android 13'ün uygulama başına dil ayarını izler. Çeviriler makine çevirisidir ve anadili konuşanların incelemesini bekliyor; yardım etmek için [docs/LOCALIZATION.md](docs/LOCALIZATION.md) dosyasına bakın.

## Durum

Alfa. Kotlin uygulaması ve Rust köprüsü CI'da APK olarak derlenir (`.github/workflows/android.yml`); uygulama henüz bir cihazda test edilmedi. Bilinen erken hatalar açık sorunlarda izleniyor.

## Mimari

- **Arayüz:** Kotlin ve Jetpack Compose, `apps/notecraft-android/` içinde.
- **Motor:** Model, depolama, biçimler, arama, mürekkep, OCR, matematik ve diyagramlar için Rust crate'leri `crates/` içindedir. Masaüstü deposu [notecraft](https://github.com/AlienTechSoftware/notecraft) içindeki `1919f68b` commit'inden kopyalandılar; kaynak [NOTICE](NOTICE) dosyasında kayıtlıdır. Derleme sırasında masaüstü deposundan hiçbir şey indirilmez. Android uygulaması masaüstünden ayrışabilir; ikisinin de ihtiyaç duyduğu düzeltmeler elle taşınır.
- **Varlıklar:** Yazı tipleri, demo not defteri ve karşılama not defteri [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets) deposundan gelir, commit ile sabitlenir ve uygulama paketiyle birlikte gelir. Uygulama çevrimdışı çalışır.

Kararlar ve kilometre taşları için [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) dosyasına bakın.

## Derleme

Gereksinimler:

- JDK 21.
- 37.0 platformu ve `29.0.14206865` NDK'sı ile Android SDK.
- `cargo-ndk` (`cargo install cargo-ndk --locked`).
- `rust-toolchain.toml` içinde belirtilen Rust araç zinciri ve Android hedefleri: `rustup target add aarch64-linux-android x86_64-linux-android`.

Varlıkları sabitlenmiş commit'te bir kez klonlayın:

```sh
git clone https://github.com/AlienTechSoftware/notecraft-assets .notecraft-assets
git -C .notecraft-assets checkout 2edf421d624ea6cc01ac81756a3316b40565ac60
```

Böylece derlemenin aradığı yere, deponun kökünde `.notecraft-assets/` içine yerleşirler. Başka bir yerde tutmak için bunun yerine `NOTECRAFT_ASSETS` değişkenini o klasöre ayarlayın.

Ardından deponun kökünden:

```sh
cargo test --workspace --locked        # Rust motoru ve köprü testleri
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

Yerel kütüphaneyi Gradle kendisi derler: `cargoBuild` görevi `cargo ndk` çalıştırır ve `libnotecraft_bridge.so` dosyasını uygulamaya kopyalar. Hiçbir `.so` dosyasını elle kopyalamazsınız. `jniLibs/` klasörü oluşturulur ve Git tarafından yok sayılır.

APK `app/build/outputs/apk/release/` içindedir. `ANDROID_KEYSTORE` olmadan hata ayıklama anahtarıyla imzalanır.

Bazı motor testleri yalnızca masaüstü deposunda bulunan dosyaları (demo not defterleri, OCR modelleri, örnek resimler) okur. Bunlar gerekçesiyle `#[ignore]` olarak işaretlidir ve masaüstü deposunda çalışır.

## Masaüstü ve diğer platformlar

Masaüstü için NoteCraft (Windows, macOS, Linux, FreeBSD) [AlienTechSoftware/notecraft](https://github.com/AlienTechSoftware/notecraft) deposundadır. İki uygulama da aynı not defteri dosyalarını okur ve yazar.

## İlgili depolar

- [notecraft](https://github.com/AlienTechSoftware/notecraft): masaüstü uygulaması ve paylaşılan Rust motoru.
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): paylaşılan statik varlıklar.

## Lisans

Android için NoteCraft, tercihinize göre [MIT](LICENSE-MIT) veya [Apache-2.0](LICENSE-APACHE) ile çift lisanslıdır. [NOTICE](NOTICE) dosyasına bakın.
