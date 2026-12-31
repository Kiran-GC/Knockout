package org.mynion.knockoutplugin.listeners;

import org.bukkit.Bukkit;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.mynion.knockoutplugin.Knockout;

import java.util.logging.Level;

public class PlayerJoinListener implements Listener {
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var manager = Knockout.getNpcManager();
        var storage = Knockout.getStorage();
        manager.endKnockoutEffects(player);
        var snapshot = storage == null ? null : storage.find(player.getUniqueId());

        if (snapshot != null) {
            new BukkitRunnable() {
                @Override public void run() {
                    if (!player.isOnline() || player.isDead() || manager.npcExists(player)) return;
                    if (storage.find(player.getUniqueId()) == null) return;
                    try {
                        var killer = snapshot.killerId() == null ? null : Bukkit.getEntity(snapshot.killerId());
                        var source = DamageSource.builder(DamageType.GENERIC);
                        if (killer != null) source.withDirectEntity(killer).withCausingEntity(killer);
                        var restoredSource = source.build();
                        manager.restoreKnockout(player, killer, snapshot.seconds(), snapshot.previousMode());
                        var npc = manager.getNpc(player);
                        if (npc == null) return;
                        npc.setKnockoutDamageSource(restoredSource);
                        npc.setLastDamageSource(restoredSource);
                        player.setHealth(Math.max(0.01, Math.min(snapshot.health(), player.getMaxHealth())));
                        storage.remove(player.getUniqueId());
                    } catch (RuntimeException e) {
                        Knockout.getPlugin().getLogger().log(Level.SEVERE, "Could not restore knockout for " + player.getUniqueId(), e);
                    }
                }
            }.runTaskLater(Knockout.getPlugin(), 1);
        }

        manager.refreshNPCsForPlayer(player);
    }
}
