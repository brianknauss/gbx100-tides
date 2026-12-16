package io.github.brianknauss.gbx100tides.ble

/**
 * GBX-100 (module 3482) BLE layer: tide transfer, time setter, and a connection
 * manager that emits connect events for the auto time-sync trigger (REQUIREMENTS §7).
 *
 * M0 stub. It holds no protocol constants and performs no BLE I/O.
 *
 * TODO(M1): connection manager and bonding through :gshockapi; feed every write to diagnostics (FR-7).
 * TODO(M2): tide payload writer. Start from GShockAPI TideTransfer/TideSettingCodecs, verified against HCI captures.
 * TODO(M3): time/date/zone writer. The GShockAPI classes and IANA→watch zone mapping are still unknown (open question 4).
 */
internal object BleModule
