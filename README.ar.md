<p align="center">
  <a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.zh.md">中文</a> · <a href="README.ru.md">Русский</a> · <a href="README.ja.md">日本語</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <b>العربية</b> · <a href="README.hi.md">हिन्दी</a> · <a href="README.ko.md">한국어</a> · <a href="README.tr.md">Türkçe</a> · <a href="README.fa.md">فارسی</a> · <a href="README.he.md">עברית</a> · <a href="README.ur.md">اردو</a>
</p>

<div dir="rtl">

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/brand/notecraft-social-dark.png">
    <img alt="NoteCraft لنظام Android: إصدار Android الرسمي من NoteCraft. إعادة إنشاء لـ OneNote بأسلوب الغرفة النظيفة، للملفات المحلية والمزامنة بشروطك." src="assets/brand/notecraft-social-light.png" width="100%">
  </picture>
</p>

<h1 align="center">NoteCraft for Android</h1>

<p align="center">
  <b>إصدار Android الرسمي من <a href="https://github.com/AlienTechSoftware/notecraft">NoteCraft</a>.</b><br>
  إعادة إنشاء لـ OneNote بأسلوب الغرفة النظيفة، للملفات المحلية والمزامنة بشروطك، والآن على الهواتف والأجهزة اللوحية.
</p>

<p align="center">
  <img alt="Rust engine" src="https://img.shields.io/badge/engine-Rust-b7410e?style=flat-square">
  <img alt="Kotlin and Jetpack Compose UI" src="https://img.shields.io/badge/UI-Kotlin%20%2B%20Compose-7f52ff?style=flat-square">
  <img alt="Licensed MIT or Apache-2.0, at your option" src="https://img.shields.io/badge/licence-MIT%20OR%20Apache--2.0-3b5bdb?style=flat-square">
  <img alt="Status: alpha" src="https://img.shields.io/badge/status-alpha-orange?style=flat-square">
</p>

<p align="center">
  <sub>انضم إلى مجتمعنا على <a href="https://discord.gg/63P7scMPyt">Discord الخاص بـ NoteCraft</a>. NoteCraft مشروع مستقل مفتوح المصدر من طرف ثالث. وهو غير تابع لـ Microsoft أو ArtCraft أو <a href="https://getartcraft.com/">getartcraft.com</a> أو Discord الخاص بـ ArtCraft، ولا تؤيده أو ترعاه أي منها.</sub>
</p>

---

> هذه ترجمة لملف [README.md](README.md). إذا اختلفا، فالنسخة الإنجليزية هي المعتمدة.

## ما هذا

NoteCraft تطبيق دفاتر: الدفاتر والأقسام والصفحات والصور والمرفقات مجلدات وملفات عادية على جهازك. لا يوجد خادم لـ NoteCraft ولا حساب. أما المزامنة فالخيار فيها لك.

هذا المستودع هو تطبيق Android الرسمي. صُمم أولًا للمس، وللأجهزة اللوحية كما للهواتف: على الشاشة العريضة تظهر الدفاتر والأقسام والصفحات جنبًا إلى جنب، وعلى الهاتف تأخذ كل منها شاشة في كل مرة. الأولوية للإيماءات الأصلية والأهداف الكبيرة وإمكانية الوصول والتكامل مع Android. وليس هو واجهة سطح المكتب على هاتف.

## اللغات

يتحدث التطبيق الإنجليزية والعربية والصينية (المبسطة) والفرنسية والألمانية والعبرية والهندية واليابانية والكورية والفارسية والروسية والإسبانية والتركية والأردية، ويتبع لغة الهاتف أو إعداد لغة التطبيق في Android 13. الترجمات آلية وتنتظر مراجعة متحدثين أصليين؛ راجع [docs/LOCALIZATION.md](docs/LOCALIZATION.md) للمساعدة.

## الحالة

