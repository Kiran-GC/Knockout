# Paper 26.3 development port

This branch adds a Paper 26.3 adapter to the publicly available Knockout source.
The upstream checkout was at 1.6.1, while the published JAR referenced in the
reported error is 1.7.0. Changes present only in that release are not included.

## Build

Install a JDK 25 and set JAVA_HOME to its directory. From the repository root on
Windows run

    .\paper-26.3\gradlew.bat -p paper-26.3 build

On Unix use `./paper-26.3/gradlew -p paper-26.3 build`.
The output is `paper-26.3/build/libs/Knockout-Paper-1.6.1-paper26.3-dev.jar`.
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
