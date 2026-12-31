# Paper 26.3 development port

This branch adds a Paper 26.3 adapter to the publicly available Knockout source.
The upstream checkout was at 1.6.1, while the published JAR referenced in the
reported error is 1.7.0. The fork reimplements the documented 1.7.0 fixes independently.

## Build

Install a JDK 25 and set JAVA_HOME to its directory. From the repository root on
Windows run

    .\paper-26.3\gradlew.bat -p paper-26.3 build

On Unix use `./paper-26.3/gradlew -p paper-26.3 build`.
The output is `paper-26.3/build/libs/Knockout-Paper-1.7.0-paper26.3-storage.3.jar`.
The wrapper downloads Gradle and Paper's development bundle on first use.

This build targets Paper 26.3 using Mojang mappings. It does not bundle the
older version adapters. The existing Maven build remains available for legacy
versions. Spigot and other forks have not been validated.

## Test on a server

Back up your server and config. On a separate Paper 26.3 test server running
Java 25, remove the old Knockout JAR from the plugins directory and install the
new JAR. Keep only one Knockout JAR installed. Restart the server.

Check startup, player knockout, body appearance and movement, revive, carry,
drop, timeout, reconnect and shutdown. Test optional integrations separately.
The build and version-routing tests pass, but in-game behavior still needs
verification. Keep the original JAR and backup available for rollback.

## License

The upstream GPL-3.0 license is in `LICENSE`. If distributing the modified JAR,
provide corresponding source under the GPL terms.

## Reimplemented 1.7.0 fixes

This port independently addresses the issues described in the 1.7.0 release
notes. It prevents mob targeting and damage against downed players, guards
against reentrant knockout cleanup on timeout, respects WorldGuard PvP and
fall-damage flags when deciding whether to knock a player out, and allows
Adventure mode during a knockout.

The original 1.7.0 implementation was not available in the public source
checkout. These changes require in-game verification, particularly timeout
with death-on-end enabled and WorldGuard region overrides. This build still
targets Paper 26.3 only. Separate adapters are needed for 26.1 and 26.2.

The Gradle Shadow task relocates bStats into org.mynion.bstats before packaging.
## SQLite persistence

`persist-knockouts: true` enables SQLite storage in
`plugins/Knockout/knockouts.db`. Existing config files receive only this missing
setting, appended without rewriting existing values or comments. Restart the
server after changing it.

Active knockouts stay in memory. A normal disconnect saves a snapshot when
`end-knockout-on-quit: false`. When that setting is true, the normal quit
behavior remains in effect. During server shutdown, active knockouts are saved
regardless of the quit setting. The timer pauses while offline. A restored
snapshot is deleted after successful rejoin.

Snapshots contain the remaining time, health, previous game mode and killer
UUID. If the killer is no longer loaded, the original damage source cannot be
reconstructed. Unexpected crashes can lose active knockouts because they are
not written continuously. If SQLite cannot open or write, the plugin logs the
error and retains the snapshot in memory for the current session.
## Rejoin and automatic recovery messages

Restoring a saved knockout skips the original knockout notifications and
knockout console commands. The player still receives their private timer title.

When `death-on-end: false`, timer expiry uses the following private messages.
Missing keys are appended to existing config files. Set values to `''` to
disable them.

    auto-revived-message: '&aYou recovered automatically.'
    auto-revived-title: '&aYou recovered!'
    auto-revived-subtitle: '&7Your knockout timer ended.'

Ending a knockout or a player death also clears any leftover saved record, including records from a failed restore.
