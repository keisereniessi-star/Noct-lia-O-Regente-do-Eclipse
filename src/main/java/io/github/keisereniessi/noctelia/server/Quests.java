package io.github.keisereniessi.noctelia.server;

import io.github.keisereniessi.noctelia.Noctelia;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;

/** Completes the quests that only the mod's code can detect (their criterion is "code"). */
public final class Quests {
    private Quests() {}

    public static void grant(ServerPlayer player, String quest) {
        for (AdvancementHolder holder : player.level().getServer().getAdvancements().getAllAdvancements()) {
            if (holder.id().getNamespace().equals(Noctelia.MODID) && holder.id().getPath().endsWith("_" + quest)) {
                player.getAdvancements().award(holder, "code");
            }
        }
    }
}
