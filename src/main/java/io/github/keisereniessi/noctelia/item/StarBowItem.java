package io.github.keisereniessi.noctelia.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Arrows shot by this bow burst into starlight on impact (handled in ServerEvents). */
public class StarBowItem extends BowItem {
    public static final String ARROW_TAG = "noctelia_star_arrow";

    public StarBowItem(Properties properties) {
        super(properties);
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean critical) {
        Projectile projectile = super.createProjectile(level, shooter, weapon, ammo, critical);
        projectile.getPersistentData().putBoolean(ARROW_TAG, true);
        return projectile;
    }
}
