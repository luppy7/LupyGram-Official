# LupyGram

Unofficial Telegram client for Naqibb, based on the official
Telegram-Android source (GPL-2.0). Not affiliated with Telegram.
Package: `com.naqibb.lupygram`, app name: **LupyGram**.

## Rebrand

- `APP_PACKAGE=com.naqibb.lupygram` in `gradle.properties`; the debug
  build has no `.beta` applicationId suffix.
- `AppName` / `AppNameBeta` are `LupyGram` (English and Bahasa Melayu).
- `BuildVars`: `CHECK_UPDATES=false`, `SUPPORTS_PASSKEYS=false`,
  `SUPPORTS_FPNV=false` (official app ids only), `SAFETYNET_KEY` and
  `GOOGLE_AUTH_CLIENT_ID` empty. `APP_ID` is a `0` placeholder and
  `APP_HASH` is empty in source; CI injects the real values from secrets.
  Never commit real api_id/api_hash values.
- The `afat` flavor builds `arm64-v8a` only (`bundleAfat` stays fat).

## LupyGram Ghost

Settings live at the top of Privacy settings ("LupyGram Ghost"),
all default **off**, stored in global main settings via
`org.telegram.messenger.lupygram.LupyGhost`:

- **Hide online status** - never sends online, forces offline status.
- **Hide typing and recording** - no typing/recording/upload actions.
- **Hide read receipts** - read-history requests are not sent (incl. secret chats).
- **Hide story views** - no story read/view requests; local seen state still updates.
- **Anti-delete messages** - server delete updates (private/group and channel)
  are recorded locally and the messages are kept on this device.
  Media that was never downloaded cannot be recovered.
- **Save edit history** - previous message text is kept in a local log
  (SharedPreferences `lupyEditLog`, capped) before an edit is applied.
- **Hide sponsored messages** - sponsored messages are not loaded.

Ghost setting strings exist in English (`values/strings.xml`) and
Bahasa Melayu Malaysia (`values-ms/strings.xml`).

Theme: "LupyGram" (neon pink `#FF2E88` on black, based on Night),
registered in `Theme.java` from `assets/lupygram.attheme`.

Real Telegram Premium is server-side and cannot be unlocked by a client
mod; nothing here claims otherwise. Test on a second account before
using the main account.

## Build (GitHub Actions)

Workflow: `.github/workflows/lupygram.yml` (manual dispatch only),
`assembleAfatDebug`, arm64-v8a.

Required repository secrets:

- `APP_ID`, `APP_HASH` - own api_id/api_hash from https://my.telegram.org.
  The workflow fails fast if they are missing, and refuses Telegram's
  official api_id values `4` and `6`.

Optional:

- `GOOGLE_SERVICES_JSON_BASE64` - Firebase config for push notifications
  (package `com.naqibb.lupygram`). Without it a dummy config is generated
  so the build passes, and push notifications will not work.

Signing is an **ephemeral test keystore** generated on the runner per
run (alias `lupygram-test`), overwriting the dummy
`TMessagesProj/config/release.keystore` and the `RELEASE_*` values in
`gradle.properties` on the runner only. Test builds therefore cannot
update each other or a future release build: uninstall the old test
build before installing a new one. A proper release keystore must be
set up before main-account use.

## Upstream sync

Workflow: `.github/workflows/upstream-sync.yml`, weekly on Monday
09:00 Asia/Kuala_Lumpur (01:00 UTC), plus manual dispatch. It merges
`TelegramMessenger/Telegram-Android` `master` into an
`upstream-sync-YYYYMMDD` branch and opens a review PR. It never
auto-merges and never auto-releases. If the merge conflicts, the job
fails with the conflicted file list in the run summary and pushes
nothing; resolve locally and open the PR manually.

## Licence

GPL-2.0, same as upstream. If the APK is distributed, this source
must be published too.
