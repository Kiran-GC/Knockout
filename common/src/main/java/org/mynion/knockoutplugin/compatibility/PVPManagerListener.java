package org.mynion.knockoutplugin.compatibility;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.mynion.knockoutplugin.Knockout;

public final class PVPManagerListener implements Listener {
    public static void register(JavaPlugin plugin) {
        try {
            Class<? extends Event> eventType = Class.forName(
                    "me.chancesd.pvpmanager.event.PlayerUntagEvent").asSubclass(Event.class);
            var getPlayer = eventType.getMethod("getPlayer");
            Bukkit.getPluginManager().registerEvent(eventType, new PVPManagerListener(),
                    EventPriority.NORMAL, (listener, event) -> {
                        if (!eventType.isInstance(event)) return;
                        try {
                            Player player = (Player) getPlayer.invoke(event);
                            var manager = Knockout.getNpcManager();
                            if (manager.npcExists(player)) manager.getVersionController().setCollisions(player, false);
                        } catch (ReflectiveOperationException e) {
                            plugin.getLogger().warning("Could not read PvPManager event: " + e.getMessage());
                        }
                    }, plugin);
        } catch (ReflectiveOperationException | ClassCastException e) {
            plugin.getLogger().warning("PvPManager integration unavailable: " + e.getMessage());
        }
    }
}
