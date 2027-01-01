package io.github.keisereniessi.noctelia.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.entity.MistStalker;
import io.github.keisereniessi.noctelia.entity.Vaelgar;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/** Renderer shared by all Noctelia creatures. */
public class MobRendererNoc<T extends Mob> extends MobRenderer<T, MobState, BoxModel> {
    private final Identifier texture;
    private final float size;

    public MobRendererNoc(EntityRendererProvider.Context context, BoxModel model, String name, float shadow,
                          float size, boolean glow) {
        super(context, model, shadow);
        this.texture = Noctelia.id("textures/entity/" + name + ".png");
        this.size = size;
        if (glow) {
            addLayer(new Glow(this, Noctelia.id("textures/entity/" + name + "_glow.png")));
        }
    }

    private static final class Glow extends EyesLayer<MobState, BoxModel> {
        private final RenderType type;

        Glow(RenderLayerParent<MobState, BoxModel> parent, Identifier texture) {
            super(parent);
            this.type = RenderTypes.eyes(texture);
        }

        @Override
        public RenderType renderType() {
            return type;
        }
    }

    @Override
    public MobState createRenderState() {
        return new MobState();
    }

    @Override
    public void extractRenderState(T entity, MobState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.attack = entity.getSwingAnimation(partialTick);
        state.dying = entity.deathTime > 0;
        state.frozen = entity instanceof MistStalker stalker && stalker.isStalkerFrozen();
        if (entity instanceof Vaelgar boss) {
            state.phase = boss.getPhase();
            state.casting = boss.isCasting();
            state.intro = boss.getIntroTicks() > 0 ? Math.max(0.0F, boss.getIntroTicks() - partialTick) : 0.0F;
        }
    }

    @Override
    public Identifier getTextureLocation(MobState state) {
        return texture;
    }

    @Override
    protected void scale(MobState state, PoseStack poseStack) {
        poseStack.scale(size, size, size);
    }

    /** The boss does not tip over when he dies: he trembles upright and sinks into the ground. */
    @Override
    protected float getFlipDegrees() {
        return size > 1.6F ? 0.0F : 90.0F;
    }

    @Override
    protected boolean isShaking(MobState state) {
        return (size > 1.6F && state.dying) || super.isShaking(state);
    }

    @Override
    protected void setupRotations(MobState state, PoseStack poseStack, float bodyRot, float entityScale) {
        super.setupRotations(state, poseStack, bodyRot, entityScale);
        if (size > 1.6F && state.deathTime > 0) {
            poseStack.translate(0.0F, -Math.max(0.0F, state.deathTime - 60.0F) / 80.0F * 3.0F, 0.0F);
        }
    }
}
