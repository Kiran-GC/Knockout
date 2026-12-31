package org.mynion.knockoutplugin.utils;

import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.VecDelta;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MannequinMovementTest {
    @Test
    void usesInterpolatedUpdatesForSmallMovesAndAbsoluteForJumps() {
        var movement = new MannequinMovement(new Vec3(10, 64, -3));
        assertInstanceOf(ClientboundTeleportEntityPacket.class,
                movement.update(42, new Vec3(10, 64, -3), 0, 0, true));

        var step = assertInstanceOf(ClientboundMoveEntityPacket.Pos.class,
                movement.update(42, new Vec3(10.25, 64, -3.5), 0, 0, true));
        var delta = assertInstanceOf(VecDelta.Linear.class, step.getPositionDelta());
        assertEquals(1024, delta.xa());
        assertEquals(0, delta.ya());
        assertEquals(-2048, delta.za());
        assertNull(movement.update(42, new Vec3(10.25, 64, -3.5), 0, 0, true));

        assertInstanceOf(ClientboundTeleportEntityPacket.class,
                movement.update(42, new Vec3(30, 64, -3.5), 0, 0, true));
        var next = assertInstanceOf(ClientboundMoveEntityPacket.Pos.class,
                movement.update(42, new Vec3(30.25, 64, -3.5), 0, 0, true));
        assertEquals(1024, assertInstanceOf(VecDelta.Linear.class, next.getPositionDelta()).xa());
    }
}
