# Project rules

## BLE safety
- All changes to the `ble/` module require explicit user approval before running.
- Before any BLE write behavior changes, show the exact payload byte diff.
- Never fabricate protocol constants; if a payload field is unknown, mark it TODO and stop.

## Sources
- NOAA CO-OPS API shapes must be verified against `fixtures/*.json` before parsing code is merged.
- REQUIREMENTS.md is the source of truth for scope; do not add excluded features (notification relay, activity history, phone finder, reminders, World Time mode).
