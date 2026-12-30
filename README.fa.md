<p align="center">
  <a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.zh.md">中文</a> · <a href="README.ru.md">Русский</a> · <a href="README.ja.md">日本語</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.ar.md">العربية</a> · <a href="README.hi.md">हिन्दी</a> · <a href="README.ko.md">한국어</a> · <a href="README.tr.md">Türkçe</a> · <b>فارسی</b> · <a href="README.he.md">עברית</a> · <a href="README.ur.md">اردو</a>
</p>

<div dir="rtl">

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/brand/notecraft-social-dark.png">
    <img alt="NoteCraft برای Android: نسخه رسمی Android از NoteCraft. بازسازی OneNote به روش اتاق تمیز، برای پرونده‌های محلی و همگام‌سازی به شیوه خودتان." src="assets/brand/notecraft-social-light.png" width="100%">
  </picture>
</p>

<h1 align="center">NoteCraft for Android</h1>

<p align="center">
  <b>نسخه رسمی Android از <a href="https://github.com/AlienTechSoftware/notecraft">NoteCraft</a>.</b><br>
  بازسازی OneNote به روش اتاق تمیز، برای پرونده‌های محلی و همگام‌سازی به شیوه خودتان، اکنون روی گوشی و تبلت.
</p>

<p align="center">
  <img alt="Rust engine" src="https://img.shields.io/badge/engine-Rust-b7410e?style=flat-square">
  <img alt="Kotlin and Jetpack Compose UI" src="https://img.shields.io/badge/UI-Kotlin%20%2B%20Compose-7f52ff?style=flat-square">
  <img alt="Licensed MIT or Apache-2.0, at your option" src="https://img.shields.io/badge/licence-MIT%20OR%20Apache--2.0-3b5bdb?style=flat-square">
  <img alt="Status: alpha" src="https://img.shields.io/badge/status-alpha-orange?style=flat-square">
</p>

<p align="center">
  <sub>به جامعه ما در <a href="https://discord.gg/63P7scMPyt">Discord نوت‌کرفت</a> بپیوندید. NoteCraft یک پروژه متن‌باز مستقل و شخص ثالث است. با Microsoft، ArtCraft، <a href="https://getartcraft.com/">getartcraft.com</a> یا Discord آرت‌کرفت وابستگی ندارد و از سوی آن‌ها تأیید یا حمایت نشده است.</sub>
</p>

---

> این ترجمه‌ای از [README.md](README.md) است. اگر با هم فرق داشتند، نسخه انگلیسی معتبر است.

## این چیست

NoteCraft یک برنامه دفترچه است: دفترچه‌ها، بخش‌ها، صفحه‌ها، تصویرها و پیوست‌ها پوشه‌ها و پرونده‌های معمولی روی دستگاه شما هستند. هیچ سرور یا حسابی برای NoteCraft وجود ندارد. همگام‌سازی با انتخاب شماست.

این مخزن برنامه رسمی Android است. نخست برای لمس طراحی شده، و برای تبلت همان‌قدر که برای گوشی: در صفحه پهن، دفترچه‌ها، بخش‌ها و صفحه‌ها کنار هم قرار می‌گیرند؛ در گوشی هر کدام به نوبت یک صفحه را می‌گیرند. حرکات بومی، اهداف لمسی بزرگ، دسترس‌پذیری و یکپارچگی با Android در اولویت‌اند. این رابط رایانه روی گوشی نیست.

## زبان‌ها

برنامه به انگلیسی، عربی، چینی (ساده‌شده)، فرانسوی، آلمانی، عبری، هندی، ژاپنی، کره‌ای، فارسی، روسی، اسپانیایی، ترکی و اردو صحبت می‌کند و از زبان گوشی یا تنظیم زبان هر برنامه در Android 13 پیروی می‌کند. ترجمه‌ها ماشینی‌اند و منتظر بازبینی گویشوران بومی هستند؛ برای کمک، [docs/LOCALIZATION.md](docs/LOCALIZATION.md) را ببینید.

## وضعیت

