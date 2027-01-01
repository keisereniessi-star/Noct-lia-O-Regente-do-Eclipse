package io.github.keisereniessi.noctelia.client;

import io.github.keisereniessi.noctelia.item.NocCompassItem;
import io.github.keisereniessi.noctelia.server.Locator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;

/** Compass read-out, zoom factor and the vein miner marker. */
public final class Hud {
    private Hud() {}

    public static void render(GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || Cutscene.active()) {
            return;
        }
        Font font = minecraft.font;
        if (ClientState.veinMiner) {
            Component text = Component.translatable("noctelia.vein_miner.hud");
            graphics.fill(4, 4, 12 + font.width(text), 18, 0x90140A26);
            graphics.text(font, text, 8, 7, 0xFFF6C85F, true);
        }
        if (ClientState.zooming) {
            Component text = Component.translatable("noctelia.zoom.hud", String.format("%.1f", ClientState.zoomLevel));
            graphics.centeredText(font, text, graphics.guiWidth() / 2, graphics.guiHeight() / 2 + 14, 0xC0FFFFFF);
        }
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof NocCompassItem) {
                compass(graphics, font, player, stack);
                break;
            }
        }
    }

    private static void compass(GuiGraphicsExtractor graphics, Font font, LocalPlayer player, ItemStack stack) {
        LodestoneTracker tracker = stack.get(DataComponents.LODESTONE_TRACKER);
        if (tracker == null || tracker.target().isEmpty()) {
            return;
        }
        GlobalPos target = tracker.target().get();
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        String key = data.copyTag().getStringOr(Locator.TARGET_KEY, "");
        Component name = Component.translatableWithFallback(key, Names.fromKey(key));
        Component detail;
        if (!target.dimension().equals(player.level().dimension())) {
            detail = Component.translatable("noctelia.compass.hud_other", Names.dimension(target.dimension().identifier()));
        } else {
            double dx = target.pos().getX() + 0.5 - player.getX();
            double dz = target.pos().getZ() + 0.5 - player.getZ();
            int distance = (int) Math.sqrt(dx * dx + dz * dz);
            float bearing = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
            float turn = Mth.wrapDegrees(bearing - player.getYRot());
            String arrow = Math.abs(turn) < 22 ? "↑" : Math.abs(turn) > 158 ? "↓"
                    : turn > 0 ? (turn < 68 ? "↗" : turn < 112 ? "→" : "↘") : (turn > -68 ? "↖" : turn > -112 ? "←" : "↙");
            detail = Component.literal(arrow + "  " + distance + " m");
        }
        int width = Math.max(font.width(name), font.width(detail)) + 12;
        int x = (graphics.guiWidth() - width) / 2;
        int y = 18;
        graphics.fill(x, y, x + width, y + 24, 0xA0140A26);
        graphics.outline(x, y, width, 24, 0xFF6B4FA8);
        graphics.centeredText(font, name, graphics.guiWidth() / 2, y + 3, 0xFFF6C85F);
        graphics.centeredText(font, detail, graphics.guiWidth() / 2, y + 13, 0xFFFFFFFF);
    }
}
