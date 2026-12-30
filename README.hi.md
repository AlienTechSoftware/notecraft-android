<p align="center">
  <a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.zh.md">中文</a> · <a href="README.ru.md">Русский</a> · <a href="README.ja.md">日本語</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.ar.md">العربية</a> · <b>हिन्दी</b> · <a href="README.ko.md">한국어</a> · <a href="README.tr.md">Türkçe</a> · <a href="README.fa.md">فارسی</a> · <a href="README.he.md">עברית</a> · <a href="README.ur.md">اردو</a>
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/brand/notecraft-social-dark.png">
    <img alt="Android के लिए NoteCraft: NoteCraft का आधिकारिक Android संस्करण। स्थानीय फ़ाइलों और आपकी शर्तों पर सिंक के लिए क्लीन-रूम तरीके से बनाया गया OneNote का नया रूप।" src="assets/brand/notecraft-social-light.png" width="100%">
  </picture>
</p>

<h1 align="center">NoteCraft for Android</h1>

<p align="center">
  <b><a href="https://github.com/AlienTechSoftware/notecraft">NoteCraft</a> का आधिकारिक Android संस्करण।</b><br>
  स्थानीय फ़ाइलों और आपकी शर्तों पर सिंक के लिए क्लीन-रूम तरीके से बनाया गया OneNote का नया रूप, अब फ़ोन और टैबलेट पर।
</p>

<p align="center">
  <img alt="Rust engine" src="https://img.shields.io/badge/engine-Rust-b7410e?style=flat-square">
  <img alt="Kotlin and Jetpack Compose UI" src="https://img.shields.io/badge/UI-Kotlin%20%2B%20Compose-7f52ff?style=flat-square">
  <img alt="Licensed MIT or Apache-2.0, at your option" src="https://img.shields.io/badge/licence-MIT%20OR%20Apache--2.0-3b5bdb?style=flat-square">
  <img alt="Status: alpha" src="https://img.shields.io/badge/status-alpha-orange?style=flat-square">
</p>

<p align="center">
  <sub><a href="https://discord.gg/63P7scMPyt">NoteCraft Discord</a> पर हमारे समुदाय से जुड़ें। NoteCraft एक स्वतंत्र, तृतीय-पक्ष ओपन सोर्स परियोजना है। यह Microsoft, ArtCraft, <a href="https://getartcraft.com/">getartcraft.com</a> या ArtCraft Discord से संबद्ध नहीं है, न ही उनके द्वारा समर्थित या प्रायोजित है।</sub>
</p>

---

> यह [README.md](README.md) का अनुवाद है। दोनों में अंतर हो तो अंग्रेज़ी संस्करण मान्य है।

## यह क्या है

NoteCraft एक नोटबुक ऐप है: नोटबुक, खंड, पृष्ठ, चित्र और अटैचमेंट आपके डिवाइस पर सामान्य फ़ोल्डर और फ़ाइलें हैं। न कोई NoteCraft सर्वर है, न खाता। सिंक कैसे करना है, यह आप चुनते हैं।

यह रिपॉज़िटरी आधिकारिक Android ऐप है। इसे सबसे पहले टच के लिए बनाया गया है, और फ़ोन जितना ही टैबलेट के लिए भी: चौड़ी स्क्रीन पर नोटबुक, खंड और पृष्ठ साथ-साथ दिखते हैं; फ़ोन पर हर एक बारी-बारी से पूरी स्क्रीन लेता है। मूल जेस्चर, बड़े टच लक्ष्य, सुलभता और Android प्लेटफ़ॉर्म के साथ जुड़ाव पहले आते हैं। यह फ़ोन पर डेस्कटॉप इंटरफ़ेस नहीं है।

## भाषाएँ

ऐप अंग्रेज़ी, अरबी, चीनी (सरलीकृत), फ़्रेंच, जर्मन, हिब्रू, हिन्दी, जापानी, कोरियाई, फ़ारसी, रूसी, स्पेनिश, तुर्की और उर्दू बोलता है, और फ़ोन की भाषा या Android 13 की ऐप-विशेष भाषा सेटिंग का पालन करता है। अनुवाद मशीन से बने हैं और मूल भाषियों की समीक्षा की प्रतीक्षा में हैं; मदद के लिए [docs/LOCALIZATION.md](docs/LOCALIZATION.md) देखें।

## स्थिति

