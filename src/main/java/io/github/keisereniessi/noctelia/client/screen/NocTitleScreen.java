package io.github.keisereniessi.noctelia.client.screen;

import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.client.ClientState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.neoforged.neoforge.client.gui.modlist.ModListScreen;

/** The mod's own main menu: an eclipse over a starry night. The vanilla menu stays one click away. */
public class NocTitleScreen extends Screen {
    private static final int SPLASHES = 8;
    private static final int BG_WIDTH = 640;
    private static final int BG_HEIGHT = 360;

    private final int splash = (int) (Util.getMillis() % SPLASHES);

    public NocTitleScreen() {
        super(Component.translatable("noctelia.screen.title"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = Math.max(86, height / 2 - 24);
        addRenderableWidget(button("menu.singleplayer", () -> minecraft.gui.setScreen(new SelectWorldScreen(this)), x, y, 200));
        addRenderableWidget(button("menu.multiplayer", () -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this)), x, y + 24, 200));
        addRenderableWidget(button("fml.menu.mods", () -> minecraft.gui.setScreen(ModListScreen.create(this)), x, y + 48, 98));
        addRenderableWidget(button("noctelia.screen.title.vanilla", () -> {
            ClientState.vanillaMenu = true;
            minecraft.gui.setScreen(new TitleScreen());
        }, x + 102, y + 48, 98));
        addRenderableWidget(button("menu.options", () -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options)),
                x, y + 78, 98));
        addRenderableWidget(button("menu.quit", () -> minecraft.stop(), x + 102, y + 78, 98));
    }

    private static Button button(String key, Runnable action, int x, int y, int width) {
        return Button.builder(Component.translatable(key), b -> action.run()).bounds(x, y, width, 20).build();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        // cover the window keeping the picture's proportions
        float scale = Math.max((float) width / BG_WIDTH, (float) height / BG_HEIGHT);
        int w = Mth.ceil(BG_WIDTH * scale);
        int h = Mth.ceil(BG_HEIGHT * scale);
        graphics.blit(GuiPipeline.TEXTURED, Noctelia.id("textures/gui/title_background.png"),
                (width - w) / 2, (height - h) / 2, 0.0F, 0.0F, w, h, w, h);
        double time = Util.getMillis() / 1000.0;
        // twinkling stars and slowly rising motes of light
        for (int i = 0; i < 90; i++) {
            int x = Math.floorMod(i * 7919 + 131, Math.max(1, width));
            int y = Math.floorMod(i * 4271 + 57, Math.max(1, height * 2 / 3));
            float glow = 0.5F + 0.5F * Mth.sin(time * (1.0 + i % 5 * 0.4) + i);
            graphics.fill(x, y, x + 1, y + 1, ((int) (glow * 220) << 24) | 0xE8DCFF);
        }
        for (int i = 0; i < 36; i++) {
            double rise = (time * (6 + i % 7) + i * 97) % (height + 20);
            int x = (int) (Math.floorMod(i * 2909, Math.max(1, width)) + Math.sin(time * 0.7 + i) * 9);
            int y = (int) (height + 10 - rise);
            int alpha = (int) (160 * Math.max(0.0, Math.sin(rise / (height + 20) * Math.PI)));
            graphics.fill(x, y, x + 2, y + 2, (alpha << 24) | (i % 3 == 0 ? 0xF6C85F : 0x9DF5E0));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        double time = Util.getMillis() / 1000.0;
        float hover = (float) Math.sin(time * 1.3) * 2.0F;
        graphics.pose().pushMatrix();
        graphics.pose().translate(width / 2.0F, 26.0F + hover);
        graphics.pose().scale(4.0F, 4.0F);
        graphics.centeredText(font, Component.literal("NOCTÉLIA"), 0, 0, 0xFFF6C85F);
        graphics.pose().popMatrix();
        graphics.centeredText(font, Component.translatable("noctelia.screen.title.subtitle"), width / 2, (int) (64 + hover), 0xFFD9C8FF);

        graphics.pose().pushMatrix();
        graphics.pose().translate(width / 2.0F + 92.0F, 56.0F);
        graphics.pose().rotate(-0.30F);
        float pulse = 1.0F + 0.06F * (float) Math.sin(time * 6.0);
        graphics.pose().scale(pulse, pulse);
        graphics.centeredText(font, Component.translatable("noctelia.screen.title.splash." + splash), 0, 0, 0xFF9DF5E0);
        graphics.pose().popMatrix();

        graphics.text(font, "Minecraft " + net.minecraft.SharedConstants.getCurrentVersion().name() + " · NeoForge", 4, height - 11,
                0xFFBFB3E6, true);
        Component credit = Component.translatable("noctelia.screen.title.credit");
        graphics.text(font, credit, width - font.width(credit) - 4, height - 11, 0xFFBFB3E6, true);
        super.extractRenderState(graphics);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
