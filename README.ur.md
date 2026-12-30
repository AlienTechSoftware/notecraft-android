<p align="center">
  <a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.zh.md">中文</a> · <a href="README.ru.md">Русский</a> · <a href="README.ja.md">日本語</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.ar.md">العربية</a> · <a href="README.hi.md">हिन्दी</a> · <a href="README.ko.md">한국어</a> · <a href="README.tr.md">Türkçe</a> · <a href="README.fa.md">فارسی</a> · <a href="README.he.md">עברית</a> · <b>اردو</b>
</p>

<div dir="rtl">

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/brand/notecraft-social-dark.png">
    <img alt="Android کے لیے NoteCraft: NoteCraft کا باضابطہ Android ورژن۔ مقامی فائلوں اور آپ کی اپنی شرائط پر ہم آہنگی کے لیے کلین روم طریقے سے OneNote کی ازسرنو تخلیق۔" src="assets/brand/notecraft-social-light.png" width="100%">
  </picture>
</p>

<h1 align="center">NoteCraft for Android</h1>

<p align="center">
  <b><a href="https://github.com/AlienTechSoftware/notecraft">NoteCraft</a> کا باضابطہ Android ورژن۔</b><br>
  مقامی فائلوں اور آپ کی اپنی شرائط پر ہم آہنگی کے لیے کلین روم طریقے سے OneNote کی ازسرنو تخلیق، اب فونز اور ٹیبلٹس پر۔
</p>

<p align="center">
  <img alt="Rust engine" src="https://img.shields.io/badge/engine-Rust-b7410e?style=flat-square">
  <img alt="Kotlin and Jetpack Compose UI" src="https://img.shields.io/badge/UI-Kotlin%20%2B%20Compose-7f52ff?style=flat-square">
  <img alt="Licensed MIT or Apache-2.0, at your option" src="https://img.shields.io/badge/licence-MIT%20OR%20Apache--2.0-3b5bdb?style=flat-square">
  <img alt="Status: alpha" src="https://img.shields.io/badge/status-alpha-orange?style=flat-square">
</p>

<p align="center">
  <sub><a href="https://discord.gg/63P7scMPyt">NoteCraft Discord</a> پر ہماری کمیونٹی میں شامل ہوں۔ NoteCraft ایک آزاد، تیسرے فریق کا اوپن سورس منصوبہ ہے۔ یہ Microsoft، ArtCraft، <a href="https://getartcraft.com/">getartcraft.com</a> یا ArtCraft Discord سے وابستہ نہیں، اور نہ ہی ان کی تائید یا سرپرستی رکھتا ہے۔</sub>
</p>

---

> یہ [README.md](README.md) کا ترجمہ ہے۔ اگر دونوں میں فرق ہو تو انگریزی ورژن معتبر ہے۔

## یہ کیا ہے

NoteCraft ایک نوٹ بک ایپ ہے: نوٹ بکس، سیکشنز، صفحات، تصاویر اور منسلکات آپ کے آلے پر عام فولڈر اور فائلیں ہیں۔ نہ NoteCraft کا کوئی سرور ہے، نہ اکاؤنٹ۔ ہم آہنگی کا انتخاب آپ کرتے ہیں۔

یہ ریپوزٹری باضابطہ Android ایپ ہے۔ یہ سب سے پہلے ٹچ کے لیے، اور فونز کی طرح ٹیبلٹس کے لیے بھی بنائی گئی ہے: چوڑی اسکرین پر نوٹ بکس، سیکشنز اور صفحات ساتھ ساتھ ہوتے ہیں؛ فون پر ہر ایک باری باری پوری اسکرین لیتا ہے۔ مقامی اشارے، بڑے ٹچ ہدف، رسائی اور Android پلیٹ فارم سے انضمام اولین ترجیح ہیں۔ یہ فون پر ڈیسک ٹاپ کا انٹرفیس نہیں ہے۔

## زبانیں

ایپ انگریزی، عربی، چینی (آسان)، فرانسیسی، جرمن، عبرانی، ہندی، جاپانی، کوریائی، فارسی، روسی، ہسپانوی، ترکی اور اردو بولتی ہے، اور فون کی زبان یا Android 13 کی فی ایپ زبان کی ترتیب پر چلتی ہے۔ ترجمے مشینی ہیں اور اہلِ زبان کے جائزے کے منتظر ہیں؛ مدد کے لیے [docs/LOCALIZATION.md](docs/LOCALIZATION.md) دیکھیں۔

## حالت

الفا۔ Kotlin ایپ اور اس کا Rust پل CI میں APK کے طور پر بنتے ہیں (`.github/workflows/android.yml`)؛ ایپ کو ابھی کسی آلے پر نہیں آزمایا گیا۔ معلوم ابتدائی خرابیاں کھلے مسائل میں درج ہیں۔

