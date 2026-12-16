# REQUIREMENTS.md — GBX-100 Tide & Watch Companion

**Project:** Open-source Android app replacing the CASIO WATCHES app for a Casio G-Shock G-LIDE GBX-100 (module 3482)
**Distribution:** GitHub (public) → CI-built releases → Obtainium on GrapheneOS
**Status:** v0.3 — auto time sync enabled at v1; travel zone-switching clarified; watch-display gaps documented

---

## 1. Purpose

Replace the official Casio app for one user's GBX-100 with a self-built, privacy-respecting Android app that:

1. **Manages the watch's timekeeping**: sets watch time, date, and home time zone from the phone — automatically on connection, including when the user travels across zones.
2. **Sets the watch's tide location and uploads tide data over BLE**, with a better location-selection UX than the official app.
3. Mirrors **every piece of tide/moon/daylight data the watch displays** with a transparent, authoritative source (NOAA, free and keyless).
4. Once synced, the official Casio app is fully uninstallable for this user.

**Explicitly out of product scope (not deferred — excluded):** notification relay, activity history, phone finder, reminders, and the watch's separate World Time viewing-mode city list (if present on module 3482 — see §2). The watch's home time zone, including travel zone-switching, **is** in scope.

## 2. Goals and non-goals

**Goals**
- Set watch time, date, and home time zone from the phone — **automatic on every connection to the watch** (app launch or any sync with the watch in range), plus a manual "Set watch time" action. Tide sync remains manual/user-initiated in v1.
- Easy home-zone switching while traveling: phone zone changes detected and pushed to the watch at next connection.
- Select any US tide station (search/list in v1; map picker later) and sync it to the GBX-100.
- All watch-displayed tide/moon/sun data computed from NOAA sources or standard astronomical algorithms — verifiable against official publications.
- Obtainium-compatible releases: stable application ID, versioned signed APKs from GitHub Releases via GitHub Actions.

