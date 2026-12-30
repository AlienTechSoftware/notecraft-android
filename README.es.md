<p align="center">
  <a href="README.md">English</a> · <b>Español</b> · <a href="README.zh.md">中文</a> · <a href="README.ru.md">Русский</a> · <a href="README.ja.md">日本語</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.ar.md">العربية</a> · <a href="README.hi.md">हिन्दी</a> · <a href="README.ko.md">한국어</a> · <a href="README.tr.md">Türkçe</a> · <a href="README.fa.md">فارسی</a> · <a href="README.he.md">עברית</a> · <a href="README.ur.md">اردو</a>
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/brand/notecraft-social-dark.png">
    <img alt="NoteCraft para Android: la versión oficial de NoteCraft para Android. Una recreación de OneNote en sala limpia para archivos locales y sincronización a tu manera." src="assets/brand/notecraft-social-light.png" width="100%">
  </picture>
</p>

<h1 align="center">NoteCraft for Android</h1>

<p align="center">
  <b>La versión oficial de <a href="https://github.com/AlienTechSoftware/notecraft">NoteCraft</a> para Android.</b><br>
  Una recreación de OneNote en sala limpia para archivos locales y sincronización a tu manera, ahora en teléfonos y tabletas.
</p>

<p align="center">
  <img alt="Rust engine" src="https://img.shields.io/badge/engine-Rust-b7410e?style=flat-square">
  <img alt="Kotlin and Jetpack Compose UI" src="https://img.shields.io/badge/UI-Kotlin%20%2B%20Compose-7f52ff?style=flat-square">
  <img alt="Licensed MIT or Apache-2.0, at your option" src="https://img.shields.io/badge/licence-MIT%20OR%20Apache--2.0-3b5bdb?style=flat-square">
  <img alt="Status: alpha" src="https://img.shields.io/badge/status-alpha-orange?style=flat-square">
</p>

<p align="center">
  <sub>Únete a nuestra comunidad en el <a href="https://discord.gg/63P7scMPyt">Discord de NoteCraft</a>. NoteCraft es un proyecto independiente de código abierto de terceros. No está afiliado a Microsoft, ArtCraft, <a href="https://getartcraft.com/">getartcraft.com</a> ni al Discord de ArtCraft, ni está respaldado ni patrocinado por ellos.</sub>
</p>

---

> Esta es una traducción de [README.md](README.md). Si no coinciden, la versión en inglés es la vigente.

## Qué es

NoteCraft es una aplicación de cuadernos: los cuadernos, secciones, páginas, imágenes y adjuntos son carpetas y archivos normales en tu dispositivo. No hay servidor ni cuenta de NoteCraft. La sincronización la eliges tú.

Este repositorio es la aplicación oficial para Android. Está pensada primero para el tacto, y para tabletas tanto como para teléfonos: en una pantalla ancha, los cuadernos, secciones y páginas están uno junto a otro; en un teléfono ocupan una pantalla cada vez. Los gestos nativos, los controles grandes, la accesibilidad y la integración con Android van primero. No es la interfaz de escritorio en un teléfono.

## Idiomas

La aplicación está en inglés, árabe, chino (simplificado), francés, alemán, hebreo, hindi, japonés, coreano, persa, ruso, español, turco y urdu, y sigue el idioma del teléfono o el ajuste de idioma por aplicación de Android 13. Las traducciones son automáticas y esperan la revisión de hablantes nativos; consulta [docs/LOCALIZATION.md](docs/LOCALIZATION.md) para ayudar.

## Estado

Alfa. La aplicación Kotlin y su puente en Rust se compilan como APK en la CI (`.github/workflows/android.yml`); la aplicación aún no se ha probado en un dispositivo. Los errores tempranos conocidos están en las incidencias abiertas.

## Arquitectura

- **Interfaz:** Kotlin y Jetpack Compose, en `apps/notecraft-android/`.
- **Motor:** los crates de Rust para el modelo, el almacenamiento, los formatos, la búsqueda, la tinta, el OCR, las matemáticas y los diagramas están en `crates/`. Se copiaron del repositorio de escritorio [notecraft](https://github.com/AlienTechSoftware/notecraft) en el commit `1919f68b`; [NOTICE](NOTICE) registra el origen. No se descarga nada del repositorio de escritorio al compilar. La aplicación de Android puede divergir del escritorio; las correcciones que necesitan ambos se trasladan a mano.
- **Recursos:** las fuentes, el cuaderno de demostración y el cuaderno de bienvenida vienen de [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets), fijados por commit e incluidos en el paquete de la aplicación. La aplicación funciona sin conexión.

Consulta [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) para ver las decisiones y los hitos.

## Compilar

Requisitos:

- JDK 21.
- El SDK de Android con la plataforma 37.0 y el NDK `29.0.14206865`.
- `cargo-ndk` (`cargo install cargo-ndk --locked`).
- La cadena de herramientas de Rust indicada en `rust-toolchain.toml`, con los destinos de Android: `rustup target add aarch64-linux-android x86_64-linux-android`.

Clona los recursos una vez, en el commit fijado:

```sh
git clone https://github.com/AlienTechSoftware/notecraft-assets .notecraft-assets
git -C .notecraft-assets checkout 2edf421d624ea6cc01ac81756a3316b40565ac60
```

Así quedan donde la compilación los busca, en la raíz del repositorio dentro de `.notecraft-assets/`. Para tenerlos en otro sitio, define `NOTECRAFT_ASSETS` con esa carpeta.

Después, desde la raíz del repositorio:

```sh
cargo test --workspace --locked        # las pruebas del motor y del puente en Rust
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

Gradle compila la biblioteca nativa por sí mismo: su tarea `cargoBuild` ejecuta `cargo ndk` y copia `libnotecraft_bridge.so` en la aplicación. No copias ningún `.so` a mano. La carpeta `jniLibs/` se genera y Git la ignora.

El APK está en `app/build/outputs/apk/release/`. Sin `ANDROID_KEYSTORE` se firma con la clave de depuración.

Algunas pruebas del motor leen archivos que solo están en el repositorio de escritorio (los cuadernos de demostración, los modelos de OCR, imágenes de ejemplo). Están marcadas con `#[ignore]` y su motivo, y se ejecutan en el repositorio de escritorio.

## Escritorio y otras plataformas

NoteCraft para escritorio (Windows, macOS, Linux, FreeBSD) está en [AlienTechSoftware/notecraft](https://github.com/AlienTechSoftware/notecraft). Ambas aplicaciones leen y escriben los mismos archivos de cuaderno.

## Repositorios relacionados

- [notecraft](https://github.com/AlienTechSoftware/notecraft): aplicación de escritorio y motor de Rust compartido.
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): recursos estáticos compartidos.

## Licencia

NoteCraft para Android tiene doble licencia, [MIT](LICENSE-MIT) o [Apache-2.0](LICENSE-APACHE), a tu elección. Consulta [NOTICE](NOTICE).
