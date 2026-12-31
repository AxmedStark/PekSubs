# Changelog

All notable changes to PekSubs will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.1.3] - 2026-12-31
### Added
- **Saved Payments:** Payments can be saved on the phone, in the app's own closed folder. Nothing on the screen uses it yet. A test makes sure that an update of the app keeps what was saved before.

## [0.1.2] - 2026-12-31
### Added
- **Payment Dates:** The app can say when a payment comes next: every few days, weeks, months or years, or only once. A payment of the 31st comes on the last day of short months and then on the 31st again, and one of 29 February comes back in the next leap year.

## [0.1.1] - 2026-12-31
### Added
- **Money:** The app can count money without losing a cent, in 153 currencies. It knows that the yen has no cents and the Kuwaiti dinar has three digits, reads amounts typed with a dot or a comma, and never adds two different currencies.

## [0.1.0] - 2026-12-31
### Added
- **First App:** PekSubs can be built and opened. It shows its name and has the duck with a "PekSubs" sign as its icon, but nothing to track yet.
- **Shared Code:** The build, the design and the test tools come from `pek-platform`, the same as in the other Pek apps.
- **Checks:** Every pull request is checked on GitHub: code format, detekt, lint, all tests with their coverage, the debug and the release build. Dependabot suggests updates once a week.
