# Lampo Note

A calm note-taking and reading app for Android. Write notes, listen to them read aloud, focus with a timer, and keep everything on your phone.

## Features
- Notes with lists, tags, folders, markdown and a PIN-locked vault
- Reader mode with voice reading and pronunciation rules
- Focus timer and ambient soundscapes
- Offline translator and word suggestions
- Backup and restore as JSON
- Six languages: English, Arabic, German, Japanese, Spanish, French (right-to-left support for Arabic)
- Free with ads. A one-time purchase removes ads.

## Download
Latest debug build: https://github.com/omegathor3-afk/lampo-note/releases/download/latest-apk/lampo-note.apk

## Build
Open in Android Studio, or run `./gradlew assembleDebug`. GitHub Actions builds the APK on every push (`.github/workflows/build-apk.yml`).
Copy `.env.example` to `.env` for optional API keys.

## Code layout
- `app/src/main/java/com/example/ui` screens, dialogs, theme and i18n
- `.../monetization` ads (AdMob) and billing
- `.../data` Room database, models and repository
- `.../reader`, `.../audio`, `.../engine` reading, music and text engines

## Translations
All user-visible text lives in `ui/i18n`. `AppStringsDefinition` lists every string. Each language file must implement all of them, so no screen falls back to English.

## Privacy
See `privacy-policy.html` and `DATA_SAFETY.md`. Notes stay on the device.