إصدار أولي (ألفا). يُبنى تطبيق Kotlin وجسره بلغة Rust كملفات APK في CI (`.github/workflows/android.yml`)؛ ولم يُختبر التطبيق على جهاز بعد. الأخطاء المبكرة المعروفة مسجلة في المشكلات المفتوحة.

## البنية

- **الواجهة:** Kotlin وJetpack Compose، في `apps/notecraft-android/`.
- **المحرك:** حزم Rust الخاصة بالنموذج والتخزين والتنسيقات والبحث والحبر والتعرف الضوئي على الحروف والرياضيات والمخططات موجودة في `crates/`. نُسخت من مستودع سطح المكتب [notecraft](https://github.com/AlienTechSoftware/notecraft) عند الإيداع `1919f68b`، ويسجل [NOTICE](NOTICE) مصدرها. لا يُجلب شيء من مستودع سطح المكتب أثناء البناء. قد يختلف تطبيق Android عن سطح المكتب، والإصلاحات التي يحتاجها الاثنان تُنقل يدويًا.
- **الموارد:** الخطوط ودفتر العرض ودفتر الترحيب تأتي من [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets)، مثبتة عند إيداع محدد ومضمنة في حزمة التطبيق. يعمل التطبيق دون اتصال.

راجع [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) للاطلاع على القرارات والمراحل.

## البناء

المتطلبات:

- JDK 21.
- Android SDK مع المنصة 37.0 وNDK `29.0.14206865`.
- `cargo-ndk` (`cargo install cargo-ndk --locked`).
- سلسلة أدوات Rust المحددة في `rust-toolchain.toml`، مع أهداف Android: `rustup target add aarch64-linux-android x86_64-linux-android`.

استنسخ الموارد مرة واحدة عند الإيداع المثبت:

```sh
git clone https://github.com/AlienTechSoftware/notecraft-assets .notecraft-assets
git -C .notecraft-assets checkout 2edf421d624ea6cc01ac81756a3316b40565ac60
```

بهذا تصبح حيث يبحث عنها البناء، في جذر المستودع داخل `.notecraft-assets/`. لحفظها في مكان آخر، اضبط `NOTECRAFT_ASSETS` على ذلك المجلد بدلًا من ذلك.

ثم من جذر المستودع:

```sh
cargo test --workspace --locked        # اختبارات محرك Rust والجسر
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

يبني Gradle المكتبة الأصلية بنفسه: تشغّل مهمته `cargoBuild` الأمر `cargo ndk` وتنسخ `libnotecraft_bridge.so` إلى التطبيق. لا تنسخ أي ملف `.so` يدويًا. المجلد `jniLibs/` مُولَّد ويتجاهله Git.

ملف APK موجود في `app/build/outputs/apk/release/`. بدون `ANDROID_KEYSTORE` يُوقَّع بمفتاح التصحيح.

بعض اختبارات المحرك تقرأ ملفات موجودة في مستودع سطح المكتب فقط (دفاتر العرض ونماذج التعرف الضوئي وصور العينات). وهي معلَّمة بـ `#[ignore]` مع السبب، وتُشغَّل في مستودع سطح المكتب.

## سطح المكتب والمنصات الأخرى

NoteCraft لسطح المكتب (Windows وmacOS وLinux وFreeBSD) موجود في [AlienTechSoftware/notecraft](https://github.com/AlienTechSoftware/notecraft). يقرأ التطبيقان ملفات الدفاتر نفسها ويكتبانها.

## مستودعات ذات صلة

- [notecraft](https://github.com/AlienTechSoftware/notecraft): تطبيق سطح المكتب ومحرك Rust المشترك.
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): الموارد الثابتة المشتركة.

## الترخيص

NoteCraft لنظام Android مرخص ترخيصًا مزدوجًا بموجب [MIT](LICENSE-MIT) أو [Apache-2.0](LICENSE-APACHE)، حسب اختيارك. راجع [NOTICE](NOTICE).

</div>
