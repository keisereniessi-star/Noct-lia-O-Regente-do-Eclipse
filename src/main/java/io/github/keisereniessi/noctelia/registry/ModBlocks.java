package io.github.keisereniessi.noctelia.registry;

import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.block.RiftBlock;
import io.github.keisereniessi.noctelia.block.SorterBlock;
import io.github.keisereniessi.noctelia.block.WaystoneBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Noctelia.MODID);

    public static final DeferredBlock<Block> LUNITA_ORE = ore("lunita_ore", 1, 3, 3.0F);
    public static final DeferredBlock<Block> UMBRIO_ORE = ore("umbrio_ore", 2, 5, 4.0F);
    public static final DeferredBlock<Block> ASTRALITA_ORE = ore("astralita_ore", 4, 8, 6.0F);
    public static final DeferredBlock<Block> LUMEN_ORE = ore("lumen_ore", 1, 4, 3.0F);

    public static final DeferredBlock<Block> LUNITA_BLOCK = metal("lunita_block", 4);
    public static final DeferredBlock<Block> UMBRIO_BLOCK = metal("umbrio_block", 0);
    public static final DeferredBlock<Block> ASTRALITA_BLOCK = metal("astralita_block", 9);

    public static final DeferredBlock<WaystoneBlock> WAYSTONE = BLOCKS.registerBlock("waystone", WaystoneBlock::new,
            p -> p.strength(2.5F, 1200.0F).sound(BlockSoundSets.STONE).noOcclusion().lightLevel(s -> 9));
    public static final DeferredBlock<SorterBlock> SORTER = BLOCKS.registerBlock("sorter", SorterBlock::new,
            p -> p.strength(2.5F).sound(BlockSoundSets.WOOD));
    public static final DeferredBlock<RiftBlock> RIFT = BLOCKS.registerBlock("eclipse_rift", RiftBlock::new,
            p -> p.noCollision().strength(-1.0F, 3600000.0F).noLootTable().noOcclusion().lightLevel(s -> 13));

    private static DeferredBlock<Block> ore(String name, int minXp, int maxXp, float hardness) {
        return BLOCKS.registerBlock(name, p -> new DropExperienceBlock(UniformInt.of(minXp, maxXp), p),
                p -> p.strength(hardness, 3.0F).requiresCorrectToolForDrops().sound(BlockSoundSets.STONE).lightLevel(s -> 3));
    }

    private static DeferredBlock<Block> metal(String name, int light) {
        return BLOCKS.registerSimpleBlock(name,
                p -> p.strength(5.0F, 6.0F).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL).lightLevel(s -> light));
    }

    private ModBlocks() {}
}
