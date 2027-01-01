package io.github.keisereniessi.noctelia.registry;

import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.block.SorterBlockEntity;
import io.github.keisereniessi.noctelia.block.WaystoneBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Noctelia.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaystoneBlockEntity>> WAYSTONE =
            BLOCK_ENTITIES.register("waystone",
                    () -> new BlockEntityType<>(WaystoneBlockEntity::new, ModBlocks.WAYSTONE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SorterBlockEntity>> SORTER =
            BLOCK_ENTITIES.register("sorter",
                    () -> new BlockEntityType<>(SorterBlockEntity::new, ModBlocks.SORTER.get()));

    private ModBlockEntities() {}
}
