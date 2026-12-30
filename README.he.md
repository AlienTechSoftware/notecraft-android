<p align="center">
  <a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.zh.md">中文</a> · <a href="README.ru.md">Русский</a> · <a href="README.ja.md">日本語</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.ar.md">العربية</a> · <a href="README.hi.md">हिन्दी</a> · <a href="README.ko.md">한국어</a> · <a href="README.tr.md">Türkçe</a> · <a href="README.fa.md">فارسی</a> · <b>עברית</b> · <a href="README.ur.md">اردو</a>
</p>

<div dir="rtl">

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/brand/notecraft-social-dark.png">
    <img alt="NoteCraft ל־Android: גרסת ה־Android הרשמית של NoteCraft. שחזור של OneNote בשיטת חדר נקי, לקבצים מקומיים ולסנכרון בתנאים שלך." src="assets/brand/notecraft-social-light.png" width="100%">
  </picture>
</p>

<h1 align="center">NoteCraft for Android</h1>

<p align="center">
  <b>גרסת ה־Android הרשמית של <a href="https://github.com/AlienTechSoftware/notecraft">NoteCraft</a>.</b><br>
  שחזור של OneNote בשיטת חדר נקי, לקבצים מקומיים ולסנכרון בתנאים שלך, עכשיו בטלפונים ובטאבלטים.
</p>

<p align="center">
  <img alt="Rust engine" src="https://img.shields.io/badge/engine-Rust-b7410e?style=flat-square">
  <img alt="Kotlin and Jetpack Compose UI" src="https://img.shields.io/badge/UI-Kotlin%20%2B%20Compose-7f52ff?style=flat-square">
  <img alt="Licensed MIT or Apache-2.0, at your option" src="https://img.shields.io/badge/licence-MIT%20OR%20Apache--2.0-3b5bdb?style=flat-square">
  <img alt="Status: alpha" src="https://img.shields.io/badge/status-alpha-orange?style=flat-square">
</p>

<p align="center">
  <sub>הצטרפו לקהילה שלנו ב־<a href="https://discord.gg/63P7scMPyt">Discord של NoteCraft</a>. NoteCraft הוא פרויקט קוד פתוח עצמאי של צד שלישי. הוא אינו קשור ל־Microsoft, ל־ArtCraft, ל־<a href="https://getartcraft.com/">getartcraft.com</a> או ל־Discord של ArtCraft, ואינו נתמך או ממומן על ידם.</sub>
</p>

---

> זהו תרגום של [README.md](README.md). אם יש הבדל ביניהם, הגרסה האנגלית קובעת.

## מה זה

NoteCraft היא אפליקציית מחברות: מחברות, מקטעים, דפים, תמונות וקבצים מצורפים הם תיקיות וקבצים רגילים במכשיר שלך. אין שרת של NoteCraft ואין חשבון. את הסנכרון אתה בוחר.

המאגר הזה הוא אפליקציית ה־Android הרשמית. היא מתוכננת קודם כול למגע, לטאבלטים כמו לטלפונים: במסך רחב המחברות, המקטעים והדפים עומדים זה לצד זה; בטלפון כל אחד מהם תופס מסך בתורו. מחוות מקוריות, מטרות מגע גדולות, נגישות ושילוב בפלטפורמת Android קודמים לכול. זה לא ממשק המחשב על טלפון.

## שפות

האפליקציה מדברת אנגלית, ערבית, סינית (מפושטת), צרפתית, גרמנית, עברית, הינדית, יפנית, קוריאנית, פרסית, רוסית, ספרדית, טורקית ואורדו, ופועלת לפי שפת הטלפון או לפי הגדרת השפה לאפליקציה ב־Android 13. התרגומים הם תרגומי מכונה ומחכים לבדיקה של דוברי השפה; כדי לעזור, ראו [docs/LOCALIZATION.md](docs/LOCALIZATION.md).

## מצב

