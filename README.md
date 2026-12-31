# PekSubs

Private Android app for keeping track of subscriptions and regular payments.

It is at its very start: the app opens and shows its name. The build, the design
and the checks are ready, the first real screen comes next.

| | |
|---|---|
| **Language** | Kotlin |
| **UI** | Jetpack Compose, Material 3 |
| **DI** | Hilt (KSP) |
| **Build** | Gradle, Java 17, minSdk 26, targetSdk 36 |

## Getting started

The code that all Pek apps share is in its own repository,
[pek-platform](https://github.com/AxmedStark/pek-platform). This one links to a
commit of it, in the folder `pek-platform`. Load it after cloning, and again
whenever a pull changed the link:

```bash
git submodule update --init
```

```bash
./gradlew assembleDevDebug
```

No keys and no Firebase config are needed so far.

## Common commands

```bash
./gradlew assembleDevDebug          # build for development
./gradlew test                      # all unit tests
./gradlew lintDevDebug              # lint
./gradlew detekt                    # Kotlin code checks, rules in pek-platform/config/detekt.yml
./gradlew :app:recordRoborazziDevDebug  # save new pictures of the screens
./gradlew spotlessApply             # format the code, rules in .editorconfig
./gradlew :koverHtmlReportCoverage  # test coverage, opens from build/reports/kover/htmlCoverage
./gradlew assembleProdRelease       # minified release build
```

To change shared code, open a pull request in
[pek-platform](https://github.com/AxmedStark/pek-platform#change-something), then
move the link here. Dependabot suggests that once a week.

## Changes

Every change is a pull request to `main`. It raises the version in
`version.properties` and adds an entry to [CHANGELOG.md](CHANGELOG.md).
[`pr.yml`](.github/workflows/pr.yml) checks the code format, runs detekt, lint and
all tests, and builds the debug and the release app.

## License

All rights reserved. The code is public so that you can read it, but it is not open
source: please don't copy, change, publish or reuse it. See [LICENSE](LICENSE).
