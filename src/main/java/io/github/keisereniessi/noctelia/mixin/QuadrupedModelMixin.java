package io.github.keisereniessi.noctelia.mixin;

import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Idle four-legged animals look around and tilt their heads. */
@Mixin(QuadrupedModel.class)
public abstract class QuadrupedModelMixin {
    @Shadow @Final protected ModelPart head;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)V", at = @At("TAIL"))
    private void noctelia$curious(LivingEntityRenderState state, CallbackInfo ci) {
        float calm = 1.0F - Math.min(state.walkAnimationSpeed * 4.0F, 1.0F);
        if (calm <= 0.0F || state.deathTime > 0) {
            return;
        }
        // every animal starts its gestures at a different moment
        float time = state.ageInTicks + (float) (state.x * 13.0 + state.z * 7.0) % 200.0F;
        float look = Math.clamp(Mth.sin(time * 0.021F) * 2.0F - 0.6F, 0.0F, 1.0F);
        float tilt = Math.clamp(Mth.sin(time * 0.013F + 2.0F) * 3.0F - 2.0F, 0.0F, 1.0F);
        head.yRot += Mth.sin(time * 0.055F) * 0.45F * look * calm;
        head.zRot += 0.35F * tilt * calm;
    }
}
