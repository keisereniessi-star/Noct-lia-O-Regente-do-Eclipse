package io.github.keisereniessi.noctelia.entity;

import io.github.keisereniessi.noctelia.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Phantom of the mist: it cannot move while a player is looking at it. */
public class MistStalker extends Monster {
    private static final EntityDataAccessor<Boolean> FROZEN =
            SynchedEntityData.defineId(MistStalker.class, EntityDataSerializers.BOOLEAN);

    public MistStalker(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 34.0).add(Attributes.ATTACK_DAMAGE, 7.0)
                .add(Attributes.MOVEMENT_SPEED, 0.34).add(Attributes.FOLLOW_RANGE, 32.0).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FROZEN, false);
    }

    public boolean isStalkerFrozen() {
        return entityData.get(FROZEN);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    private boolean isWatched() {
        for (Player player : level().players()) {
            if (player.isSpectator() || player.isCreative() || distanceToSqr(player) > 48 * 48) {
                continue;
            }
            Vec3 toMe = new Vec3(getX() - player.getX(), getY(0.6) - player.getEyeY(), getZ() - player.getZ()).normalize();
            if (player.getViewVector(1.0F).normalize().dot(toMe) > 0.85 && player.hasLineOfSight(this)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void aiStep() {
        if (!level().isClientSide()) {
            boolean frozen = getTarget() != null && hurtTime == 0 && isWatched();
            entityData.set(FROZEN, frozen);
            if (frozen) {
                getNavigation().stop();
                setDeltaMovement(0, Math.min(getDeltaMovement().y, 0), 0);
                setSpeed(0);
            }
        } else if (getRandom().nextInt(3) == 0) {
            level().addParticle(ParticleTypes.SMOKE, getRandomX(0.6), getRandomY(), getRandomZ(0.6), 0, 0.01, 0);
        }
        super.aiStep();
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || isStalkerFrozen();
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (isStalkerFrozen()) {
            return false;
        }
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0), this);
        }
        return hit;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isStalkerFrozen() ? null : ModSounds.get("mob.mist_stalker.ambient");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.get("mob.mist_stalker.hurt");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.get("mob.mist_stalker.death");
    }
}
