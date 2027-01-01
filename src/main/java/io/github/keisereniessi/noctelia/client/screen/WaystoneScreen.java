package io.github.keisereniessi.noctelia.client.screen;

import io.github.keisereniessi.noctelia.client.Names;
import io.github.keisereniessi.noctelia.net.Payloads;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Rename this waystone or travel to another one already discovered. */
public class WaystoneScreen extends NocScreen {
    private static final int ROW = 24;

    private final Payloads.Stone here;
    private final List<Payloads.Stone> others;
    private EditBox name;
    private int scroll;

    public WaystoneScreen(Payloads.Stone here, List<Payloads.Stone> others) {
        super(Component.translatable("noctelia.screen.waystone"), 280, 230);
        this.here = here;
        this.others = others;
    }

    private int listTop() {
        return top + 50;
    }

    private int visible() {
        return Math.max(1, (panelHeight - 58) / ROW);
    }

    @Override
    protected void build() {
        name = new EditBox(font, left + 10, top + 26, panelWidth - 104, 18, Component.translatable("noctelia.screen.waystone.name"));
        name.setMaxLength(32);
        name.setValue(here.name());
        addRenderableWidget(name);
        addRenderableWidget(Button.builder(Component.translatable("noctelia.screen.waystone.rename"), b -> {
            if (!name.getValue().isBlank()) {
                ClientPacketDistributor.sendToServer(new Payloads.WaystoneAction(here.pos(), here.id(), name.getValue()));
                onClose();
            }
        }).bounds(left + panelWidth - 88, top + 25, 78, 20).build());
    }

    @Override
    protected void draw(GuiGraphicsExtractor graphics) {
        int x = left + 10;
        int width = panelWidth - 24;
        int y = listTop();
        for (int i = scroll; i < Math.min(others.size(), scroll + visible()); i++) {
            Payloads.Stone stone = others.get(i);
            boolean hover = inside(graphics.mouseX(), graphics.mouseY(), x, y, width, ROW - 2);
            graphics.fill(x, y, x + width, y + ROW - 2, hover ? 0x80F6C85F : 0x40000000);
            graphics.text(font, stone.name(), x + 5, y + 3, TEXT, true);
            Component where = Names.dimension(stone.dimension());
            if (stone.dimension().equals(here.dimension())) {
                int distance = (int) Math.sqrt(stone.pos().distSqr(here.pos()));
                where = Component.translatable("noctelia.screen.waystone.distance", where, distance);
            }
            graphics.text(font, where, x + 5, y + 13, MUTED, false);
            y += ROW;
        }
        if (others.isEmpty()) {
            graphics.textWithWordWrap(font, Component.translatable("noctelia.screen.waystone.empty"), x, listTop() + 6, width, MUTED);
        }
        scrollBar(graphics, x + width + 2, listTop(), visible() * ROW - 2, others.size(), visible(), scroll);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        int y = listTop();
        for (int i = scroll; i < Math.min(others.size(), scroll + visible()); i++) {
            if (inside(event.x(), event.y(), left + 10, y, panelWidth - 24, ROW - 2)) {
                ClientPacketDistributor.sendToServer(new Payloads.WaystoneAction(here.pos(), others.get(i).id(), ""));
                onClose();
                return true;
            }
            y += ROW;
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, Math.max(0, others.size() - visible()));
        return true;
    }
}
