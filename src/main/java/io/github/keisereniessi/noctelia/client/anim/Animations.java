package io.github.keisereniessi.noctelia.client.anim;

import io.github.keisereniessi.noctelia.Noctelia;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;

/** Data the extra player and animal animations need, gathered when an entity is prepared for drawing. */
public final class Animations {
    private Animations() {}

    /** 0 on the ground, 1 fully in the air (eased so jumps blend in). */
    public static final ContextKey<Float> AIR = new ContextKey<>(Noctelia.id("air"));
    /** Vertical speed in blocks per tick. */
    public static final ContextKey<Float> FALL = new ContextKey<>(Noctelia.id("fall"));
    public static final ContextKey<Float> SPRINT = new ContextKey<>(Noctelia.id("sprint"));
    public static final ContextKey<Boolean> ANIMAL = new ContextKey<>(Noctelia.id("animal"));

    private static final class Smooth {
        float air;
        float sprint;
    }

    private static final Map<LivingEntity, Smooth> STATE = new WeakHashMap<>();

    public static void extract(LivingEntity entity, net.minecraft.client.renderer.entity.state.LivingEntityRenderState state) {
        state.setRenderData(ANIMAL, entity instanceof Animal);
        if (!(entity instanceof Avatar)) {
            return;
        }
        Smooth smooth = STATE.computeIfAbsent(entity, e -> new Smooth());
        float step = Math.clamp(Minecraft.getInstance().getDeltaTracker().getRealtimeDeltaTicks() * 0.3F, 0.0F, 1.0F);
        boolean airborne = !entity.onGround() && !entity.isInWater() && !entity.isPassenger() && !entity.isFallFlying()
                && !entity.onClimbable() && !(entity instanceof Player player && player.getAbilities().flying);
        smooth.air = Mth.lerp(step, smooth.air, airborne ? 1.0F : 0.0F);
        smooth.sprint = Mth.lerp(step, smooth.sprint, entity.isSprinting() && !entity.isInWater() ? 1.0F : 0.0F);
        state.setRenderData(AIR, smooth.air);
        state.setRenderData(SPRINT, smooth.sprint);
        state.setRenderData(FALL, (float) entity.getDeltaMovement().y);
    }
}
