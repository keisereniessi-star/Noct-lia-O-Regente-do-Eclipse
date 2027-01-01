package io.github.keisereniessi.noctelia.registry;

import io.github.keisereniessi.noctelia.Noctelia;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** One creative tab with everything the mod adds (JEI lists the same items automatically). */
public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Noctelia.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("noctelia",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.noctelia"))
                    .icon(() -> new ItemStack(ModItems.ECLIPSE_HEART.get()))
                    .displayItems((params, output) -> ModItems.TAB_ITEMS.forEach(item -> output.accept(item.get())))
                    .build());

    private ModTabs() {}
}
