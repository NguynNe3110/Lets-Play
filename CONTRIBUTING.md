# Contributing

Contributions to LetsPlay should follow the [migration requirements](docs/requirements/2026-12-07-flutter-to-kotlin-migration.md) and confirmed product rules.
Keep changes focused and distinguish implemented Kotlin behavior from Flutter/React Native reference documents.

## Before starting

Read the [README](README.md) and [architecture guide](docs/architecture.md). Check existing
[issues](https://github.com/NguynNe3110/Lets-Play/issues) before opening a new one.
For a larger change, describe the problem and proposed scope in an issue first.

## Development setup

Fork the repository, clone your fork, and create a branch from `main`.
Use JDK 21 and Android SDK 34 as described in [getting started](README.md#getting-started).

```bash
git switch -c fix/describe-the-change
./gradlew verifyModuleBoundaries :app:assembleDevDebug
```

On Windows, replace `./gradlew` with `.\gradlew.bat`.

## Architecture expectations

- Keep the six modules: app, composition, domain, data, shared and resources.
- Put domain models, business rules, and repository contracts in `domain`.
- Put implementations and technical data mapping in `data`.
- Keep Android presentation, navigation, runtime configuration and app-owned session bindings in `app`.
- Put Hilt network/repository/use-case providers and qualifiers in `composition`; it must not depend on app.
- App production and test sources must not import data implementations or network SDKs. Production UI must not import composition or app/di.
- Preserve cancellation. Do not map `CancellationException` into an application failure.
- Make operation replay explicit. A failed network request does not automatically make a write safe to retry.
- Preserve the repository's observable source-of-truth contract when adding persistence or network writes.
- Add abstractions when LetsPlay features need them; preserve existing infrastructure contracts.

## Validation

Run the checks relevant to your change. For application or architecture changes, use:

```bash
./gradlew spotlessApply
./gradlew qualityCheck
```

Add a regression test for a behavior fix when it protects a meaningful failure case.
Include device testing results when changing interactions that need a real Android environment.
Existing lint warnings are documented in [testing](docs/testing.md); avoid introducing unrelated warnings.
Quality tooling lives in `build-logic/`; keep its six-module dependency policy aligned with the source architecture checks. Formatting adoption covers Kotlin and Gradle sources, including tests and build logic. Do not add a baseline or disable a gate to hide a violation.

## Documentation and diagrams

Keep [README.md](README.md) and [README.vi.md](README.vi.md) consistent when changing documented behavior.
Use relative links for repository files. Describe capabilities that exist in the code.

Keep the dependency diagram in [architecture](docs/architecture.md) aligned with settings.gradle.kts,
module Gradle files and the rules in build-logic. Historical reports are not the current architecture contract.

## Pull requests

Use a title that describes the resulting behavior. In the description, explain the problem, the change,
and the validation performed. Link a related issue when there is one.

Keep unrelated refactors out of a bug fix. Update documentation when public contracts or setup steps change.
Include screenshots for visual UI changes and note any validation that was not performed.

## License

Contributions are provided under the repository's [MIT License](LICENSE).
Retain required notices when incorporating third-party material and identify its source.
