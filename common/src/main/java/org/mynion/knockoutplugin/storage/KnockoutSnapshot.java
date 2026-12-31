package org.mynion.knockoutplugin.storage;

import org.bukkit.GameMode;
import org.mynion.knockoutplugin.utils.NpcModel;

import java.util.UUID;

public record KnockoutSnapshot(UUID playerId, int seconds, double health,
                               GameMode previousMode, UUID killerId) {
    public static KnockoutSnapshot capture(NpcModel npc) {
        return new KnockoutSnapshot(npc.getPlayer().getUniqueId(),
                Math.max(1, npc.getKnockoutCooldown()), npc.getPlayer().getHealth(),
                npc.getPreviousGameMode(), npc.getKiller() == null ? null : npc.getKiller().getUniqueId());
    }
}
