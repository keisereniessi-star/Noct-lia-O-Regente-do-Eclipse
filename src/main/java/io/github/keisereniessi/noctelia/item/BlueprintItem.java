package io.github.keisereniessi.noctelia.item;

import io.github.keisereniessi.noctelia.server.Houses;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * "Planta de Construção": right click in the air to choose a house, right click the ground to preview
 * it and right click the same spot again to build it.
 */
public class BlueprintItem extends Item {
    public BlueprintItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            Houses.openMenu(serverPlayer, player.getItemInHand(hand));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() instanceof ServerPlayer player) {
            if (player.isShiftKeyDown() || Houses.selected(context.getItemInHand()).isEmpty()) {
                Houses.openMenu(player, context.getItemInHand());
            } else {
                BlockPos anchor = context.getClickedFace() == Direction.UP ? context.getClickedPos()
                        : context.getClickedPos().relative(context.getClickedFace()).below();
                Houses.previewOrBuild(player, context.getItemInHand(), anchor);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, EquipmentSlot slot) {
        if ((slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND) && owner instanceof ServerPlayer player
                && level.getGameTime() % 10 == 0) {
            Houses.drawPreview(player, stack);
        }
    }
}
