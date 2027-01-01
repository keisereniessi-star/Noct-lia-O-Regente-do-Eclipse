package io.github.keisereniessi.noctelia.entity;

import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** Miniature black hole created by the Eclipse Scepter: drags everything in, then implodes. */
public class SingularityEntity extends Entity {
    private static final int LIFE = 70;
    private UUID owner;

    public SingularityEntity(EntityType<? extends SingularityEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
        this.noPhysics = true;
    }

    public void setOwnerId(UUID owner) {
        this.owner = owner;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            for (int i = 0; i < 8; i++) {
                double a = random.nextDouble() * Math.PI * 2;
                double r = 1.0 + random.nextDouble() * 2.5;
                double h = random.nextDouble() * 2 - 1;
                level().addParticle(ParticleTypes.PORTAL, getX(), getY(), getZ(), Math.cos(a) * r, h, Math.sin(a) * r);
            }
            level().addParticle(ParticleTypes.SQUID_INK, getX(), getY(), getZ(), 0, 0, 0);
            return;
        }
        ServerLevel server = (ServerLevel) level();
        for (Entity other : server.getEntities(this, getBoundingBox().inflate(9.0))) {
            boolean isOwner = owner != null && owner.equals(other.getUUID());
            if (isOwner || other instanceof Player p && (p.isCreative() || p.isSpectator())) {
                continue;
            }
            if (other instanceof LivingEntity || other instanceof ItemEntity) {
                Vec3 pull = position().subtract(other.position());
                double d = Math.max(1.0, pull.length());
                double strength = other instanceof Vaelgar ? 0.01 : 0.14;
                other.push(pull.x / d * strength, pull.y / d * strength + 0.03, pull.z / d * strength);
                other.syncVelocity = true;
            }
        }
        if (tickCount >= LIFE) {
            Entity source = owner == null ? null : server.getPlayerByUUID(owner);
            for (LivingEntity victim : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4.0))) {
                if (source != victim) {
                    victim.hurtServer(server, damageSources().indirectMagic(this, source == null ? this : source), 22.0F);
                }
            }
            server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.6F);
            discard();
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
}
