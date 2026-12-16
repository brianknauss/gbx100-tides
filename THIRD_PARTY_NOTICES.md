# Third-party notices

## GShockAPI

- Location: `third_party/gshockapi/` (vendored via git subtree; the build uses only `api/` as `:gshockapi`)
- Upstream: https://github.com/izivkov/GShockAPI
- Pinned commit: `f0a2f2b006c78613fabcfc62404774c5cbbf8c53` (2026-12-12)
- Local changes: upstream `app/`, `docs/`, `.github/`, `.idea/`, Gradle wrapper, release scripts and `build_log.txt` removed; Dokka and ktlint plugins stripped from `api/build.gradle.kts`. Re-accept these deletions after any `git subtree pull`.
- License: MIT, Copyright (c) 2023 Ivo Zivkov. Full text: `third_party/gshockapi/LICENSE`
