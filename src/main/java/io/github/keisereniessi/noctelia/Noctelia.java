package io.github.keisereniessi.noctelia;

import io.github.keisereniessi.noctelia.registry.ModBlockEntities;
import io.github.keisereniessi.noctelia.registry.ModBlocks;
import io.github.keisereniessi.noctelia.registry.ModEntities;
import io.github.keisereniessi.noctelia.registry.ModItems;
import io.github.keisereniessi.noctelia.registry.ModSounds;
import io.github.keisereniessi.noctelia.registry.ModTabs;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Noctelia.MODID)
public final class Noctelia {
    public static final String MODID = "noctelia";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    public Noctelia(IEventBus modBus) {
        ModSounds.SOUNDS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModTabs.TABS.register(modBus);
    }
}
