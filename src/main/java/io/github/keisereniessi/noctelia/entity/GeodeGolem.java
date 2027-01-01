package io.github.keisereniessi.noctelia.entity;

import io.github.keisereniessi.noctelia.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;

/** Slow crystal guardian with a ground slam. Neutral until provoked. */
public class GeodeGolem extends Monster {
    private int slamCooldown = 80;
    private int slamDelay;

    public GeodeGolem(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 90.0).add(Attributes.ATTACK_DAMAGE, 11.0)
                .add(Attributes.ARMOR, 12.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
                .add(Attributes.MOVEMENT_SPEED, 0.21).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        LivingEntity target = getTarget();
        if (slamCooldown > 0) {
            slamCooldown--;
        }
        if (slamDelay > 0 && --slamDelay == 0) {
            slam(level);
        } else if (target != null && slamCooldown == 0 && onGround() && distanceToSqr(target) < 36.0) {
            slamCooldown = 140;
            slamDelay = 14;
            swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
            playSound(ModSounds.get("mob.geode_golem.ambient"), 1.5F, 0.7F);
        }
    }

    private void slam(ServerLevel level) {
        playSound(ModSounds.get("vaelgar.slam"), 1.2F, 1.3F);
        level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.2, getZ(), 8, 2.0, 0.1, 2.0, 0.0);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(5.0, 1.0, 5.0),
                e -> e != this && !(e instanceof GeodeGolem))) {
            if (victim.hurtServer(level, damageSources().mobAttack(this), 9.0F)) {
                victim.push(0.0, 0.75, 0.0);
                victim.syncVelocity = true;
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.get("mob.geode_golem.ambient");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.get("mob.geode_golem.hurt");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.get("mob.geode_golem.death");
    }
}
