package io.github.keisereniessi.noctelia.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.keisereniessi.noctelia.client.anim.Animations;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Animals breathe, waddle and hop a little as they walk. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void noctelia$extract(LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo ci) {
        Animations.extract(entity, state);
    }

    @Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
            at = @At("TAIL"))
    private void noctelia$waddle(LivingEntityRenderState state, PoseStack poseStack, float bodyRot, float scale, CallbackInfo ci) {
        if (!Boolean.TRUE.equals(state.getRenderData(Animations.ANIMAL)) || state.deathTime > 0) {
            return;
        }
        float speed = Math.min(state.walkAnimationSpeed, 1.0F);
        if (speed > 0.02F) {
            float step = Mth.sin(state.walkAnimationPos * 0.6662F);
            poseStack.translate(0.0F, Math.abs(step) * (state.isBaby ? 0.11F : 0.06F) * speed, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(step * 3.5F * speed));
        }
        float breathe = Mth.sin(state.ageInTicks * 0.09F) * 0.014F;
        poseStack.scale(1.0F - breathe * 0.4F, 1.0F + breathe, 1.0F - breathe * 0.4F);
    }
}
