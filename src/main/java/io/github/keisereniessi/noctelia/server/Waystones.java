package io.github.keisereniessi.noctelia.server;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.block.WaystoneBlockEntity;
import io.github.keisereniessi.noctelia.net.Payloads;
import io.github.keisereniessi.noctelia.registry.ModSounds;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.network.PacketDistributor;

/** Registry of placed waystones and of who has discovered which ones. */
public final class Waystones {
    private static final String[] NAMES = {"Lua Nova", "Vale Sereno", "Pedra do Alvorecer", "Bosque Antigo",
            "Colina das Estrelas", "Fonte Lúmen", "Passo do Eclipse", "Refúgio", "Clareira", "Mirante"};

    private record Entry(Identifier dimension, BlockPos pos, String name) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                Identifier.CODEC.fieldOf("dimension").forGetter(Entry::dimension),
                BlockPos.CODEC.fieldOf("pos").forGetter(Entry::pos),
                Codec.STRING.fieldOf("name").forGetter(Entry::name)
        ).apply(i, Entry::new));
    }

    private static final class Data extends SavedData {
        final Map<UUID, Entry> stones = new LinkedHashMap<>();
        final Map<UUID, List<UUID>> known = new HashMap<>();

        static final Codec<Data> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.unboundedMap(UUIDUtil.STRING_CODEC, Entry.CODEC).fieldOf("stones").forGetter(d -> d.stones),
                Codec.unboundedMap(UUIDUtil.STRING_CODEC, UUIDUtil.STRING_CODEC.listOf()).fieldOf("known").forGetter(d -> d.known)
        ).apply(i, (stones, known) -> {
            Data data = new Data();
            data.stones.putAll(stones);
            known.forEach((player, list) -> data.known.put(player, new ArrayList<>(list)));
            return data;
        }));
    }

    private static final SavedDataType<Data> TYPE = new SavedDataType<>(Noctelia.id("waystones"), Data::new, Data.CODEC);

    private Waystones() {}

    private static Data data(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public static void use(ServerPlayer player, BlockPos pos, WaystoneBlockEntity be) {
        ServerLevel level = player.level();
        Data data = data(level);
        UUID id = be.waystoneId();
        if (be.waystoneName().isEmpty()) {
            be.setWaystoneName(NAMES[level.getRandom().nextInt(NAMES.length)] + " " + Math.abs(pos.getX() % 97 + pos.getZ() % 89));
        }
        data.stones.put(id, new Entry(level.dimension().identifier(), pos.immutable(), be.waystoneName()));
        List<UUID> mine = data.known.computeIfAbsent(player.getUUID(), k -> new ArrayList<>());
        if (!mine.contains(id)) {
            mine.add(id);
            level.playSound(null, pos, ModSounds.get("waystone.activate"), SoundSource.BLOCKS, 1.0F, 1.0F);
            level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 40, 0.4, 0.5, 0.4, 0.08);
            player.sendOverlayMessage(Component.translatable("noctelia.waystone.discovered", be.waystoneName()));
        }
        data.setDirty();
        List<Payloads.Stone> others = new ArrayList<>();
        for (UUID other : mine) {
            Entry e = data.stones.get(other);
            if (e != null && !other.equals(id)) {
                others.add(new Payloads.Stone(other, e.name(), e.dimension(), e.pos()));
            }
        }
        others.sort(Comparator.comparing(Payloads.Stone::name));
        PacketDistributor.sendToPlayer(player, new Payloads.OpenWaystones(
                new Payloads.Stone(id, be.waystoneName(), level.dimension().identifier(), pos), others));
    }

    public static void remove(ServerLevel level, BlockPos pos) {
        Data data = data(level);
        Identifier dim = level.dimension().identifier();
        if (data.stones.values().removeIf(e -> e.dimension().equals(dim) && e.pos().equals(pos))) {
            data.setDirty();
        }
    }

    public static void handle(ServerPlayer player, Payloads.WaystoneAction action) {
        ServerLevel level = player.level();
        if (player.distanceToSqr(action.here().getX() + 0.5, action.here().getY() + 0.5, action.here().getZ() + 0.5) > 100
                || !(level.getBlockEntity(action.here()) instanceof WaystoneBlockEntity here)) {
            return;
        }
        Data data = data(level);
        if (!action.rename().isEmpty()) {
            String name = action.rename().strip();
            if (!name.isEmpty() && name.length() <= 32) {
                here.setWaystoneName(name);
                data.stones.put(here.waystoneId(), new Entry(level.dimension().identifier(), action.here(), name));
                data.setDirty();
            }
            return;
        }
        Entry target = data.stones.get(action.target());
        List<UUID> mine = data.known.get(player.getUUID());
        if (target == null || mine == null || !mine.contains(action.target())) {
            return;
        }
        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, target.dimension());
        ServerLevel destination = level.getServer().getLevel(key);
        if (destination == null) {
            return;
        }
        destination.getChunk(target.pos().getX() >> 4, target.pos().getZ() >> 4);
        if (!(destination.getBlockEntity(target.pos()) instanceof WaystoneBlockEntity)) {
            data.stones.remove(action.target());
            data.setDirty();
            player.sendOverlayMessage(Component.translatable("noctelia.waystone.gone"));
            return;
        }
        level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1, player.getZ(), 40, 0.3, 0.6, 0.3, 0.5);
        Travel.teleport(player, destination, arrivalNextTo(destination, target.pos()));
        destination.playSound(null, player.blockPosition(), ModSounds.get("waystone.teleport"), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static BlockPos arrivalNextTo(ServerLevel level, BlockPos stone) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos p = stone.relative(d);
            if (level.getBlockState(p).canBeReplaced() && level.getBlockState(p.above()).canBeReplaced()
                    && !level.getBlockState(p.below()).isAir()) {
                return p;
            }
        }
        return stone.above();
    }
}
