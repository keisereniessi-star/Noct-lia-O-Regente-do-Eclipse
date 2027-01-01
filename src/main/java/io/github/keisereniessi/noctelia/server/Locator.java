package io.github.keisereniessi.noctelia.server;

import com.mojang.datafixers.util.Pair;
import io.github.keisereniessi.noctelia.item.NocCompassItem;
import io.github.keisereniessi.noctelia.net.Payloads;
import io.github.keisereniessi.noctelia.registry.ModSounds;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server side of the structure and biome compasses. */
public final class Locator {
    public static final String TARGET_KEY = "TargetKey";

    private Locator() {}

    private static Set<Holder<Biome>> biomesOf(ServerLevel level) {
        return level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes();
    }

    /** The dimension where a structure or biome can generate, preferring the one the player is in. */
    private static ServerLevel levelFor(ServerPlayer player, boolean biomes, Identifier id) {
        List<ServerLevel> levels = new ArrayList<>();
        levels.add(player.level());
        for (ServerLevel level : player.level().getServer().getAllLevels()) {
            if (level != player.level()) {
                levels.add(level);
            }
        }
        Registry<Structure> structures = player.level().registryAccess().lookupOrThrow(Registries.STRUCTURE);
        for (ServerLevel level : levels) {
            Set<Holder<Biome>> possible = biomesOf(level);
            boolean found = biomes
                    ? possible.stream().anyMatch(b -> b.is(id))
                    : structures.get(id).map(s -> s.value().biomes().stream().anyMatch(possible::contains)).orElse(false);
            if (found) {
                return level;
            }
        }
        return null;
    }

    public static void openMenu(ServerPlayer player, boolean biomes) {
        Registry<?> registry = player.level().registryAccess()
                .lookupOrThrow(biomes ? Registries.BIOME : Registries.STRUCTURE);
        List<Payloads.Target> targets = new ArrayList<>();
        for (Identifier id : registry.keySet()) {
            ServerLevel level = levelFor(player, biomes, id);
            if (level != null) {
                targets.add(new Payloads.Target(id, level.dimension().identifier().toString()));
            }
        }
        targets.sort(Comparator.comparing(t -> t.id().toString()));
        PacketDistributor.sendToPlayer(player, new Payloads.OpenCompass(biomes, targets));
    }

    public static void search(ServerPlayer player, Payloads.CompassSearch request) {
        ItemStack compass = heldCompass(player, request.biomes());
        if (compass.isEmpty()) {
            return;
        }
        Identifier id = request.id();
        ServerLevel level = levelFor(player, request.biomes(), id);
        if (level == null) {
            player.sendSystemMessage(Component.translatable("noctelia.compass.not_found"));
            return;
        }
        double scale = player.level().dimensionType().coordinateScale() / level.dimensionType().coordinateScale();
        BlockPos from = BlockPos.containing(player.getX() * scale, level == player.level() ? player.getY() : 70,
                player.getZ() * scale);
        BlockPos found = null;
        if (request.biomes()) {
            Pair<BlockPos, Holder<Biome>> result = level.findClosestBiome3d(b -> b.is(id), from, 6400, 32, 64);
            found = result == null ? null : result.getFirst();
        } else {
            Registry<Structure> structures = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
            Optional<Holder.Reference<Structure>> structure = structures.get(id);
            if (structure.isPresent()) {
                Pair<BlockPos, Holder<Structure>> result = level.getChunkSource().getGenerator()
                        .findNearestMapStructure(level, HolderSet.direct(structure.get()), from, 100, false);
                found = result == null ? null : result.getFirst();
            }
        }
        if (found == null) {
            player.sendSystemMessage(Component.translatable("noctelia.compass.not_found"));
            return;
        }
        BlockPos target = found;
        compass.set(DataComponents.LODESTONE_TRACKER,
                new LodestoneTracker(Optional.of(GlobalPos.of(level.dimension(), target)), false));
        String key = (request.biomes() ? "biome." : "structure.") + id.getNamespace() + "." + id.getPath().replace('/', '.');
        CustomData.update(DataComponents.CUSTOM_DATA, compass, tag -> tag.putString(TARGET_KEY, key));
        int distance = (int) Math.sqrt(Math.pow(target.getX() - from.getX(), 2) + Math.pow(target.getZ() - from.getZ(), 2));
        Component where = Component.translatable(level.dimension() == Travel.NOCTELIA ? "dimension.noctelia.noctelia"
                : level.dimension() == Level.NETHER ? "noctelia.dimension.nether"
                : level.dimension() == Level.END ? "noctelia.dimension.end" : "noctelia.dimension.overworld");
        player.sendSystemMessage(Component.translatable("noctelia.compass.found",
                Component.translatableWithFallback(key, id.toString()), target.getX(), target.getZ(), distance, where));
        player.level().playSound(null, player.blockPosition(), ModSounds.get("compass.ping"), SoundSource.PLAYERS, 1.0F, 1.0F);
        if (request.teleport() && player.hasInfiniteMaterials()) {
            Travel.teleport(player, level, Travel.safeSpot(level, target.getX(), target.getZ()));
        }
    }

    private static ItemStack heldCompass(ServerPlayer player, boolean biomes) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof NocCompassItem compass && compass.findsBiomes() == biomes) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