**Non-goals**
- Notification relay, activity history, phone finder, reminders (excluded permanently — the user does not use them; the watch handles what remains natively).
- World Time viewing-mode management (configuring the watch's secondary foreign-city time mode). Home-time zone setting and travel are **not** part of this exclusion.
- Wave/wind surf-conditions **display on the watch**: the GBX-100's documented display set (§3.1) contains no wave or wind elements, so there is nothing to sync. (If M2 payload captures reveal otherwise, revisit.)
- Wave/wind surf-conditions **dashboard in the phone app**: optional later phase (§4.4).
- International tide coverage (WorldTides provider may be added later behind the same interface).
- Publishing to Google Play.

## 3. Watch data model

### 3.1 Tide/Moon screen — every displayed element and its source

The GBX-100 Tide/Moon screen displays the following elements (per module 3482 documentation). The app must be able to produce or provide each one.

| # | Watch display element | Data needed | Source | Notes |
|---|---|---|---|---|
| 1 | Port name | Station name string | CO-OPS Metadata API (`/mdapi/prod/stations/{id}`) | Sent in BLE payload; watch has a name-length limit — abbreviate if needed |
| 2 | Sunrise time | Local sunrise for station lat/lon | Computed locally (NOAA solar position algorithm) | Must be station-local time incl. DST |
| 3 | Sunset time | Local sunset | Same as sunrise | |
| 4 | Moon graph & moon age | Moon age (days), phase icon | Computed locally (standard lunar age algorithm, e.g. Meeus approximation) | Deterministic; no network needed |
| 5 | Tide graph (12 h) | Height samples spanning ±6 h around now | CO-OPS `predictions` at 6-min or hourly interval (harmonic stations only) | Subordinate stations give only hilo → app must interpolate or restrict selection |
| 6 | High/low tide times & levels | Next several hilo events | CO-OPS `predictions`, `interval=hilo` | `t`, `v` (height vs MLLW), `type` (H/L) |
| 7 | Tide cycle (L/M/S — spring/half/neap) | Derived from moon age relative to new/full moon | Computed locally from moon age | Spring = near syzygy; neap = near quadrature |
| 8 | Tide graph (24 h) | Height samples over 24 h | Same as element 5 | |
| 9 | Sunshine hours | Sunset − sunrise | Derived from elements 2 & 3 | |
| 10 | Tide level / cycle indicator | Current height + cycle class | Derived from 5 + 7 | |
| 11 | Day (date at port) | Station-local date | Derived from lat/lon timezone + TZ database | CO-OPS station metadata includes timezone offset |

**No wave or wind elements are displayed by the watch**, so no wave/wind data is synced to it.

### 3.2 Watch timekeeping — settable properties

| # | Property | Source on phone | Notes |
|---|---|---|---|
| 12 | Watch time (HH:MM:SS) | Android system clock (auto time) or user-entered value | One BLE write; verify against watch display |
| 13 | Watch date | Android system date or user-entered value | Includes day-of-week derivation |
| 14 | Home time zone / DST flag | Phone timezone or user-selected zone | Watch displays a city code/offset — map IANA zone → watch zone format per GShockAPI reference; switching zones while traveling must be a one-tap or automatic action |

**Watch-side constraints (fixed by firmware):**
- One active tide port at a time; plus up to 3 user-set custom points editable on the watch itself (lat/lon + one high-time reference). Custom points show cycle info only, no measured levels — the app will always use a real station instead.
- BLE payload layouts are undocumented officially; the app uses the community-reverse-engineered protocol (GShockAPI classes) as its reference implementation for both tide transfer and time setting.

### 3.3 Known gaps vs. the watch's capabilities (documented, accepted)

| Gap | Description | Disposition |
|---|---|---|
| Custom tide points | Watch supports up to 3 user-defined points editable on-watch (cycle info only). App cannot create, edit, or view them; they diverge from the app's active station. | Accepted for v1; app always uses a real CO-OPS station. Revisit if custom-point protocol is reverse-engineered. |
| Subordinate stations | Watch could show cycle info for subordinate (hilo-only) locations; app steers users to harmonic stations. | Accepted; station picker flags type and orders harmonic first (FR-1). |
| Port name truncation | App must abbreviate to the watch's unknown length limit; preview may differ from watch display. | Resolve at M2 (open question 2). |
| Moon phase precision | App computes continuous moon age; watch shows a fixed icon set — preview can be more precise than the display. | Cosmetic; icon mapping pinned at M2. |
| Graph resolution | App preview uses 6-minute NOAA samples; watch graph resolution is payload-defined and may be coarser. | Cosmetic; confirmed at M2. |
| Units/datum | App must match the watch's units (ft vs m) and datum (MLLW) in its preview, or identical data will look different. | Add unit-matching to FR-3 preview; watch unit setting confirmed at M1. |

## 4. Data sources

### 4.1 Primary: NOAA CO-OPS (free, keyless, public domain)
- **Data Retrieval API** — `api.tidesandcurrents.noaa.gov/api/prod/datagetter`
  - `product=predictions`, `interval=hilo` → high/low events: `{"predictions":[{"t":"...","v":"...","type":"H|L"}]}` (up to 10 years)
  - `product=predictions`, `interval=h|6` → continuous heights for the graph (harmonic stations; 1-year limit per request)
  - Station type matters: **harmonic** stations serve any interval; **subordinate** stations serve `hilo` only. Station picker prefers harmonic stations.
- **Metadata API** — `api.tidesandcurrents.noaa.gov/mdapi/prod`
  - Station list with lat/lon, timezone, and (per station) `harcon` harmonic constituents.

### 4.2 Local computation (no network)
- Moon age/phase, tide-cycle class (spring/neap), sunrise/sunset, sunshine hours, station-local date.
- These follow the watch's own logic, so all daylight/moon data works offline; only the tide heights/hi-lo events need fetching.

### 4.3 Time sources
- Watch time/date/zone derive from the Android system clock and phone timezone (which on GrapheneOS follow network/GPS time by default); manual override available.
- Automatic push occurs on every app↔watch connection and when a phone zone change is detected.

### 4.4 Later phases (documented for planning only)
- **NDBC buoys** — current wave height/period/direction and wind observations; `ndbc.noaa.gov` realtime files or ERDDAP JSON. **Phone dashboard only — the watch has no wave/wind display.**
- **NWS marine forecasts** — 7-day swell/wind text+digital forecasts (marine.weather.gov), free/keyless. Phone dashboard only.
- **WorldTides.info** — international coverage; metered API key. Candidate `TideProvider` implementation behind the same interface.

## 5. Functional requirements

- **FR-1 Station selection (v1: search + list)** — Search by station name or coordinates; results sorted by distance, indicating harmonic vs subordinate. *Acceptance:* Searching "Santa Cruz" returns CO-OPS station 9413745 (or nearest actual station) with type and distance shown.
- **FR-2 Station persistence** — Favorite stations saved; active station remembered across launches. *Acceptance:* Kill and relaunch app; state survives.
- **FR-3 Tide data fetch** — Fetch hilo events covering today and the next N days (initially 7) plus hourly heights if the payload requires them; display on-screen before syncing, sourced to NOAA, in units/datum matching the watch (see §3.3). *Acceptance:* Displayed high/low times match tidesandcurrents.noaa.gov for the same station/date.
- **FR-4 Local computation suite** — Sunrise, sunset, moon age/phase, tide-cycle class, sunshine hours, station-local date computed for station coordinates. *Acceptance:* Sunrise/sunset within ±2 min of NOAA-published values for the test station; moon age matches a published lunar calendar within ±0.5 day.
- **FR-5 Tide sync (v1: manual)** — "Sync to watch" connects to the paired GBX-100 and writes the tide payload: port name, tide graph data, hi-lo events, moon data, sunrise/sunset. Foreground-only, user-initiated, visible progress, explicit success/failure states. *Acceptance:* Watch's Tide/Moon screen shows the chosen port name and its displayed high/low times match the app's NOAA-sourced values for today.
- **FR-6 Watch time sync (automatic + manual)** — Whenever the app connects to the watch (launch, tide sync, or any foreground session with the watch in range), it automatically pushes time, date, and home time zone/DST flag, previewing values before the write on manual invocation. A phone time-zone change is detected and pushed at the next connection. A manual "Set watch time" action with a searchable zone picker covers deliberate changes and overrides. *Acceptance:* (a) After app launch with watch in range, watch matches phone time to the second, date matches, zone/city code matches; (b) after changing the phone's zone (travel) and reopening the app, the watch shows the new local time and zone without further input; (c) manual zone switch via picker verifies identically.
- **FR-7 Verification mode** — Always-available diagnostics screen showing exact payload bytes and decoded fields for every BLE write (tide and time), log-exportable, for diffing against official-app captures. *Acceptance:* Hex/decoded dump of last sync payload visible and exportable.
- **FR-8 Release pipeline** — Every git tag triggers GitHub Actions to build a signed release APK published to GitHub Releases with stable application ID and monotonic versionCode. *Acceptance:* Obtainium on GrapheneOS detects and upgrades across two consecutive tagged releases.

## 6. User journeys

- **J1 — First run:** Install via Obtainium → grant Bluetooth/nearby-devices permission → app prompts to pair with GBX-100 → bond succeeds (no Casio app required) → J2.
- **J2 — Choose a spot:** Search → pick station → app shows tide/moon/sun preview (elements 1–11) → "Set as active" → saved.
- **J3 — Sync tides:** Tap "Sync to watch" → app connects, transfers payload (time sync rides along automatically per FR-6) → watch shows new port → on-watch display matches app preview. *(Primary acceptance journey.)*
- **J4 — Time and travel:** (a) Open app with watch in range → watch silently matches phone time/date/zone. (b) Land in a new time zone → phone zone updates → open app → watch shows the new local time/zone. (c) Deliberate switch: search a zone in the picker → preview → write → watch matches. After J3 + J4, the official Casio app can be uninstalled — *replacement complete.*
- **J5 — Change spots:** Repeat J2/J3; watch's previous port is replaced.
- **J6 — Background updates (future):** App detects watch in range, refreshes tide window and time without the app opened. Deferred — excluded from v1 acceptance.

## 7. Architecture summary

- **Kotlin, Jetpack Compose UI**, minSdk targeting modern Android (GrapheneOS device).
- **Layers:** `provider` (CO-OPS client + local astro calc behind `TideProvider`/`AstroProvider` interfaces) → `domain` (station model, tide records, time/zone model, payload assembly) → `ble` (GShockAPI-derived GBX-100 writers: tide transfer + time setter; connection manager exposing connect-events used by the auto time-sync trigger) → `ui` (search, detail/preview, sync status, time/zone picker, diagnostics).
- **Vendor approach:** GShockAPI (Java) included as a source dependency/module so tide-transfer and time-setting classes can be extended and debugged; license reviewed before public release.
- **Testing:** unit tests parse recorded CO-OPS JSON fixtures (captured via curl at project start); BLE layers tested against real hardware with the diagnostics dump as the artifact of record.
- **Toolchain note:** development uses a private, open-source coding agent (Lumo Code) in ask/approval mode for all BLE-touching changes; protocol correctness is ultimately verified on-device.

## 8. Constraints and risks

| Risk | Mitigation |
|---|---|
| Undocumented BLE protocol; payload formats guessed wrong | Use GShockAPI classes as reference; capture HCI snoop logs of the official Casio app performing a tide sync **and** a time adjustment; diff against our payloads in diagnostics view |
| Casio firmware update changes protocol | Risk accepted; repo pinning to module 3482 behavior; protocol layer isolated in one module |
| **Automatic time write pushes bad data silently** (wrong TZ/DST mapping, GPS-clock skew) | Auto writes only happen when the app deliberately connects (foreground) — never opportunistic background writes; zone mapping unit-tested against GShockAPI constants; preview + diagnostics dump retained for every write; FR-6 acceptance includes travel-zone test |
| Time-set write desynchronizes watch (wrong TZ/DST mapping) | Preview-before-write on manual path; verified on-device before release |
| Subordinate station picked → no graph heights available | Station picker flags station type; warn user; prefer harmonic stations in ordering |
| Two apps competing for BLE connection | Document: keep official app force-stopped or uninstalled while syncing |
| CO-OPS API hiccup (occasional backend issues reported) | Retry/backoff; cached last-good data shown with "stale" indicator |
| Tide predictions vs. actual water level (storm surge) | Show predictions as astronomical tide; do not represent as observed water level (matches watch disclaimer) |

## 9. Milestones

- **M0 — Project bootstrap:** repo, Gradle scaffold, CI producing unsigned debug APK; CO-OPS fixtures captured (curl dumps committed under `fixtures/`).
- **M1 — Pair & connect:** GBX-100 bonds via vendored GShockAPI; read watch name/battery; diagnostics screen live; watch unit setting confirmed (feeds §3.3 unit-matching).
- **M2 — Tide payload breakthrough:** known-good tide payload written to watch; on-watch tide screen matches hand-verified data for one station. *(Biggest risk retired here.)*
- **M3 — Watch time breakthrough:** time/date/zone write verified on-device; watch matches phone; auto-on-connect behavior implemented and travel-zone acceptance test passes. *(Smaller payload; follows the same capture-diff-verify loop.)*
- **M4 — v1 feature-complete:** search/list station picker, preview screen (elements 1–11), favorites, manual tide sync, **automatic time sync**, signed Obtainium-compatible releases. Official Casio app now fully removable.
- **M5 — v2 (optional):** background/auto tide sync; map picker; optionally NDBC/NWS surf-conditions **phone** dashboard.

## 10. Open questions

1. Exact BLE payload horizon — how many days of tide data does the watch accept? (Resolve in M2 by experiment; official app syncs appear to cover a rolling window.)
2. Port name display length limit on watch screen (truncation behavior) — resolve in M2.
3. Whether the payload needs sunrise/sunset per-day for a range or just "next event" — resolve via payload captures in M2.
4. Which GShockAPI classes implement time/date/zone setting, and the exact watch zone-list mapping (IANA → watch city codes) — resolve at M3.
5. Whether the time-set write also carries DST flag separately or derives from zone — resolve via M3 captures.
6. Whether module 3482 exposes a separate World Time mode and, if so, whether its city list is writable over BLE (currently excluded from scope — §2) — confirm from GShockAPI class inventory at M3.
7. Whether M2 payload captures reveal any watch-displayable fields beyond elements 1–11 (would trigger scope review — e.g., wave/wind display, currently believed absent).
8. Auto time-sync trigger policy details: connect-on-launch behavior, debounce for rapid zone changes (airport transitions), and whether a background listen for zone changes requires the app to be opened — resolve at M3/M4 against GrapheneOS background-connection limits.
9. Harmonic-consumers bundling decision (compute tides on-device from `harcon` constituents for offline syncs) — defer to post-v1; v1 fetches NOAA's precomputed predictions.
