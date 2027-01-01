package io.github.keisereniessi.noctelia.server;

import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.registry.ModSounds;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Moving between the overworld and Noctelia (and safe arrival anywhere). */
public final class Travel {
    public static final ResourceKey<Level> NOCTELIA = ResourceKey.create(Registries.DIMENSION, Noctelia.id("noctelia"));

    private Travel() {}

    public static void throughRift(ServerPlayer player) {
        ServerLevel from = player.level();
        ServerLevel to = from.getServer().getLevel(from.dimension() == NOCTELIA ? Level.OVERWORLD : NOCTELIA);
        if (to == null) {
            return;
        }
        BlockPos arrival = safeSpot(to, player.getBlockX(), player.getBlockZ());
        teleport(player, to, arrival);
        to.playSound(null, arrival, ModSounds.get("portal.travel"), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    public static void teleport(ServerPlayer player, ServerLevel level, BlockPos pos) {
        player.stopRiding();
        player.teleportTo(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, Set.of(), player.getYRot(), player.getXRot(), true);
        player.resetFallDistance();
        player.setPortalCooldown(100);
    }

    /** Finds solid, dry ground near x/z; builds a small platform if there is only void or liquid. */
    public static BlockPos safeSpot(ServerLevel level, int x, int z) {
        for (int radius = 0; radius <= 48; radius += 8) {
            for (int dx = -radius; dx <= radius; dx += Math.max(1, radius)) {
                for (int dz = -radius; dz <= radius; dz += Math.max(1, radius)) {
                    BlockPos spot = surface(level, x + dx, z + dz);
                    if (spot != null) {
                        return spot;
                    }
                }
            }
        }
        BlockPos base = new BlockPos(x, 100, z);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                level.setBlockAndUpdate(base.offset(dx, -1, dz), Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                for (int dy = 0; dy < 3; dy++) {
                    level.setBlockAndUpdate(base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
            }
        }
        return base;
    }

    private static BlockPos surface(ServerLevel level, int x, int z) {
        level.getChunk(x >> 4, z >> 4);
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (top <= level.getMinY() + 1) {
            return null;
        }
        BlockPos pos = new BlockPos(x, top, z);
        BlockState floor = level.getBlockState(pos.below());
        if (!floor.getFluidState().isEmpty() || !floor.isSolid() || floor.is(Blocks.BEDROCK)
                || !level.getBlockState(pos).getFluidState().isEmpty()) {
            return null;
        }
        return pos;
    }
}
