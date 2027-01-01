package io.github.keisereniessi.noctelia.server;

import io.github.keisereniessi.noctelia.Noctelia;
import io.github.keisereniessi.noctelia.entity.CorpseEntity;
import io.github.keisereniessi.noctelia.entity.Vaelgar;
import io.github.keisereniessi.noctelia.item.StarBowItem;
import io.github.keisereniessi.noctelia.registry.ModEntities;
import io.github.keisereniessi.noctelia.registry.ModItems;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Noctelia.MODID)
public final class ServerEvents {
    private static final Set<UUID> VEIN_MINERS = new HashSet<>();
    private static final Set<UUID> MINING = new HashSet<>();
    private static final Map<UUID, CorpseEntity> FRESH_CORPSES = new HashMap<>();
    private static final int VEIN_LIMIT = 96;

    private ServerEvents() {}

    public static void setVeinMiner(ServerPlayer player, boolean enabled) {
        if (enabled) {
            VEIN_MINERS.add(player.getUUID());
        } else {
            VEIN_MINERS.remove(player.getUUID());
        }
    }

    // ------------------------------------------------------------ corpse
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getDrops().isEmpty()) {
            return;
        }
        ServerLevel level = player.level();
        CorpseEntity corpse = ModEntities.CORPSE.get().create(level, EntitySpawnReason.TRIGGERED);
        if (corpse == null) {
            return;
        }
        List<ItemStack> stacks = new ArrayList<>();
        for (ItemEntity drop : event.getDrops()) {
            if (!drop.getItem().isEmpty()) {
                stacks.add(drop.getItem().copy());
            }
        }
        double y = Math.max(player.getY(), level.getMinY() + 4);
        corpse.setPos(player.getX(), y, player.getZ());
        corpse.fill(player, stacks);
        level.addFreshEntity(corpse);
        FRESH_CORPSES.put(player.getUUID(), corpse);
        event.setCanceled(true);
        player.sendSystemMessage(Component.translatable("noctelia.corpse.left",
                (int) Math.floor(player.getX()), (int) Math.floor(y), (int) Math.floor(player.getZ())));
    }

    @SubscribeEvent
    public static void onExperience(LivingExperienceDropEvent event) {
        CorpseEntity corpse = FRESH_CORPSES.remove(event.getEntity().getUUID());
        if (corpse != null) {
            corpse.addExperience(event.getDroppedExperience());
            event.setCanceled(true);
        }
    }

    // ------------------------------------------------------------ vein miner
    private static boolean veinable(BlockState state) {
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return state.is(BlockTags.LOGS) || path.endsWith("_ore") || path.equals("ancient_debris");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreak(BreakBlockEvent event) {
        if (event.isCanceled() || !(event.getPlayer() instanceof ServerPlayer player)
                || !VEIN_MINERS.contains(player.getUUID()) || MINING.contains(player.getUUID())) {
            return;
        }
        BlockState first = event.getState();
        if (!veinable(first) || (!player.hasInfiniteMaterials() && !player.hasCorrectToolForDrops(first))) {
            return;
        }
        ServerLevel level = player.level();
        Deque<BlockPos> open = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        List<BlockPos> vein = new ArrayList<>();
        open.add(event.getPos());
        seen.add(event.getPos());
        while (!open.isEmpty() && vein.size() < VEIN_LIMIT) {
            BlockPos at = open.poll();
            for (BlockPos next : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, 1, 1))) {
                if (!seen.contains(next) && level.getBlockState(next).is(first.getBlock())) {
                    BlockPos fixed = next.immutable();
                    seen.add(fixed);
                    open.add(fixed);
                    vein.add(fixed);
                }
            }
        }
        MINING.add(player.getUUID());
        try {
            for (BlockPos pos : vein) {
                // stop before the tool breaks
                ItemStack tool = player.getMainHandItem();
                if (!player.hasInfiniteMaterials() && tool.isDamageableItem()
                        && tool.getDamageValue() >= tool.getMaxDamage() - 2) {
                    break;
                }
                player.gameMode.destroyBlock(pos);
            }
        } finally {
            MINING.remove(player.getUUID());
        }
    }

    // ------------------------------------------------------------ item powers
    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        if (event.getBreaker() instanceof ServerPlayer player && event.getTool().is(ModItems.ASTRAL_PICKAXE.get())) {
            for (ItemEntity drop : event.getDrops()) {
                drop.setPos(player.getX(), player.getY() + 0.5, player.getZ());
                drop.setNoPickUpDelay();
            }
        }
    }

    @SubscribeEvent
    public static void onImpact(ProjectileImpactEvent event) {
        Entity projectile = event.getProjectile();
        if (projectile.level() instanceof ServerLevel level
                && projectile.getPersistentData().getBooleanOr(StarBowItem.ARROW_TAG, false)) {
            projectile.getPersistentData().remove(StarBowItem.ARROW_TAG);
            level.explode(event.getProjectile().getOwner(), projectile.getX(), projectile.getY(), projectile.getZ(), 2.5F,
                    Level.ExplosionInteraction.NONE);
            level.sendParticles(ParticleTypes.END_ROD, projectile.getX(), projectile.getY(), projectile.getZ(), 30, 0.2, 0.2, 0.2, 0.25);
            projectile.discard();
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        // the shield crystals of Vaelgar explode without destroying the arena
        for (EndCrystal crystal : event.getLevel().getEntitiesOfClass(EndCrystal.class,
                new net.minecraft.world.phys.AABB(event.getExplosion().center(), event.getExplosion().center()).inflate(1.5))) {
            if (crystal.getPersistentData().getBooleanOr(Vaelgar.SHIELD_TAG, false)) {
                event.getAffectedBlocks().clear();
                return;
            }
        }
        if (event.getExplosion().getDirectSourceEntity() instanceof EndCrystal crystal
                && crystal.getPersistentData().getBooleanOr(Vaelgar.SHIELD_TAG, false)) {
            event.getAffectedBlocks().clear();
        }
    }

    private static boolean wearing(Player player, Item helmet, Item chest, Item legs, Item boots) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(helmet) && player.getItemBySlot(EquipmentSlot.CHEST).is(chest)
                && player.getItemBySlot(EquipmentSlot.LEGS).is(legs) && player.getItemBySlot(EquipmentSlot.FEET).is(boots);
    }

    private static void keep(Player player, Holder<MobEffect> effect, int ticks, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, ticks, amplifier, true, false));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) {
            return;
        }
        if (wearing(player, ModItems.LUNITA_HELMET.get(), ModItems.LUNITA_CHESTPLATE.get(),
                ModItems.LUNITA_LEGGINGS.get(), ModItems.LUNITA_BOOTS.get())) {
            keep(player, MobEffects.NIGHT_VISION, 300, 0);
            keep(player, MobEffects.SPEED, 60, 0);
        }
        if (wearing(player, ModItems.UMBRIO_HELMET.get(), ModItems.UMBRIO_CHESTPLATE.get(),
                ModItems.UMBRIO_LEGGINGS.get(), ModItems.UMBRIO_BOOTS.get())) {
            keep(player, MobEffects.STRENGTH, 60, 0);
            if (player.isShiftKeyDown()) {
                keep(player, MobEffects.INVISIBILITY, 40, 0);
            }
        }
        if (wearing(player, ModItems.ASTRALITA_HELMET.get(), ModItems.ASTRALITA_CHESTPLATE.get(),
                ModItems.ASTRALITA_LEGGINGS.get(), ModItems.ASTRALITA_BOOTS.get())) {
            keep(player, MobEffects.RESISTANCE, 60, 0);
            keep(player, MobEffects.FIRE_RESISTANCE, 60, 0);
            keep(player, MobEffects.SLOW_FALLING, 60, 0);
        }
        if (player.getMainHandItem().is(ModItems.ECLIPSE_SCEPTER.get())) {
            keep(player, MobEffects.STRENGTH, 60, 1);
            keep(player, MobEffects.RESISTANCE, 60, 1);
            keep(player, MobEffects.REGENERATION, 60, 0);
        }
    }

    // ------------------------------------------------------------ first join and cleanup
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && !player.getPersistentData().getBooleanOr("noctelia_welcomed", false)) {
            player.getPersistentData().putBoolean("noctelia_welcomed", true);
            player.getInventory().add(new ItemStack(ModItems.CODEX.get()));
            player.sendSystemMessage(Component.translatable("noctelia.welcome"));
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getOriginal().getPersistentData().getBooleanOr("noctelia_welcomed", false)) {
            event.getEntity().getPersistentData().putBoolean("noctelia_welcomed", true);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        VEIN_MINERS.remove(event.getEntity().getUUID());
        FRESH_CORPSES.remove(event.getEntity().getUUID());
    }
}
