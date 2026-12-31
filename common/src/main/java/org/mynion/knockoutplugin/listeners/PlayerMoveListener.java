package org.mynion.knockoutplugin.listeners;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.mynion.knockoutplugin.Knockout;
import org.mynion.knockoutplugin.utils.NpcManager;

public class PlayerMoveListener implements Listener {
    @EventHandler(ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent e) {
        if (e instanceof PlayerTeleportEvent || e.getTo() == null) return;
        Player p = e.getPlayer();
        NpcManager NpcManager = Knockout.getNpcManager();

        // Prevent a KO player from moving in water
        if (NpcManager.npcExists(p) && p.isInWater() && !Knockout.getPlugin().getConfig().getBoolean("swim-when-knocked-out")) {
            Location from = e.getFrom();
            Location to = e.getTo();
            Location newTo = createNewLocation(from, to);

            if (isNotAtBottom(newTo)) {

                // Drown the player if not at the bottom
                newTo.subtract(0, 0.1, 0);
            }

            e.setTo(newTo);
            return;
        }

        // On supported versions, stop ground drift once directional input is
        // released. Keep vehicles, falls and externally applied velocity intact.
        if (NpcManager.npcExists(p)
                && Knockout.getPlugin().getConfig().getBoolean("move-when-knocked-out")
                && !p.isInsideVehicle() && !p.isInWater() && p.isOnGround()
                && !NpcManager.getVersionController().hasDirectionalMovementInput(p)) {
            var velocity = p.getVelocity();
            if (velocity.getX() * velocity.getX() + velocity.getZ() * velocity.getZ() > 0.0001) return;
            Location from = e.getFrom();
            Location to = e.getTo();
            if (from.getX() != to.getX() || from.getZ() != to.getZ()) {
                Location stopped = to.clone();
                stopped.setX(from.getX());
                stopped.setZ(from.getZ());
                e.setTo(stopped);
            }
        }
    }

    private Location createNewLocation(Location from, Location to) {
        return new Location(from.getWorld(), from.getX(), from.getY(), from.getZ(), to.getYaw(), to.getPitch());
    }

    private boolean isNotAtBottom(Location location) {
        return location.clone().subtract(0, 0.1, 0).getBlock().isPassable();
    }
}
