package io.github.keisereniessi.noctelia.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/** Safe short-range teleport used by the bosses: needs solid ground and free space. */
final class Teleports {
    private Teleports() {}

    static boolean tryStandAt(Entity entity, ServerLevel level, double x, double y, double z) {
        BlockPos pos = BlockPos.containing(x, y, z);
        int steps = 0;
        while (steps++ < 8 && level.getBlockState(pos.below()).isAir()) {
            pos = pos.below();
        }
        if (level.getBlockState(pos.below()).isAir()) {
            return false;
        }
        double ny = pos.getY();
        if (!level.noCollision(entity, entity.getBoundingBox().move(x - entity.getX(), ny - entity.getY(), z - entity.getZ()))) {
            return false;
        }
        entity.teleportTo(x, ny, z);
        return true;
    }
}
