# NOAA CO-OPS fixtures

Captured 2026-12-15 with curl. Raw API responses, unedited.

| File | Station | Request |
|---|---|---|
| `9413745_meta.json` | Santa Cruz, Monterey Bay (subordinate, `type: "S"`, ref 9413450) | `mdapi/prod/webapi/stations/9413745.json?expand=details,tidepredoffsets` |
| `9413745_hilo.json` | Santa Cruz | `datagetter?product=predictions&interval=hilo&station=9413745&begin_date=20261215&end_date=20261221&datum=MLLW&time_zone=lst_ldt&units=english&format=json` |
| `9413450_meta.json` | Monterey (harmonic reference) | `mdapi/prod/webapi/stations/9413450.json?expand=details,tidepredoffsets` |
| `9413450_hilo.json` | Monterey | as Santa Cruz hilo, `station=9413450` |
| `9413450_hourly.json` | Monterey | `interval=h`, `begin_date=end_date=20261215`, otherwise as hilo |

Shape notes for the parsers (verify against these files, per CLAUDE.md):
- The Metadata API path is `/mdapi/prod/webapi/stations/{id}.json`. REQUIREMENTS §3.1 says `/mdapi/prod/stations/{id}`, which returns 404.
- Station type: subordinate 9413745 has top-level `type: "S"` and a `tidepredoffsets` object (lowercase key). Harmonic 9413450 has no top-level `type`; its `tidePredOffsets` object (camelCase) has `type: "R"`. Parsers must handle both key spellings.
- `interval=h` for subordinate 9413745 returns `{"error":{"message":"No Predictions data was found. ..."}}` with no `predictions` key. Treat it as "hilo only".
- `t` is station-local (`lst_ldt`) `yyyy-MM-dd HH:mm`, with no offset. `v` is a string in feet above MLLW.
- If `end_date` is repeated, the API uses the first one.