## ساخت

- **انٹرفیس:** Kotlin اور Jetpack Compose، `apps/notecraft-android/` میں۔
- **انجن:** ماڈل، ذخیرہ، فارمیٹس، تلاش، روشنائی، OCR، ریاضی اور خاکوں کے Rust کریٹس `crates/` میں ہیں۔ انہیں ڈیسک ٹاپ ریپوزٹری [notecraft](https://github.com/AlienTechSoftware/notecraft) کے کمٹ `1919f68b` سے نقل کیا گیا؛ ان کا ماخذ [NOTICE](NOTICE) میں درج ہے۔ بناتے وقت ڈیسک ٹاپ ریپوزٹری سے کچھ نہیں لیا جاتا۔ Android ایپ ڈیسک ٹاپ سے مختلف ہو سکتی ہے؛ جو اصلاحات دونوں کو درکار ہوں وہ ہاتھ سے منتقل کی جاتی ہیں۔
- **وسائل:** فونٹس، ڈیمو نوٹ بک اور خوش آمدید نوٹ بک [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets) سے آتے ہیں، کمٹ کے ذریعے طے شدہ ہیں اور ایپ پیکج میں شامل ہیں۔ ایپ آف لائن کام کرتی ہے۔

فیصلوں اور سنگ میل کے لیے [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) دیکھیں۔

## تعمیر

ضروریات:

- JDK 21۔
- پلیٹ فارم 37.0 اور NDK `29.0.14206865` کے ساتھ Android SDK۔
- `cargo-ndk` (`cargo install cargo-ndk --locked`)۔
- `rust-toolchain.toml` میں درج Rust ٹول چین، Android اہداف کے ساتھ: `rustup target add aarch64-linux-android x86_64-linux-android`۔

طے شدہ کمٹ پر وسائل ایک بار کلون کریں:

```sh
git clone https://github.com/AlienTechSoftware/notecraft-assets .notecraft-assets
git -C .notecraft-assets checkout 2edf421d624ea6cc01ac81756a3316b40565ac60
```

اس طرح وہ وہاں رکھے جاتے ہیں جہاں تعمیر انہیں ڈھونڈتی ہے، ریپوزٹری کی جڑ میں `.notecraft-assets/` کے اندر۔ انہیں کہیں اور رکھنے کے لیے اس کے بجائے `NOTECRAFT_ASSETS` کو اس فولڈر پر سیٹ کریں۔

پھر ریپوزٹری کی جڑ سے:

```sh
cargo test --workspace --locked        # Rust انجن اور پل کے ٹیسٹ
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

Gradle مقامی لائبریری خود بناتا ہے: اس کا `cargoBuild` کام `cargo ndk` چلاتا ہے اور `libnotecraft_bridge.so` کو ایپ میں نقل کرتا ہے۔ آپ کوئی `.so` ہاتھ سے نقل نہیں کرتے۔ `jniLibs/` فولڈر خود بنتا ہے اور Git اسے نظرانداز کرتا ہے۔

APK `app/build/outputs/apk/release/` میں ہے۔ `ANDROID_KEYSTORE` کے بغیر اس پر ڈیبگ کلید سے دستخط ہوتے ہیں۔

انجن کے کچھ ٹیسٹ ایسی فائلیں پڑھتے ہیں جو صرف ڈیسک ٹاپ ریپوزٹری میں ہیں (ڈیمو نوٹ بکس، OCR ماڈلز، نمونہ تصاویر)۔ ان پر وجہ کے ساتھ `#[ignore]` لگا ہے اور یہ ڈیسک ٹاپ ریپوزٹری میں چلتے ہیں۔

## ڈیسک ٹاپ اور دیگر پلیٹ فارم

ڈیسک ٹاپ کے لیے NoteCraft (Windows، macOS، Linux، FreeBSD) [AlienTechSoftware/notecraft](https://github.com/AlienTechSoftware/notecraft) میں ہے۔ دونوں ایپس ایک ہی نوٹ بک فائلیں پڑھتی اور لکھتی ہیں۔

## متعلقہ ریپوزٹریز

- [notecraft](https://github.com/AlienTechSoftware/notecraft): ڈیسک ٹاپ ایپ اور مشترکہ Rust انجن۔
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): مشترکہ جامد وسائل۔

## لائسنس

Android کے لیے NoteCraft آپ کی پسند کے مطابق [MIT](LICENSE-MIT) یا [Apache-2.0](LICENSE-APACHE) کے تحت دوہرے لائسنس پر ہے۔ [NOTICE](NOTICE) دیکھیں۔

</div>
