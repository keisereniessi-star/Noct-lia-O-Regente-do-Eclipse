package io.github.keisereniessi.noctelia.client.screen;

import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.net.Payloads;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Catalogue of ready-made houses shown by the blueprint. */
public class HousesScreen extends NocScreen {
    private static final int ROW = 20;

    private final List<Payloads.House> houses;
    private final String current;
    private int selected;
    private int scroll;

    public HousesScreen(List<Payloads.House> houses, String current) {
        super(Component.translatable("noctelia.screen.houses"), 390, 240);
        this.houses = houses;
        this.current = current;
        for (int i = 0; i < houses.size(); i++) {
            if (houses.get(i).id().equals(current)) {
                selected = i;
            }
        }
    }

    private int listWidth() {
        return Math.min(150, panelWidth * 42 / 100);
    }

    private int visible() {
        return Math.max(1, (panelHeight - 32) / ROW);
    }

    @Override
    protected void build() {
        scroll = Math.clamp(scroll, 0, Math.max(0, houses.size() - visible()));
        int dx = left + listWidth() + 10;
        addRenderableWidget(Button.builder(Component.translatable("noctelia.screen.houses.choose"), b -> choose())
                .bounds(dx, top + panelHeight - 27, panelWidth - listWidth() - 20, 20).build());
    }

    private void choose() {
        if (!houses.isEmpty()) {
            ClientPacketDistributor.sendToServer(new Payloads.SelectHouse(houses.get(selected).id()));
            onClose();
        }
    }

    @Override
    protected void draw(GuiGraphicsExtractor graphics) {
        int x = left + 8;
        int y = top + 26;
        for (int i = scroll; i < Math.min(houses.size(), scroll + visible()); i++) {
            Payloads.House house = houses.get(i);
            boolean hover = inside(graphics.mouseX(), graphics.mouseY(), x, y, listWidth() - 8, ROW - 2);
            graphics.fill(x, y, x + listWidth() - 8, y + ROW - 2, i == selected ? 0x80F6C85F : hover ? 0x40FFFFFF : 0x25000000);
            String name = Component.translatable("house.noctelia." + house.id()).getString();
            graphics.text(font, font.plainSubstrByWidth(name, listWidth() - 16), x + 4, y + 5,
                    house.id().equals(current) ? 0xFF8CFFA8 : TEXT, true);
            y += ROW;
        }
        scrollBar(graphics, left + listWidth() + 2, top + 26, visible() * ROW - 2, houses.size(), visible(), scroll);
        if (houses.isEmpty()) {
            return;
        }
        Payloads.House house = houses.get(selected);
        int dx = left + listWidth() + 10;
        int dw = panelWidth - listWidth() - 20;
        int textHeight = 58;
        int size = Math.max(32, Math.min(dw, panelHeight - 56 - textHeight));
        int previewX = dx + (dw - size) / 2;
        graphics.fill(previewX - 1, top + 25, previewX + size + 1, top + 27 + size, 0x70000000);
        graphics.blit(GuiPipeline.TEXTURED, Noctelia.id("textures/gui/house/" + house.id() + ".png"),
                previewX, top + 26, 0.0F, 0.0F, size, size, size, size);
        int textY = top + 30 + size;
        graphics.text(font, Component.translatable("noctelia.screen.houses.size", house.width(), house.height(), house.depth()),
                dx, textY, GOLD, true);
        graphics.textWithWordWrap(font, Component.translatable("house.noctelia." + house.id() + ".desc"), dx, textY + 12, dw, TEXT);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        int y = top + 26;
        for (int i = scroll; i < Math.min(houses.size(), scroll + visible()); i++) {
            if (inside(event.x(), event.y(), left + 8, y, listWidth() - 8, ROW - 2)) {
                if (doubled && i == selected) {
                    choose();
                } else {
                    selected = i;
                }
                return true;
            }
            y += ROW;
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, Math.max(0, houses.size() - visible()));
        return true;
    }
}
