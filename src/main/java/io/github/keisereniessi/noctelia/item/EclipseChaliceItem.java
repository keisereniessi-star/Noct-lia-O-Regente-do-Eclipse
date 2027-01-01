package io.github.keisereniessi.noctelia.item;

import io.github.keisereniessi.noctelia.entity.Vaelgar;
import io.github.keisereniessi.noctelia.registry.ModEntities;
import io.github.keisereniessi.noctelia.registry.ModSounds;
import io.github.keisereniessi.noctelia.server.Travel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Summons Vaelgar on the altar of the Eclipse Throne. */
public class EclipseChaliceItem extends Item {
    public EclipseChaliceItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null || !level.getBlockState(pos).is(Blocks.LODESTONE)) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }
        if (server.dimension() != Travel.NOCTELIA) {
            return refuse(player, "noctelia.chalice.wrong_dimension");
        }
        if (server.getDifficulty() == Difficulty.PEACEFUL) {
            return refuse(player, "noctelia.chalice.peaceful");
        }
        if (!isAltar(server, pos)) {
            return refuse(player, "noctelia.chalice.no_altar");
        }
        if (!server.getEntitiesOfClass(Vaelgar.class, new AABB(pos).inflate(64)).isEmpty()) {
            return refuse(player, "noctelia.chalice.already");
        }
        Vaelgar boss = ModEntities.VAELGAR.get().create(server, EntitySpawnReason.TRIGGERED);
        if (boss == null) {
            return InteractionResult.FAIL;
        }
        boss.snapTo(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, player.getYRot() + 180.0F, 0.0F);
        server.addFreshEntity(boss);
        server.playSound(null, pos, ModSounds.get("altar.call"), SoundSource.HOSTILE, 4.0F, 0.7F);
        if (!player.hasInfiniteMaterials()) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.SUCCESS;
    }

    private static boolean isAltar(ServerLevel level, BlockPos center) {
        for (BlockPos offset : new BlockPos[] {center.offset(2, 0, 0), center.offset(-2, 0, 0),
                center.offset(0, 0, 2), center.offset(0, 0, -2)}) {
            if (!level.getBlockState(offset).is(Blocks.CRYING_OBSIDIAN)
                    && !level.getBlockState(offset.below()).is(Blocks.CRYING_OBSIDIAN)) {
                return false;
            }
        }
        return true;
    }

    private static InteractionResult refuse(Player player, String key) {
        player.sendOverlayMessage(Component.translatable(key));
        return InteractionResult.FAIL;
    }
}
