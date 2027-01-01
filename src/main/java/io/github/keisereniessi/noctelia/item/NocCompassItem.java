package io.github.keisereniessi.noctelia.item;

import io.github.keisereniessi.noctelia.server.Locator;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Finds any structure or biome of the game and of the mod, in every dimension. */
public class NocCompassItem extends Item {
    private final boolean biomes;

    public NocCompassItem(Properties properties, boolean biomes) {
        super(properties);
        this.biomes = biomes;
    }

    public boolean findsBiomes() {
        return biomes;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            Locator.openMenu(serverPlayer, biomes);
        }
        return InteractionResult.SUCCESS;
    }
}