גרסת אלפא. אפליקציית ה־Kotlin והגשר שלה ב־Rust נבנים כקובצי APK ב־CI (`.github/workflows/android.yml`); האפליקציה עוד לא נבדקה במכשיר. באגים מוקדמים ידועים מתועדים בבעיות הפתוחות.

## ארכיטקטורה

- **ממשק:** Kotlin ו־Jetpack Compose, ב־`apps/notecraft-android/`.
- **מנוע:** חבילות ה־Rust של המודל, האחסון, הפורמטים, החיפוש, הדיו, ה־OCR, המתמטיקה והתרשימים נמצאות ב־`crates/`. הן הועתקו ממאגר המחשב [notecraft](https://github.com/AlienTechSoftware/notecraft) בקומיט `1919f68b`; המקור מתועד ב־[NOTICE](NOTICE). שום דבר לא נמשך ממאגר המחשב בזמן הבנייה. אפליקציית ה־Android רשאית להתפצל מגרסת המחשב; תיקונים ששתיהן צריכות מועברים ידנית.
- **נכסים:** הגופנים, מחברת ההדגמה ומחברת הברכה מגיעים מ־[notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets), נעוצים לפי קומיט ונכללים בחבילת האפליקציה. האפליקציה עובדת ללא חיבור.

ההחלטות ואבני הדרך מתוארות ב־[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## בנייה

דרישות:

- JDK 21.
- Android SDK עם פלטפורמה 37.0 ו־NDK `29.0.14206865`.
- `cargo-ndk` (`cargo install cargo-ndk --locked`).
- שרשרת הכלים של Rust שמוגדרת ב־`rust-toolchain.toml`, עם יעדי Android: `rustup target add aarch64-linux-android x86_64-linux-android`.

שכפלו את הנכסים פעם אחת, בקומיט הנעוץ:

```sh
git clone https://github.com/AlienTechSoftware/notecraft-assets .notecraft-assets
git -C .notecraft-assets checkout 2edf421d624ea6cc01ac81756a3316b40565ac60
```

כך הם נמצאים במקום שבו הבנייה מחפשת אותם, בשורש המאגר תחת `.notecraft-assets/`. כדי לשמור אותם במקום אחר, הגדירו במקום זאת את `NOTECRAFT_ASSETS` לתיקייה הזו.

ואז, משורש המאגר:

```sh
cargo test --workspace --locked        # הבדיקות של מנוע ה־Rust והגשר
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

Gradle בונה בעצמו את הספרייה המקורית: המשימה `cargoBuild` שלו מריצה את `cargo ndk` ומעתיקה את `libnotecraft_bridge.so` לאפליקציה. אין להעתיק שום `.so` ידנית. התיקייה `jniLibs/` נוצרת אוטומטית ו־Git מתעלם ממנה.

קובץ ה־APK נמצא ב־`app/build/outputs/apk/release/`. בלי `ANDROID_KEYSTORE` הוא נחתם במפתח הניפוי.

חלק מבדיקות המנוע קוראות קבצים שקיימים רק במאגר המחשב (מחברות ההדגמה, מודלי ה־OCR, תמונות לדוגמה). הן מסומנות ב־`#[ignore]` עם הסיבה, ורצות במאגר המחשב.

## מחשב ופלטפורמות אחרות

NoteCraft למחשב (Windows, macOS, Linux, FreeBSD) נמצא ב־[AlienTechSoftware/notecraft](https://github.com/AlienTechSoftware/notecraft). שתי האפליקציות קוראות וכותבות את אותם קובצי מחברת.

## מאגרים קשורים

- [notecraft](https://github.com/AlienTechSoftware/notecraft): אפליקציית המחשב ומנוע ה־Rust המשותף.
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): נכסים סטטיים משותפים.

## רישיון

NoteCraft ל־Android ברישיון כפול, [MIT](LICENSE-MIT) או [Apache-2.0](LICENSE-APACHE), לבחירתך. ראו [NOTICE](NOTICE).

</div>
