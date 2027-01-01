package io.github.keisereniessi.noctelia.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Impact releases a shockwave around the target. */
public class UmbriteHammerItem extends Item {
    public UmbriteHammerItem(Properties properties) {
        super(properties);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (target.level() instanceof ServerLevel level) {
            for (LivingEntity near : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(3.5),
                    e -> e != attacker && e != target && !(e instanceof Player) && !attacker.isAlliedTo(e))) {
                near.hurtServer(level, level.damageSources().generic(), 6.0F);
                near.push(near.getX() - target.getX(), 0.35, near.getZ() - target.getZ());
                near.syncVelocity = true;
            }
            level.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY() + 0.5, target.getZ(), 4, 1.0, 0.3, 1.0, 0.0);
            level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), attacker.getSoundSource(), 0.5F, 1.4F);
        }
        super.postHurtEnemy(stack, target, attacker);
    }
}
