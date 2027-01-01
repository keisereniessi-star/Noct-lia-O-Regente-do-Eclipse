package io.github.keisereniessi.noctelia.entity;

import io.github.keisereniessi.noctelia.registry.ModEntities;
import io.github.keisereniessi.noctelia.registry.ModSounds;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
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
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Mini boss that guards the eclipse temples. */
public class EclipseHerald extends Monster {
    private final ServerBossEvent bossBar = new ServerBossEvent(UUID.randomUUID(),
            Component.translatable("entity.noctelia.eclipse_herald"), BossEvent.BossBarColor.PURPLE,
            BossEvent.BossBarOverlay.PROGRESS);
    private int boltCooldown = 50;
    private int summonCooldown = 200;
    private int blinkCooldown = 100;

    public EclipseHerald(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 120;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 180.0).add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.ARMOR, 8.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.FOLLOW_RANGE, 32.0).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        bossBar.setProgress(getHealth() / getMaxHealth());
        LivingEntity target = getTarget();
        if (target == null) {
            return;
        }
        if (--boltCooldown <= 0) {
            boltCooldown = getHealth() < getMaxHealth() / 2 ? 30 : 50;
            shootAt(level, target);
        }
        if (--summonCooldown <= 0) {
            summonCooldown = 400;
            if (level.getEntitiesOfClass(MistStalker.class, getBoundingBox().inflate(20.0)).size() < 2) {
                for (int i = 0; i < 2; i++) {
                    BlockPos pos = blockPosition().offset(i == 0 ? 3 : -3, 0, getRandom().nextInt(5) - 2);
                    ModEntities.MIST_STALKER.get().spawn(level, pos, EntitySpawnReason.MOB_SUMMONED);
                    level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX(), pos.getY() + 1, pos.getZ(), 20, 0.3, 0.8, 0.3, 0.02);
                }
            }
        }
        if (--blinkCooldown <= 0 && (distanceToSqr(target) > 144 || distanceToSqr(target) < 6)) {
            blinkCooldown = 90;
            blinkNear(level, target);
        }
    }

    private void shootAt(ServerLevel level, LivingEntity target) {
        EclipseBolt bolt = ModEntities.ECLIPSE_BOLT.get().create(level, EntitySpawnReason.MOB_SUMMONED);
        if (bolt == null) {
            return;
        }
        Vec3 from = new Vec3(getX(), getY() + 2.0, getZ());
        Vec3 to = new Vec3(target.getX(), target.getY(0.5), target.getZ()).subtract(from);
        bolt.setPos(from.x, from.y, from.z);
        bolt.setOwner(this);
        bolt.shoot(to.x, to.y, to.z, 1.1F, 1.5F);
        level.addFreshEntity(bolt);
        playSound(ModSounds.get("scepter.cast"), 1.0F, 0.8F);
    }

    private void blinkNear(ServerLevel level, LivingEntity target) {
        for (int attempt = 0; attempt < 12; attempt++) {
            double x = target.getX() + (getRandom().nextDouble() - 0.5) * 10;
            double z = target.getZ() + (getRandom().nextDouble() - 0.5) * 10;
            double y = target.getY() + 1;
            if (Teleports.tryStandAt(this, level, x, y, z)) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1, getZ(), 30, 0.4, 1.0, 0.4, 0.02);
                playSound(ModSounds.get("mob.eclipse_herald.ambient"), 1.0F, 1.4F);
                return;
            }
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossBar.removePlayer(player);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.get("mob.eclipse_herald.ambient");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.get("mob.eclipse_herald.hurt");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.get("mob.eclipse_herald.death");
    }
}
