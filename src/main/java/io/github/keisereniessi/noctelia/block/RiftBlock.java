package io.github.keisereniessi.noctelia.block;

import io.github.keisereniessi.noctelia.server.Travel;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Temporary portal: stand inside it for two seconds to travel. It closes after 30 seconds. */
public class RiftBlock extends Block {
    private static final VoxelShape SHAPE = box(3, 0, 3, 13, 16, 13);
    private static final Map<UUID, long[]> CHARGE = new HashMap<>();

    public RiftBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, 600);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.removeBlock(pos, false);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier effects, boolean intersects) {
        if (!(entity instanceof ServerPlayer player) || player.isOnPortalCooldown()) {
            return;
        }
        long now = level.getGameTime();
        long[] charge = CHARGE.computeIfAbsent(player.getUUID(), id -> new long[] {now, 0});
        if (now == charge[0] && charge[1] > 0) {
            return;
        }
        if (now - charge[0] > 2) {
            charge[1] = 0;
        }
        charge[0] = now;
        charge[1]++;
        if (charge[1] >= 40) {
            CHARGE.remove(player.getUUID());
            Travel.throughRift(player);
        } else if (charge[1] % 10 == 1) {
            player.sendOverlayMessage(Component.translatable("noctelia.rift.charging", (40 - charge[1]) / 20 + 1));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (int i = 0; i < 6; i++) {
            level.addParticle(ParticleTypes.PORTAL, pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble() * 1.6,
                    pos.getZ() + random.nextDouble(), random.nextGaussian() * 0.2, random.nextGaussian() * 0.2,
                    random.nextGaussian() * 0.2);
        }
        level.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + random.nextDouble() * 1.4, pos.getZ() + 0.5,
                0, 0.02, 0);
    }
}
