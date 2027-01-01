package io.github.keisereniessi.noctelia.client;

import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.client.screen.NocTitleScreen;
import io.github.keisereniessi.noctelia.net.Payloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.locale.Language;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderHudLayerEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Keys, zoom, cutscene upkeep, tooltips and the main menu. */
@EventBusSubscriber(modid = Noctelia.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        while (ClientSetup.ZOOM.consumeClick()) {
            ClientState.zooming = !ClientState.zooming;
        }
        while (ClientSetup.VEIN_MINER.consumeClick()) {
            if (minecraft.player != null) {
                ClientState.veinMiner = !ClientState.veinMiner;
                ClientPacketDistributor.sendToServer(new Payloads.VeinMiner(ClientState.veinMiner));
                minecraft.player.sendOverlayMessage(Component.translatable(
                        ClientState.veinMiner ? "noctelia.vein_miner.on" : "noctelia.vein_miner.off"));
            }
        }
        Cutscene.tick();
    }

    /** Toggles do not carry over to another world. */
    @SubscribeEvent
    public static void loggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientState.veinMiner = false;
        ClientState.zooming = false;
        ClientState.zoomNow = 1.0F;
        Cutscene.stop();
    }

    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        float wanted = ClientState.zooming && !Cutscene.active() ? ClientState.zoomLevel : 1.0F;
        float frame = Minecraft.getInstance().getDeltaTracker().getRealtimeDeltaTicks();
        ClientState.zoomNow = Mth.lerp(Math.clamp(frame * 0.45F, 0.0F, 1.0F), ClientState.zoomNow, wanted);
        if (ClientState.zoomNow > 1.001F) {
            event.setFOV(event.getFOV() / ClientState.zoomNow);
        }
    }

    /** Slow the mouse down while zoomed so aiming stays comfortable. */
    @SubscribeEvent
    public static void turn(CalculatePlayerTurnEvent event) {
        if (ClientState.zooming) {
            double slow = (event.getMouseSensitivity() * 0.6 + 0.2) / Math.sqrt(ClientState.zoomLevel) - 0.2;
            event.setMouseSensitivity(slow / 0.6);
            event.setCinematicCameraEnabled(true);
        }
    }

    @SubscribeEvent
    public static void scroll(InputEvent.MouseScrollingEvent event) {
        if (ClientState.zooming && Minecraft.getInstance().gui.screen() == null) {
            ClientState.zoomLevel = Math.clamp(ClientState.zoomLevel * (event.getScrollDeltaY() > 0 ? 1.2F : 1.0F / 1.2F), 1.5F, 16.0F);
            event.setCanceled(true);
        }
    }

    /** During a cutscene only the film itself is drawn. */
    @SubscribeEvent
    public static void hud(RenderHudLayerEvent.Pre event) {
        if (Cutscene.active() && !event.getName().getNamespace().equals(Noctelia.MODID)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!id.getNamespace().equals(Noctelia.MODID)) {
            return;
        }
        for (int line = 1; line <= 4; line++) {
            String key = stack.getItem().getDescriptionId() + ".desc" + (line == 1 ? "" : line);
            if (Language.getInstance().has(key)) {
                event.getToolTip().add(line, Component.translatable(key).withStyle(style -> style.withColor(0xA99BD6)));
            }
        }
    }

    @SubscribeEvent
    public static void opening(ScreenEvent.Opening event) {
        if (!(event.getNewScreen() instanceof TitleScreen)) {
            return;
        }
        if (ClientState.vanillaMenu) {
            // only the one time the player asked for it
            ClientState.vanillaMenu = false;
            return;
        }
        event.setNewScreen(new NocTitleScreen());
    }
}
