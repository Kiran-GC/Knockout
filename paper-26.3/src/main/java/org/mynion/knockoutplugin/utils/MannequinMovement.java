package org.mynion.knockoutplugin.utils;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.VecDelta;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.world.phys.Vec3;

// Tracks the position sent to clients for relative, interpolated movement.
final class MannequinMovement {
    private final VecDeltaCodec codec = new VecDeltaCodec();
    private boolean needsAbsolute = true;
    private boolean lastOnGround;

    MannequinMovement(Vec3 initialPosition) {
        codec.setBase(initialPosition);
    }

    Packet<?> update(int id, Vec3 position, float yaw, float pitch, boolean onGround) {
        VecDelta delta = codec.tryEncode(position);
        boolean absolute = needsAbsolute || delta == null;
        codec.setBase(position);
        needsAbsolute = false;
        boolean groundChanged = lastOnGround != onGround;
        lastOnGround = onGround;

        if (absolute) {
            return VersionController_v26_3.createMannequinTeleportPacket(
                    id, position.x, position.y, position.z, yaw, pitch, onGround);
        }
        // Repeated zero-delta packets restart the client's interpolation.
        if (VecDelta.ZERO.equals(delta) && !groundChanged) return null;
        return new ClientboundMoveEntityPacket.Pos(id, delta, onGround);
    }
}
