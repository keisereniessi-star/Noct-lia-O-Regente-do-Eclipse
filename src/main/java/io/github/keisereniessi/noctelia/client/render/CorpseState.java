package io.github.keisereniessi.noctelia.client.render;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class CorpseState extends EntityRenderState {
    public final AvatarRenderState body = new AvatarRenderState();
    public float yaw;
}
