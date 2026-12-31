# Security Policy

KikaiSpec is designed as an offline-first, read-only hardware diagnostics application.

## Security Guarantees
- `INTERNET` permission is used only to check GitHub Releases for app updates (no telemetry, analytics, ads, or data uploads).
- No arbitrary shell execution, including when optional Shizuku access is authorized.
- No dynamic code loading.
- Local exports use `FileProvider` restricted strictly to `cacheDir/exports/`.
- No signing keys, passwords, or secrets are stored in this repository.

## Reporting a Vulnerability
If you discover a security or privacy issue, please open a private security advisory on the official GitHub repository instead of posting exploit details publicly.
