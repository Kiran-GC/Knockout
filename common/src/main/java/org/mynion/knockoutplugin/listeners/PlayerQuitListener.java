package org.mynion.knockoutplugin.listeners;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.mynion.knockoutplugin.Knockout;

public class PlayerQuitListener implements Listener {
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        var player = event.getPlayer();
        var manager = Knockout.getNpcManager();
        var storage = Knockout.getStorage();

        if (manager.npcExists(player)) {
            boolean stopping = isServerStopping();
            boolean endOnQuit = Knockout.getPlugin().getConfig().getBoolean("end-knockout-on-quit");
            if (stopping || !endOnQuit) {
                if (storage != null) storage.save(manager.getNpc(player));
                manager.endKnockout(player, false);
            } else {
                manager.endKnockout(player, Knockout.getPlugin().getConfig().getBoolean("death-on-end"));
            }
        }

        if (player.hasMetadata("KnockoutLooting")) {
            player.removeMetadata("KnockoutLooting", Knockout.getPlugin());
        }
    }

    private boolean isServerStopping() {
        try {
            return Boolean.TRUE.equals(Bukkit.class.getMethod("isStopping").invoke(null));
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }
}
