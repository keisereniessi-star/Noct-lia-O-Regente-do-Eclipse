package io.github.keisereniessi.noctelia.entity;

import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.net.CutscenePayload;
import io.github.keisereniessi.noctelia.registry.ModEntities;
import io.github.keisereniessi.noctelia.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Vaelgar, the Eclipse Regent. Three phases, five telegraphed attacks, a damage cap per hit
 * and a shield phase that only falls when the four eclipse crystals are destroyed.
 */
public class Vaelgar extends Monster {
    public static final int INTRO_TICKS = 185;
    public static final int DEATH_TICKS = 140;
    public static final String SHIELD_TAG = "noctelia_shield";
    private static final float HIT_CAP = 22.0F;
    private static final Identifier ECLIPSE_EFFECT = Noctelia.id("eclipse");

    private static final EntityDataAccessor<Integer> PHASE =
            SynchedEntityData.defineId(Vaelgar.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> INTRO =
            SynchedEntityData.defineId(Vaelgar.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CASTING =
            SynchedEntityData.defineId(Vaelgar.class, EntityDataSerializers.BOOLEAN);

    private enum Attack { METEORS, SLAM, BEAM, SUMMON, GRAVITY }

    private final ServerBossEvent bossBar = new ServerBossEvent(UUID.randomUUID(),
            Component.translatable("entity.noctelia.vaelgar"), BossEvent.BossBarColor.PURPLE,
            BossEvent.BossBarOverlay.NOTCHED_10);
    private int attackCooldown = 60;
    private Attack current;
    private int attackTick;
    private final List<Vec3> marks = new ArrayList<>();
    private boolean shieldRaised;
    private final List<UUID> crystals = new ArrayList<>();
    private int lonelyTicks;

    public Vaelgar(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 1500;
        setPersistenceRequired();
        bossBar.setDarkenScreen(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 700.0).add(Attributes.ATTACK_DAMAGE, 18.0)
                .add(Attributes.ARMOR, 14.0).add(Attributes.ARMOR_TOUGHNESS, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.STEP_HEIGHT, 1.5);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PHASE, 1);
        builder.define(INTRO, INTRO_TICKS);
        builder.define(CASTING, false);
    }

    public int getPhase() {
        return entityData.get(PHASE);
    }

    public int getIntroTicks() {
        return entityData.get(INTRO);
    }

    public boolean isCasting() {
        return entityData.get(CASTING);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 24.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || getIntroTicks() > 0;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        bossBar.setProgress(getHealth() / getMaxHealth());
        if (getIntroTicks() > 0) {
            tickIntro(level);
            return;
        }
        if (checkAbandoned(level)) {
            return;
        }
        updatePhase(level);
        if (shieldRaised) {
            tickShield(level);
        }
        LivingEntity target = getTarget();
        if (target == null) {
            return;
        }
        if (tickCount % 60 == 0 && distanceToSqr(target) > 400) {
            Teleports.tryStandAt(this, level, target.getX() + 3, target.getY() + 1, target.getZ() + 3);
        }
        if (current != null) {
            tickAttack(level, target);
        } else if (--attackCooldown <= 0) {
            startAttack(level, target);
        }
    }

    private void tickIntro(ServerLevel level) {
        int left = getIntroTicks() - 1;
        entityData.set(INTRO, left);
        if (left == INTRO_TICKS - 3) {
            for (ServerPlayer player : nearbyPlayers(level, 48)) {
                PacketDistributor.sendToPlayer(player, new CutscenePayload(getId(), 0, INTRO_TICKS - 8));
                player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, INTRO_TICKS + 20, 4, false, false));
            }
            playSound(SoundEvents.END_PORTAL_SPAWN, 3.0F, 0.6F);
        }
        double spread = 6.0 * left / INTRO_TICKS + 0.5;
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 2.5, getZ(), 30, spread, spread * 0.6, spread, 0.05);
        if (left % 30 == 0) {
            level.sendParticles(ParticleTypes.SONIC_BOOM, getX(), getY() + 3, getZ(), 1, 0, 0, 0, 0);
            playSound(ModSounds.get("mob.vaelgar.ambient"), 3.0F, 0.6F + (INTRO_TICKS - left) / 400.0F);
        }
        if (left == 0) {
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1, getZ(), 3, 1.5, 0.5, 1.5, 0);
            playSound(SoundEvents.ENDER_DRAGON_GROWL, 4.0F, 0.6F);
        }
    }

    private boolean checkAbandoned(ServerLevel level) {
        if (nearbyPlayers(level, 80).isEmpty()) {
            if (++lonelyTicks == 600) {
                setHealth(getMaxHealth());
                entityData.set(PHASE, 1);
                shieldRaised = false;
                removeCrystals(level);
                current = null;
                entityData.set(CASTING, false);
            }
            return true;
        }
        lonelyTicks = 0;
        return false;
    }

    private List<ServerPlayer> nearbyPlayers(ServerLevel level, double range) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : level.players()) {
            if (p.isAlive() && !p.isSpectator() && p.distanceToSqr(this) < range * range) {
                out.add(p);
            }
        }
        return out;
    }

    private void updatePhase(ServerLevel level) {
        float ratio = getHealth() / getMaxHealth();
        int phase = getPhase();
        if (phase == 1 && ratio <= 0.66F) {
            entityData.set(PHASE, 2);
            announce(level, "noctelia.boss.phase2");
            raiseShield(level);
        } else if (phase == 2 && ratio <= 0.33F) {
            entityData.set(PHASE, 3);
            announce(level, "noctelia.boss.phase3");
            var speed = getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) {
                speed.setBaseValue(0.34);
            }
        }
        if (getPhase() == 3 && tickCount % 20 == 0) {
            for (ServerPlayer p : nearbyPlayers(level, 48)) {
                p.addPostEffect(ECLIPSE_EFFECT);
            }
        }
    }

    private void announce(ServerLevel level, String key) {
        for (ServerPlayer p : nearbyPlayers(level, 64)) {
            p.sendSystemMessage(Component.translatable(key));
        }
        playSound(SoundEvents.ENDER_DRAGON_GROWL, 4.0F, 0.5F);
    }

    private void raiseShield(ServerLevel level) {
        shieldRaised = true;
        crystals.clear();
        int[][] offsets = {{9, 0}, {-9, 0}, {0, 9}, {0, -9}};
        for (int[] o : offsets) {
            BlockPos pos = blockPosition().offset(o[0], 2, o[1]);
            EndCrystal crystal = new EndCrystal(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            crystal.setShowBottom(false);
            crystal.getPersistentData().putBoolean(SHIELD_TAG, true);
            level.addFreshEntity(crystal);
            crystals.add(crystal.getUUID());
        }
    }

    private void tickShield(ServerLevel level) {
        if (tickCount % 10 != 0) {
            return;
        }
        int alive = 0;
        for (EndCrystal c : level.getEntitiesOfClass(EndCrystal.class, getBoundingBox().inflate(40.0))) {
            if (crystals.contains(c.getUUID())) {
                c.setBeamTarget(blockPosition().above(2));
                alive++;
            }
        }
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 2.5, getZ(), 12, 1.4, 1.8, 1.4, 0.01);
        if (alive == 0) {
            shieldRaised = false;
            announce(level, "noctelia.boss.shield_down");
        }
    }

    private void removeCrystals(ServerLevel level) {
        for (EndCrystal c : level.getEntitiesOfClass(EndCrystal.class, getBoundingBox().inflate(64.0))) {
            if (crystals.contains(c.getUUID())) {
                c.discard();
            }
        }
        crystals.clear();
    }

    private void startAttack(ServerLevel level, LivingEntity target) {
        Attack[] all = Attack.values();
        current = all[getRandom().nextInt(all.length)];
        if (current == Attack.SLAM && distanceToSqr(target) > 100) {
            current = Attack.METEORS;
        }
        if (current == Attack.SUMMON
                && level.getEntitiesOfClass(Monster.class, getBoundingBox().inflate(24.0), m -> m != this).size() >= 5) {
            current = Attack.BEAM;
        }
        attackTick = 0;
        marks.clear();
        entityData.set(CASTING, true);
        swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
    }

    private void finishAttack() {
        current = null;
        entityData.set(CASTING, false);
        attackCooldown = switch (getPhase()) {
            case 1 -> 70;
            case 2 -> 55;
            default -> 35;
        };
    }

    private void tickAttack(ServerLevel level, LivingEntity target) {
        int t = attackTick++;
        switch (current) {
            case METEORS -> meteors(level, t);
            case SLAM -> slam(level, t);
            case BEAM -> beam(level, target, t);
            case SUMMON -> summon(level, t);
            case GRAVITY -> gravity(level, t);
        }
    }

    private void hit(ServerLevel level, LivingEntity victim, float amount) {
        victim.hurtServer(level, damageSources().indirectMagic(this, this), amount);
    }

    private boolean isVictim(Entity e) {
        return e instanceof Player p && !p.isCreative() && !p.isSpectator();
    }

    private void meteors(ServerLevel level, int t) {
        if (t == 0) {
            playSound(ModSounds.get("vaelgar.meteor"), 3.0F, 1.0F);
            for (ServerPlayer p : nearbyPlayers(level, 40)) {
                marks.add(p.position());
                for (int i = 0; i < getPhase() + 2; i++) {
                    marks.add(p.position().add(getRandom().nextInt(13) - 6, 0, getRandom().nextInt(13) - 6));
                }
            }
        }
        for (Vec3 m : marks) {
            if (t < 34) {
                for (int i = 0; i < 6; i++) {
                    double a = (i / 6.0) * Math.PI * 2 + t * 0.3;
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.x + Math.cos(a) * 2, m.y + 0.2, m.z + Math.sin(a) * 2, 1, 0, 0, 0, 0);
                }
                double fall = m.y + (34 - t) * 0.6;
                level.sendParticles(ParticleTypes.FLAME, m.x, fall, m.z, 6, 0.2, 0.2, 0.2, 0.01);
            } else if (t == 34) {
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, m.x, m.y + 0.5, m.z, 1, 0, 0, 0, 0);
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(m, m).inflate(2.5, 2.0, 2.5), this::isVictim)) {
                    hit(level, v, 16.0F);
                    v.igniteForSeconds(3);
                }
            }
        }
        if (t == 34) {
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 3.0F, 0.8F);
            finishAttack();
        }
    }

    private void slam(ServerLevel level, int t) {
        if (t == 0) {
            playSound(ModSounds.get("vaelgar.slam"), 3.0F, 0.8F);
            setDeltaMovement(0, 0.8, 0);
            syncVelocity = true;
        }
        if (t >= 16) {
            double radius = (t - 16) * 0.9 + 1.0;
            int points = (int) (radius * 8);
            for (int i = 0; i < points; i++) {
                double a = (i / (double) points) * Math.PI * 2;
                level.sendParticles(ParticleTypes.SCULK_SOUL, getX() + Math.cos(a) * radius, getY() + 0.2, getZ() + Math.sin(a) * radius, 1, 0, 0, 0, 0);
            }
            for (ServerPlayer p : nearbyPlayers(level, radius + 1.0)) {
                double d = Math.sqrt(p.distanceToSqr(this));
                // the wave only hits players standing on the ground: jumping over it works
                if (d > radius - 1.0 && p.onGround() && isVictim(p)) {
                    hit(level, p, 14.0F);
                    p.push(0, 0.9, 0);
                    p.syncVelocity = true;
                }
            }
        }
        if (t >= 30) {
            finishAttack();
        }
    }

    private void beam(ServerLevel level, LivingEntity target, int t) {
        Vec3 from = new Vec3(getX(), getY() + 4.0, getZ());
        if (t == 0) {
            playSound(SoundEvents.WARDEN_SONIC_CHARGE, 3.0F, 0.9F);
        }
        if (t <= 24) {
            marks.clear();
            marks.add(target.position().add(0, 1.0, 0));
        }
        if (marks.isEmpty()) {
            finishAttack();
            return;
        }
        Vec3 dir = marks.get(0).subtract(from).normalize();
        getLookControl().setLookAt(marks.get(0).x, marks.get(0).y, marks.get(0).z);
        if (t < 32) {
            for (int i = 2; i < 40; i += 2) {
                Vec3 p = from.add(dir.scale(i));
                level.sendParticles(ParticleTypes.WITCH, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }
        } else if (t == 32) {
            playSound(ModSounds.get("vaelgar.beam"), 3.0F, 1.0F);
            for (int i = 1; i < 40; i++) {
                Vec3 p = from.add(dir.scale(i));
                level.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(0.9), this::isVictim)) {
                    hit(level, v, 20.0F);
                }
            }
        } else if (t > 40) {
            finishAttack();
        }
    }

    private void summon(ServerLevel level, int t) {
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 10, 3.0, 0.2, 3.0, 0.01);
        if (t == 20) {
            for (int i = 0; i < 1 + getPhase(); i++) {
                BlockPos pos = blockPosition().offset(getRandom().nextInt(11) - 5, 1, getRandom().nextInt(11) - 5);
                EntityType<? extends Monster> type = getRandom().nextBoolean()
                        ? ModEntities.MIST_STALKER.get() : ModEntities.ABYSS_WEAVER.get();
                type.spawn(level, pos, EntitySpawnReason.MOB_SUMMONED);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 40, 0.4, 0.8, 0.4, 0.05);
            }
            playSound(ModSounds.get("altar.call"), 3.0F, 0.8F);
            finishAttack();
        }
    }

    private void gravity(ServerLevel level, int t) {
        if (t == 0) {
            playSound(SoundEvents.PORTAL_TRIGGER, 3.0F, 0.6F);
            for (ServerPlayer p : nearbyPlayers(level, 24)) {
                p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
            }
        }
        level.sendParticles(ParticleTypes.PORTAL, getX(), getY() + 2.5, getZ(), 40, 0.5, 0.5, 0.5, 2.0);
        for (ServerPlayer p : nearbyPlayers(level, 24)) {
            if (isVictim(p)) {
                Vec3 pull = position().add(0, 1, 0).subtract(p.position()).normalize().scale(0.085);
                p.push(pull.x, pull.y * 0.3, pull.z);
                p.syncVelocity = true;
            }
        }
        if (t == 60) {
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 3.0F, 0.5F);
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1, getZ(), 4, 2.0, 1.0, 2.0, 0);
            for (ServerPlayer p : nearbyPlayers(level, 7)) {
                if (isVictim(p)) {
                    hit(level, p, 18.0F);
                }
            }
            finishAttack();
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurtServer(level, source, amount);
        }
        if (getIntroTicks() > 0 || source.getEntity() == this) {
            return false;
        }
        if (shieldRaised) {
            playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, 0.5F);
            return false;
        }
        return super.hurtServer(level, source, Math.min(amount, HIT_CAP));
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel level) {
            removeCrystals(level);
            for (ServerPlayer p : level.players()) {
                p.removePostEffect(ECLIPSE_EFFECT);
            }
            for (ServerPlayer p : nearbyPlayers(level, 64)) {
                PacketDistributor.sendToPlayer(p, new CutscenePayload(getId(), 1, DEATH_TICKS - 5));
                p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, DEATH_TICKS, 4, false, false));
            }
            announce(level, "noctelia.boss.defeated");
        }
    }

    @Override
    protected void tickDeath() {
        deathTime++;
        if (level() instanceof ServerLevel level) {
            setDeltaMovement(0, deathTime < 100 ? 0.03 : 0, 0);
            level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 2.5, getZ(), deathTime / 6, 0.8, 1.6, 0.8, 0.15);
            if (deathTime % 20 == 0) {
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 2, getZ(), 1, 1.0, 1.0, 1.0, 0);
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.5F + deathTime / 200.0F);
            }
            if (deathTime >= DEATH_TICKS && !isRemoved()) {
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 2, getZ(), 8, 2.0, 2.0, 2.0, 0);
                playSound(SoundEvents.TOTEM_USE, 3.0F, 0.8F);
                remove(Entity.RemovalReason.KILLED);
            }
        }
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (level() instanceof ServerLevel level && reason.shouldDestroy()) {
            removeCrystals(level);
            for (ServerPlayer p : level.players()) {
                p.removePostEffect(ECLIPSE_EFFECT);
            }
        }
        bossBar.removeAllPlayers();
        super.remove(reason);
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
        player.removePostEffect(ECLIPSE_EFFECT);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Phase", getPhase());
        output.putInt("Intro", getIntroTicks());
        output.putBoolean("Shield", shieldRaised);
        output.putString("Crystals", String.join(",", crystals.stream().map(UUID::toString).toList()));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        entityData.set(PHASE, input.getIntOr("Phase", 1));
        entityData.set(INTRO, input.getIntOr("Intro", 0));
        shieldRaised = input.getBooleanOr("Shield", false);
        crystals.clear();
        for (String s : input.getStringOr("Crystals", "").split(",")) {
            if (!s.isEmpty()) {
                crystals.add(UUID.fromString(s));
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.get("mob.vaelgar.ambient");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.get("mob.vaelgar.hurt");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.get("mob.vaelgar.death");
    }

    @Override
    protected float getSoundVolume() {
        return 3.0F;
    }
}
