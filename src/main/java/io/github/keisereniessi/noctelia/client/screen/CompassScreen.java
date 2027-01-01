package io.github.keisereniessi.noctelia.client.screen;

import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.client.Names;
import io.github.keisereniessi.noctelia.net.Payloads;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Search any structure or biome of any dimension; entries are tagged vanilla, Noctelia or other mod. */
public class CompassScreen extends NocScreen {
    private static final int ROW = 14;

    private record Row(Payloads.Target target, Component name, String search, int source) {}

    private final boolean biomes;
    private final List<Row> all = new ArrayList<>();
    private List<Row> shown = new ArrayList<>();
    private EditBox search;
    private String query = "";
    /** 0 all, 1 Noctelia, 2 vanilla, 3 other mods */
    private int filter;
    private Row selected;
    private int scroll;

    public CompassScreen(boolean biomes, List<Payloads.Target> targets) {
        super(Component.translatable(biomes ? "noctelia.screen.compass.biomes" : "noctelia.screen.compass.structures"), 340, 240);
        this.biomes = biomes;
        for (Payloads.Target target : targets) {
            Component name = Names.target(biomes, target.id());
            int source = target.id().getNamespace().equals(Noctelia.MODID) ? 1
                    : target.id().getNamespace().equals("minecraft") ? 2 : 3;
            all.add(new Row(target, name, (name.getString() + " " + target.id()).toLowerCase(Locale.ROOT), source));
        }
        all.sort(Comparator.<Row>comparingInt(r -> r.source).thenComparing(r -> r.name.getString()));
    }

    private int listTop() {
        return top + 48;
    }

    private int visible() {
        return Math.max(1, (panelHeight - 80) / ROW);
    }

    @Override
    protected void build() {
        search = new EditBox(font, left + 10, top + 26, panelWidth - 110, 18, Component.translatable("noctelia.screen.search"));
        search.setHint(Component.translatable("noctelia.screen.search"));
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            scroll = 0;
            refresh();
        });
        addRenderableWidget(search);
        addRenderableWidget(Button.builder(filterName(), button -> {
            filter = (filter + 1) % 4;
            button.setMessage(filterName());
            scroll = 0;
            refresh();
        }).bounds(left + panelWidth - 94, top + 25, 84, 20).build());

        int buttonY = top + panelHeight - 27;
        boolean creative = minecraft.player != null && minecraft.player.hasInfiniteMaterials();
        int width = creative ? (panelWidth - 26) / 2 : panelWidth - 20;
        addRenderableWidget(Button.builder(Component.translatable("noctelia.screen.compass.find"), b -> send(false))
                .bounds(left + 10, buttonY, width, 20).build());
        if (creative) {
            addRenderableWidget(Button.builder(Component.translatable("noctelia.screen.compass.teleport"), b -> send(true))
                    .bounds(left + 16 + width, buttonY, width, 20).build());
        }
        setInitialFocus(search);
        refresh();
    }

    private Component filterName() {
        return Component.translatable("noctelia.screen.filter." + filter);
    }

    private void refresh() {
        String needle = query.toLowerCase(Locale.ROOT).strip();
        shown = all.stream().filter(r -> (filter == 0 || r.source == filter) && r.search.contains(needle)).toList();
        scroll = Math.clamp(scroll, 0, Math.max(0, shown.size() - visible()));
    }

    private void send(boolean teleport) {
        if (selected != null) {
            ClientPacketDistributor.sendToServer(new Payloads.CompassSearch(biomes, selected.target.id(), teleport));
            onClose();
        }
    }

    @Override
    protected void draw(GuiGraphicsExtractor graphics) {
        int x = left + 10;
        int width = panelWidth - 24;
        int y = listTop();
        graphics.fill(x, y - 1, x + width, y + visible() * ROW + 1, 0x50000000);
        for (int i = scroll; i < Math.min(shown.size(), scroll + visible()); i++) {
            Row row = shown.get(i);
            boolean hover = inside(graphics.mouseX(), graphics.mouseY(), x, y, width, ROW);
            if (row == selected || hover) {
                graphics.fill(x, y, x + width, y + ROW, row == selected ? 0x80F6C85F : 0x30FFFFFF);
            }
            Component tag = row.source == 1 ? Component.literal("[Noctélia]") : row.source == 2
                    ? Component.literal("[Vanilla]") : Component.literal("[" + row.target.id().getNamespace() + "]");
            int color = row.source == 1 ? 0xFFC89BFF : row.source == 2 ? 0xFF8CFFA8 : 0xFF8FD4FF;
            graphics.text(font, tag, x + 3, y + 3, color, true);
            Component dimension = Names.dimension(net.minecraft.resources.Identifier.parse(row.target.dimension()));
            int dimensionWidth = font.width(dimension);
            int nameX = x + 7 + font.width(tag);
            graphics.text(font, font.plainSubstrByWidth(row.name.getString(), x + width - dimensionWidth - 8 - nameX),
                    nameX, y + 3, TEXT, true);
            graphics.text(font, dimension, x + width - dimensionWidth - 3, y + 3, MUTED, false);
            y += ROW;
        }
        if (shown.isEmpty()) {
            graphics.centeredText(font, Component.translatable("noctelia.screen.empty"), left + panelWidth / 2, listTop() + 8, MUTED);
        }
        scrollBar(graphics, x + width + 2, listTop(), visible() * ROW, shown.size(), visible(), scroll);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        int y = listTop();
        for (int i = scroll; i < Math.min(shown.size(), scroll + visible()); i++) {
            if (inside(event.x(), event.y(), left + 10, y, panelWidth - 24, ROW)) {
                Row row = shown.get(i);
                if (doubled && row == selected) {
                    send(false);
                } else {
                    selected = row;
                }
                return true;
            }
            y += ROW;
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY) * 3, 0, Math.max(0, shown.size() - visible()));
        return true;
    }
}
