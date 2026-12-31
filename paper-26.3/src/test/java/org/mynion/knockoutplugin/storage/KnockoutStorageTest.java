package org.mynion.knockoutplugin.storage;

import org.bukkit.GameMode;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class KnockoutStorageTest {
    @TempDir Path directory;

    private Plugin plugin() {
        return (Plugin) Proxy.newProxyInstance(Plugin.class.getClassLoader(), new Class<?>[]{Plugin.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getDataFolder" -> directory.toFile();
                    case "getLogger" -> Logger.getLogger("storage-test");
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    @Test
    void persistsOnlySavedSnapshotsAcrossReopen() {
        UUID id = UUID.randomUUID();
        var snapshot = new KnockoutSnapshot(id, 42, 8.5, GameMode.ADVENTURE, null);
        try (var storage = new KnockoutStorage(plugin(), true)) {
            assertNull(storage.find(id));
            storage.save(snapshot);
            assertEquals(snapshot, storage.find(id));
        }
        try (var storage = new KnockoutStorage(plugin(), true)) {
            assertEquals(snapshot, storage.find(id));
            storage.remove(id);
        }
        try (var storage = new KnockoutStorage(plugin(), true)) {
            assertNull(storage.find(id));
        }
    }

    @Test
    void clearingAStaleRecordSurvivesRestart() {
        UUID id = UUID.randomUUID();
        UUID other = UUID.randomUUID();
        var stale = new KnockoutSnapshot(id, 25, 7, GameMode.SURVIVAL, null);
        var remaining = new KnockoutSnapshot(other, 10, 5, GameMode.ADVENTURE, null);
        try (var storage = new KnockoutStorage(plugin(), true)) {
            storage.save(stale);
            storage.save(remaining);
        }
        try (var storage = new KnockoutStorage(plugin(), true)) {
            storage.remove(id);
            storage.remove(id);
        }
        try (var storage = new KnockoutStorage(plugin(), true)) {
            assertNull(storage.find(id));
            assertEquals(remaining, storage.find(other));
        }
    }
    @Test
    void disabledStorageUsesMemoryOnly() {
        UUID id = UUID.randomUUID();
        var snapshot = new KnockoutSnapshot(id, 12, 4, GameMode.SURVIVAL, null);
        try (var storage = new KnockoutStorage(plugin(), false)) {
            storage.save(snapshot);
            assertEquals(snapshot, storage.find(id));
            assertFalse(directory.resolve("knockouts.db").toFile().exists());
            storage.remove(id);
            assertNull(storage.find(id));
        }
    }
}
