package org.mynion.knockoutplugin.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTargetEvent;
import org.mynion.knockoutplugin.Knockout;

public class EntityTargetListener implements Listener {
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerTarget(EntityTargetEvent event) {
        if (event.getTarget() instanceof Player player && Knockout.getNpcManager().npcExists(player)) {
            event.setCancelled(true);
        }
    }
}