अल्फ़ा। Kotlin ऐप और उसका Rust ब्रिज CI में APK के रूप में बनते हैं (`.github/workflows/android.yml`); ऐप का अभी किसी डिवाइस पर परीक्षण नहीं हुआ है। ज्ञात शुरुआती बग खुले इश्यू में दर्ज हैं।

## संरचना

- **इंटरफ़ेस:** Kotlin और Jetpack Compose, `apps/notecraft-android/` में।
- **इंजन:** मॉडल, स्टोरेज, फ़ॉर्मेट, खोज, इंक, OCR, गणित और आरेखों के Rust क्रेट `crates/` में हैं। इन्हें डेस्कटॉप रिपॉज़िटरी [notecraft](https://github.com/AlienTechSoftware/notecraft) के कमिट `1919f68b` से कॉपी किया गया था; इनका स्रोत [NOTICE](NOTICE) में दर्ज है। बिल्ड के समय डेस्कटॉप रिपॉज़िटरी से कुछ नहीं लिया जाता। Android ऐप डेस्कटॉप से अलग हो सकता है; दोनों को चाहिए ऐसे सुधार हाथ से पोर्ट किए जाते हैं।
- **एसेट:** फ़ॉन्ट, डेमो नोटबुक और स्वागत नोटबुक [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets) से आते हैं, कमिट से तय किए जाते हैं और ऐप पैकेज के साथ आते हैं। ऐप ऑफ़लाइन काम करता है।

निर्णयों और पड़ावों के लिए [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) देखें।

## बिल्ड

आवश्यकताएँ:

- JDK 21।
- प्लेटफ़ॉर्म 37.0 और NDK `29.0.14206865` के साथ Android SDK।
- `cargo-ndk` (`cargo install cargo-ndk --locked`)।
- `rust-toolchain.toml` में बताई गई Rust टूलचेन, Android लक्ष्यों के साथ: `rustup target add aarch64-linux-android x86_64-linux-android`।

तय किए गए कमिट पर एसेट एक बार क्लोन करें:

```sh
git clone https://github.com/AlienTechSoftware/notecraft-assets .notecraft-assets
git -C .notecraft-assets checkout 2edf421d624ea6cc01ac81756a3316b40565ac60
```

इससे वे वहीं रखे जाते हैं जहाँ बिल्ड उन्हें खोजता है, रिपॉज़िटरी की जड़ में `.notecraft-assets/` के भीतर। उन्हें कहीं और रखने के लिए, इसके बजाय `NOTECRAFT_ASSETS` को उस फ़ोल्डर पर सेट करें।

फिर रिपॉज़िटरी की जड़ से:

```sh
cargo test --workspace --locked        # Rust इंजन और ब्रिज के परीक्षण
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

Gradle नेटिव लाइब्रेरी ख़ुद बनाता है: इसका `cargoBuild` कार्य `cargo ndk` चलाता है और `libnotecraft_bridge.so` को ऐप में कॉपी करता है। आपको कोई `.so` हाथ से कॉपी नहीं करनी पड़ती। `jniLibs/` फ़ोल्डर अपने आप बनता है और Git उसे अनदेखा करता है।

APK `app/build/outputs/apk/release/` में है। `ANDROID_KEYSTORE` के बिना इस पर डीबग कुंजी से हस्ताक्षर होते हैं।

कुछ इंजन परीक्षण ऐसी फ़ाइलें पढ़ते हैं जो सिर्फ़ डेस्कटॉप रिपॉज़िटरी में हैं (डेमो नोटबुक, OCR मॉडल, नमूना चित्र)। उन पर कारण सहित `#[ignore]` लगा है और वे डेस्कटॉप रिपॉज़िटरी में चलते हैं।

## डेस्कटॉप और अन्य प्लेटफ़ॉर्म

डेस्कटॉप के लिए NoteCraft (Windows, macOS, Linux, FreeBSD) [AlienTechSoftware/notecraft](https://github.com/AlienTechSoftware/notecraft) में है। दोनों ऐप एक जैसी नोटबुक फ़ाइलें पढ़ते और लिखते हैं।

## संबंधित रिपॉज़िटरी

- [notecraft](https://github.com/AlienTechSoftware/notecraft): डेस्कटॉप ऐप और साझा Rust इंजन।
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): साझा स्थिर एसेट।

## लाइसेंस

Android के लिए NoteCraft आपकी पसंद के अनुसार [MIT](LICENSE-MIT) या [Apache-2.0](LICENSE-APACHE) के अंतर्गत दोहरे लाइसेंस पर है। [NOTICE](NOTICE) देखें।
