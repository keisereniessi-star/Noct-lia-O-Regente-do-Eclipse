package io.github.keisereniessi.noctelia.item;

import io.github.keisereniessi.noctelia.entity.SingularityEntity;
import io.github.keisereniessi.noctelia.registry.ModEntities;
import io.github.keisereniessi.noctelia.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Vaelgar's drop. Right click: singularity. Sneak + right click: eclipse leap. */
public class EclipseScepterItem extends Item {
    public EclipseScepterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }
        if (player.isShiftKeyDown()) {
            Vec3 look = player.getLookAngle();
            player.setDeltaMovement(look.x * 2.2, Math.max(0.5, look.y * 1.8), look.z * 2.2);
            player.resetFallDistance();
            if (level instanceof ServerLevel server) {
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, false, false));
                server.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1, player.getZ(), 60, 0.4, 0.8, 0.4, 0.1);
            }
            player.getCooldowns().addCooldown(stack, 60);
            return InteractionResult.SUCCESS;
        }
        if (level instanceof ServerLevel server) {
            Vec3 from = player.getEyePosition();
            Vec3 to = from.add(player.getLookAngle().scale(28));
            BlockHitResult hit = server.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            Vec3 spot = hit.getLocation().subtract(player.getLookAngle().scale(0.8)).add(0, 1.2, 0);
            SingularityEntity singularity = ModEntities.SINGULARITY.get().create(server, EntitySpawnReason.TRIGGERED);
            if (singularity != null) {
                singularity.setPos(spot.x, spot.y, spot.z);
                singularity.setOwnerId(player.getUUID());
                server.addFreshEntity(singularity);
                server.playSound(null, player.blockPosition(), ModSounds.get("scepter.cast"), SoundSource.PLAYERS, 1.5F, 1.0F);
            }
        }
        player.getCooldowns().addCooldown(stack, 160);
        return InteractionResult.SUCCESS;
    }
}
