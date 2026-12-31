package org.mynion.knockoutplugin.utils;

import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MannequinTeleportTest {
    @Test
    void resetsClientMotionAndPositionOnEveryUpdate() {
        var packet = VersionController_v26_3.createMannequinTeleportPacket(
                42, 10, 64, -3, 90, 15, true);
        var previous = new PositionMoveRotation(new Vec3(8, 64, -5),
                new Vec3(0.4, 0, 0.2), 45, 0);

        assertTrue(packet.relatives().isEmpty());
        var resolved = PositionMoveRotation.calculateAbsolute(previous, packet.change(), packet.relatives());
        assertEquals(new Vec3(10, 64, -3), resolved.position());
        assertEquals(Vec3.ZERO, resolved.deltaMovement());
        assertEquals(90, resolved.yRot());
        assertEquals(15, resolved.xRot());
    }
}
