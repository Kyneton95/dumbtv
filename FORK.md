# dumbtv home — fork

**Short description for GitHub (About):**

> A fork of dumbtv home: a quieter, cinematic Fire TV launcher with four bundled
> ambient scenes and a working HOME takeover on Fire OS 8. Still offline, ad-free,
> and permission-free on Fire OS 7/8. Apps and HDMI inputs only.

This is a fork of [humblemuzzu/dumbtv](https://github.com/humblemuzzu/dumbtv),
focused on the home screen. This copy lives at
[Kyneton95/dumbtv](https://github.com/Kyneton95/dumbtv). It keeps the upstream purpose — a fast, offline
launcher for apps and HDMI inputs with no ads, tracking, accounts or network
permission — and changes how it looks and how reliably it takes HOME on newer
Fire OS.

## What is different

- **Upstream synced to 1.14.** The launcher carries the full upstream main as of
  13 December 2026, which adds the long-idle standby wake fix, bounded tile art, Fire OS 6
  cold boot and the Guard ring log on top of 1.13. Upstream 1.13 brought Art mode, the
  "Switch to startup input after" row and the HOME guard log; 1.12 brought: grid layout, the built-in HDMI
  input screen, adaptive backgrounds, Afterglow, brand colors, memory meter, recent apps,
  All apps, the library banner, icon packs, the Live TV tile, wake/idle input, Home
  position, Aurora glow and video backgrounds, six languages, and upstream's own HOME and
  standby fixes (1.7 retained retry, 1.10 wakeup alarm, 1.11/1.12 guard rebinding).
- **A new look.** Full-bleed ambient scenes, a layered scrim, a 64 sp light clock,
  larger 16:9 cards, a softer multi-cue focus state, and a redesigned Options
  screen.
- **Four built-in scenes.** Daylight, Dunes at dusk, Moonlit coast and Aurora
  scene are packed into the APK (1920×1080 WebP). `Auto` follows the clock:
  daylight 09:00–17:00, dunes 05:00–09:00 and 17:00–20:00, moonlit coast
  20:00–00:00, aurora scene 00:00–05:00. `Next background` steps through them. No
  download, no storage permission. Upstream's own `background=aurora` glow keeps
  its key, so the fork's night scene is saved as `night`; an old
  `background=aurora` is read as the night scene once and rewritten.
- **Fast Fire OS 8 HOME path.** On top of upstream's cover-based fix, Guard moves
  the existing Home task to the front first (`AppTask.moveToFront`, targeting the
  task whose base activity is `Home`) and keeps the cover/alarm path as fallback.
  The cover now stays until our Home is resumed, and duplicate Amazon window
  events are debounced, so the stock page is not revealed while the fallback
  starts. The cover window exists only during the handoff and is removed
  immediately afterwards, so no full-screen overlay exists over YouTube. The
  fast path skips empty stale Home tasks in recents and prefers the task with
  Home on top. If Options is above Home, it moves the task forward and starts
  Home with CLEAR_TOP so the user never lands back in Options. The cold retry is
  bounded at 750 ms and the alarm path remains the fallback. No new permission.
  Fire OS still shows Amazon for a moment before it emits the accessibility
  event; that first frame cannot be removed without system privileges.
- **Cleaner artwork.** Supersampled, smoothed ridgelines and lossless source
  encoding remove the stair-stepping visible on a 4K panel.
- **Small build/install fixes.** Bundled assets are packed by `build.sh`; the
  build tolerates a missing `zip`; `install.sh` understands newer adb output.

## Screenshot

![dumbtv home](docs/screenshots/homepage.png)

This is the only fork screenshot kept in the repository: the public front page,
with the app row and no server addresses, account details, IPs or setup tokens.
The wallpaper art itself lives in `launcher/assets/wallpapers/` as app assets, not
as documentation photos.

## What stays the same

- No `INTERNET` permission. The launcher cannot phone home.
- No ads, recommendations, accounts, analytics or update checks.
- On Fire OS 7/8 it requests no permissions; on Fire OS 6 the same legacy
  usage/access/boot permissions as upstream.
- No `/system` writes, no root, no factory reset.
- MIT-licensed code and original artwork generated for this fork.

## Install

The 1.17 release is published from this fork, and `install.sh` downloads it from
this repository, verifies the pinned SHA-256, installs it and takes over HOME. It is
signed with the same key as 1.13, 1.14 and 1.16, so `adb install -r` updates in place and keeps
`home.conf`.

```sh
git clone https://github.com/Kyneton95/dumbtv.git && cd dumbtv   # or: git pull
adb connect <tv-ip>:5555        # press Allow on the TV
./launcher/install.sh
```

To build from source instead, use `./launcher/install.sh --build`. Build
requirements: JDK 17 and an Android SDK with `platforms;android-28` and
build-tools. No Gradle.

## Fire TV Stick 4K Max (2nd gen, AFTKRT)

Upstream lists the AFTKRT as **tested**: by 1.12 the
[AFTKRT catalog entry](https://github.com/humblemuzzu/dumbtv/blob/main/catalog/devices/fireos-amazon-aftkrt.yaml)
has six units, five of them full passes including two with dumbtv home. The original
"partial" status came from a unit whose owner deliberately did not run `launcher.sh` or
`dnsfilter.sh` (DNS filtering was handled network-wide by Pi-hole); it never meant the
launcher had failed there.

The upstream sync brings those AFTKRT findings into the fork: the
[entry](catalog/devices/fireos-amazon-aftkrt.yaml) now records six units, including the
sixth (RS8185.3898N), where the filter needed `always_on_vpn_app` removed to come up after
a reboot. That finding belongs to a unit whose DNSFILTER setting was on; this fork's
`dumbtv.conf` keeps `DNSFILTER=0`, so `dnsfilter.sh` does not touch it.

On this fork the **launcher side is tested on an AFTKRT running Fire OS
8.1.8.2**:

- dumbtv home installs, binds as the HOME app and opens;
- the first HOME press after an install, repeated presses and rapid presses all
  return to dumbtv in about a second;
- rows and grid, all four scenes, the Options screen and app-row changes were
  exercised.

The full pass — debloat, DNS filter, launcher — was also run and `verify.sh`
exited 0 on this device: Amazon telemetry and update hosts are blocked, YouTube,
Prime Video and the Appstore remain reachable, and 34 Amazon packages are
disabled with 13 privacy settings applied.

## Tested on

- Amazon AFTKRT (Fire TV Stick 4K Max), Fire OS 8.1.8.2 (Android 11, SDK 30):
  look, scenes, HOME takeover, rapid HOME presses, full debloat + DNS filter pass
  with `verify.sh` exiting 0.
- The upstream project's Fire OS 6/7 paths are unchanged.
- The 1.17 build (upstream 1.14 merged) builds cleanly, passes the host-side Java tests and
  the 208 script tests, and is published as `fork-v1.17`. It was installed on the AFTKRT
  (RS8186.3977N) from that release: HOME returns to dumbtv home and the Guard is bound; see
  [CHANGELOG.md](CHANGELOG.md#117--2026-12-15).

## Upstream, license and versioning

- Upstream: [humblemuzzu/dumbtv](https://github.com/humblemuzzu/dumbtv)
- Not affiliated with or endorsed by upstream.
- License: MIT (see [LICENSE](LICENSE)); the four scenes are original artwork
  generated for this fork.
- Version: 1.17, carrying upstream dumbtv main at launcher 1.14. See `launcher/version.env`;
  changes are in [CHANGELOG.md](CHANGELOG.md).
