<p align="center">
  <a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.zh.md">中文</a> · <a href="README.ru.md">Русский</a> · <a href="README.ja.md">日本語</a> · <b>Français</b> · <a href="README.de.md">Deutsch</a> · <a href="README.ar.md">العربية</a> · <a href="README.hi.md">हिन्दी</a> · <a href="README.ko.md">한국어</a> · <a href="README.tr.md">Türkçe</a> · <a href="README.fa.md">فارسی</a> · <a href="README.he.md">עברית</a> · <a href="README.ur.md">اردو</a>
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/brand/notecraft-social-dark.png">
    <img alt="NoteCraft pour Android : la version Android officielle de NoteCraft. Une recréation de OneNote en salle blanche, pour des fichiers locaux et une synchronisation selon vos règles." src="assets/brand/notecraft-social-light.png" width="100%">
  </picture>
</p>

<h1 align="center">NoteCraft for Android</h1>

<p align="center">
  <b>La version Android officielle de <a href="https://github.com/AlienTechSoftware/notecraft">NoteCraft</a>.</b><br>
  Une recréation de OneNote en salle blanche, pour des fichiers locaux et une synchronisation selon vos règles, désormais sur téléphones et tablettes.
</p>

<p align="center">
  <img alt="Rust engine" src="https://img.shields.io/badge/engine-Rust-b7410e?style=flat-square">
  <img alt="Kotlin and Jetpack Compose UI" src="https://img.shields.io/badge/UI-Kotlin%20%2B%20Compose-7f52ff?style=flat-square">
  <img alt="Licensed MIT or Apache-2.0, at your option" src="https://img.shields.io/badge/licence-MIT%20OR%20Apache--2.0-3b5bdb?style=flat-square">
  <img alt="Status: alpha" src="https://img.shields.io/badge/status-alpha-orange?style=flat-square">
</p>

<p align="center">
  <sub>Rejoignez notre communauté sur le <a href="https://discord.gg/63P7scMPyt">Discord de NoteCraft</a>. NoteCraft est un projet open source indépendant et tiers. Il n'est ni affilié à Microsoft, ArtCraft, <a href="https://getartcraft.com/">getartcraft.com</a> ou au Discord d'ArtCraft, ni approuvé ou parrainé par eux.</sub>
</p>

---

> Ceci est une traduction de [README.md](README.md). En cas de différence, la version anglaise fait foi.

## De quoi s'agit-il

NoteCraft est une application de carnets : les carnets, sections, pages, images et pièces jointes sont des dossiers et fichiers ordinaires sur votre appareil. Il n'y a ni serveur ni compte NoteCraft. La synchronisation, c'est vous qui la choisissez.

Ce dépôt est l'application Android officielle. Elle est conçue d'abord pour le tactile, pour les tablettes comme pour les téléphones : sur un écran large, carnets, sections et pages sont côte à côte ; sur un téléphone, ils occupent un écran chacun à leur tour. Les gestes natifs, les grandes cibles, l'accessibilité et l'intégration à Android passent en premier. Ce n'est pas l'interface de bureau sur un téléphone.

## Langues

L'application parle anglais, arabe, chinois (simplifié), français, allemand, hébreu, hindi, japonais, coréen, persan, russe, espagnol, turc et ourdou, et suit la langue du téléphone ou le réglage de langue par application d'Android 13. Les traductions sont automatiques et attendent la relecture de locuteurs natifs ; voyez [docs/LOCALIZATION.md](docs/LOCALIZATION.md) pour aider.

## État

Alpha. L'application Kotlin et son pont Rust sont compilés en APK par la CI (`.github/workflows/android.yml`) ; l'application n'a pas encore été testée sur un appareil. Les premiers bogues connus sont suivis dans les tickets ouverts.

## Architecture

- **Interface :** Kotlin et Jetpack Compose, dans `apps/notecraft-android/`.
- **Moteur :** les crates Rust du modèle, du stockage, des formats, de la recherche, de l'encre, de l'OCR, des maths et des diagrammes sont dans `crates/`. Ils ont été copiés depuis le dépôt de bureau [notecraft](https://github.com/AlienTechSoftware/notecraft) au commit `1919f68b` ; [NOTICE](NOTICE) en garde l'origine. Rien n'est récupéré du dépôt de bureau à la compilation. L'application Android peut s'écarter de la version de bureau ; les corrections utiles aux deux sont reportées à la main.
- **Ressources :** les polices, le carnet de démonstration et le carnet d'accueil viennent de [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets), figés par commit et livrés dans le paquet de l'application. L'application fonctionne hors ligne.

Voir [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) pour les décisions et les jalons.

## Compiler

Prérequis :

- JDK 21.
- Le SDK Android avec la plateforme 37.0 et le NDK `29.0.14206865`.
- `cargo-ndk` (`cargo install cargo-ndk --locked`).
- La chaîne d'outils Rust indiquée dans `rust-toolchain.toml`, avec les cibles Android : `rustup target add aarch64-linux-android x86_64-linux-android`.

Clonez les ressources une fois, au commit figé :

```sh
git clone https://github.com/AlienTechSoftware/notecraft-assets .notecraft-assets
git -C .notecraft-assets checkout 2edf421d624ea6cc01ac81756a3316b40565ac60
```

Elles se trouvent alors là où la compilation les cherche, à la racine du dépôt dans `.notecraft-assets/`. Pour les garder ailleurs, définissez plutôt `NOTECRAFT_ASSETS` sur ce dossier.

Puis, depuis la racine du dépôt :

```sh
cargo test --workspace --locked        # les tests du moteur et du pont Rust
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

Gradle compile lui-même la bibliothèque native : sa tâche `cargoBuild` lance `cargo ndk` et copie `libnotecraft_bridge.so` dans l'application. Vous ne copiez aucun `.so` à la main. Le dossier `jniLibs/` est généré et ignoré par Git.

L'APK se trouve dans `app/build/outputs/apk/release/`. Sans `ANDROID_KEYSTORE`, il est signé avec la clé de débogage.

Certains tests du moteur lisent des fichiers propres au dépôt de bureau (les carnets de démonstration, les modèles d'OCR, des images d'exemple). Ils sont marqués `#[ignore]` avec leur raison et s'exécutent dans le dépôt de bureau.

## Bureau et autres plateformes

NoteCraft pour le bureau (Windows, macOS, Linux, FreeBSD) se trouve dans [AlienTechSoftware/notecraft](https://github.com/AlienTechSoftware/notecraft). Les deux applications lisent et écrivent les mêmes fichiers de carnet.

## Dépôts liés

- [notecraft](https://github.com/AlienTechSoftware/notecraft): application de bureau et moteur Rust partagé.
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): ressources statiques partagées.

## Licence

NoteCraft pour Android est sous double licence [MIT](LICENSE-MIT) ou [Apache-2.0](LICENSE-APACHE), au choix. Voir [NOTICE](NOTICE).
