# AGENTS.md

Repo root holds two sibling projects with no shared build system:
- `RemotePandroid/` — Android client (Kotlin + Jetpack Compose), Gradle build.
- `RemotePC/` — .NET 9 ASP.NET Core minimal API that runs on the Windows PC being remote-controlled.

Goal: the phone controls the PC — system volume, default audio device, and media keys (play/pause, next, previous).

## Build & run

Android (run from `RemotePandroid/`):
- `.\gradlew.bat assembleDebug` — build the app
- `.\gradlew.bat testDebugUnitTest` — unit tests
- `.\gradlew.bat lintDebug`
- `.\gradlew.bat connectedDebugAndroidTest` — instrumented tests (requires device/emulator)

PC (run from `RemotePC/`):
- `dotnet run` — serves `http://localhost:5295`; https profile is `https://localhost:7208;http://localhost:5295` (ActiveDebugProfile is `https`)
- `dotnet build RemotePC.sln`

## RemotePC (server) notes

- Windows-only by design: AudioSwitcher.CoreAudio for volume/default device, `keybd_event` P/Invoke (`user32.dll`) for media keys.
- Services folder is misspelled `Sercvices/` even though the namespace is `RemotePC.Services`. Don't rename it as a drive-by change.
- `Sercvices/MediaKeyServices.cs` declares `MediaKeyService` in the **global namespace** (no `namespace` block), so the `using RemotePC.Services;` in `Program.cs` isn't what resolves it.
- All endpoints are POST, minimal-API style (`MapPost` extension methods in `Endpoints/`), registered in `Program.cs`:
  - `/audio/volume` body `{ "level": <double 0-100> }`
  - `/audio/device` body `{ "deviceName": "<partial name match>" }`
  - `/media/playpause`, `/media/next`, `/media/previous` — no body
- `RemotePC.http` (the VS `.http` file) references port 5000, but real dev ports are 5295/7208 — it's stale.
- No tests on the server side.

## RemotePandroid (client) notes

- AGP 9.2.1 / Gradle 9.4.1 / Kotlin 2.2.10; single `:app` module. `org.gradle.configuration-cache=true` is enabled.
- compileSdk 36 uses the newer AGP DSL: `version = release(36) { minorApiLevel = 1 }`. Java 11 source/target.
- `local.properties` holds the SDK path and is gitignored; `sdk.dir` is machine-specific.
- Still template scaffolding: `MainActivity` only renders a greeting. There is no networking code, no HTTP client, and **no `INTERNET` permission in the manifest yet** — the client↔server integration is unwritten.

## Repo quirks

- `RemotePC/bin/`, `RemotePC/obj/`, and `.vs/` are committed to git — there is no `RemotePC/.gitignore` and no root `.gitignore`. Don't assume build artifacts are ignored, and don't add new ones without care.
- No CI, no README, no existing instruction files. Only a single "start init" commit so far.
- Code comments and API response messages are in Spanish — match that tone.
