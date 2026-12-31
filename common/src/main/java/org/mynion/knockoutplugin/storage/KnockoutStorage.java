package org.mynion.knockoutplugin.storage;

import org.bukkit.GameMode;
import org.bukkit.plugin.Plugin;
import org.mynion.knockoutplugin.utils.NpcModel;

import java.io.File;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/** Keeps disconnected snapshots in memory and optionally persists them to SQLite. */
public final class KnockoutStorage implements AutoCloseable {
    private final Plugin plugin;
    private final boolean enabled;
    private final Map<UUID, KnockoutSnapshot> offline = new HashMap<>();
    private Connection connection;

    public KnockoutStorage(Plugin plugin, boolean enabled) {
        this.plugin = plugin;
        this.enabled = enabled;
        if (!enabled) return;
        try {
            File folder = plugin.getDataFolder();
            if (!folder.isDirectory() && !folder.mkdirs()) throw new IllegalStateException("Cannot create data directory");
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection("jdbc:sqlite:" + new File(folder, "knockouts.db").getAbsolutePath());
            try (Statement statement = connection.createStatement()) {
                statement.execute("CREATE TABLE IF NOT EXISTS knockouts (player_id TEXT PRIMARY KEY, seconds INTEGER NOT NULL, health REAL NOT NULL, previous_mode TEXT NOT NULL, killer_id TEXT)");
            }
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Cannot open knockout storage; using memory for this session", e);
            closeConnection();
        }
    }

    public boolean isEnabled() { return enabled; }

    public void save(NpcModel npc) {
        save(KnockoutSnapshot.capture(npc));
    }

    void save(KnockoutSnapshot snapshot) {
        offline.put(snapshot.playerId(), snapshot);
        if (connection == null) return;
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT OR REPLACE INTO knockouts (player_id, seconds, health, previous_mode, killer_id) VALUES (?, ?, ?, ?, ?)")) {
            statement.setString(1, snapshot.playerId().toString());
            statement.setInt(2, snapshot.seconds());
            statement.setDouble(3, snapshot.health());
            statement.setString(4, snapshot.previousMode().name());
            statement.setString(5, snapshot.killerId() == null ? null : snapshot.killerId().toString());
            statement.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not persist knockout for " + snapshot.playerId() + "; retained in memory", e);
        }
    }

    public KnockoutSnapshot find(UUID id) {
        if (offline.containsKey(id)) return offline.get(id);
        if (connection == null) return null;
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT seconds, health, previous_mode, killer_id FROM knockouts WHERE player_id = ?")) {
            statement.setString(1, id.toString());
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next()) return null;
                String killer = row.getString("killer_id");
                return new KnockoutSnapshot(id, Math.max(1, row.getInt("seconds")), row.getDouble("health"),
                        GameMode.valueOf(row.getString("previous_mode")), killer == null ? null : UUID.fromString(killer));
            }
        } catch (SQLException | IllegalArgumentException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not read knockout for " + id, e);
            return null;
        }
    }

    public void remove(UUID id) {
        offline.remove(id);
        if (connection == null) return;
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM knockouts WHERE player_id = ?")) {
            statement.setString(1, id.toString());
            statement.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not remove restored knockout for " + id, e);
        }
    }

    private void closeConnection() {
        if (connection == null) return;
        try { connection.close(); }
        catch (SQLException e) { plugin.getLogger().log(Level.WARNING, "Could not close knockout storage", e); }
        finally { connection = null; }
    }

    @Override public void close() { closeConnection(); }
}
