package io.github.keisereniessi.noctelia.net;

import io.github.keisereniessi.noctelia.Noctelia;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server -> client: play a boss cutscene around the given entity. kind 0 = intro, 1 = death. */
public record CutscenePayload(int entityId, int kind, int ticks) implements CustomPacketPayload {
    public static final Type<CutscenePayload> TYPE = new Type<>(Noctelia.id("cutscene"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CutscenePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CutscenePayload::entityId,
            ByteBufCodecs.VAR_INT, CutscenePayload::kind,
            ByteBufCodecs.VAR_INT, CutscenePayload::ticks,
            CutscenePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
