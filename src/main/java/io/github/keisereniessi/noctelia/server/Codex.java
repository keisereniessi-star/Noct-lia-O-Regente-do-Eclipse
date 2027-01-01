package io.github.keisereniessi.noctelia.server;

import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.net.Payloads;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** The quest book shows the mod's advancements (data/noctelia/advancement/quests). */
public final class Codex {
    private Codex() {}

    public static void open(ServerPlayer player) {
        List<AdvancementHolder> quests = new ArrayList<>();
        for (AdvancementHolder holder : player.level().getServer().getAdvancements().getAllAdvancements()) {
            if (holder.id().getNamespace().equals(Noctelia.MODID) && holder.id().getPath().startsWith("quests/")) {
                quests.add(holder);
            }
        }
        quests.sort(Comparator.comparing(h -> h.id().getPath()));
        List<Payloads.Quest> out = new ArrayList<>();
        for (AdvancementHolder holder : quests) {
            holder.value().display().ifPresent(display -> out.add(new Payloads.Quest(display.title(), display.description(),
                    display.icon().create(), player.getAdvancements().getOrStartProgress(holder).isDone())));
        }
        PacketDistributor.sendToPlayer(player, new Payloads.OpenCodex(out));
    }
}