آلفا. برنامه Kotlin و پل Rust آن در CI به صورت APK ساخته می‌شوند (`.github/workflows/android.yml`)؛ برنامه هنوز روی دستگاه آزموده نشده است. اشکال‌های اولیه شناخته‌شده در مسائل باز پیگیری می‌شوند.

## معماری

- **رابط کاربری:** Kotlin و Jetpack Compose، در `apps/notecraft-android/`.
- **موتور:** بسته‌های Rust برای مدل، ذخیره‌سازی، قالب‌ها، جستجو، جوهر، OCR، ریاضی و نمودارها در `crates/` قرار دارند. آن‌ها از مخزن رایانه [notecraft](https://github.com/AlienTechSoftware/notecraft) در کامیت `1919f68b` کپی شده‌اند و [NOTICE](NOTICE) منشأ آن‌ها را ثبت می‌کند. هنگام ساخت چیزی از مخزن رایانه دریافت نمی‌شود. برنامه Android ممکن است از نسخه رایانه جدا شود؛ اصلاحاتی که هر دو لازم دارند دستی منتقل می‌شوند.
- **منابع:** قلم‌ها، دفترچه نمایشی و دفترچه خوش‌آمدگویی از [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets) می‌آیند، با کامیت ثابت شده‌اند و در بسته برنامه گنجانده می‌شوند. برنامه بدون اینترنت کار می‌کند.

تصمیم‌ها و مراحل را در [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) ببینید.

## ساخت

پیش‌نیازها:

- JDK 21.
- Android SDK با پلتفرم 37.0 و NDK `29.0.14206865`.
- `cargo-ndk` (`cargo install cargo-ndk --locked`).
- زنجیره ابزار Rust که در `rust-toolchain.toml` مشخص شده، با هدف‌های Android: `rustup target add aarch64-linux-android x86_64-linux-android`.

منابع را یک بار در کامیت ثابت‌شده کلون کنید:

```sh
git clone https://github.com/AlienTechSoftware/notecraft-assets .notecraft-assets
git -C .notecraft-assets checkout 2edf421d624ea6cc01ac81756a3316b40565ac60
```

به این ترتیب آن‌ها جایی قرار می‌گیرند که ساخت به دنبالشان می‌گردد، در ریشه مخزن داخل `.notecraft-assets/`. برای نگه‌داشتن آن‌ها در جای دیگر، به جای آن `NOTECRAFT_ASSETS` را روی آن پوشه تنظیم کنید.

سپس از ریشه مخزن:

```sh
cargo test --workspace --locked        # آزمون‌های موتور Rust و پل
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

Gradle خودش کتابخانه بومی را می‌سازد: وظیفه `cargoBuild` آن `cargo ndk` را اجرا می‌کند و `libnotecraft_bridge.so` را در برنامه کپی می‌کند. هیچ `.so` را دستی کپی نمی‌کنید. پوشه `jniLibs/` تولید می‌شود و Git آن را نادیده می‌گیرد.

APK در `app/build/outputs/apk/release/` است. بدون `ANDROID_KEYSTORE` با کلید اشکال‌زدایی امضا می‌شود.

برخی آزمون‌های موتور پرونده‌هایی را می‌خوانند که فقط در مخزن رایانه هستند (دفترچه‌های نمایشی، مدل‌های OCR، تصویرهای نمونه). آن‌ها با ذکر دلیل با `#[ignore]` علامت خورده‌اند و در مخزن رایانه اجرا می‌شوند.

## رایانه و سکوهای دیگر

NoteCraft برای رایانه (Windows، macOS، Linux، FreeBSD) در [AlienTechSoftware/notecraft](https://github.com/AlienTechSoftware/notecraft) است. هر دو برنامه همان پرونده‌های دفترچه را می‌خوانند و می‌نویسند.

## مخزن‌های مرتبط

- [notecraft](https://github.com/AlienTechSoftware/notecraft): برنامه رایانه و موتور Rust مشترک.
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): منابع ایستای مشترک.

## مجوز

NoteCraft برای Android به انتخاب شما تحت مجوز دوگانه [MIT](LICENSE-MIT) یا [Apache-2.0](LICENSE-APACHE) است. [NOTICE](NOTICE) را ببینید.

</div>
