package io.github.keisereniessi.noctelia.entity;

import io.github.keisereniessi.noctelia.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Dark orb thrown by the Herald and by Vaelgar. */
public class EclipseBolt extends ThrowableItemProjectile {
    private float damage = 8.0F;

    public EclipseBolt(EntityType<? extends ThrowableItemProjectile> type, Level level) {
        super(type, level);
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.ECLIPSE_BOLT.get();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            level().addParticle(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 0.2, getZ(), 0, 0, 0);
        } else if (tickCount > 120) {
            discard();
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && !(entity instanceof EclipseHerald) && !(entity instanceof Vaelgar)
                && !(entity instanceof EclipseBolt);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level() instanceof ServerLevel server && result.getEntity() instanceof LivingEntity victim) {
            Entity owner = getOwner();
            victim.hurtServer(server, damageSources().indirectMagic(this, owner == null ? this : owner), damage);
            victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.WITCH, getX(), getY(), getZ(), 20, 0.3, 0.3, 0.3, 0.05);
            playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 0.6F);
            discard();
        }
    }
}
