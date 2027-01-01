package io.github.keisereniessi.noctelia.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Common look of the mod's menus: a night-sky panel with a golden frame. */
public abstract class NocScreen extends Screen {
    protected static final int GOLD = 0xFFF6C85F;
    protected static final int TEXT = 0xFFEDE6FF;
    protected static final int MUTED = 0xFF9C8FC4;

    private final int wantedWidth;
    private final int wantedHeight;
    protected int left;
    protected int top;
    protected int panelWidth;
    protected int panelHeight;

    protected NocScreen(Component title, int width, int height) {
        super(title);
        this.wantedWidth = width;
        this.wantedHeight = height;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(wantedWidth, width - 12);
        panelHeight = Math.min(wantedHeight, height - 12);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        build();
    }

    protected abstract void build();

    protected abstract void draw(GuiGraphicsExtractor graphics);

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        graphics.fill(left - 2, top - 2, left + panelWidth + 2, top + panelHeight + 2, 0xFF0B0618);
        graphics.fillGradient(left, top, left + panelWidth, top + panelHeight, 0xF52A1650, 0xF5120A28);
        graphics.outline(left, top, panelWidth, panelHeight, 0xFF6B4FA8);
        graphics.outline(left + 2, top + 2, panelWidth - 4, panelHeight - 4, 0x60F6C85F);
        graphics.centeredText(font, title, left + panelWidth / 2, top + 8, GOLD);
        graphics.horizontalLine(left + 10, left + panelWidth - 11, top + 20, 0x80F6C85F);
        draw(graphics);
        super.extractRenderState(graphics);
    }

    protected static boolean inside(double x, double y, int left, int top, int width, int height) {
        return x >= left && x < left + width && y >= top && y < top + height;
    }

    /** A thin scroll bar for a list of {@code total} rows of which {@code visible} fit. */
    protected void scrollBar(GuiGraphicsExtractor graphics, int x, int y, int height, int total, int visible, int scroll) {
        if (total <= visible) {
            return;
        }
        int thumb = Math.max(10, height * visible / total);
        int offset = (height - thumb) * scroll / (total - visible);
        graphics.fill(x, y, x + 3, y + height, 0x40FFFFFF);
        graphics.fill(x, y + offset, x + 3, y + offset + thumb, 0xFFF6C85F);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
