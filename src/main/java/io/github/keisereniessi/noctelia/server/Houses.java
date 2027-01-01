package io.github.keisereniessi.noctelia.server;

import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.net.Payloads;
import io.github.keisereniessi.noctelia.registry.ModItems;
import io.github.keisereniessi.noctelia.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.neoforge.network.PacketDistributor;

/** Ready-made furnished houses, chosen in a menu and placed with a blueprint. */
public final class Houses {
    public static final List<String> IDS = List.of("medieval_small", "medieval_large", "modern_small", "modern_large",
            "rustic_cabin", "oriental", "crystal", "warehouse", "storage_module");

    private Houses() {}

    private static CustomData custom(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
    }

    public static String selected(ItemStack stack) {
        return custom(stack).copyTag().getStringOr("House", "");
    }

    private static Optional<StructureTemplate> template(ServerLevel level, String id) {
        return level.getStructureTemplateManager().get(Noctelia.id("house/" + id));
    }

    public static void openMenu(ServerPlayer player, ItemStack blueprint) {
        List<Payloads.House> houses = new ArrayList<>();
        for (String id : IDS) {
            template(player.level(), id).ifPresent(t -> {
                Vec3i size = t.getSize();
                houses.add(new Payloads.House(id, size.getX(), size.getY(), size.getZ()));
            });
        }
        PacketDistributor.sendToPlayer(player, new Payloads.OpenHouses(houses, selected(blueprint)));
    }

    public static void select(ServerPlayer player, String id) {
        if (!IDS.contains(id)) {
            return;
        }
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.is(ModItems.BLUEPRINT.get())) {
                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                    tag.putString("House", id);
                    tag.remove("Anchor");
                });
                player.sendOverlayMessage(Component.translatable("noctelia.house.selected",
                        Component.translatable("house.noctelia." + id)));
                return;
            }
        }
    }

    private static Rotation rotation(Direction looking) {
        // templates are built with the front door facing south (+z), towards a player looking north
        return switch (looking) {
            case SOUTH -> Rotation.CLOCKWISE_180;
            case EAST -> Rotation.CLOCKWISE_90;
            case WEST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    private static BlockPos origin(StructureTemplate template, BlockPos anchor, Rotation rotation) {
        Vec3i size = template.getSize();
        BlockPos front = new BlockPos(size.getX() / 2, 0, size.getZ() - 1);
        BlockPos offset = StructureTemplate.transform(front, Mirror.NONE, rotation, BlockPos.ZERO);
        return anchor.subtract(offset);
    }

    public static void previewOrBuild(ServerPlayer player, ItemStack blueprint, BlockPos anchor) {
        String id = selected(blueprint);
        String key = anchor.getX() + "," + anchor.getY() + "," + anchor.getZ() + "," + player.getDirection().getName();
        if (!custom(blueprint).copyTag().getStringOr("Anchor", "").equals(key)) {
            CustomData.update(DataComponents.CUSTOM_DATA, blueprint, tag -> tag.putString("Anchor", key));
            player.sendOverlayMessage(Component.translatable("noctelia.house.preview"));
            drawPreview(player, blueprint);
            return;
        }
        build(player, blueprint, id, anchor, rotation(player.getDirection()));
    }

    private static void build(ServerPlayer player, ItemStack blueprint, String id, BlockPos anchor, Rotation rotation) {
        ServerLevel level = player.level();
        StructureTemplate template = template(level, id).orElse(null);
        if (template == null) {
            return;
        }
        BlockPos origin = origin(template, anchor, rotation);
        StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(rotation);
        BoundingBox box = template.getBoundingBox(settings, origin);
        if (box.minY() <= level.getMinY() || box.maxY() >= level.getMaxY()
                || !player.mayInteract(level, new BlockPos(box.minX(), box.minY(), box.minZ()))
                || !player.mayInteract(level, new BlockPos(box.maxX(), box.maxY(), box.maxZ()))) {
            player.sendOverlayMessage(Component.translatable("noctelia.house.no_room"));
            return;
        }
        template.placeInWorld(level, origin, origin, settings, level.getRandom(), 2);
        level.playSound(null, anchor, ModSounds.get("house.build"), SoundSource.BLOCKS, 2.0F, 1.0F);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, (box.minX() + box.maxX()) / 2.0, box.minY() + 3,
                (box.minZ() + box.maxZ()) / 2.0, 120, box.getXSpan() / 2.0, 2.0, box.getZSpan() / 2.0, 0.0);
        player.sendSystemMessage(Component.translatable("noctelia.house.built", Component.translatable("house.noctelia." + id)));
        Quests.grant(player, "home");
        CustomData.update(DataComponents.CUSTOM_DATA, blueprint, tag -> tag.remove("Anchor"));
        if (!player.hasInfiniteMaterials()) {
            blueprint.shrink(1);
        }
    }

    /** Outlines the footprint of the chosen house with particles, only for the holder. */
    public static void drawPreview(ServerPlayer player, ItemStack blueprint) {
        String key = custom(blueprint).copyTag().getStringOr("Anchor", "");
        if (key.isEmpty()) {
            return;
        }
        String[] parts = key.split(",");
        BlockPos anchor = new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
        Direction looking = Direction.byName(parts[3]);
        ServerLevel level = player.level();
        StructureTemplate template = template(level, selected(blueprint)).orElse(null);
        if (template == null || looking == null || anchor.distSqr(player.blockPosition()) > 96 * 96) {
            return;
        }
        Rotation rotation = rotation(looking);
        BoundingBox box = template.getBoundingBox(new StructurePlaceSettings().setRotation(rotation),
                origin(template, anchor, rotation));
        double x0 = box.minX(), x1 = box.maxX() + 1, y0 = box.minY() + 1.1, y1 = box.maxY() + 1, z0 = box.minZ(), z1 = box.maxZ() + 1;
        for (double x = x0; x <= x1; x++) {
            dot(level, player, x, y0, z0);
            dot(level, player, x, y0, z1);
            dot(level, player, x, y1, z0);
            dot(level, player, x, y1, z1);
        }
        for (double z = z0; z <= z1; z++) {
            dot(level, player, x0, y0, z);
            dot(level, player, x1, y0, z);
            dot(level, player, x0, y1, z);
            dot(level, player, x1, y1, z);
        }
        for (double y = y0; y <= y1; y++) {
            dot(level, player, x0, y, z0);
            dot(level, player, x0, y, z1);
            dot(level, player, x1, y, z0);
            dot(level, player, x1, y, z1);
        }
    }

    private static void dot(ServerLevel level, ServerPlayer player, double x, double y, double z) {
        level.sendParticles(player, ParticleTypes.END_ROD, true, false, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
    }
}
