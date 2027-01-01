package io.github.keisereniessi.noctelia.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Every hit heals the wielder; a kill heals more. */
public class MoonBladeItem extends Item {
    public MoonBladeItem(Properties properties) {
        super(properties);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        attacker.heal(target.isDeadOrDying() ? 5.0F : 1.0F);
        super.postHurtEnemy(stack, target, attacker);
    }
}
