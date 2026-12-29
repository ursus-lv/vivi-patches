# 🧩 ursus-lv Vivi patches

Android app patches for use with Morphe. This is not an official Morphe project, and it is not affiliated with Vivi or AS "Pasažieru vilciens".

## ❓ About

Patches for Vivi Latvija, the Latvian train ticket app. Each patch supports only the Vivi version it lists.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/ursus-lv/vivi-patches

<a href="https://morphe.software/add-source?github=ursus-lv/vivi-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/ursus-lv/vivi-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**3 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Vivi Latvija**](PATCHES.md#vivi-latvija-compvvivi) | 3 | `1.0.127` | [`com.pv.vivi`](https://play.google.com/store/apps/details?id=com.pv.vivi) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

ursus-lv Vivi patches are licensed under the [GNU General Public License v3.0](LICENSE)
