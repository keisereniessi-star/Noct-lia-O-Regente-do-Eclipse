package io.github.keisereniessi.noctelia.item;

import io.github.keisereniessi.noctelia.registry.ModBlocks;
import io.github.keisereniessi.noctelia.registry.ModSounds;
import io.github.keisereniessi.noctelia.server.Travel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Opens the eclipse rift: on amethyst in the overworld, on any block inside Noctelia. */
public class DuskKeyItem extends Item {
    public DuskKeyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        BlockState clicked = level.getBlockState(context.getClickedPos());
        boolean home = level.dimension() == Travel.NOCTELIA;
        boolean amethyst = clicked.is(Blocks.AMETHYST_BLOCK) || clicked.is(Blocks.BUDDING_AMETHYST);
        if (!home && !(level.dimension() == Level.OVERWORLD && amethyst)) {
            if (!level.isClientSide()) {
                player.sendOverlayMessage(Component.translatable("noctelia.key.need_amethyst"));
            }
            return InteractionResult.FAIL;
        }
        BlockPos at = context.getClickedPos().relative(context.getClickedFace());
        if (!level.getBlockState(at).canBeReplaced()) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(at, ModBlocks.RIFT.get().defaultBlockState());
            level.playSound(null, at, ModSounds.get("portal.open"), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.SUCCESS;
    }
}
