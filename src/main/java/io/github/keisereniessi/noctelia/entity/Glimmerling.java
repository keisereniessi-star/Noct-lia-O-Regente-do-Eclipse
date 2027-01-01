package io.github.keisereniessi.noctelia.entity;

import io.github.keisereniessi.noctelia.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Little floating spirit that lights the way (grants night vision to players around it). */
public class Glimmerling extends PathfinderMob {
    public Glimmerling(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl<>(this, 20, true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 8.0)
                .add(Attributes.FLYING_SPEED, 0.45).add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new FlyingPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new Drift());
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10.0F));
    }

    /** Wanders through the air, staying a few blocks above the ground. */
    private class Drift extends Goal {
        Drift() {
            setFlags(java.util.EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return getNavigation().isDone() && getRandom().nextInt(reducedTickDelay(20)) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return !getNavigation().isDone();
        }

        @Override
        public void start() {
            BlockPos base = blockPosition();
            BlockPos target = base.offset(getRandom().nextInt(13) - 6, getRandom().nextInt(7) - 3, getRandom().nextInt(13) - 6);
            int height = 0;
            while (height < 8 && level().getBlockState(target.below(height + 1)).isAir()) {
                height++;
            }
            if (height >= 8) {
                target = target.below(4);
            }
            if (level().getBlockState(target).isAir()) {
                getNavigation().moveTo(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, 1.0);
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        Vec3 motion = getDeltaMovement();
        if (!onGround() && motion.y < 0) {
            setDeltaMovement(motion.multiply(1.0, 0.6, 1.0));
        }
        if (level() instanceof ServerLevel server && tickCount % 100 == 0) {
            for (Player player : server.getEntitiesOfClass(Player.class, getBoundingBox().inflate(8.0))) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 320, 0, true, false));
            }
        }
        if (level().isClientSide() && getRandom().nextInt(4) == 0) {
            level().addParticle(ParticleTypes.END_ROD, getRandomX(0.5), getRandomY(), getRandomZ(0.5), 0, -0.01, 0);
        }
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.get("mob.glimmerling.ambient");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.get("mob.glimmerling.hurt");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.get("mob.glimmerling.death");
    }

    @Override
    protected float getSoundVolume() {
        return 0.5F;
    }
}
