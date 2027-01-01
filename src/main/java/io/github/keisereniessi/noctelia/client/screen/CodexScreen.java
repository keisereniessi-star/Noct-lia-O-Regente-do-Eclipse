package io.github.keisereniessi.noctelia.client.screen;

import io.github.keisereniessi.noctelia.net.Payloads;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** The quest book. */
public class CodexScreen extends NocScreen {
    private static final int ROW = 22;

    private final List<Payloads.Quest> quests;
    private int selected;
    private int scroll;

    public CodexScreen(List<Payloads.Quest> quests) {
        super(Component.translatable("noctelia.screen.codex"), 380, 230);
        this.quests = quests;
        for (int i = 0; i < quests.size(); i++) {
            if (!quests.get(i).done()) {
                selected = i;
                break;
            }
        }
    }

    private int listWidth() {
        return panelWidth * 45 / 100;
    }

    private int listTop() {
        return top + 26;
    }

    private int visible() {
        return Math.max(1, (panelHeight - 50) / ROW);
    }

    @Override
    protected void build() {
        scroll = Math.clamp(selected - visible() / 2, 0, Math.max(0, quests.size() - visible()));
    }

    @Override
    protected void draw(GuiGraphicsExtractor graphics) {
        int x = left + 8;
        int y = listTop();
        for (int i = scroll; i < Math.min(quests.size(), scroll + visible()); i++) {
            Payloads.Quest quest = quests.get(i);
            boolean hover = inside(graphics.mouseX(), graphics.mouseY(), x, y, listWidth() - 12, ROW - 2);
            graphics.fill(x, y, x + listWidth() - 12, y + ROW - 2,
                    i == selected ? 0x80F6C85F : hover ? 0x40FFFFFF : 0x25000000);
            graphics.item(quest.icon(), x + 2, y + 2);
            String name = font.plainSubstrByWidth(quest.title().getString(), listWidth() - 48);
            graphics.text(font, name, x + 21, y + 6, quest.done() ? 0xFF8CFFA8 : TEXT, true);
            if (quest.done()) {
                graphics.text(font, "✔", x + listWidth() - 22, y + 6, 0xFF8CFFA8, true);
            }
            y += ROW;
        }
        scrollBar(graphics, left + listWidth() - 2, listTop(), visible() * ROW - 2, quests.size(), visible(), scroll);

        int dx = left + listWidth() + 8;
        int dw = panelWidth - listWidth() - 16;
        if (!quests.isEmpty()) {
            Payloads.Quest quest = quests.get(selected);
            graphics.item(quest.icon(), dx, listTop());
            int textY = graphics.textWithWordWrap(font, quest.title(), dx + 20, listTop() + 4, dw - 20, GOLD) ;
            textY = Math.max(textY, listTop() + 20) + 6;
            graphics.textWithWordWrap(font, quest.description(), dx, textY, dw, TEXT);
            graphics.text(font, Component.translatable(quest.done() ? "noctelia.screen.codex.done" : "noctelia.screen.codex.todo"),
                    dx, top + panelHeight - 34, quest.done() ? 0xFF8CFFA8 : MUTED, true);
        }
        long done = quests.stream().filter(Payloads.Quest::done).count();
        int barY = top + panelHeight - 18;
        int barWidth = panelWidth - 20;
        graphics.fill(left + 10, barY, left + 10 + barWidth, barY + 10, 0x80000000);
        if (!quests.isEmpty()) {
            graphics.fill(left + 10, barY, left + 10 + (int) (barWidth * done / quests.size()), barY + 10, 0xFF7C55C8);
        }
        graphics.centeredText(font, Component.literal(done + " / " + quests.size()), left + panelWidth / 2, barY + 1, TEXT);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        int y = listTop();
        for (int i = scroll; i < Math.min(quests.size(), scroll + visible()); i++) {
            if (inside(event.x(), event.y(), left + 8, y, listWidth() - 12, ROW - 2)) {
                selected = i;
                return true;
            }
            y += ROW;
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, Math.max(0, quests.size() - visible()));
        return true;
    }
}
