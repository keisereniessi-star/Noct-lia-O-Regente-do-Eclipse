package io.github.keisereniessi.noctelia.net;

import io.github.keisereniessi.noctelia.Noctelia;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** All the small client/server messages of the mod. */
public final class Payloads {
    private Payloads() {}

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> named(String name) {
        return new CustomPacketPayload.Type<>(Noctelia.id(name));
    }

    // -------------------------------------------------------------- codex
    public record Quest(Component title, Component description, ItemStack icon, boolean done) {
        static final StreamCodec<RegistryFriendlyByteBuf, Quest> CODEC = StreamCodec.composite(
                ComponentSerialization.STREAM_CODEC, Quest::title,
                ComponentSerialization.STREAM_CODEC, Quest::description,
                ItemStack.STREAM_CODEC, Quest::icon,
                ByteBufCodecs.BOOL, Quest::done,
                Quest::new);
    }

    public record OpenCodex(List<Quest> quests) implements CustomPacketPayload {
        public static final Type<OpenCodex> TYPE = named("open_codex");
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenCodex> CODEC = StreamCodec.composite(
                Quest.CODEC.apply(ByteBufCodecs.list()), OpenCodex::quests, OpenCodex::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // -------------------------------------------------------------- compasses
    public record Target(Identifier id, String dimension) {
        static final StreamCodec<RegistryFriendlyByteBuf, Target> CODEC = StreamCodec.composite(
                Identifier.STREAM_CODEC, Target::id,
                ByteBufCodecs.STRING_UTF8, Target::dimension,
                Target::new);
    }

    public record OpenCompass(boolean biomes, List<Target> targets) implements CustomPacketPayload {
        public static final Type<OpenCompass> TYPE = named("open_compass");
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenCompass> CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, OpenCompass::biomes,
                Target.CODEC.apply(ByteBufCodecs.list()), OpenCompass::targets,
                OpenCompass::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record CompassSearch(boolean biomes, Identifier id, boolean teleport) implements CustomPacketPayload {
        public static final Type<CompassSearch> TYPE = named("compass_search");
        public static final StreamCodec<RegistryFriendlyByteBuf, CompassSearch> CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, CompassSearch::biomes,
                Identifier.STREAM_CODEC, CompassSearch::id,
                ByteBufCodecs.BOOL, CompassSearch::teleport,
                CompassSearch::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // -------------------------------------------------------------- houses
    public record House(String id, int width, int height, int depth) {
        static final StreamCodec<RegistryFriendlyByteBuf, House> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, House::id,
                ByteBufCodecs.VAR_INT, House::width,
                ByteBufCodecs.VAR_INT, House::height,
                ByteBufCodecs.VAR_INT, House::depth,
                House::new);
    }

    public record OpenHouses(List<House> houses, String selected) implements CustomPacketPayload {
        public static final Type<OpenHouses> TYPE = named("open_houses");
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenHouses> CODEC = StreamCodec.composite(
                House.CODEC.apply(ByteBufCodecs.list()), OpenHouses::houses,
                ByteBufCodecs.STRING_UTF8, OpenHouses::selected,
                OpenHouses::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SelectHouse(String id) implements CustomPacketPayload {
        public static final Type<SelectHouse> TYPE = named("select_house");
        public static final StreamCodec<RegistryFriendlyByteBuf, SelectHouse> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, SelectHouse::id, SelectHouse::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // -------------------------------------------------------------- waystones
    public record Stone(UUID id, String name, Identifier dimension, BlockPos pos) {
        static final StreamCodec<RegistryFriendlyByteBuf, Stone> CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Stone::id,
                ByteBufCodecs.STRING_UTF8, Stone::name,
                Identifier.STREAM_CODEC, Stone::dimension,
                BlockPos.STREAM_CODEC, Stone::pos,
                Stone::new);
    }

    public record OpenWaystones(Stone here, List<Stone> others) implements CustomPacketPayload {
        public static final Type<OpenWaystones> TYPE = named("open_waystones");
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenWaystones> CODEC = StreamCodec.composite(
                Stone.CODEC, OpenWaystones::here,
                Stone.CODEC.apply(ByteBufCodecs.list()), OpenWaystones::others,
                OpenWaystones::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** rename == "" means "teleport to target", otherwise rename the waystone at {@code here}. */
    public record WaystoneAction(BlockPos here, UUID target, String rename) implements CustomPacketPayload {
        public static final Type<WaystoneAction> TYPE = named("waystone_action");
        public static final StreamCodec<RegistryFriendlyByteBuf, WaystoneAction> CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, WaystoneAction::here,
                UUIDUtil.STREAM_CODEC, WaystoneAction::target,
                ByteBufCodecs.STRING_UTF8, WaystoneAction::rename,
                WaystoneAction::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // -------------------------------------------------------------- vein miner
    public record VeinMiner(boolean enabled) implements CustomPacketPayload {
        public static final Type<VeinMiner> TYPE = named("vein_miner");
        public static final StreamCodec<RegistryFriendlyByteBuf, VeinMiner> CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, VeinMiner::enabled, VeinMiner::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
