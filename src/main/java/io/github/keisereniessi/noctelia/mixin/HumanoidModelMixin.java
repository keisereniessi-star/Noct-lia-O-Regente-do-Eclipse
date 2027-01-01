package io.github.keisereniessi.noctelia.mixin;

import io.github.keisereniessi.noctelia.client.anim.Animations;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Richer player movement: breathing, leaning into a sprint and flailing while in the air. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart body;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void noctelia$animate(HumanoidRenderState state, CallbackInfo ci) {
        if (state.isPassenger || state.isVisuallySwimming || state.isFallFlying || state.deathTime > 0) {
            return;
        }
        float age = state.ageInTicks;
        float speed = Math.min(state.walkAnimationSpeed, 1.0F);
        Float air = state.getRenderData(Animations.AIR);
        Float sprint = state.getRenderData(Animations.SPRINT);
        Float fall = state.getRenderData(Animations.FALL);

        if (!state.isCrouching && !state.isUsingItem) {
            float calm = 1.0F - speed;
            float breathe = Mth.sin(age * 0.08F);
            rightArm.zRot += (breathe * 0.04F + 0.02F) * calm;
            leftArm.zRot -= (breathe * 0.04F + 0.02F) * calm;
            head.y += breathe * 0.12F * calm;
            rightArm.y += breathe * 0.22F * calm;
            leftArm.y += breathe * 0.22F * calm;

            if (sprint != null && sprint > 0.01F) {
                // lean forward from the shoulders and keep the legs under the hips
                float lean = 0.24F * sprint;
                float bounce = Math.abs(Mth.sin(state.walkAnimationPos * 0.6662F)) * 0.7F * sprint;
                body.xRot += lean;
                rightLeg.z += 12.0F * Mth.sin(lean);
                leftLeg.z += 12.0F * Mth.sin(lean);
                head.y += bounce;
                body.y += bounce;
                rightArm.y += bounce;
                leftArm.y += bounce;
                rightArm.xRot *= 1.0F + 0.35F * sprint;
                leftArm.xRot *= 1.0F + 0.35F * sprint;
                rightArm.zRot += 0.12F * sprint;
                leftArm.zRot -= 0.12F * sprint;
            }
        }
        if (air != null && air > 0.01F) {
            float falling = fall == null ? 0.0F : Math.clamp(-fall - 0.3F, 0.0F, 1.0F);
            float flail = Mth.sin(age * 1.1F) * 0.6F * falling;
            rightArm.zRot += air * (0.35F + falling * 1.4F) + flail * air;
            leftArm.zRot -= air * (0.35F + falling * 1.4F) + flail * air;
            rightArm.xRot -= air * 0.35F;
            leftArm.xRot -= air * 0.35F;
            rightLeg.xRot += air * (0.25F + flail * 0.5F);
            leftLeg.xRot -= air * (0.18F + flail * 0.5F);
        }
    }
}
