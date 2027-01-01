package io.github.keisereniessi.noctelia.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.keisereniessi.noctelia.entity.CorpseEntity;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

/** Draws the fallen player lying on their back, with their own skin. */
public class CorpseRenderer extends EntityRenderer<CorpseEntity, CorpseState> {
    private final PlayerModel wide;
    private final PlayerModel slim;

    public CorpseRenderer(EntityRendererProvider.Context context) {
        super(context);
        wide = new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false);
        slim = new PlayerModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        shadowRadius = 0.6F;
    }

    @Override
    public CorpseState createRenderState() {
        return new CorpseState();
    }

    @Override
    public void extractRenderState(CorpseEntity corpse, CorpseState state, float partialTick) {
        super.extractRenderState(corpse, state, partialTick);
        state.yaw = corpse.getYRot();
        UUID owner = corpse.ownerId();
        PlayerSkin skin = null;
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (owner != null && connection != null) {
            PlayerInfo info = connection.getPlayerInfo(owner);
            if (info != null) {
                skin = info.getSkin();
            }
        }
        if (skin == null) {
            skin = DefaultPlayerSkin.get(owner == null ? new UUID(0L, 0L) : owner);
        }
        state.body.skin = skin;
        state.body.showHat = true;
        state.body.showJacket = true;
        state.body.showLeftPants = true;
        state.body.showRightPants = true;
        state.body.showLeftSleeve = true;
        state.body.showRightSleeve = true;
    }

    @Override
    public void submit(CorpseState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        PlayerModel model = state.body.skin.model() == PlayerModelType.SLIM ? slim : wide;
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.14F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.yaw));
        // tip the standing model over so it rests on its back
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.translate(0.0F, -0.9F, 0.0F);
        poseStack.scale(-0.9375F, -0.9375F, 0.9375F);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        collector.submitModel(model, state.body, poseStack, RenderTypes.entityTranslucent(state.body.skin.body().texturePath()),
                state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
