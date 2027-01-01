package io.github.keisereniessi.noctelia.client.render;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * One model class for every creature. The first half of each part name says how it moves
 * ("head__antlers" follows the look direction, "legA__leg_r" walks, "wingR__wing_r" flaps).
 */
public class BoxModel extends EntityModel<MobState> {
    private record Part(String anim, ModelPart model) {}

    private final List<Part> parts = new ArrayList<>();
    private final boolean hover;
    private final boolean fastWings;

    public BoxModel(ModelPart root, String[] names, boolean hover, boolean fastWings) {
        super(root);
        this.hover = hover;
        this.fastWings = fastWings;
        for (String name : names) {
            parts.add(new Part(name.substring(0, name.indexOf("__")), root.getChild(name)));
        }
    }

    @Override
    public void setupAnim(MobState state) {
        super.setupAnim(state);
        float walk = state.walkAnimationPos * 0.6662F;
        float speed = state.frozen ? 0.0F : Math.min(state.walkAnimationSpeed, 1.0F);
        float age = state.frozen ? 0.0F : state.ageInTicks;
        float breathe = Mth.sin(age * 0.067F) * 0.05F;
        float swing = Mth.sin(Mth.sqrt(state.attack) * Mth.PI);
        // 0 while the boss is still kneeling, 1 once he has fully risen
        float rise = state.intro > 0 ? Math.clamp((1.0F - state.intro / 185.0F - 0.35F) / 0.4F, 0.0F, 1.0F) : 1.0F;
        float bob = hover ? Mth.sin(age * 0.09F) * 1.2F : 0.0F;

        for (Part part : parts) {
            ModelPart m = part.model;
            switch (part.anim) {
                case "head" -> {
                    m.yRot += state.yRot * Mth.DEG_TO_RAD;
                    m.xRot += state.xRot * Mth.DEG_TO_RAD + (1.0F - rise) * 0.6F;
                }
                case "legA" -> m.xRot += Mth.cos(walk) * 1.2F * speed;
                case "legB" -> m.xRot += Mth.cos(walk + Mth.PI) * 1.2F * speed;
                case "armA" -> {
                    m.xRot += Mth.cos(walk + Mth.PI) * 0.9F * speed - swing * 1.8F;
                    m.zRot += breathe + 0.04F;
                    if (state.casting) {
                        m.xRot = -2.6F + Mth.sin(age * 0.45F) * 0.15F;
                        m.zRot = 0.35F;
                    }
                }
                case "armB" -> {
                    m.xRot += Mth.cos(walk) * 0.9F * speed - swing * 1.2F;
                    m.zRot -= breathe + 0.04F;
                    if (state.casting) {
                        m.xRot = -2.6F + Mth.cos(age * 0.45F) * 0.15F;
                        m.zRot = -0.35F;
                    }
                }
                case "wingR", "wingL" -> {
                    float side = part.anim.equals("wingR") ? 1.0F : -1.0F;
                    float flap = fastWings
                            ? Mth.sin(age * 1.3F) * 0.8F
                            : Mth.sin(age * (state.phase >= 3 ? 0.35F : 0.15F)) * 0.22F + 0.1F;
                    m.zRot += side * (flap - (1.0F - rise) * 1.1F);
                    m.yRot += side * (0.3F + (1.0F - rise) * 0.9F);
                }
                case "skA", "skB" -> {
                    float offset = part.anim.equals("skA") ? 0.0F : Mth.PI;
                    m.yRot += Mth.cos(walk * 2.0F + offset) * 0.35F * speed + Mth.sin(age * 0.08F + offset) * 0.03F;
                    m.y -= Math.max(0.0F, Mth.sin(walk * 2.0F + offset)) * 1.5F * speed;
                    m.xRot -= swing * 0.25F;
                }
                case "spin" -> {
                    m.yRot += age * (state.casting ? 0.35F : 0.08F);
                    m.y += Mth.sin(age * 0.12F) * 1.0F;
                }
                case "spinz" -> m.zRot += age * (state.casting ? 0.2F : 0.04F) * (state.phase >= 2 ? 2.0F : 1.0F);
                default -> m.y += breathe * 4.0F;
            }
            m.y += bob;
        }
    }
}
