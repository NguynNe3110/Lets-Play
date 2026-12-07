# Let’s Play

Native Android app for planning outings, shared expenses, and photo memories. This is the Kotlin/Compose migration target for the Flutter app, forked from [Kotlin-multi-module](https://github.com/NguynNe3110/Kotlin-multi-module).

[Tiếng Việt](README.vi.md) · [Migration requirements](docs/requirements/2026-12-07-flutter-to-kotlin-migration.md) · [Product documents](docs/README.md) · [Contributing](CONTRIBUTING.md)

## Current status

LetsPlay includes a main tab shell and domain rules for outing plans and shared expenses. It also includes the upstream Todo/Users examples and [REST practice flows for auth and products](docs/architecture.md#composition-chuyên-trách-di-app-vẫn-có-bindings-cấp-ứng-dụng). The LetsPlay backend integration is tracked in the [migration requirements](docs/requirements/2026-12-07-flutter-to-kotlin-migration.md).

## Project configuration

- Gradle project: `LetsPlay`; app label: **Let’s Play** in English and Vietnamese.
- App namespace and Kotlin package prefix: `com.uzuu.letplay`.
- Resources namespace: `com.uzuu.letplay.resources`.
- Source and test folders: `com/uzuu/letplay`; infrastructure classes such as `BaseViewModel` remain reusable.

| Variant | Application ID |
| --- | --- |
| `devDebug` | `com.uzuu.letplay.dev.debug` |
| `devRelease` | `com.uzuu.letplay.dev` |
| `prodDebug` | `com.uzuu.letplay.debug` |
| `prodRelease` | `com.uzuu.letplay` |

Use `devDebug` for local development. Before distributing an update over an existing app, verify application IDs, signing, versioning and data migration against the actual source release.

## Getting started

Use **JDK 21** for Gradle; Java/Kotlin bytecode targets 17. Install Android SDK **34**, Build Tools **35.0.0**; devices need API **24** or later. The project uses Gradle **8.14.3**, AGP **8.8.2**, Kotlin **2.0.21**. See the [version catalog](gradle/libs.versions.toml).

```bash
git clone https://github.com/NguynNe3110/Lets-Play.git
cd Lets-Play
```

Open the root in Android Studio, select Gradle JDK 21, and sync. Machine-specific paths stay in local configuration. Select run configuration `app` and build variant `devDebug`.

```powershell
.\gradlew.bat verifyModuleBoundaries :app:assembleDevDebug
```

On macOS/Linux use `./gradlew`. APK: `app/build/outputs/apk/dev/debug/app-dev-debug.apk`.

## Architecture

Six modules organize the app: `app` (Compose, navigation, session and runtime config), `composition` (Hilt bindings for network, repositories and use cases), `domain` (business contracts and use cases), `data` (API, DTOs and repositories), `shared` (errors, results and coroutine utilities), and `resources` (theme, colors and strings).

`app → composition/domain/shared/resources`; `composition → data/domain/shared`; `data → domain/shared`; `domain → shared`. See the [architecture and DI guide](docs/architecture.md) for ownership and source boundary rules.

## API and release configuration

Supply `DEV_API_BASE_URL` / `PROD_API_BASE_URL` via Gradle properties or environment variables. Their current fallback is JSONPlaceholder for the inherited Users sample. Changing a URL alone does not implement the LetsPlay API contract.

The existing production release check rejects the demo endpoint unless explicitly authorized for a demo build. Real releases require product backend integration and release/signing setup. Renaming packages does not register a Firebase project or configure production credentials.

## Verification

```powershell
.\gradlew.bat qualityCheck
```

See [testing](docs/testing.md) for individual gates, reports and validation limits. CI runs formatting, Detekt, source architecture/module boundaries, unit tests, Android lint, both debug APK builds and convention plugin checks as seven independent jobs. Run `.\gradlew.bat spotlessApply` to apply Kotlin/Gradle formatting before checking.

## License and origin

Keep the inherited [MIT license notice](LICENSE) with reused code. Architecture notes and diagrams inherited from Kotlin-multi-module describe starter infrastructure. Flutter requirements, React Native evidence snapshots and HTML prototypes are migration references; start at [docs/README.md](docs/README.md).
