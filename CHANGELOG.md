# Changelog

Changes in this fork relative to upstream dumbtv home. Upstream baseline:
[dumbtv home 1.14](https://github.com/humblemuzzu/dumbtv).

## 1.17 — 2026-12-15

**Sync with upstream main (launcher 1.14, 10 commits), keeping the fork's look.**
This is the first release tagged **`fork-v1.17`** (with `launcher-v1.17` on the same commit
for compatibility); it no longer uses the upstream `launcher-v<number>` name.

- **Wake after long idle standby** (upstream 1.14, #251/#255): Guard remembers whether the
  last window it saw was dumbtv home and, if ours is not in front 1 s after screen-on,
  brings it back. Two wake paths that were found to leave Amazon's home showing are covered;
  the fork's fast `moveToFront` path is used first, the cover/alarm as the fallback.
- **Less memory on Fire OS 6 and large app lists** (upstream 1.14, #246): app banners and
  icon-pack art decode at tile size, oversized icons are capped at 256 px, and hidden apps'
  drawables are released.
- **Fire OS 6 cold boot** (#256): `min_futurity=0` is set on Fire OS 6 too, so the Keeper's
  first launch at boot is not held back 5 s.
- **Guard ring log** (#153): the last 40 timestamped lines are available with
  `adb shell dumpsys activity service tv.dumbtv.home/.Guard` after logcat wraps.
- **DNS filter** (#249/#253): falls back when Android 11+ hides or makes Android/data
  unwritable; `dcape-na.amazon.com` is no longer blocked (the Appstore reads the account's
  marketplace from it).
- **Catalog** (#244/#245/#247/#250/#253): AFTMD002, AFTKRT RS8160, and updates to AFTMM,
  AFTHY7ABBA, AFTCIBFBD1.
- **Tests/CI** (out of the APK): script tests run in parallel with fake sleeps skipped,
  `tests/run.py` replaces `unittest discover` in CI, and `test_hygiene.py` enforces it.

The fork's look, scenes, scrim, grouped Options and fast HOME path are unchanged. Build and
all host-side Java tests pass; `python3 tests/run.py` runs 208 tests OK in 6.6 s. Published
as `fork-v1.17` and installed on the AFTKRT (RS8186.3977N) from that release via
`scripts/launcher.sh`: versionCode 18, HOME returns to dumbtv home, the Guard is bound, and
the Guard ring log (`dumpsys activity service tv.dumbtv.home/.Guard`) answers.

APK: 804,167 bytes, versionCode 18.

## 1.16 — 2026-12-07

**Sync with upstream main (launcher 1.13, 32 commits), keeping the fork's look.**

- **Art mode** (upstream 1.13, opt-in): paintings on the whole screen, an optional
  title/artist caption, the volume keys still working, 32-bit colour on a 4K panel, and
  the option to be the TV's screensaver. Off by default; documented under
  [launcher/README.md](launcher/README.md#art-mode).
- **Switch to startup input after** (upstream 1.13): the `idle_input` timeout as an
  Options row under Show on startup, 1 to 30 minutes.
- **HOME guard logging** (upstream 1.13): what the guard knew at each window change and
  screen-on, `adb logcat -s dumbtv`, for a TV that still lands on Amazon's home. Kept
  alongside the fork's handoff codes.
- **DNS filter**: keeps a newer personalDNSfilter the owner installed, and reads
  Android 11's view dump so Fire OS 8 reaches the config editor.
- **Reports**: each TV's settings snapshot and package log now go in their own folder
  under `report/`.
- **YouTube**: SmartTube's launch is checked without `monkey`.
- **Catalog**: five more reports (Hisense AFTCIBFBD1, TCL AFTPF650, Amazon AFTMA08C15,
  AFTSSS on PS7718, AFTMM on NS6711), a BenQ GP520 remote map, and a second AFTSS unit.
- `contribute.sh` names the build's own file when that build is already in the catalog.

The fork's look, scenes, scrim, grouped Options and fast HOME path are unchanged. Tests:
the build passes, every host-side Java test (ArtTest included) and the script suite pass.
Installed on the AFTKRT (RS8186.3977N) both from a local build and through
`scripts/launcher.sh`, which downloaded the published release and checked its SHA-256.

- **Release files.** `install.sh`, `release-check.sh` and the releasing steps now use the
  release asset's real name, `dumbtv-home-<VERSION>.apk`. The old `dumbtv-home.apk` name
  only worked because 1.14 happened to be uploaded under it.

APK: 800,072 bytes, versionCode 17.

## 1.15 — 2026-11-27

**Sync with upstream main (launcher 1.12, 209 commits), keeping the fork's look.**

Merged: everything upstream released after 1.6, as usability and function, with an
aesthetic upstream change kept only where it adds something. The fork's four scenes,
its scrim, its 64 sp clock and larger type, its grouped Options, its soft focus halo
and its fast HOME path stay.

Usability and function taken from upstream:

- **All apps section**, sorted alphabetically below the pinned apps, with Pin/Unpin.
- **Icon packs** (ADW/Nova), picked per app with the icon picker; sharp icons for apps
  without a TV banner.
- **Library banner** of hand-picked titles with deep links, and `scripts/library.sh`.
- **Live TV tile** for a tuner on Fire TV Edition televisions.
- **Show on startup** (`wake_input`) and `idle_input`, so the TV can wake to an input.
- **Home position** (rows at the bottom), **Chip style** (icon buttons).
- **Export settings for adb pull**, for Fire OS 8, where adb cannot read the app folder.
- **Fire OS 6 settings list**, and a clearer message when parental controls block HOME.
- **Six languages**: English, German, Spanish, Italian, French and Portuguese (Brazil).
- **HOME fixes**: 1.7's retained retry (a throttled HOME event is not lost), 1.10's
  standby fix (the launch is a wakeup alarm, so the TV no longer wakes on Amazon's home),
  1.11/1.12's guard rebinding, and upstream's own cover path kept as the fallback under
  the fork's fast `moveToFront` path.
- **Appstore tile** opens the store on Fire OS 7 and 8.
- **Filters.** The DNS filter restarts after Android kills it, keeps the pushed list
  through a config merge, and no longer rebuilds its VPN during boot. `debloat.sh` turns
  back on packages an older dumbtv disabled (Prime Video's `com.amazon.firebat`),
  `verify.sh` warns about them and about Data Saver, and `youtube.sh` handles Fire OS 8.
- **Lists and catalog.** The Android TV list (+42 packages), 19 more packages Fire OS
  must never lose (Amlogic inputs, HbbTV), `com.amazon.diode` protected, and 29 more
  device reports: 65 devices.

Aesthetic changes taken where they add value:

- **Aurora glow and video backgrounds** (upstream's `aurora` and `video`): live
  backgrounds that run only while the home screen is in front. The fork's own night
  scene is now **Aurora scene** and saved as `night`, so the two share no name. An
  existing `background=aurora` keeps showing the night scene and is rewritten to
  `night` once, on the first start.
- **See-through tile fill** (opt-in, solid by default) and the **bigger clock
  placement** of Home position › Bottom.
- **Background dim** now covers scenes, wallpapers, aurora and video alike, and defaults
  to 40 % (it was 0). `dim` is read defensively: a value this build does not list falls
  back to 40 instead of crashing the home screen.
- **Options is grouped**: Picture, Layout, Home screen, Apps, System.

Not taken:

- Upstream's 136 KB figure, its smaller clock and type, and its single flat dim over
  pictures: the fork's look is the reason it exists.
- Nothing else. The default background was kept at Auto, and the dim default (the one default
  that changed, see above) is documented in [launcher/README.md](launcher/README.md).

Tests: the build passes, and the host-side Java tests (ConfigTest with new migration and
dim cases, FocusColorTest, AppSectionsTest, MeterTest, LibraryTest, HomeRetryTest,
OwnWindowTest, GridGeometryTest, IconMatchTest, AuroraPaletteTest) and the script suite
pass. The launcher changes have not yet been run on a TV.

APK: 791,735 bytes, versionCode 16.

## 1.14 — 2026-10-29

**Sync with upstream main, verified on Fire OS 8 (AFTKRT).**

- Merged upstream main beyond 1.2: Afterglow tile style, brand colors,
  memory meter, recent-apps tracking, new device catalog entries (35 valid),
  blocklist updates and launcher fixes.
- Full pass verified on an AFTKRT running Fire OS 8.1.8.2: debloat (34 Amazon
  packages disabled), DNS filter (Amazon telemetry and update hosts blocked,
  YouTube/Prime Video/Appstore reachable), launcher 1.13 bound as HOME;
  `verify.sh` exits 0.
- Fork features retained: four built-in scenes (Daylight, Aurora, Dunes at
  dusk, Moonlit coast), cinematic look, fast Fire OS 8 HOME takeover path.
- README and FORK.md updated to reflect the sync; homepage screenshot replaced
  with a live capture from the test TV.
- APK: 717,696 bytes.

## 1.13 — 2026-10-23

**Review pass: rendering, HOME handoff and Options.**

- Shade now caches its four gradients and uses a separate paint for the flat dim,
  so the dim colour's alpha cannot leak into the next gradient. Removed identical
  conditional branches and the unsupported contrast claim.
- Wallpaper crossfades are replaced by the final drawable when they finish;
  generation checks stop a stale completion from overwriting a newer scene. No
  bitmap is recycled while a drawable can still reference it.
- HOME handoff now uses generation tokens for retries, arrival checks and launch
  callbacks. `moveToFront` is treated as a requested move, not proof of arrival;
  Home must acknowledge, with a bounded alarm fallback.
- Empty stale Home tasks are skipped. If Options is above Home, the task is
  brought forward and Home is started with CLEAR_TOP rather than leaving Options
  on screen.
- Duplicate Amazon-event suppression is reset by a real app event, so a quick
  app-to-HOME return is not swallowed.
- Cover cleanup is cancellable and runs on success, cancellation, failure and
  service destruction; transient task errors are logged.
- Options groups Appearance and Home screen settings separately, fills the
  available width, and has a corrected scene list. Next background now advances
  from Auto's resolved scene, becomes explicit, and does nothing for solid or
  adaptive backgrounds.
- `Config.autoScene(hour)` and scene stepping are host-tested at all documented
  boundaries.

## 1.12 — 2026-10-23

**First-return HOME cold start and the missing cover fixed.**

- Recents can hold two dumbtv Home tasks, including an empty stale one. The fast
  path could move the empty task, forcing a cold Home launch and leaving Amazon
  on screen until it finished. It now skips empty tasks and prefers the task with
  Home on top.
- The cold retry was 3 seconds before falling back; it is now 750 ms, so a cold
  first return does not sit on Amazon while waiting for a task that will not
  appear.
- Home is declared `alwaysRetainTaskState` and no longer clears its task on
  launch, so the first app switch is less likely to lose it.
- 1.11 left a regression where the cover window was never added at all. The cover
  is now created only for the handoff and removed afterwards; it is present when
  needed and absent over apps.
- APK: 709,501 bytes.

## 1.11 — 2026-10-23

**No launcher window over running apps.**

- The full-screen accessibility cover is now created only when the HOME handoff
  begins and removed immediately afterwards. While YouTube or any other app is in
  front, there is no dumbtv overlay window at all. This targets the intermittent
  YouTube fade/flash; the hidden cover layer was the only launcher window that
  existed over playback.
- Removed the `Home.onTrimMemory` hidden-window GPU trim, which manipulated the
  launcher's window manager while another app was playing. It saved about 35 MB
  but is not worth a display-side side effect.
- The 1.10 HOME handoff/cover timing is unchanged.
- No new permission.

## 1.10 — 2026-10-23

**HOME handoff no longer reveals Amazon's home during the fallback.**

- The black cover now stays up for up to 6 seconds, until our Home is resumed,
  instead of dropping after 1.5 seconds and exposing Amazon while the alarm start
  completes.
- A duplicate Amazon window event within 1.5 seconds of a successful task move is
  ignored, so it cannot re-cover the screen after Home has already resumed.
- The cover is removed 800 ms after a successful move and on Home's first frame.
- No new permission: this stays on the accessibility `AppTask` path.
- Fire OS still shows Amazon for a moment before its accessibility event; that
  first frame cannot be removed without system privileges.

## 1.9 — 2026-10-23

**Back to the day-home2 ocean, refined.**

- Restored the open-ocean composition from the original daylight scene instead of
  replacing it.
- Lifted the exposure and reduced the vignette so it no longer reads as dusk.
- Local contrast, a defined sun, a cleaner horizon and fine wave texture give the
  same scene more clarity without changing what it depicts.
- No new land, beach or mountain shapes.
- APK: 709,502 bytes.

## 1.8 — 2026-10-23

**Daylight beach, on the same horizon as the other scenes.**

- Replaced the daylight mountain landscape with a beach whose horizon sits at the
  same level (about 61% down) as the coast and dunes scenes, so it underlines the
  app row instead of running into it.
- Warm sand, a crisp surf edge, broken foam lines, blue sky and cloud. The day-only
  bottom scrim is lighter so the sand stays visible.
- Renamed the scene from Daylight to Daylight beach. The auto hours are unchanged.
- APK: 635,774 bytes.

## 1.7 — 2026-10-23

**Sharper, brighter daylight.**

- Replaced the soft sea/sky daylight scene with a layered mountain landscape:
  crisp 4×-antialiased ridgelines, a defined sun, cloud and open blue sky. The
  old scene's smooth sea read as blurry on a 4K panel.
- Removed a ridge-clipping artefact that drew a flat horizontal line through the
  first ridge.
- Lightened the day-only scrim (left 55%, top 50%, vignette 44%) so the scene no
  longer looks like dusk; text shadows and the darker chips keep the UI legible.
- Renamed the scene from Daylight coast to Daylight. The auto hours are unchanged.
- APK: 611,198 bytes.

## 1.6 — 2026-10-23

**Auto scene hours.**

- Daylight 09:00–17:00.
- Dunes 05:00–09:00 and 17:00–20:00.
- Moonlit coast 20:00–00:00.
- Aurora 00:00–05:00.
- No asset or size change; only the `Auto` clock mapping in `Config.autoScene()`.

## 1.5 — 2026-10-23

**Daylight background, and `Auto` now follows a full day.**

- Added a fourth scene, **Daylight coast**: blue sky, cloud, sun and open sea, no
  stars or moon.
- `Auto` now maps 06:00–17:00 to Daylight coast, 17:00–20:00 to Dunes at dusk and
  the rest to Aurora. Previously 06:00–17:00 used the moonlit coast, so a 4pm
  screen showed a starry night.
- The day scene gets a stronger left/top scrim; the date, row labels and idle
  chips also gained contrast so white type holds over a bright sky.
- APK: 627,582 bytes with four scenes; SHA-256 pinned in `launcher/version.env`.

## 1.4 — 2026-10-23

**Merged upstream 1.2 (95 commits) and kept the fork's look.**

- Upstream launcher 1.2 features: grid layout, built-in HDMI input screen
  (`Input`/`TvView`), adaptive solid/tint backgrounds (`FocusColor`), the new
  `Open inputs with` option, host-side launcher tests, and the cover-based Fire OS
  8 HOME fix.
- The fork's three scenes and visual layer are preserved on top: Aurora, Dunes at
  dusk and Moonlit coast, `Auto`, layered `Shade` scrim, 64 sp clock, larger cards,
  softer focus and the grouped Options screen.
- HOME now tries the existing Home task first with `AppTask.moveToFront` (no extra
  permission), retries briefly on the first press after an install, and falls back
  to upstream's cover/alarm path. Tested on AFTKRT / Fire OS 8.1.8.2: first press
  and repeated/rapid presses all return in about a second.
- APK: 488,247 bytes with the three scenes; SHA-256 pinned in `launcher/version.env`.

## 1.3 — 2026-10-22

**Fire OS 8 HOME takeover fixed (interim; superseded by 1.4's combined path).**

- Android 11 refuses the Guard's alarm-fired activity start from the background
  (`callingUidHasAnyVisibleWindow: false`), which left HOME on Amazon's launcher.
- Guard now moves its existing Home task to the front with `moveTaskToFront`
  instead. It remembers the Home task ID and otherwise selects the task whose
  base activity is `tv.dumbtv.home/.Home`; it never moves an arbitrary task.
- No new permission. The alarm remains only as the cold-start fallback before a
  Home task exists.
- Tested on AFTKRT (Fire TV Stick 4K Max, Fire OS 8.1.8.2 / Android 11): HOME
  returns in about a second, including repeated and rapid presses.
- Updated `docs/GOTCHAS.md`, `catalog/devices/fire-os-8-aftkm.yaml` and
  `launcher/README.md`.
- APK: 480,053 bytes; SHA-256 pinned in `launcher/version.env`.

## 1.2 — 2026-10-22

**Visual refresh.**

- Three original 1920×1080 scenes bundled in the APK: Aurora, Dunes at dusk and
  Moonlit coast. `Auto` follows the time of day; scenes crossfade; `Next
  background` steps through them.
- New layered scrim (left, top, bottom, vignette) replaces the flat dim.
- 64 sp light clock, larger type and cards, 6.7% overscan margins, softer
  multi-cue focus (scale + outline + shadow), redesigned Options screen with
  grouped sections.
- New `Shade` view; wallpapers packed into the APK with `aapt2 -A`.
- APK about 480 KB including the three scenes.

**Artwork pass.**

- Ridgelines are drawn at 4× and box-filtered; mountain profiles are smoothed
  along their length.
- Removed the hard crest/rim lines, which were the visible staircase.
- Lossless PNG source, WebP q95, and a 0.35 px soften for the 1080p→4K upscale.

**Build and install.**

- `build.sh` packs `assets/`; falls back to `jar` when `zip` is unavailable.
- `install.sh` accepts newer adb's `Install command complete` output.
- Docs cover the Fire OS 8 `Android/data` adb block and the built-in scenes.

## 1.1 — upstream baseline

- No fork changes. See the upstream repository.
