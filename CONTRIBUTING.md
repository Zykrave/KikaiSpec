# Contributing to KikaiSpec

Thank you for contributing to KikaiSpec by ZykRave!

## Guidelines

1. **No Fabricated Data:** Never return fake or hardcoded hardware values. Always use `MetricValue<T>` with an accurate `AvailabilityStatus` and `MetricSource`.
2. **Offline-First Privacy:** `INTERNET` is restricted solely to checking GitHub Releases for app updates. Do not add analytics, trackers, ads, or remote data transmission.
3. **Minimal Permissions:** Avoid requesting broad storage, location, camera, or `QUERY_ALL_PACKAGES` permissions.
4. **Shizuku Safety:** Shizuku integrations must remain optional, read-only, documented, and never run arbitrary shell commands.
5. **Code Style:** Follow Kotlin conventions, keep UI strictly in Jetpack Compose with Material 3 tokens, and maintain clean modular packages.
6. **Testing:** Run `./gradlew :app:testDebugUnitTest` before submitting pull requests.

## Licensing

By contributing to KikaiSpec, you agree that your contributions will be licensed under the GNU General Public License v3.0 (GPL-3.0-or-later).
