package io.github.keisereniessi.noctelia.block;

import io.github.keisereniessi.noctelia.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.Tags;

public class SorterBlockEntity extends BaseContainerBlockEntity {
    private static final int RADIUS = 7;
    private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);

    /** A chest category: the names (lower case, no accents needed) that a container may carry. */
    private enum Category {
        ORES("minérios", "minerios", "ores"),
        FOOD("comida", "food"),
        GEAR("equipamento", "equipment", "gear"),
        DROPS("drops"),
        NATURE("natureza", "nature"),
        BLOCKS("blocos", "blocks"),
        NOCTELIA("noctélia", "noctelia"),
        MISC("diversos", "misc");

        final List<String> names;

        Category(String... names) {
            this.names = List.of(names);
        }
    }

    public SorterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SORTER.get(), pos, state);
    }

    private static Category categoryOf(ItemStack stack) {
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if (stack.is(Tags.Items.INGOTS) || stack.is(Tags.Items.GEMS)
                || stack.is(Tags.Items.RAW_MATERIALS) || stack.is(Tags.Items.NUGGETS) || stack.is(ItemTags.COALS)
                || path.endsWith("_ore") || path.equals("lunita") || path.equals("umbrio") || path.equals("astralita")) {
            return Category.ORES;
        }
        if (stack.get(DataComponents.FOOD) != null) {
            return Category.FOOD;
        }
        if (stack.isDamageableItem() || stack.is(ItemTags.ARROWS)) {
            return Category.GEAR;
        }
        if (stack.is(Tags.Items.BONES) || stack.is(Tags.Items.STRINGS) || path.equals("rotten_flesh") || path.equals("gunpowder")
                || path.equals("spider_eye") || path.equals("ender_pearl") || path.equals("slime_ball") || path.equals("feather")
                || path.equals("leather")) {
            return Category.DROPS;
        }
        if (stack.is(ItemTags.LOGS) || stack.is(ItemTags.SAPLINGS) || stack.is(ItemTags.LEAVES) || stack.is(Tags.Items.SEEDS)
                || stack.is(Tags.Items.CROPS) || path.endsWith("_flower") || path.endsWith("_mushroom")) {
            return Category.NATURE;
        }
        if (BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("noctelia")) {
            return Category.NOCTELIA;
        }
        return stack.getItem() instanceof BlockItem ? Category.BLOCKS : Category.MISC;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SorterBlockEntity sorter) {
        if (level.getGameTime() % 20 != 0 || sorter.isEmpty()) {
            return;
        }
        List<BaseContainerBlockEntity> targets = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-RADIUS, -4, -RADIUS), pos.offset(RADIUS, 5, RADIUS))) {
            BlockEntity be = level.getBlockEntity(p);
            if (be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity || be instanceof ShulkerBoxBlockEntity) {
                targets.add((BaseContainerBlockEntity) be);
            }
        }
        boolean moved = false;
        for (int slot = 0; slot < sorter.items.size(); slot++) {
            ItemStack stack = sorter.items.get(slot);
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack rest = stack.copy();
            // 1st: chests already holding this item; 2nd: chest of the category; 3rd: "Diversos"
            for (BaseContainerBlockEntity target : targets) {
                if (!rest.isEmpty() && contains(target, rest)) {
                    rest = HopperBlockEntity.addItem(null, target, rest, null);
                }
            }
            for (Category category : new Category[] {categoryOf(stack), Category.MISC}) {
                for (BaseContainerBlockEntity target : targets) {
                    if (!rest.isEmpty() && named(target, category)) {
                        rest = HopperBlockEntity.addItem(null, target, rest, null);
                    }
                }
            }
            if (rest.getCount() != stack.getCount()) {
                sorter.items.set(slot, rest);
                moved = true;
            }
        }
        if (moved) {
            sorter.setChanged();
            ((ServerLevel) level).sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 6, 0.3, 0.2, 0.3, 0.0);
        }
    }

    private static boolean contains(BaseContainerBlockEntity container, ItemStack stack) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            if (ItemStack.isSameItemSameComponents(container.getItem(i), stack)) {
                return true;
            }
        }
        return false;
    }

    private static boolean named(BaseContainerBlockEntity container, Category category) {
        if (container.getCustomName() == null) {
            return false;
        }
        return category.names.contains(container.getCustomName().getString().trim().toLowerCase(Locale.ROOT));
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.noctelia.sorter");
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> newItems) {
        items = newItems;
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return ChestMenu.threeRows(id, inventory, this);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(27, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
    }
}
